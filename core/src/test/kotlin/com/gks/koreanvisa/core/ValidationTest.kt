package com.gks.koreanvisa.core

import com.gks.koreanvisa.core.model.FormSection
import com.gks.koreanvisa.core.model.MaritalStatus
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.model.YesNo
import com.gks.koreanvisa.core.sample.SAMPLE_APPLICATION
import com.gks.koreanvisa.core.validation.isComplete
import com.gks.koreanvisa.core.validation.isValidDate
import com.gks.koreanvisa.core.validation.isValidEmail
import com.gks.koreanvisa.core.validation.validate
import com.gks.koreanvisa.core.validation.validateBySection
import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertTrue

class ValidationTest {

    @Test
    fun blankApplicationHasErrors() {
        val errors = validate(VisaApplication())
        assertTrue(errors.isNotEmpty())
        // The blank form should flag the very first required field.
        assertTrue(errors.any { it.section == FormSection.PERSONAL })
    }

    @Test
    fun sampleApplicationIsComplete() {
        val errors = validate(SAMPLE_APPLICATION)
        assertTrue(errors.isEmpty(), "Sample should validate cleanly but had: $errors")
        assertTrue(isComplete(SAMPLE_APPLICATION))
    }

    @Test
    fun marriedRequiresSpouseName() {
        val app = SAMPLE_APPLICATION.copy(
            marital = SAMPLE_APPLICATION.marital.copy(status = MaritalStatus.MARRIED),
        )
        val marital = validateBySection(app)[FormSection.MARITAL].orEmpty()
        assertTrue(marital.any { it.message.contains("Spouse") })
    }

    @Test
    fun yesToOtherNamesRequiresDetails() {
        val app = SAMPLE_APPLICATION.copy(
            personal = SAMPLE_APPLICATION.personal.copy(
                usedOtherNames = YesNo.YES,
                otherFamilyName = "",
                otherGivenName = "",
            ),
        )
        assertFalse(isComplete(app))
    }

    @Test
    fun invalidDatesAreRejected() {
        assertTrue(isValidDate("2026/03/02"))
        assertFalse(isValidDate("2026-03-02"))
        assertFalse(isValidDate("2026/13/02"))
        assertFalse(isValidDate("March 2, 2026"))
    }

    @Test
    fun invalidEmailsAreRejected() {
        assertTrue(isValidEmail("becko0312@gmail.com"))
        assertFalse(isValidEmail("becko0312"))
        assertFalse(isValidEmail("a@b"))
    }
}
