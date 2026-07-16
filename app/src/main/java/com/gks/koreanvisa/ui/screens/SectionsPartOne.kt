package com.gks.koreanvisa.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.ui.text.input.KeyboardType
import com.gks.koreanvisa.core.model.EducationLevel
import com.gks.koreanvisa.core.model.MaritalStatus
import com.gks.koreanvisa.core.model.PassportType
import com.gks.koreanvisa.core.model.Sex
import com.gks.koreanvisa.core.model.StayPeriod
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.model.YesNo
import com.gks.koreanvisa.ui.components.BilingualRadioGroup
import com.gks.koreanvisa.ui.components.BilingualTextField
import com.gks.koreanvisa.ui.components.ConditionalDetail
import com.gks.koreanvisa.ui.components.DateField
import com.gks.koreanvisa.ui.components.YesNoField

/** All screens receive the current form and an immutable updater. */
typealias Update = (transform: (VisaApplication) -> VisaApplication) -> Unit

/** 1. Personal Details / 인적사항 */
@Composable
fun PersonalSection(app: VisaApplication, update: Update) {
    val p = app.personal
    fun set(block: (com.gks.koreanvisa.core.model.PersonalDetails) -> com.gks.koreanvisa.core.model.PersonalDetails) =
        update { it.copy(personal = block(it.personal)) }

    BilingualTextField("Family Name (English)", "성", p.familyNameEn,
        { v -> set { it.copy(familyNameEn = v) } }, required = true)
    BilingualTextField("Given Names (English)", "명", p.givenNamesEn,
        { v -> set { it.copy(givenNamesEn = v) } }, required = true)
    BilingualTextField("Name in Chinese characters", "한자성명", p.hanjaName,
        { v -> set { it.copy(hanjaName = v) } })
    BilingualRadioGroup("Sex", "성별", Sex.entries, p.sex,
        { v -> set { it.copy(sex = v) } }, required = true)
    DateField("Date of Birth", "생년월일", p.dateOfBirth,
        { v -> set { it.copy(dateOfBirth = v) } }, required = true)
    BilingualTextField("Nationality", "국적", p.nationality,
        { v -> set { it.copy(nationality = v) } }, required = true)
    BilingualTextField("Country of Birth", "출생국가", p.countryOfBirth,
        { v -> set { it.copy(countryOfBirth = v) } }, required = true)
    BilingualTextField("National Identity No.", "국가신분증번호", p.nationalIdNo,
        { v -> set { it.copy(nationalIdNo = v) } })

    YesNoField("Ever used other names to enter/depart Korea?", "이전에 다른 성명 사용 여부",
        p.usedOtherNames, { v -> set { it.copy(usedOtherNames = v) } })
    ConditionalDetail(p.usedOtherNames == YesNo.YES) {
        BilingualTextField("Other Family Name", "이전 성", p.otherFamilyName,
            { v -> set { it.copy(otherFamilyName = v) } })
        BilingualTextField("Other Given Name", "이전 명", p.otherGivenName,
            { v -> set { it.copy(otherGivenName = v) } })
    }

    YesNoField("Citizen of more than one country?", "복수 국적 여부",
        p.multipleCitizenship, { v -> set { it.copy(multipleCitizenship = v) } })
    ConditionalDetail(p.multipleCitizenship == YesNo.YES) {
        BilingualTextField("Countries of citizenship", "국적 국가", p.citizenshipCountries,
            { v -> set { it.copy(citizenshipCountries = v) } })
    }
}

/** 2. Details of Visa Application / 신청 사증 정보 */
@Composable
fun VisaSection(app: VisaApplication, update: Update) {
    val v = app.visa
    BilingualRadioGroup("Period of Stay", "체류기간", StayPeriod.entries, v.stayPeriod,
        { sel -> update { it.copy(visa = it.visa.copy(stayPeriod = sel)) } }, required = true)
    BilingualTextField("Status of Stay (e.g. D-2 study)", "체류자격", v.statusOfStay,
        { sel -> update { it.copy(visa = it.visa.copy(statusOfStay = sel)) } }, required = true)
}

/** 3. Passport Information / 여권정보 */
@Composable
fun PassportSection(app: VisaApplication, update: Update) {
    val p = app.passport
    fun set(block: (com.gks.koreanvisa.core.model.PassportInfo) -> com.gks.koreanvisa.core.model.PassportInfo) =
        update { it.copy(passport = block(it.passport)) }

    BilingualRadioGroup("Passport Type", "여권종류", PassportType.entries, p.type,
        { v -> set { it.copy(type = v) } }, required = true)
    ConditionalDetail(p.type == PassportType.OTHER) {
        BilingualTextField("Other passport type", "기타 상세", p.typeOther,
            { v -> set { it.copy(typeOther = v) } })
    }
    BilingualTextField("Passport No.", "여권번호", p.number,
        { v -> set { it.copy(number = v) } }, required = true)
    BilingualTextField("Country of Passport", "발급국가", p.countryOfPassport,
        { v -> set { it.copy(countryOfPassport = v) } }, required = true)
    BilingualTextField("Place of Issue", "발급지", p.placeOfIssue,
        { v -> set { it.copy(placeOfIssue = v) } })
    DateField("Date of Issue", "발급일자", p.dateOfIssue,
        { v -> set { it.copy(dateOfIssue = v) } }, required = true)
    DateField("Date of Expiry", "기간만료일", p.dateOfExpiry,
        { v -> set { it.copy(dateOfExpiry = v) } }, required = true)

    YesNoField("Any other valid passport?", "다른 여권 소지 여부",
        p.hasOtherPassport, { v -> set { it.copy(hasOtherPassport = v) } })
    ConditionalDetail(p.hasOtherPassport == YesNo.YES) {
        BilingualRadioGroup("Other passport type", "여권종류", PassportType.entries,
            p.otherPassport.type,
            { v -> set { it.copy(otherPassport = it.otherPassport.copy(type = v)) } })
        BilingualTextField("Other passport no.", "여권번호", p.otherPassport.number,
            { v -> set { it.copy(otherPassport = it.otherPassport.copy(number = v)) } })
        BilingualTextField("Other passport country", "발급국가", p.otherPassport.country,
            { v -> set { it.copy(otherPassport = it.otherPassport.copy(country = v)) } })
        DateField("Other passport expiry", "기간만료일", p.otherPassport.dateOfExpiry,
            { v -> set { it.copy(otherPassport = it.otherPassport.copy(dateOfExpiry = v)) } })
    }
}

/** 4. Contact Information / 연락처 */
@Composable
fun ContactSection(app: VisaApplication, update: Update) {
    val c = app.contact
    fun set(block: (com.gks.koreanvisa.core.model.ContactInfo) -> com.gks.koreanvisa.core.model.ContactInfo) =
        update { it.copy(contact = block(it.contact)) }

    BilingualTextField("Home Country Address", "본국 주소", c.homeCountryAddress,
        { v -> set { it.copy(homeCountryAddress = v) } }, required = true, singleLine = false)
    BilingualTextField("Current Residential Address", "현 거주지", c.currentResidentialAddress,
        { v -> set { it.copy(currentResidentialAddress = v) } }, singleLine = false)
    BilingualTextField("Cell Phone / Telephone No.", "휴대전화 또는 일반전화", c.cellOrTelephone,
        { v -> set { it.copy(cellOrTelephone = v) } }, required = true, keyboardType = KeyboardType.Phone)
    BilingualTextField("E-mail", "전자우편", c.email,
        { v -> set { it.copy(email = v) } }, required = true, keyboardType = KeyboardType.Email)

    BilingualTextField("Emergency contact – Name", "비상연락처 성명", c.emergency.fullName,
        { v -> set { it.copy(emergency = it.emergency.copy(fullName = v)) } })
    BilingualTextField("Emergency contact – Country", "비상연락처 거주국가", c.emergency.countryOfResidence,
        { v -> set { it.copy(emergency = it.emergency.copy(countryOfResidence = v)) } })
    BilingualTextField("Emergency contact – Phone", "비상연락처 전화번호", c.emergency.telephone,
        { v -> set { it.copy(emergency = it.emergency.copy(telephone = v)) } }, keyboardType = KeyboardType.Phone)
    BilingualTextField("Emergency contact – Relationship", "비상연락처 관계", c.emergency.relationship,
        { v -> set { it.copy(emergency = it.emergency.copy(relationship = v)) } })
}

/** 5. Marital Status and Family Details / 혼인사항 및 가족사항 */
@Composable
fun MaritalSection(app: VisaApplication, update: Update) {
    val m = app.marital
    fun set(block: (com.gks.koreanvisa.core.model.MaritalFamily) -> com.gks.koreanvisa.core.model.MaritalFamily) =
        update { it.copy(marital = block(it.marital)) }

    BilingualRadioGroup("Current Marital Status", "현재 혼인사항", MaritalStatus.entries, m.status,
        { v -> set { it.copy(status = v) } }, required = true)
    ConditionalDetail(m.status == MaritalStatus.MARRIED) {
        BilingualTextField("Spouse – Family Name", "배우자 성", m.spouse.familyName,
            { v -> set { it.copy(spouse = it.spouse.copy(familyName = v)) } })
        BilingualTextField("Spouse – Given Names", "배우자 명", m.spouse.givenNames,
            { v -> set { it.copy(spouse = it.spouse.copy(givenNames = v)) } })
        DateField("Spouse – Date of Birth", "배우자 생년월일", m.spouse.dateOfBirth,
            { v -> set { it.copy(spouse = it.spouse.copy(dateOfBirth = v)) } })
        BilingualTextField("Spouse – Nationality", "배우자 국적", m.spouse.nationality,
            { v -> set { it.copy(spouse = it.spouse.copy(nationality = v)) } })
        BilingualTextField("Spouse – Residential Address", "배우자 거주지", m.spouse.residentialAddress,
            { v -> set { it.copy(spouse = it.spouse.copy(residentialAddress = v)) } }, singleLine = false)
        BilingualTextField("Spouse – Contact No.", "배우자 연락처", m.spouse.contactNo,
            { v -> set { it.copy(spouse = it.spouse.copy(contactNo = v)) } }, keyboardType = KeyboardType.Phone)
    }
    YesNoField("Any children?", "자녀 유무", m.hasChildren,
        { v -> set { it.copy(hasChildren = v) } })
    ConditionalDetail(m.hasChildren == YesNo.YES) {
        BilingualTextField("Number of children", "자녀수", m.numberOfChildren,
            { v -> set { it.copy(numberOfChildren = v) } }, keyboardType = KeyboardType.Number)
    }
}

/** 6. Education / 학력 */
@Composable
fun EducationSection(app: VisaApplication, update: Update) {
    val e = app.education
    fun set(block: (com.gks.koreanvisa.core.model.Education) -> com.gks.koreanvisa.core.model.Education) =
        update { it.copy(education = block(it.education)) }

    BilingualRadioGroup("Highest level of education", "최종학력", EducationLevel.entries, e.highestLevel,
        { v -> set { it.copy(highestLevel = v) } }, required = true)
    ConditionalDetail(e.highestLevel == EducationLevel.OTHER) {
        BilingualTextField("Other – details", "기타 상세", e.highestLevelOther,
            { v -> set { it.copy(highestLevelOther = v) } })
    }
    BilingualTextField("Name of School", "학교명", e.schoolName,
        { v -> set { it.copy(schoolName = v) } }, required = true)
    BilingualTextField("Location of School (city/province/country)", "학교 소재지", e.schoolLocation,
        { v -> set { it.copy(schoolLocation = v) } })
}
