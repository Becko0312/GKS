package com.gks.koreanvisa.core

import com.gks.koreanvisa.core.pdf.buildPdfContent
import com.gks.koreanvisa.core.sample.SAMPLE_APPLICATION
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class PdfContentTest {

    private val content = buildPdfContent(SAMPLE_APPLICATION)

    @Test
    fun producesAllTwelveSections() {
        assertEquals(12, content.sections.size)
    }

    @Test
    fun headingsAreNumberedAndBilingual() {
        assertTrue(content.sections.first().heading.startsWith("1. Personal Details"))
        assertTrue(content.sections.first().heading.contains("인적사항"))
        assertTrue(content.sections.last().heading.startsWith("12. Declaration"))
    }

    @Test
    fun keyApplicantValuesAppear() {
        val allValues = content.sections.flatMap { it.fields }.map { it.value }
        assertTrue(allValues.any { it.contains("Khatanbaatar") })
        assertTrue(allValues.any { it.contains("D-2-3") })
        assertTrue(allValues.any { it.contains("Halla University") })
        assertTrue(allValues.any { it.contains("becko0312@gmail.com") })
    }

    @Test
    fun choiceFieldsRenderBilingualLabels() {
        val sexField = content.sections[0].fields.first { it.labelEn == "Sex" }
        assertEquals("Male / 남성", sexField.value)
    }

    @Test
    fun conditionalRowsOnlyAppearWhenRelevant() {
        // Sample is single, so no spouse rows should be produced.
        val maritalFields = content.sections[4].fields.map { it.labelEn }
        assertTrue(maritalFields.none { it.startsWith("Spouse") })
    }

    @Test
    fun listEntriesAreExpanded() {
        // Sample has one past trip to Japan under section 8.
        val visitValues = content.sections[7].fields.map { it.value }
        assertTrue(visitValues.any { it.contains("Japan") })
    }
}
