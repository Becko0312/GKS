package com.gks.koreanvisa.core.model

import kotlinx.serialization.Serializable

/** 4.5 비상시 연락처 Emergency Contact Information. */
@Serializable
data class EmergencyContact(
    val fullName: String = "",
    val countryOfResidence: String = "",
    val telephone: String = "",
    val relationship: String = "",
)

/** 5.2 배우자 인적사항 Spouse details (only when marital status = Married). */
@Serializable
data class Spouse(
    val familyName: String = "",
    val givenNames: String = "",
    val dateOfBirth: String = "",
    val nationality: String = "",
    val residentialAddress: String = "",
    val contactNo: String = "",
)

/** 3.7 다른 여권 정보 Details of another valid passport. */
@Serializable
data class OtherPassport(
    val type: PassportType? = null,
    val typeOther: String = "",
    val number: String = "",
    val country: String = "",
    val dateOfExpiry: String = "",
)

/** 8.6 과거 5년간 한국 방문 경력 A single past visit to Korea. */
@Serializable
data class KoreaVisit(
    val purpose: String = "",
    val periodFrom: String = "",
    val periodTo: String = "",
)

/** 8.7 과거 5년간 여행 국가 A single trip taken outside the country of residence. */
@Serializable
data class TravelEntry(
    val country: String = "",
    val purpose: String = "",
    val periodFrom: String = "",
    val periodTo: String = "",
)

/**
 * 8.8 / 8.9 A family member (staying in Korea, or travelling with the applicant).
 * Scope per the form: spouse, children, parents, siblings.
 */
@Serializable
data class FamilyMember(
    val fullName: String = "",
    val dateOfBirth: String = "",
    val nationality: String = "",
    val relationship: String = "",
)
