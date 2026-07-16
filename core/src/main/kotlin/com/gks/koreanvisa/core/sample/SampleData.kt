package com.gks.koreanvisa.core.sample

import com.gks.koreanvisa.core.model.Assistance
import com.gks.koreanvisa.core.model.ContactInfo
import com.gks.koreanvisa.core.model.Declaration
import com.gks.koreanvisa.core.model.Education
import com.gks.koreanvisa.core.model.EducationLevel
import com.gks.koreanvisa.core.model.EmergencyContact
import com.gks.koreanvisa.core.model.Employment
import com.gks.koreanvisa.core.model.Funding
import com.gks.koreanvisa.core.model.Invitation
import com.gks.koreanvisa.core.model.MaritalFamily
import com.gks.koreanvisa.core.model.MaritalStatus
import com.gks.koreanvisa.core.model.Occupation
import com.gks.koreanvisa.core.model.PassportInfo
import com.gks.koreanvisa.core.model.PassportType
import com.gks.koreanvisa.core.model.PersonalDetails
import com.gks.koreanvisa.core.model.PurposeOfVisit
import com.gks.koreanvisa.core.model.Sex
import com.gks.koreanvisa.core.model.StayPeriod
import com.gks.koreanvisa.core.model.TravelEntry
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.model.VisaDetails
import com.gks.koreanvisa.core.model.VisitDetails
import com.gks.koreanvisa.core.model.YesNo

/**
 * The worked example from the reference form: a Mongolian student (BILGUUN Khatanbaatar) applying
 * for a D-2-3 study visa to attend Halla University. Loadable in-app as a "Load example" so users
 * can see a fully completed form, and used by unit tests as a realistic fixture.
 */
val SAMPLE_APPLICATION: VisaApplication = VisaApplication(
    personal = PersonalDetails(
        familyNameEn = "Khatanbaatar",
        givenNamesEn = "BILGUUN",
        sex = Sex.MALE,
        dateOfBirth = "1996/03/12",
        nationality = "Mongolian",
        countryOfBirth = "Mongolia",
        nationalIdNo = "YeE96031214",
        usedOtherNames = YesNo.NO,
        multipleCitizenship = YesNo.NO,
    ),
    visa = VisaDetails(
        stayPeriod = StayPeriod.LONG_TERM,
        statusOfStay = "D-2-3",
    ),
    passport = PassportInfo(
        type = PassportType.REGULAR,
        number = "E2813202",
        countryOfPassport = "Mongolia",
        placeOfIssue = "Ulaanbaatar",
        dateOfIssue = "2020/04/06",
        dateOfExpiry = "2030/04/05",
        hasOtherPassport = YesNo.NO,
    ),
    contact = ContactInfo(
        homeCountryAddress = "Ulaanbaatar city, Bayangol district, 6th khoroo, APT-65, #73",
        currentResidentialAddress = "Same as home country address",
        cellOrTelephone = "(+976) 9933-3506",
        email = "becko0312@gmail.com",
        emergency = EmergencyContact(
            fullName = "Buyankhishig ARIUNTUYA",
            countryOfResidence = "Mongolia",
            telephone = "(+976) 9522-1065",
            relationship = "Mother",
        ),
    ),
    marital = MaritalFamily(
        status = MaritalStatus.SINGLE,
        hasChildren = YesNo.NO,
    ),
    education = Education(
        highestLevel = EducationLevel.BACHELOR,
        schoolName = "Mongolian University of Science and Technology",
        schoolLocation = "Ulaanbaatar city / Mongolia",
    ),
    employment = Employment(
        occupation = Occupation.EMPLOYED,
        organizationName = "Mongolyn Alt LLC",
        position = "Electrical Engineer",
        organizationAddress = "Ulaanbaatar city, Khan-Uul district, 1st khoroo, Chinggis avenue",
        organizationPhone = "(+976) 7575-9707",
    ),
    visit = VisitDetails(
        purpose = PurposeOfVisit.STUDY_TRAINING,
        intendedPeriodOfStay = "2 years",
        intendedDateOfEntry = "2026/03/02",
        addressInKorea = "(26404) 28, Halladae-gil, Heungeop-myeon, Wonju-si, Gangwon-do",
        contactInKorea = "(033) 760-1921~3",
        visitedKoreaLast5Years = YesNo.NO,
        travelledOtherCountries = YesNo.YES,
        otherTravels = listOf(
            TravelEntry(
                country = "Japan",
                purpose = "Work",
                periodFrom = "2019/04/01",
                periodTo = "2021/03/15",
            ),
        ),
        hasFamilyInKorea = YesNo.NO,
        travellingWithFamily = YesNo.NO,
    ),
    invitation = Invitation(
        hasInviter = YesNo.YES,
        name = "Halla University",
        dobOrBizRegNo = "224-82-05645",
        relationship = "Admitting school",
        address = "(26404) 28, Halladae-gil, Heungeop-myeon, Wonju-si, Gangwon-do",
        phone = "(033) 760-1921~3",
    ),
    funding = Funding(
        estimatedCostUsd = "14600",
        payerName = "KHATANBAATAR Khayankhyarvaa / Government of Home Country",
        payerRelationship = "Father / Sponsor Organization",
        typeOfSupport = "Tuition fee and Living expenses",
        payerContactNo = "+976 99055738 / +976-11-327199",
    ),
    assistance = Assistance(
        receivedAssistance = YesNo.NO,
    ),
    declaration = Declaration(
        dateOfApplication = "2026/02/10",
        applicantName = "Khatanbaatar BILGUUN",
        agreed = true,
    ),
)
