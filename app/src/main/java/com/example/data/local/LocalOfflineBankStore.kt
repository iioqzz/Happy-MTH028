package com.example.data.local

import android.content.Context
import com.example.data.bank.MthQuestionBank
import com.example.model.MthChapter
import com.example.model.MthQuestion
import com.example.model.QuestionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

data class OfflineBankStatus(
    val isDownloaded: Boolean = false,
    val isDownloading: Boolean = false,
    val questionCount: Int = 0,
    val newTfCount: Int = 0,
    val fileSizeKb: Long = 0L,
    val downloadedAtMillis: Long = 0L,
    val packageVersion: Int = CURRENT_BANK_VERSION
) {
    companion object {
        const val CURRENT_BANK_VERSION = 2
    }
}

class LocalOfflineBankStore(context: Context) {

    private val appContext = context.applicationContext
    private val bankFile = File(appContext.filesDir, BANK_FILE_NAME)
    private val metaFile = File(appContext.filesDir, META_FILE_NAME)
    private val mutex = Mutex()

    private val _status = MutableStateFlow(readInitialStatus())
    val status: StateFlow<OfflineBankStatus> = _status.asStateFlow()

    private val _questions = MutableStateFlow(readInitialQuestions())
    val questions: StateFlow<List<MthQuestion>> = _questions.asStateFlow()

    private fun readInitialStatus(): OfflineBankStatus {
        return runCatching {
            if (!bankFile.exists() || !metaFile.exists()) return OfflineBankStatus()
            val meta = JSONObject(metaFile.readText(Charsets.UTF_8))
            val version = meta.optInt("version", 0)
            val count = meta.optInt("questionCount", 0)
            if (version != OfflineBankStatus.CURRENT_BANK_VERSION || count <= 0) {
                return OfflineBankStatus()
            }
            OfflineBankStatus(
                isDownloaded = true,
                isDownloading = false,
                questionCount = count,
                newTfCount = meta.optInt("newTfCount", 0),
                fileSizeKb = (bankFile.length() / 1024L).coerceAtLeast(1L),
                downloadedAtMillis = meta.optLong("downloadedAtMillis", bankFile.lastModified()),
                packageVersion = version
            )
        }.getOrDefault(OfflineBankStatus())
    }

    private fun readInitialQuestions(): List<MthQuestion> {
        return runCatching {
            if (!bankFile.exists()) return MthQuestionBank.allQuestions
            val parsed = parseQuestionsJson(bankFile.readText(Charsets.UTF_8))
            if (parsed.size >= MthQuestionBank.allQuestions.size) parsed else MthQuestionBank.allQuestions
        }.getOrDefault(MthQuestionBank.allQuestions)
    }

    suspend fun downloadBankToLocal(): Result<OfflineBankStatus> = withContext(Dispatchers.IO) {
        mutex.withLock {
            _status.value = _status.value.copy(isDownloading = true)
            runCatching {
                val sourceQuestions = MthQuestionBank.allQuestions
                val jsonArray = JSONArray()
                for (q in sourceQuestions) {
                    val obj = JSONObject().apply {
                        put("id", q.id)
                        put("sequenceNumber", q.sequenceNumber)
                        put("chapter", q.chapter.name)
                        put("type", q.type.name)
                        put("sourceTag", q.sourceTag)
                        put("isSampleExpansion", q.isSampleExpansion)
                        put("promptEn", q.promptEn)
                        if (!q.mathBlock.isNullOrEmpty()) {
                            put("mathBlock", q.mathBlock)
                        }
                        put("optionsEn", JSONArray(q.optionsEn))
                        put("correctIndex", q.correctIndex)
                        put("keyConceptZh", q.keyConceptZh)
                        put("explanationZh", q.explanationZh)
                        put("commonPitfallZh", q.commonPitfallZh)
                    }
                    jsonArray.put(obj)
                }

                val root = JSONObject().apply {
                    put("version", OfflineBankStatus.CURRENT_BANK_VERSION)
                    put("totalQuestions", sourceQuestions.size)
                    put("newTfCount", sourceQuestions.count { it.isSampleExpansion })
                    put("questions", jsonArray)
                }

                val tempBankFile = File(appContext.filesDir, "$BANK_FILE_NAME.tmp")
                tempBankFile.writeText(root.toString(), Charsets.UTF_8)
                if (!tempBankFile.renameTo(bankFile)) {
                    tempBankFile.copyTo(bankFile, overwrite = true)
                    tempBankFile.delete()
                }

                val parsedBack = parseQuestionsJson(bankFile.readText(Charsets.UTF_8))
                check(parsedBack.size == sourceQuestions.size) {
                    "离线题库校验失败：期望 ${sourceQuestions.size} 题，实际 ${parsedBack.size} 题"
                }

                val now = System.currentTimeMillis()
                val newTfCount = parsedBack.count { it.isSampleExpansion }
                val metaObj = JSONObject().apply {
                    put("version", OfflineBankStatus.CURRENT_BANK_VERSION)
                    put("questionCount", parsedBack.size)
                    put("newTfCount", newTfCount)
                    put("downloadedAtMillis", now)
                }
                val tempMetaFile = File(appContext.filesDir, "$META_FILE_NAME.tmp")
                tempMetaFile.writeText(metaObj.toString(), Charsets.UTF_8)
                if (!tempMetaFile.renameTo(metaFile)) {
                    tempMetaFile.copyTo(metaFile, overwrite = true)
                    tempMetaFile.delete()
                }

                val newStatus = OfflineBankStatus(
                    isDownloaded = true,
                    isDownloading = false,
                    questionCount = parsedBack.size,
                    newTfCount = newTfCount,
                    fileSizeKb = (bankFile.length() / 1024L).coerceAtLeast(1L),
                    downloadedAtMillis = now,
                    packageVersion = OfflineBankStatus.CURRENT_BANK_VERSION
                )
                _questions.value = parsedBack
                _status.value = newStatus
                newStatus
            }.onFailure {
                _status.value = _status.value.copy(isDownloading = false)
            }
        }
    }

    private fun parseQuestionsJson(raw: String): List<MthQuestion> {
        val root = JSONObject(raw)
        val arr = root.getJSONArray("questions")
        val list = ArrayList<MthQuestion>(arr.length())
        for (i in 0 until arr.length()) {
            val obj = arr.getJSONObject(i)
            val optionsArr = obj.getJSONArray("optionsEn")
            val options = ArrayList<String>(optionsArr.length())
            for (j in 0 until optionsArr.length()) {
                options.add(optionsArr.getString(j))
            }
            list.add(
                MthQuestion(
                    id = obj.getString("id"),
                    sequenceNumber = obj.getInt("sequenceNumber"),
                    chapter = MthChapter.valueOf(obj.getString("chapter")),
                    type = QuestionType.valueOf(obj.getString("type")),
                    sourceTag = obj.getString("sourceTag"),
                    isSampleExpansion = obj.optBoolean("isSampleExpansion", false),
                    promptEn = obj.getString("promptEn"),
                    mathBlock = if (obj.has("mathBlock") && !obj.isNull("mathBlock")) {
                        obj.getString("mathBlock")
                    } else null,
                    optionsEn = options,
                    correctIndex = obj.getInt("correctIndex"),
                    keyConceptZh = obj.getString("keyConceptZh"),
                    explanationZh = obj.getString("explanationZh"),
                    commonPitfallZh = obj.getString("commonPitfallZh")
                )
            )
        }
        return list.sortedWith(compareBy<MthQuestion> { it.chapter.order }.thenBy { it.sequenceNumber })
    }

    private companion object {
        const val BANK_FILE_NAME = "mth028_offline_question_bank.json"
        const val META_FILE_NAME = "mth028_offline_bank_meta.json"
    }
}
