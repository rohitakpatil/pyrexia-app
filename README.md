# Pyrexia — Nursing Exam Preparation App

**Pyrexia** is a native Android nursing exam preparation application built with **Kotlin**, **Jetpack Compose**, **Material 3**, **Firebase (Firestore + Auth)**, **Room**, **MPAndroidChart**, and **Google Play Billing**.

Target Indian competitive nursing exams: **NORCET (AIIMS)**, **RRB Staff Nurse**, **ESIC**, **DSSSB**, and **CHO**.

## Features Included
- **Student Dashboard (Home):** Overall accuracy %, solved MCQs, tests taken, bookmarks, FREE/PRO status badge, Quick Quiz launcher, exam filter chips (`All`, `NORCET`, `RRB`, `ESIC`, `DSSSB`, `CHO`), and 7 subject-wise practice cards (Fundamentals of Nursing, Medical-Surgical Nursing, OBG & Midwifery, Pediatric Nursing, Community Health Nursing, Pharmacology, Psychiatric Nursing).
- **Test Series (CBT Mocks):** Timed mock tests with optional **−1/3 negative marking**, FREE/PRO badges, and a full **Result Summary + Answer Review** with clinical rationales.
- **Practice Quiz Mode:** Interactive 4-option MCQs with timer, progress bar, instant right/wrong clinical rationales, and per-question bookmarking synced to Firestore.
- **High-Yield Notes:** Expandable subject-wise revision sheets including Normal Lab Values, Biomedical Waste Color Codes, Antidotes, Vital Ranges, AMTSL/PPH, Lithium/NMS, Immunization Schedule, and ACLS ECG rhythms.
- **Video Lectures:** Subject-grouped lectures with duration, descriptions, FREE/PRO gating, and real video URL launching.
- **Flip Flashcards:** Dedicated 3D flip-animated revision cards covering **Normal Lab Values**, **Emergency Drugs**, **Biomedical Waste Guidelines**, and **Antidotes & Toxins**, with shuffle and Room-persisted mastery tracking.
- **Local Analytics (Room + MPAndroidChart):**
  - Weekly Questions Solved bar chart (`MPAndroidChart` `BarChart`)
  - Subject-Wise Weakness Heatmap across all 7 subjects
  - Historical Test Performance Trend curve (`MPAndroidChart` `LineChart`)
- **Admin Content Manager:** Live Firestore CRUD for MCQs, Study Notes, and Video Lectures (plus one-tap curriculum seeding) so updates appear instantly for students without rebuilding the APK.
- **Pyrexia Pro Billing Interface:** Ready-to-connect Google Play Billing 7.x integration (`PlayBillingManager`).

## Project & Backend Setup

### 1. Open in Android Studio
1. Open this root folder in Android Studio (Arctic Fox / Koala / Meerkat or newer with JDK 11+).
2. Sync Gradle (JitPack is pre-configured in `settings.gradle.kts` for `MPAndroidChart`).
3. Run the `app` configuration or build via `./gradlew :app:assembleDebug` / `:app:bundleRelease`.

### 2. Firebase Configuration
- This project is wired to Firebase **Firestore Enterprise** using the named database resource `R.string.firestore_database_id` (defined in `app/src/main/res/values/firebase_applet_config.xml`) and `app/google-services.json`.
- **Google Sign-In** is enabled via Jetpack `CredentialManager` (`GetSignInWithGoogleOption`).
- **Optional Email/Password Auth:** This environment provisions Google Sign-In automatically. If you also want Email/Password login, enable it under **Firebase Console → Authentication → Sign-in method**.
- **Admin Access:** Security rules in `firestore.rules` grant live content CRUD to verified bootstrap admin accounts and any UID present as a document at `/admins/{uid}` with `{ "role": "ADMIN", "createdAt": <timestamp> }`.
- **Seed Sample Content:** Sign in with an admin account, open the **Admin Content Manager** from the top bar on Home, and tap **"Push Bundled Sample Curriculum to Live Firestore"**.

### 3. Google Play Billing Setup
1. Upload a signed release `.aab` to Google Play Console (Internal Testing track).
2. Create these matching product IDs in **Monetize → Products**:
   - `pyrexia_pro_monthly` (Subscription)
   - `pyrexia_pro_yearly` (Subscription)
   - `pyrexia_pro_lifetime` (One-time In-App Product)
3. Connect a secure server-side endpoint (e.g., Cloud Function using Google Play Developer API) to verify purchase tokens and set `/users/{uid}.planTier = "PRO"`. Client writes to `planTier` are intentionally blocked by `firestore.rules` to prevent tampering.
