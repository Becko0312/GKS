package com.gks.koreanvisa.core.model

/** The 12 numbered sections of the form, in order, with the exact bilingual headings. */
enum class FormSection(val number: Int, override val ko: String, override val en: String) : Bilingual {
    PERSONAL(1, "인적사항", "Personal Details"),
    VISA(2, "신청 사증 정보", "Details of Visa Application"),
    PASSPORT(3, "여권정보", "Passport Information"),
    CONTACT(4, "연락처", "Contact Information"),
    MARITAL(5, "혼인사항 및 가족사항", "Marital Status and Family Details"),
    EDUCATION(6, "학력", "Education"),
    EMPLOYMENT(7, "직업", "Employment"),
    VISIT(8, "방문정보", "Details of Visit"),
    INVITATION(9, "초청 정보", "Details of Invitation"),
    FUNDING(10, "방문경비", "Funding Details"),
    ASSISTANCE(11, "서류 작성 시 도움 여부", "Assistance with This Form"),
    DECLARATION(12, "서약", "Declaration");

    /** Heading as printed on the form, e.g. "1. Personal Details / 인적사항". */
    fun heading(): String = "$number. $en / $ko"
}
