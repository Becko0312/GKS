package com.gks.koreanvisa.core.model

import kotlinx.serialization.Serializable

/**
 * A complete Korean Visa Application (사증발급신청서 / VISA APPLICATION FORM, Immigration Act
 * Enforcement Rule Form No. 17). Structure mirrors the paper form's 12 numbered sections.
 *
 * Every field defaults to an empty / unanswered value so a blank draft is a valid instance, and
 * the whole tree is @Serializable so a draft can be persisted as JSON.
 */
@Serializable
data class VisaApplication(
    val personal: PersonalDetails = PersonalDetails(),
    val visa: VisaDetails = VisaDetails(),
    val passport: PassportInfo = PassportInfo(),
    val contact: ContactInfo = ContactInfo(),
    val marital: MaritalFamily = MaritalFamily(),
    val education: Education = Education(),
    val employment: Employment = Employment(),
    val visit: VisitDetails = VisitDetails(),
    val invitation: Invitation = Invitation(),
    val funding: Funding = Funding(),
    val assistance: Assistance = Assistance(),
    val declaration: Declaration = Declaration(),
)

/** 1. 인적사항 / PERSONAL DETAILS */
@Serializable
data class PersonalDetails(
    val familyNameEn: String = "",
    val givenNamesEn: String = "",
    val hanjaName: String = "",
    val sex: Sex? = null,
    val dateOfBirth: String = "",           // yyyy/mm/dd
    val nationality: String = "",
    val countryOfBirth: String = "",
    val nationalIdNo: String = "",
    // 1.8 Has the applicant ever used any other names to enter/depart Korea?
    val usedOtherNames: YesNo? = null,
    val otherFamilyName: String = "",
    val otherGivenName: String = "",
    // 1.9 Is the applicant a citizen of more than one country?
    val multipleCitizenship: YesNo? = null,
    val citizenshipCountries: String = "",
)

/** 2. 신청 사증 정보 / DETAILS OF VISA APPLICATION. Defaults tuned for foreign students (D-2). */
@Serializable
data class VisaDetails(
    val stayPeriod: StayPeriod? = StayPeriod.LONG_TERM,
    val statusOfStay: String = "D-2",       // 유학 Study
)

/** 3. 여권정보 / PASSPORT INFORMATION */
@Serializable
data class PassportInfo(
    val type: PassportType? = PassportType.REGULAR,
    val typeOther: String = "",
    val number: String = "",
    val countryOfPassport: String = "",
    val placeOfIssue: String = "",
    val dateOfIssue: String = "",
    val dateOfExpiry: String = "",
    val hasOtherPassport: YesNo? = null,
    val otherPassport: OtherPassport = OtherPassport(),
)

/** 4. 연락처 / CONTACT INFORMATION */
@Serializable
data class ContactInfo(
    val homeCountryAddress: String = "",
    val currentResidentialAddress: String = "",
    val cellOrTelephone: String = "",
    val email: String = "",
    val emergency: EmergencyContact = EmergencyContact(),
)

/** 5. 혼인사항 및 가족사항 / MARITAL STATUS AND FAMILY DETAILS */
@Serializable
data class MaritalFamily(
    val status: MaritalStatus? = null,
    val spouse: Spouse = Spouse(),
    val hasChildren: YesNo? = null,
    val numberOfChildren: String = "",
)

/** 6. 학력 / EDUCATION */
@Serializable
data class Education(
    val highestLevel: EducationLevel? = null,
    val highestLevelOther: String = "",
    val schoolName: String = "",
    val schoolLocation: String = "",       // city / province / country
)

/** 7. 직업 / EMPLOYMENT. Defaults to Student for the foreign-student use case. */
@Serializable
data class Employment(
    val occupation: Occupation? = Occupation.STUDENT,
    val occupationOther: String = "",
    val organizationName: String = "",     // company / institute / school
    val position: String = "",             // position / course
    val organizationAddress: String = "",
    val organizationPhone: String = "",
)

/** 8. 방문정보 / DETAILS OF VISIT. Purpose defaults to Study/Training. */
@Serializable
data class VisitDetails(
    val purpose: PurposeOfVisit? = PurposeOfVisit.STUDY_TRAINING,
    val purposeOther: String = "",
    val intendedPeriodOfStay: String = "",
    val intendedDateOfEntry: String = "",
    val addressInKorea: String = "",
    val contactInKorea: String = "",
    // 8.6 travelled to Korea in the last 5 years?
    val visitedKoreaLast5Years: YesNo? = null,
    val koreaVisitCount: String = "",
    val koreaVisits: List<KoreaVisit> = emptyList(),
    // 8.7 travelled outside country of residence (excl. Korea) in the last 5 years?
    val travelledOtherCountries: YesNo? = null,
    val otherTravels: List<TravelEntry> = emptyList(),
    // 8.8 family member(s) staying in Korea?
    val hasFamilyInKorea: YesNo? = null,
    val familyInKorea: List<FamilyMember> = emptyList(),
    // 8.9 travelling to Korea with family member(s)?
    val travellingWithFamily: YesNo? = null,
    val accompanyingFamily: List<FamilyMember> = emptyList(),
)

/** 9. 초청 정보 / DETAILS OF INVITATION */
@Serializable
data class Invitation(
    val hasInviter: YesNo? = null,
    val name: String = "",                 // inviting person / organization
    val dobOrBizRegNo: String = "",
    val relationship: String = "",
    val address: String = "",
    val phone: String = "",
)

/** 10. 방문경비 / FUNDING DETAILS */
@Serializable
data class Funding(
    val estimatedCostUsd: String = "",
    val payerName: String = "",            // person / organization paying
    val payerRelationship: String = "",
    val typeOfSupport: String = "",
    val payerContactNo: String = "",
)

/** 11. 서류 작성 시 도움 여부 / ASSISTANCE WITH THIS FORM */
@Serializable
data class Assistance(
    val receivedAssistance: YesNo? = null,
    val helperName: String = "",
    val helperDateOfBirth: String = "",
    val helperTelephone: String = "",
    val helperRelationship: String = "",
)

/** 12. 서약 / DECLARATION */
@Serializable
data class Declaration(
    val dateOfApplication: String = "",    // yyyy/mm/dd
    val applicantName: String = "",
    val agreed: Boolean = false,
)
