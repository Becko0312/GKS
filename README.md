# Korean Visa Application (D-2) — Android app

A native Android app that helps **foreign students** complete the Republic of Korea
**Visa Application Form** (사증발급신청서 / *VISA APPLICATION FORM*, Immigration Act Enforcement
Rule Form No. 17). It reproduces the whole official form as a guided, **bilingual (Korean + English)**
wizard, validates the input, auto-saves a draft on the device, and exports a filled **PDF** to
share or print for submission.

It is an **unofficial helper tool**. Always confirm current requirements on the
[Korea Visa Portal](https://www.visa.go.kr). All data stays on the device.

## Features

- **All 12 sections** of the official form (personal details, visa, passport, contact, marital &
  family, education, employment, visit, invitation, funding, assistance, declaration).
- **Bilingual labels** on every field, mirroring the paper form.
- **Student-tuned defaults**: Long-term stay, Status of Stay `D-2`, Purpose of Visit *Study/Training*,
  Occupation *Student*.
- **Conditional fields** ("If Yes / If Other, provide details") and **repeatable lists**
  (past visits to Korea, other travel, family members).
- **Validation** with per-section problem summaries and a completeness check before export.
- **Draft auto-save** via DataStore; **Load example** pre-fills a realistic sample student.
- **PDF export** via the platform `PdfDocument` (no third-party PDF dependency), shared through a
  `FileProvider`.

## Project layout

```
core/                     Standalone pure-Kotlin/JVM module — no Android dependencies
  …/core/model            VisaApplication + section data classes + bilingual enums (@Serializable)
  …/core/validation       Required-field / conditional / date / email validation
  …/core/pdf              buildPdfContent(): maps the model into printable bilingual rows
  …/core/sample           SAMPLE_APPLICATION (the worked example)
  src/test                JVM unit tests (serialization, validation, PDF content)
app/                      Android application (Jetpack Compose, Material 3)
  …/ui/components         Reusable bilingual field composables
  …/ui/screens            Home, About, 12 section forms, Review
  …/ui/navigation         NavHost + section dispatcher + export
  …/viewmodel             VisaViewModel (state + auto-save + derived validation)
  …/data                  DraftRepository (Preferences DataStore + JSON)
  …/pdf                   PdfGenerator (renders core PdfContent with PdfDocument/Canvas)
```

The `core` module is a **standalone Gradle build** included into the app via a composite build
(`includeBuild("core")`). That lets the framework-independent logic be compiled and unit-tested
without the Android SDK, while the app consumes it as a normal dependency.

## Build

Requirements: JDK 17+, Android SDK (compileSdk 34, build-tools 34.0.0).

1. `cp local.properties.sample local.properties` and set `sdk.dir` to your Android SDK path
   (or install via Android Studio, which sets it automatically).
2. Build the debug APK:
   ```
   ./gradlew assembleDebug
   ```
   Output: `app/build/outputs/apk/debug/app-debug.apk`.
3. Install on a device/emulator:
   ```
   ./gradlew installDebug
   ```

Opening the project in **Android Studio** and pressing Run also works.

### Build a signed APK in CI

No local Android SDK? Build a **signed release APK** with GitHub Actions instead: push a version
tag (e.g. `v1.0`) and the [`Build Release APK`](.github/workflows/release-apk.yml) workflow builds
it and attaches it to a GitHub Release. See **[RELEASING.md](RELEASING.md)** for the one-time
keystore + secrets setup.

## Test

The core logic has JVM unit tests that run without the Android SDK:

```
cd core && ./gradlew test        # or: gradle test
```

(covers model JSON round-trip, validation rules, and PDF content mapping over the sample data.)

Android instrumentation/UI tests require a device or emulator and the SDK.

## Notes on the reference form

The field structure, section numbering, and bilingual labels follow the official form image
provided as the design reference. The **Load example** feature and the test fixtures use the
sample data from that reference (a Mongolian student applying for a D-2-3 study visa).
