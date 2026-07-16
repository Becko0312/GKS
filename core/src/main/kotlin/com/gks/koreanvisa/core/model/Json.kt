package com.gks.koreanvisa.core.model

import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/** Shared JSON configuration used for persisting drafts. Tolerant of schema growth. */
val VisaJson: Json = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
}

fun VisaApplication.toJson(): String = VisaJson.encodeToString(this)

fun visaFromJson(text: String): VisaApplication = VisaJson.decodeFromString(text)
