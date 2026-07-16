package com.gks.koreanvisa.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import com.gks.koreanvisa.core.model.FamilyMember
import com.gks.koreanvisa.core.model.KoreaVisit
import com.gks.koreanvisa.core.model.Occupation
import com.gks.koreanvisa.core.model.PurposeOfVisit
import com.gks.koreanvisa.core.model.TravelEntry
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.model.YesNo
import com.gks.koreanvisa.ui.components.BilingualRadioGroup
import com.gks.koreanvisa.ui.components.BilingualTextField
import com.gks.koreanvisa.ui.components.ConditionalDetail
import com.gks.koreanvisa.ui.components.DateField
import com.gks.koreanvisa.ui.components.RepeatableList
import com.gks.koreanvisa.ui.components.YesNoField

/** 7. Employment / 직업 */
@Composable
fun EmploymentSection(app: VisaApplication, update: Update) {
    val e = app.employment
    fun set(block: (com.gks.koreanvisa.core.model.Employment) -> com.gks.koreanvisa.core.model.Employment) =
        update { it.copy(employment = block(it.employment)) }

    BilingualRadioGroup("Occupation", "직업", Occupation.entries, e.occupation,
        { v -> set { it.copy(occupation = v) } }, required = true)
    ConditionalDetail(e.occupation == Occupation.OTHER) {
        BilingualTextField("Other – details", "기타 상세", e.occupationOther,
            { v -> set { it.copy(occupationOther = v) } })
    }
    BilingualTextField("Company / Institute / School", "회사/기관/학교명", e.organizationName,
        { v -> set { it.copy(organizationName = v) } })
    BilingualTextField("Position / Course", "직위/과정", e.position,
        { v -> set { it.copy(position = v) } })
    BilingualTextField("Address", "주소", e.organizationAddress,
        { v -> set { it.copy(organizationAddress = v) } }, singleLine = false)
    BilingualTextField("Telephone No.", "전화번호", e.organizationPhone,
        { v -> set { it.copy(organizationPhone = v) } }, keyboardType = KeyboardType.Phone)
}

/** 8. Details of Visit / 방문정보 */
@Composable
fun VisitSection(app: VisaApplication, update: Update) {
    val v = app.visit
    fun set(block: (com.gks.koreanvisa.core.model.VisitDetails) -> com.gks.koreanvisa.core.model.VisitDetails) =
        update { it.copy(visit = block(it.visit)) }

    BilingualRadioGroup("Purpose of Visit", "입국목적", PurposeOfVisit.entries, v.purpose,
        { sel -> set { it.copy(purpose = sel) } }, required = true)
    ConditionalDetail(v.purpose == PurposeOfVisit.OTHER) {
        BilingualTextField("Other – details", "기타 상세", v.purposeOther,
            { sel -> set { it.copy(purposeOther = sel) } })
    }
    BilingualTextField("Intended Period of Stay", "체류예정기간", v.intendedPeriodOfStay,
        { sel -> set { it.copy(intendedPeriodOfStay = sel) } }, required = true)
    DateField("Intended Date of Entry", "입국예정일", v.intendedDateOfEntry,
        { sel -> set { it.copy(intendedDateOfEntry = sel) } }, required = true)
    BilingualTextField("Address in Korea (incl. hotels)", "체류예정지", v.addressInKorea,
        { sel -> set { it.copy(addressInKorea = sel) } }, required = true, singleLine = false)
    BilingualTextField("Contact No. in Korea", "한국 내 연락처", v.contactInKorea,
        { sel -> set { it.copy(contactInKorea = sel) } }, keyboardType = KeyboardType.Phone)

    YesNoField("Travelled to Korea in the last 5 years?", "과거 5년간 한국 방문 경력",
        v.visitedKoreaLast5Years, { sel -> set { it.copy(visitedKoreaLast5Years = sel) } })
    ConditionalDetail(v.visitedKoreaLast5Years == YesNo.YES) {
        BilingualTextField("Number of visits", "방문 횟수", v.koreaVisitCount,
            { sel -> set { it.copy(koreaVisitCount = sel) } }, keyboardType = KeyboardType.Number)
        RepeatableList(
            en = "Visits to Korea", ko = "한국 방문 내역",
            items = v.koreaVisits, newItem = { KoreaVisit() },
            onChange = { list -> set { it.copy(koreaVisits = list) } },
        ) { _, item, upd ->
            BilingualTextField("Purpose of Visit", "방문목적", item.purpose,
                { s -> upd(item.copy(purpose = s)) })
            DateField("From", "방문기간 시작", item.periodFrom, { s -> upd(item.copy(periodFrom = s)) })
            DateField("To", "방문기간 종료", item.periodTo, { s -> upd(item.copy(periodTo = s)) })
        }
    }

    YesNoField("Travelled to other countries in the last 5 years?", "과거 5년간 타국 여행",
        v.travelledOtherCountries, { sel -> set { it.copy(travelledOtherCountries = sel) } })
    ConditionalDetail(v.travelledOtherCountries == YesNo.YES) {
        RepeatableList(
            en = "Trips outside your country", ko = "해외 여행 내역",
            items = v.otherTravels, newItem = { TravelEntry() },
            onChange = { list -> set { it.copy(otherTravels = list) } },
        ) { _, item, upd ->
            BilingualTextField("Country", "국가명", item.country, { s -> upd(item.copy(country = s)) })
            BilingualTextField("Purpose of Visit", "방문목적", item.purpose, { s -> upd(item.copy(purpose = s)) })
            DateField("From", "방문기간 시작", item.periodFrom, { s -> upd(item.copy(periodFrom = s)) })
            DateField("To", "방문기간 종료", item.periodTo, { s -> upd(item.copy(periodTo = s)) })
        }
    }

    YesNoField("Family member(s) staying in Korea?", "국내 체류 가족 유무",
        v.hasFamilyInKorea, { sel -> set { it.copy(hasFamilyInKorea = sel) } })
    ConditionalDetail(v.hasFamilyInKorea == YesNo.YES) {
        FamilyMemberList(
            en = "Family in Korea", ko = "국내 체류 가족",
            items = v.familyInKorea,
            onChange = { list -> set { it.copy(familyInKorea = list) } },
        )
    }

    YesNoField("Travelling to Korea with family member(s)?", "동반입국 가족 유무",
        v.travellingWithFamily, { sel -> set { it.copy(travellingWithFamily = sel) } })
    ConditionalDetail(v.travellingWithFamily == YesNo.YES) {
        FamilyMemberList(
            en = "Accompanying family", ko = "동반입국 가족",
            items = v.accompanyingFamily,
            onChange = { list -> set { it.copy(accompanyingFamily = list) } },
        )
    }
}

@Composable
private fun FamilyMemberList(
    en: String,
    ko: String,
    items: List<FamilyMember>,
    onChange: (List<FamilyMember>) -> Unit,
) {
    RepeatableList(en = en, ko = ko, items = items, newItem = { FamilyMember() }, onChange = onChange) { _, item, upd ->
        BilingualTextField("Full name (English)", "성명", item.fullName, { s -> upd(item.copy(fullName = s)) })
        DateField("Date of Birth", "생년월일", item.dateOfBirth, { s -> upd(item.copy(dateOfBirth = s)) })
        BilingualTextField("Nationality", "국적", item.nationality, { s -> upd(item.copy(nationality = s)) })
        BilingualTextField("Relationship", "관계", item.relationship, { s -> upd(item.copy(relationship = s)) })
    }
}

/** 9. Details of Invitation / 초청 정보 */
@Composable
fun InvitationSection(app: VisaApplication, update: Update) {
    val inv = app.invitation
    fun set(block: (com.gks.koreanvisa.core.model.Invitation) -> com.gks.koreanvisa.core.model.Invitation) =
        update { it.copy(invitation = block(it.invitation)) }

    YesNoField("Anyone inviting the applicant?", "초청인/초청회사 유무",
        inv.hasInviter, { v -> set { it.copy(hasInviter = v) } })
    ConditionalDetail(inv.hasInviter == YesNo.YES) {
        BilingualTextField("Inviting person / organization", "초청인/초청회사명", inv.name,
            { v -> set { it.copy(name = v) } })
        BilingualTextField("Date of Birth / Business Reg. No.", "생년월일/사업자등록번호", inv.dobOrBizRegNo,
            { v -> set { it.copy(dobOrBizRegNo = v) } })
        BilingualTextField("Relationship", "관계", inv.relationship,
            { v -> set { it.copy(relationship = v) } })
        BilingualTextField("Address", "주소", inv.address,
            { v -> set { it.copy(address = v) } }, singleLine = false)
        BilingualTextField("Phone No.", "전화번호", inv.phone,
            { v -> set { it.copy(phone = v) } }, keyboardType = KeyboardType.Phone)
    }
}

/** 10. Funding Details / 방문경비 */
@Composable
fun FundingSection(app: VisaApplication, update: Update) {
    val f = app.funding
    fun set(block: (com.gks.koreanvisa.core.model.Funding) -> com.gks.koreanvisa.core.model.Funding) =
        update { it.copy(funding = block(it.funding)) }

    BilingualTextField("Estimated travel costs (US dollars)", "방문경비(미국 달러)", f.estimatedCostUsd,
        { v -> set { it.copy(estimatedCostUsd = v) } }, keyboardType = KeyboardType.Number)
    BilingualTextField("Payer – Name / Organization", "경비지급자 성명/회사명", f.payerName,
        { v -> set { it.copy(payerName = v) } })
    BilingualTextField("Payer – Relationship", "관계", f.payerRelationship,
        { v -> set { it.copy(payerRelationship = v) } })
    BilingualTextField("Payer – Type of Support", "지원내용", f.typeOfSupport,
        { v -> set { it.copy(typeOfSupport = v) } }, singleLine = false)
    BilingualTextField("Payer – Contact No.", "연락처", f.payerContactNo,
        { v -> set { it.copy(payerContactNo = v) } }, keyboardType = KeyboardType.Phone)
}

/** 11. Assistance with This Form / 서류 작성 시 도움 여부 */
@Composable
fun AssistanceSection(app: VisaApplication, update: Update) {
    val a = app.assistance
    fun set(block: (com.gks.koreanvisa.core.model.Assistance) -> com.gks.koreanvisa.core.model.Assistance) =
        update { it.copy(assistance = block(it.assistance)) }

    YesNoField("Received assistance completing this form?", "작성 도움 여부",
        a.receivedAssistance, { v -> set { it.copy(receivedAssistance = v) } })
    ConditionalDetail(a.receivedAssistance == YesNo.YES) {
        BilingualTextField("Helper – Full Name", "성명", a.helperName,
            { v -> set { it.copy(helperName = v) } })
        DateField("Helper – Date of Birth", "생년월일", a.helperDateOfBirth,
            { v -> set { it.copy(helperDateOfBirth = v) } })
        BilingualTextField("Helper – Telephone No.", "연락처", a.helperTelephone,
            { v -> set { it.copy(helperTelephone = v) } }, keyboardType = KeyboardType.Phone)
        BilingualTextField("Helper – Relationship", "관계", a.helperRelationship,
            { v -> set { it.copy(helperRelationship = v) } })
    }
}

/** 12. Declaration / 서약 */
@Composable
fun DeclarationSection(app: VisaApplication, update: Update) {
    val d = app.declaration
    fun set(block: (com.gks.koreanvisa.core.model.Declaration) -> com.gks.koreanvisa.core.model.Declaration) =
        update { it.copy(declaration = block(it.declaration)) }

    DeclarationNotice()
    BilingualTextField("Applicant Name (typed signature)", "신청인 성명 (자필서명)", d.applicantName,
        { v -> set { it.copy(applicantName = v) } }, required = true)
    DateField("Date of Application", "신청일자", d.dateOfApplication,
        { v -> set { it.copy(dateOfApplication = v) } }, required = true)
    AgreementCheckbox(checked = d.agreed, onChange = { v -> set { it.copy(agreed = v) } })
}
