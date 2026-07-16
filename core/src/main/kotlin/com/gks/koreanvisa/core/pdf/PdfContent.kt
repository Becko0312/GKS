package com.gks.koreanvisa.core.pdf

import com.gks.koreanvisa.core.model.Bilingual
import com.gks.koreanvisa.core.model.FormSection
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.model.YesNo
import com.gks.koreanvisa.core.model.both

/** One printed label/value row. Labels are bilingual; [value] is the applicant's answer. */
data class PdfField(val labelEn: String, val labelKo: String, val value: String)

/** A printed section: a heading plus its rows. */
data class PdfSection(val heading: String, val fields: List<PdfField>)

/** The whole printable document, independent of any drawing framework. */
data class PdfContent(
    val title: String,
    val subtitle: String,
    val sections: List<PdfSection>,
    val declarationNote: String,
)

private fun Bilingual?.display(): String = this?.both() ?: ""

/**
 * Maps a [VisaApplication] into a framework-independent [PdfContent]. This is the single place
 * that decides how each answer is printed, so it is unit-tested on the JVM; the Android exporter
 * only has to lay the resulting rows onto pages.
 */
fun buildPdfContent(app: VisaApplication): PdfContent {
    val sections = mutableListOf<PdfSection>()

    fun section(fs: FormSection, build: MutableList<PdfField>.() -> Unit) {
        val fields = mutableListOf<PdfField>().apply(build)
        sections += PdfSection(fs.heading(), fields)
    }

    fun MutableList<PdfField>.f(en: String, ko: String, value: String) {
        add(PdfField(en, ko, value))
    }

    // 1. Personal details
    section(FormSection.PERSONAL) {
        f("Family Name (English)", "성", app.personal.familyNameEn)
        f("Given Names (English)", "명", app.personal.givenNamesEn)
        f("Name in Chinese characters", "한자성명", app.personal.hanjaName)
        f("Sex", "성별", app.personal.sex.display())
        f("Date of Birth", "생년월일", app.personal.dateOfBirth)
        f("Nationality", "국적", app.personal.nationality)
        f("Country of Birth", "출생국가", app.personal.countryOfBirth)
        f("National Identity No.", "국가신분증번호", app.personal.nationalIdNo)
        f("Used other names to enter/depart Korea?", "다른 성명 사용 여부", app.personal.usedOtherNames.display())
        if (app.personal.usedOtherNames == YesNo.YES) {
            f("Other name(s)", "이전 성명",
                listOf(app.personal.otherFamilyName, app.personal.otherGivenName)
                    .filter { it.isNotBlank() }.joinToString(" "))
        }
        f("Citizen of more than one country?", "복수 국적 여부", app.personal.multipleCitizenship.display())
        if (app.personal.multipleCitizenship == YesNo.YES) {
            f("Countries of citizenship", "국적 국가", app.personal.citizenshipCountries)
        }
    }

    // 2. Visa details
    section(FormSection.VISA) {
        f("Period of Stay", "체류기간", app.visa.stayPeriod.display())
        f("Status of Stay", "체류자격", app.visa.statusOfStay)
    }

    // 3. Passport
    section(FormSection.PASSPORT) {
        f("Passport Type", "여권종류", app.passport.type.display() +
            if (app.passport.typeOther.isNotBlank()) " (${app.passport.typeOther})" else "")
        f("Passport No.", "여권번호", app.passport.number)
        f("Country of Passport", "발급국가", app.passport.countryOfPassport)
        f("Place of Issue", "발급지", app.passport.placeOfIssue)
        f("Date of Issue", "발급일자", app.passport.dateOfIssue)
        f("Date of Expiry", "기간만료일", app.passport.dateOfExpiry)
        f("Other valid passport?", "다른 여권 소지 여부", app.passport.hasOtherPassport.display())
        if (app.passport.hasOtherPassport == YesNo.YES) {
            val op = app.passport.otherPassport
            f("Other passport type", "여권종류", op.type.display())
            f("Other passport no.", "여권번호", op.number)
            f("Other passport country", "발급국가", op.country)
            f("Other passport expiry", "기간만료일", op.dateOfExpiry)
        }
    }

    // 4. Contact
    section(FormSection.CONTACT) {
        f("Home Country Address", "본국 주소", app.contact.homeCountryAddress)
        f("Current Residential Address", "현 거주지", app.contact.currentResidentialAddress)
        f("Cell Phone / Telephone No.", "휴대전화 또는 일반전화", app.contact.cellOrTelephone)
        f("E-mail", "전자우편", app.contact.email)
        f("Emergency contact – Name", "비상연락처 성명", app.contact.emergency.fullName)
        f("Emergency contact – Country", "비상연락처 거주국가", app.contact.emergency.countryOfResidence)
        f("Emergency contact – Phone", "비상연락처 전화번호", app.contact.emergency.telephone)
        f("Emergency contact – Relationship", "비상연락처 관계", app.contact.emergency.relationship)
    }

    // 5. Marital / family
    section(FormSection.MARITAL) {
        f("Current Marital Status", "현재 혼인사항", app.marital.status.display())
        if (app.marital.status?.name == "MARRIED") {
            val s = app.marital.spouse
            f("Spouse – Family Name", "배우자 성", s.familyName)
            f("Spouse – Given Names", "배우자 명", s.givenNames)
            f("Spouse – Date of Birth", "배우자 생년월일", s.dateOfBirth)
            f("Spouse – Nationality", "배우자 국적", s.nationality)
            f("Spouse – Residential Address", "배우자 거주지", s.residentialAddress)
            f("Spouse – Contact No.", "배우자 연락처", s.contactNo)
        }
        f("Has children?", "자녀 유무", app.marital.hasChildren.display())
        if (app.marital.hasChildren == YesNo.YES) {
            f("Number of children", "자녀수", app.marital.numberOfChildren)
        }
    }

    // 6. Education
    section(FormSection.EDUCATION) {
        f("Highest level of education", "최종학력", app.education.highestLevel.display() +
            if (app.education.highestLevelOther.isNotBlank()) " (${app.education.highestLevelOther})" else "")
        f("Name of School", "학교명", app.education.schoolName)
        f("Location of School", "학교 소재지", app.education.schoolLocation)
    }

    // 7. Employment
    section(FormSection.EMPLOYMENT) {
        f("Occupation", "직업", app.employment.occupation.display() +
            if (app.employment.occupationOther.isNotBlank()) " (${app.employment.occupationOther})" else "")
        f("Company/Institute/School", "회사/기관/학교명", app.employment.organizationName)
        f("Position / Course", "직위/과정", app.employment.position)
        f("Address", "주소", app.employment.organizationAddress)
        f("Telephone No.", "전화번호", app.employment.organizationPhone)
    }

    // 8. Visit
    section(FormSection.VISIT) {
        f("Purpose of Visit", "입국목적", app.visit.purpose.display() +
            if (app.visit.purposeOther.isNotBlank()) " (${app.visit.purposeOther})" else "")
        f("Intended Period of Stay", "체류예정기간", app.visit.intendedPeriodOfStay)
        f("Intended Date of Entry", "입국예정일", app.visit.intendedDateOfEntry)
        f("Address in Korea", "체류예정지", app.visit.addressInKorea)
        f("Contact No. in Korea", "한국 내 연락처", app.visit.contactInKorea)
        f("Visited Korea in last 5 years?", "과거 5년간 한국 방문 경력", app.visit.visitedKoreaLast5Years.display())
        if (app.visit.visitedKoreaLast5Years == YesNo.YES) {
            if (app.visit.koreaVisitCount.isNotBlank()) f("Number of visits", "방문 횟수", app.visit.koreaVisitCount)
            app.visit.koreaVisits.forEachIndexed { i, v ->
                f("Korea visit ${i + 1}", "한국 방문 ${i + 1}",
                    "${v.purpose} (${v.periodFrom} ~ ${v.periodTo})")
            }
        }
        f("Travelled to other countries in last 5 years?", "과거 5년간 타국 여행", app.visit.travelledOtherCountries.display())
        app.visit.otherTravels.forEachIndexed { i, t ->
            f("Trip ${i + 1}", "여행 ${i + 1}",
                "${t.country} – ${t.purpose} (${t.periodFrom} ~ ${t.periodTo})")
        }
        f("Family member(s) staying in Korea?", "국내 체류 가족 유무", app.visit.hasFamilyInKorea.display())
        app.visit.familyInKorea.forEachIndexed { i, m ->
            f("Family in Korea ${i + 1}", "국내 가족 ${i + 1}",
                "${m.fullName}, ${m.dateOfBirth}, ${m.nationality}, ${m.relationship}")
        }
        f("Travelling with family member(s)?", "동반입국 가족 유무", app.visit.travellingWithFamily.display())
        app.visit.accompanyingFamily.forEachIndexed { i, m ->
            f("Accompanying family ${i + 1}", "동반 가족 ${i + 1}",
                "${m.fullName}, ${m.dateOfBirth}, ${m.nationality}, ${m.relationship}")
        }
    }

    // 9. Invitation
    section(FormSection.INVITATION) {
        f("Anyone inviting the applicant?", "초청인/초청회사 유무", app.invitation.hasInviter.display())
        if (app.invitation.hasInviter == YesNo.YES) {
            f("Inviting person/organization", "초청인/초청회사명", app.invitation.name)
            f("Date of Birth / Business Reg. No.", "생년월일/사업자등록번호", app.invitation.dobOrBizRegNo)
            f("Relationship", "관계", app.invitation.relationship)
            f("Address", "주소", app.invitation.address)
            f("Phone No.", "전화번호", app.invitation.phone)
        }
    }

    // 10. Funding
    section(FormSection.FUNDING) {
        f("Estimated travel costs (USD)", "방문경비(미국 달러)", app.funding.estimatedCostUsd)
        f("Payer – Name / Organization", "경비지급자 성명/회사명", app.funding.payerName)
        f("Payer – Relationship", "관계", app.funding.payerRelationship)
        f("Payer – Type of Support", "지원내용", app.funding.typeOfSupport)
        f("Payer – Contact No.", "연락처", app.funding.payerContactNo)
    }

    // 11. Assistance
    section(FormSection.ASSISTANCE) {
        f("Received assistance completing this form?", "작성 도움 여부", app.assistance.receivedAssistance.display())
        if (app.assistance.receivedAssistance == YesNo.YES) {
            f("Helper – Full Name", "성명", app.assistance.helperName)
            f("Helper – Date of Birth", "생년월일", app.assistance.helperDateOfBirth)
            f("Helper – Telephone No.", "연락처", app.assistance.helperTelephone)
            f("Helper – Relationship", "관계", app.assistance.helperRelationship)
        }
    }

    // 12. Declaration
    section(FormSection.DECLARATION) {
        f("Applicant Name (Signature)", "신청인 성명 (자필서명)", app.declaration.applicantName)
        f("Date of Application", "신청일자", app.declaration.dateOfApplication)
        f("Agreed to declaration", "서약 동의", if (app.declaration.agreed) "Yes / 예" else "No / 아니요")
    }

    return PdfContent(
        title = "VISA APPLICATION FORM",
        subtitle = "사증발급신청서",
        sections = sections,
        declarationNote = "I declare that the statements made in this application are true and correct, " +
            "and that I will comply with the Immigration Act of the Republic of Korea.",
    )
}
