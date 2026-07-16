package com.gks.koreanvisa.core

import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.model.toJson
import com.gks.koreanvisa.core.model.visaFromJson
import com.gks.koreanvisa.core.sample.SAMPLE_APPLICATION
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class SerializationTest {

    @Test
    fun blankApplicationRoundTrips() {
        val app = VisaApplication()
        assertEquals(app, visaFromJson(app.toJson()))
    }

    @Test
    fun sampleApplicationRoundTrips() {
        assertEquals(SAMPLE_APPLICATION, visaFromJson(SAMPLE_APPLICATION.toJson()))
    }

    @Test
    fun toleratesUnknownKeys() {
        val json = """{"personal":{"familyNameEn":"Kim"},"somethingNew":123}"""
        val app = visaFromJson(json)
        assertEquals("Kim", app.personal.familyNameEn)
    }

    @Test
    fun jsonContainsNestedData() {
        val json = SAMPLE_APPLICATION.toJson()
        assertTrue(json.contains("Khatanbaatar"))
        assertTrue(json.contains("Halla University"))
    }
}
