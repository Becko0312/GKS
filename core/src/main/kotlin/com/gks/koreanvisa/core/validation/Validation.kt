package com.gks.koreanvisa.core.validation

import com.gks.koreanvisa.core.model.FormSection
import com.gks.koreanvisa.core.model.MaritalStatus
import com.gks.koreanvisa.core.model.PassportType
import com.gks.koreanvisa.core.model.VisaApplication
import com.gks.koreanvisa.core.model.YesNo

/** A single validation problem, tied to the section it belongs to. */
data class ValidationError(val section: FormSection, val message: String)

private val DATE_REGEX = Regex("""^\d{4}/\d{2}/\d{2}$""")
private val EMAIL_REGEX = Regex("""^[^@\s]+@[^@\s]+\.[^@\s]+$""")

/** True for a well-formed yyyy/mm/dd date (also does a light range check on month/day). */
fun isValidDate(value: String): Boolean {
    if (!DATE_REGEX.matches(value)) return false
    val (_, m, d) = value.split("/")
    val month = m.toInt()
    val day = d.toInt()
    return month in 1..12 && day in 1..31
}

fun isValidEmail(value: String): Boolean = EMAIL_REGEX.matches(value)

/**
 * Validates the whole application and returns every problem found. An empty list means the form is
 * ready to export. Conditional rules mirror the form: e.g. spouse details are required only when
 * marital status is Married, and "If Yes/Other, provide details" fields are enforced.
 */
fun validate(app: VisaApplication): List<ValidationError> {
    val errors = mutableListOf<ValidationError>()
    fun require(section: FormSection, condition: Boolean, message: String) {
        if (!condition) errors += ValidationError(section, message)
    }

    // 1. Personal details
    with(app.personal) {
        require(FormSection.PERSONAL, familyNameEn.isNotBlank(), "Family name (English) is required")
        require(FormSection.PERSONAL, givenNamesEn.isNotBlank(), "Given names (English) are required")
        require(FormSection.PERSONAL, sex != null, "Sex is required")
        require(FormSection.PERSONAL, dateOfBirth.isNotBlank(), "Date of birth is required")
        if (dateOfBirth.isNotBlank()) {
            require(FormSection.PERSONAL, isValidDate(dateOfBirth), "Date of birth must be yyyy/mm/dd")
        }
        require(FormSection.PERSONAL, nationality.isNotBlank(), "Nationality is required")
        require(FormSection.PERSONAL, countryOfBirth.isNotBlank(), "Country of birth is required")
        if (usedOtherNames == YesNo.YES) {
            require(
                FormSection.PERSONAL,
                otherFamilyName.isNotBlank() || otherGivenName.isNotBlank(),
                "Provide the other name(s) previously used",
            )
        }
        if (multipleCitizenship == YesNo.YES) {
            require(FormSection.PERSONAL, citizenshipCountries.isNotBlank(), "List the countries of citizenship")
        }
    }

    // 2. Visa details
    with(app.visa) {
        require(FormSection.VISA, stayPeriod != null, "Period of stay is required")
        require(FormSection.VISA, statusOfStay.isNotBlank(), "Status of stay is required")
    }

    // 3. Passport
    with(app.passport) {
        require(FormSection.PASSPORT, type != null, "Passport type is required")
        if (type == PassportType.OTHER) {
            require(FormSection.PASSPORT, typeOther.isNotBlank(), "Describe the 'Other' passport type")
        }
        require(FormSection.PASSPORT, number.isNotBlank(), "Passport number is required")
        require(FormSection.PASSPORT, countryOfPassport.isNotBlank(), "Country of passport is required")
        require(FormSection.PASSPORT, dateOfIssue.isNotBlank(), "Date of issue is required")
        if (dateOfIssue.isNotBlank()) {
            require(FormSection.PASSPORT, isValidDate(dateOfIssue), "Date of issue must be yyyy/mm/dd")
        }
        require(FormSection.PASSPORT, dateOfExpiry.isNotBlank(), "Date of expiry is required")
        if (dateOfExpiry.isNotBlank()) {
            require(FormSection.PASSPORT, isValidDate(dateOfExpiry), "Date of expiry must be yyyy/mm/dd")
        }
    }

    // 4. Contact
    with(app.contact) {
        require(FormSection.CONTACT, homeCountryAddress.isNotBlank(), "Home country address is required")
        require(FormSection.CONTACT, cellOrTelephone.isNotBlank(), "A phone number is required")
        require(FormSection.CONTACT, email.isNotBlank(), "E-mail is required")
        if (email.isNotBlank()) {
            require(FormSection.CONTACT, isValidEmail(email), "E-mail format looks invalid")
        }
    }

    // 5. Marital / family
    with(app.marital) {
        require(FormSection.MARITAL, status != null, "Marital status is required")
        if (status == MaritalStatus.MARRIED) {
            require(
                FormSection.MARITAL,
                spouse.familyName.isNotBlank() && spouse.givenNames.isNotBlank(),
                "Spouse name is required when married",
            )
        }
        if (hasChildren == YesNo.YES) {
            require(FormSection.MARITAL, numberOfChildren.isNotBlank(), "Number of children is required")
        }
    }

    // 6. Education
    with(app.education) {
        require(FormSection.EDUCATION, highestLevel != null, "Highest education level is required")
        require(FormSection.EDUCATION, schoolName.isNotBlank(), "School name is required")
    }

    // 7. Employment
    with(app.employment) {
        require(FormSection.EMPLOYMENT, occupation != null, "Occupation is required")
    }

    // 8. Visit
    with(app.visit) {
        require(FormSection.VISIT, purpose != null, "Purpose of visit is required")
        require(FormSection.VISIT, intendedPeriodOfStay.isNotBlank(), "Intended period of stay is required")
        require(FormSection.VISIT, intendedDateOfEntry.isNotBlank(), "Intended date of entry is required")
        if (intendedDateOfEntry.isNotBlank()) {
            require(FormSection.VISIT, isValidDate(intendedDateOfEntry), "Intended date of entry must be yyyy/mm/dd")
        }
        require(FormSection.VISIT, addressInKorea.isNotBlank(), "Address in Korea is required")
    }

    // 12. Declaration
    with(app.declaration) {
        require(FormSection.DECLARATION, applicantName.isNotBlank(), "Applicant name is required")
        require(FormSection.DECLARATION, dateOfApplication.isNotBlank(), "Date of application is required")
        if (dateOfApplication.isNotBlank()) {
            require(FormSection.DECLARATION, isValidDate(dateOfApplication), "Date of application must be yyyy/mm/dd")
        }
        require(FormSection.DECLARATION, agreed, "You must agree to the declaration")
    }

    return errors
}

/** Convenience: problems grouped by section, for badges in the wizard / review screen. */
fun validateBySection(app: VisaApplication): Map<FormSection, List<ValidationError>> =
    validate(app).groupBy { it.section }

/** True when the whole form passes validation and can be exported. */
fun isComplete(app: VisaApplication): Boolean = validate(app).isEmpty()
