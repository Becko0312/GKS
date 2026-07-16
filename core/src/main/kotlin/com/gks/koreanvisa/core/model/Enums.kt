package com.gks.koreanvisa.core.model

import kotlinx.serialization.Serializable

/**
 * Every choice field on the official form is modelled as an enum whose entries carry both the
 * Korean and English label exactly as printed on the paper form. Both the Compose UI and the PDF
 * exporter render from these labels, so the two never drift apart.
 */
interface Bilingual {
    val ko: String
    val en: String
}

/** English + Korean joined, e.g. "Male / 남성" – used on the review screen and in the PDF. */
fun Bilingual.both(): String = "$en / $ko"

@Serializable
enum class Sex(override val ko: String, override val en: String) : Bilingual {
    MALE("남성", "Male"),
    FEMALE("여성", "Female");
}

/** 2.1 체류기간 Period of Stay. */
@Serializable
enum class StayPeriod(override val ko: String, override val en: String) : Bilingual {
    LONG_TERM("90일 이상 장기체류", "Long-term Stay over 90 days"),
    SHORT_TERM("90일 이하 단기체류", "Short-term Stay less than 90 days");
}

/** 3.1 여권종류 Passport Type. */
@Serializable
enum class PassportType(override val ko: String, override val en: String) : Bilingual {
    DIPLOMATIC("외교관", "Diplomatic"),
    OFFICIAL("관용", "Official"),
    REGULAR("일반", "Regular"),
    OTHER("기타", "Other");
}

/** 5.1 현재 혼인사항 Current Marital Status. */
@Serializable
enum class MaritalStatus(override val ko: String, override val en: String) : Bilingual {
    MARRIED("기혼", "Married"),
    DIVORCED("이혼", "Divorced"),
    SINGLE("미혼", "Single");
}

/** 6.1 최종학력 Highest level of education. */
@Serializable
enum class EducationLevel(override val ko: String, override val en: String) : Bilingual {
    MASTER_DOCTORAL("석사/박사", "Master's / Doctoral Degree"),
    BACHELOR("대졸", "Bachelor's Degree"),
    HIGH_SCHOOL("고졸", "High School Diploma"),
    OTHER("기타", "Other");
}

/** 7.1 직업 Current personal circumstances. */
@Serializable
enum class Occupation(override val ko: String, override val en: String) : Bilingual {
    ENTREPRENEUR("사업가", "Entrepreneur"),
    SELF_EMPLOYED("자영업자", "Self-Employed"),
    EMPLOYED("직장인", "Employed"),
    CIVIL_SERVANT("공무원", "Civil Servant"),
    STUDENT("학생", "Student"),
    RETIRED("퇴직자", "Retired"),
    UNEMPLOYED("무직", "Unemployed"),
    OTHER("기타", "Other");
}

/** 8.1 입국목적 Purpose of Visit to Korea. */
@Serializable
enum class PurposeOfVisit(override val ko: String, override val en: String) : Bilingual {
    TOURISM_TRANSIT("관광/통과", "Tourism / Transit"),
    MEETING_CONFERENCE("행사참석", "Meeting, Conference"),
    MEDICAL_TOURISM("의료관광", "Medical Tourism"),
    BUSINESS_TRIP("단기상용", "Business Trip"),
    STUDY_TRAINING("유학/연수", "Study / Training"),
    WORK("취업활동", "Work"),
    TRADE_INVESTMENT("무역/투자/주재", "Trade / Investment / Intra-Corporate Transferee"),
    VISITING_FAMILY("가족 또는 친지방문", "Visiting Family / Relatives / Friends"),
    MARRIAGE_MIGRANT("결혼이민", "Marriage Migrant"),
    DIPLOMATIC_OFFICIAL("외교/공무", "Diplomatic / Official"),
    OTHER("기타", "Other");
}

/** Tri-state yes/no used by every "아니요 No / 예 Yes" toggle on the form. */
@Serializable
enum class YesNo(override val ko: String, override val en: String) : Bilingual {
    NO("아니요", "No"),
    YES("예", "Yes");
}
