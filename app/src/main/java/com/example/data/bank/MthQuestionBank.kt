package com.example.data.bank

import com.example.model.MthChapter
import com.example.model.MthQuestion

object MthQuestionBank {
    val allQuestions: List<MthQuestion> = (
        bankCh1Part1 +
            bankCh1Part2 +
            bankCh2Part1 +
            bankCh2Part2 +
            bankCh3And5 +
            bankExtendedDrills +
            bankSampleTfPart1 +
            bankSampleTfPart2 +
            bankSampleTfPart3 +
            bankSampleTfPart4 +
            bankSampleTfPart5
        ).sortedWith(compareBy<MthQuestion> { it.chapter.order }.thenBy { it.sequenceNumber })

    val sampleExpansionCount: Int
        get() = allQuestions.count { it.isSampleExpansion }

    private val byId: Map<String, MthQuestion> = allQuestions.associateBy { it.id }

    fun getById(id: String): MthQuestion? = byId[id]

    fun indexById(id: String): Int {
        val idx = allQuestions.indexOfFirst { it.id == id }
        return if (idx >= 0) idx else 0
    }

    fun firstIndexOfChapter(chapter: MthChapter): Int {
        val idx = allQuestions.indexOfFirst { it.chapter == chapter }
        return if (idx >= 0) idx else 0
    }

    fun questionsForChapter(chapter: MthChapter): List<MthQuestion> =
        allQuestions.filter { it.chapter == chapter }
}
