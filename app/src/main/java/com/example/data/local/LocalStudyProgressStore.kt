package com.example.data.local

import android.content.Context
import com.example.model.QuestionRecord
import com.example.model.UserProgress
import com.google.firebase.Timestamp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.Date

class LocalStudyProgressStore(
    context: Context,
    private val scopeId: String
) {
    private val appContext = context.applicationContext
    private val sanitizedScope = scopeId.replace(Regex("[^a-zA-Z0-9_-]"), "_")
    private val progressFile = File(appContext.filesDir, "mth028_progress_${sanitizedScope}.json")
    private val mutex = Mutex()

    private val state = MutableStateFlow(loadSnapshot())

    private data class LocalSnapshot(
        val progress: UserProgress,
        val records: Map<String, QuestionRecord>
    )

    private fun loadSnapshot(): LocalSnapshot {
        val defaultProgress = UserProgress(
            id = scopeId,
            userId = scopeId,
            displayName = if (scopeId == OFFLINE_LOCAL_SCOPE_ID) "离线学习模式" else ""
        )
        return runCatching {
            if (!progressFile.exists()) {
                return LocalSnapshot(defaultProgress, emptyMap())
            }
            val root = JSONObject(progressFile.readText(Charsets.UTF_8))
            val pObj = root.optJSONObject("progress")
            val progress = if (pObj != null) {
                UserProgress(
                    id = scopeId,
                    userId = scopeId,
                    displayName = pObj.optString("displayName", defaultProgress.displayName),
                    currentQuestionIndex = pObj.optLong("currentQuestionIndex", 0L),
                    answeredCount = pObj.optLong("answeredCount", 0L),
                    correctCount = pObj.optLong("correctCount", 0L),
                    totalAttempts = pObj.optLong("totalAttempts", 0L),
                    createdAt = Timestamp(Date(pObj.optLong("createdAtMs", System.currentTimeMillis()))),
                    updatedAt = Timestamp(Date(pObj.optLong("updatedAtMs", System.currentTimeMillis())))
                )
            } else {
                defaultProgress
            }

            val recsArr = root.optJSONArray("records") ?: JSONArray()
            val recordsMap = LinkedHashMap<String, QuestionRecord>(recsArr.length())
            for (i in 0 until recsArr.length()) {
                val rObj = recsArr.getJSONObject(i)
                val qId = rObj.getString("questionId")
                recordsMap[qId] = QuestionRecord(
                    id = qId,
                    userId = scopeId,
                    questionId = qId,
                    selectedIndex = rObj.optLong("selectedIndex", -1L),
                    correct = rObj.optBoolean("correct", false),
                    inWrongBank = rObj.optBoolean("inWrongBank", false),
                    wrongCount = rObj.optLong("wrongCount", 0L),
                    flagged = rObj.optBoolean("flagged", false),
                    note = rObj.optString("note", ""),
                    createdAt = Timestamp(Date(rObj.optLong("createdAtMs", System.currentTimeMillis()))),
                    updatedAt = Timestamp(Date(rObj.optLong("updatedAtMs", System.currentTimeMillis())))
                )
            }
            LocalSnapshot(progress, recordsMap)
        }.getOrDefault(LocalSnapshot(defaultProgress, emptyMap()))
    }

    private fun writeSnapshotLocked(snapshot: LocalSnapshot) {
        val p = snapshot.progress
        val pObj = JSONObject().apply {
            put("userId", scopeId)
            put("displayName", p.displayName)
            put("currentQuestionIndex", p.currentQuestionIndex)
            put("answeredCount", p.answeredCount)
            put("correctCount", p.correctCount)
            put("totalAttempts", p.totalAttempts)
            put("createdAtMs", p.createdAt?.toDate()?.time ?: System.currentTimeMillis())
            put("updatedAtMs", p.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
        }
        val recsArr = JSONArray()
        for ((_, r) in snapshot.records) {
            recsArr.put(
                JSONObject().apply {
                    put("questionId", r.questionId)
                    put("selectedIndex", r.selectedIndex)
                    put("correct", r.correct)
                    put("inWrongBank", r.inWrongBank)
                    put("wrongCount", r.wrongCount)
                    put("flagged", r.flagged)
                    put("note", r.note)
                    put("createdAtMs", r.createdAt?.toDate()?.time ?: System.currentTimeMillis())
                    put("updatedAtMs", r.updatedAt?.toDate()?.time ?: System.currentTimeMillis())
                }
            )
        }
        val root = JSONObject().apply {
            put("progress", pObj)
            put("records", recsArr)
        }
        val tmp = File(appContext.filesDir, "${progressFile.name}.tmp")
        tmp.writeText(root.toString(), Charsets.UTF_8)
        if (!tmp.renameTo(progressFile)) {
            tmp.copyTo(progressFile, overwrite = true)
            tmp.delete()
        }
    }

    fun observeUserProgress(): Flow<UserProgress> = state.map { it.progress }

    fun observeQuestionRecords(): Flow<Map<String, QuestionRecord>> = state.map { it.records }

    suspend fun cacheRemoteState(
        progress: UserProgress?,
        records: Map<String, QuestionRecord>
    ) = withContext(Dispatchers.IO) {
        mutex.withLock {
            val current = state.value
            val mergedProgress = progress ?: current.progress
            val mergedRecords = if (records.isNotEmpty()) records else current.records
            val next = LocalSnapshot(mergedProgress, mergedRecords)
            writeSnapshotLocked(next)
            state.value = next
        }
    }

    suspend fun submitAnswer(
        displayName: String?,
        questionId: String,
        selectedIndex: Int,
        isCorrect: Boolean,
        nextCursorIndex: Int,
        totalAnsweredCount: Int,
        totalCorrectCount: Int
    ): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val nowTs = Timestamp.now()
                val cur = state.value
                val oldRec = cur.records[questionId]
                val newRec = if (oldRec == null) {
                    QuestionRecord(
                        id = questionId,
                        userId = scopeId,
                        questionId = questionId,
                        selectedIndex = selectedIndex.toLong(),
                        correct = isCorrect,
                        inWrongBank = !isCorrect,
                        wrongCount = if (isCorrect) 0L else 1L,
                        flagged = false,
                        createdAt = nowTs,
                        updatedAt = nowTs
                    )
                } else {
                    oldRec.copy(
                        selectedIndex = selectedIndex.toLong(),
                        correct = isCorrect,
                        inWrongBank = if (!isCorrect) true else oldRec.inWrongBank,
                        wrongCount = if (!isCorrect) oldRec.wrongCount + 1L else oldRec.wrongCount,
                        updatedAt = nowTs
                    )
                }

                val updatedRecords = cur.records.toMutableMap().apply {
                    put(questionId, newRec)
                }
                val newProgress = cur.progress.copy(
                    displayName = (displayName ?: cur.progress.displayName).take(80),
                    currentQuestionIndex = nextCursorIndex.coerceIn(0, 1000).toLong(),
                    answeredCount = totalAnsweredCount.coerceIn(0, 1000).toLong(),
                    correctCount = totalCorrectCount.coerceIn(0, 1000).toLong(),
                    totalAttempts = cur.progress.totalAttempts + 1L,
                    updatedAt = nowTs
                )
                val next = LocalSnapshot(newProgress, updatedRecords)
                writeSnapshotLocked(next)
                state.value = next
            }
        }
    }

    suspend fun updateSequentialCursor(newIndex: Int): Result<Unit> = withContext(Dispatchers.IO) {
        mutex.withLock {
            runCatching {
                val cur = state.value
                val nextProgress = cur.progress.copy(
                    currentQuestionIndex = newIndex.coerceIn(0, 1000).toLong(),
                    updatedAt = Timestamp.now()
                )
                val next = cur.copy(progress = nextProgress)
                writeSnapshotLocked(next)
                state.value = next
            }
        }
    }

    suspend fun toggleFlag(questionId: String, newFlagged: Boolean): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val nowTs = Timestamp.now()
                    val cur = state.value
                    val oldRec = cur.records[questionId]
                    val newRec = (oldRec ?: QuestionRecord(
                        id = questionId,
                        userId = scopeId,
                        questionId = questionId,
                        createdAt = nowTs
                    )).copy(
                        flagged = newFlagged,
                        updatedAt = nowTs
                    )
                    val updatedRecords = cur.records.toMutableMap().apply {
                        put(questionId, newRec)
                    }
                    val next = cur.copy(records = updatedRecords)
                    writeSnapshotLocked(next)
                    state.value = next
                }
            }
        }

    suspend fun removeFromWrongBank(questionId: String): Result<Unit> =
        withContext(Dispatchers.IO) {
            mutex.withLock {
                runCatching {
                    val cur = state.value
                    val oldRec = cur.records[questionId] ?: return@runCatching
                    val updatedRecords = cur.records.toMutableMap().apply {
                        put(
                            questionId,
                            oldRec.copy(
                                inWrongBank = false,
                                updatedAt = Timestamp.now()
                            )
                        )
                    }
                    val next = cur.copy(records = updatedRecords)
                    writeSnapshotLocked(next)
                    state.value = next
                }
            }
        }

    companion object {
        const val OFFLINE_LOCAL_SCOPE_ID = "offline_local"
        private const val PREFS_FILE_NAME = "mth028_app_prefs.json"

        fun isOfflineEntryPreferred(context: Context): Boolean {
            return runCatching {
                val file = File(context.applicationContext.filesDir, PREFS_FILE_NAME)
                if (!file.exists()) return false
                JSONObject(file.readText(Charsets.UTF_8)).optBoolean("offlineMode", false)
            }.getOrDefault(false)
        }

        fun setOfflineEntryPreferred(context: Context, enabled: Boolean) {
            runCatching {
                val file = File(context.applicationContext.filesDir, PREFS_FILE_NAME)
                val obj = JSONObject().apply { put("offlineMode", enabled) }
                file.writeText(obj.toString(), Charsets.UTF_8)
            }
        }
    }
}
