package com.example

import com.example.data.bank.MthQuestionBank
import com.example.model.QuestionType
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun questionBankHas375UniqueQuestionsAnd60PercentSampleTfExpansion() {
        val all = MthQuestionBank.allQuestions
        assertEquals(375, all.size)
        assertEquals(375, all.map { it.id }.toSet().size)
        assertEquals(375, all.map { it.sequenceNumber }.toSet().size)

        val expanded = all.filter { it.isSampleExpansion }
        assertEquals(225, expanded.size)
        assertEquals(60, (expanded.size * 100) / all.size)
        assertTrue(expanded.all { it.type == QuestionType.TRUE_FALSE && it.optionsEn == listOf("True", "False") })

        for (q in all) {
            assertTrue("Empty prompt on ${q.id}", q.promptEn.isNotBlank())
            assertTrue("Empty explanation on ${q.id}", q.explanationZh.isNotBlank())
            assertTrue("Invalid correctIndex on ${q.id}", q.correctIndex in q.optionsEn.indices)
        }
    }
}
