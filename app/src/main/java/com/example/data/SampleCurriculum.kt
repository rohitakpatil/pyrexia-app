package com.example.data

import com.example.model.AccessTiers
import com.example.model.Flashcard
import com.example.model.FlashcardCategories
import com.example.model.MockTest
import com.example.model.NursingSubjects
import com.example.model.Question
import com.example.model.StudyNote
import com.example.model.VideoLecture

/**
 * Curated clinical sample curriculum bundled for immediate offline readiness
 * and one-tap seeding into Firestore from the Admin Content Manager.
 */
object SampleCurriculum {

    val questions: List<Question> = listOf(
        // Fundamentals of Nursing
        Question(
            id = "q_fon_01",
            subject = NursingSubjects.FUNDAMENTALS,
            examTag = "NORCET",
            questionText = "Which position is most appropriate for a patient immediately after a lumbar puncture to minimize post-dural puncture headache?",
            options = listOf("High Fowler's position", "Supine flat position", "Left Sims' position", "Reverse Trendelenburg"),
            correctIndex = 1L,
            rationale = "Keeping the patient flat/supine for 4–8 hours helps reduce CSF leakage through the dural puncture site and decreases traction on pain-sensitive meningeal structures, reducing headache risk.",
            accessTier = AccessTiers.FREE,
            testId = "test_norcet_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_fon_02",
            subject = NursingSubjects.FUNDAMENTALS,
            examTag = "RRB",
            questionText = "According to BMW Management Rules (India), discarded blood-soaked cotton swabs and soiled dressings are disposed of in which color-coded bag?",
            options = listOf("Red bag", "Yellow bag", "White translucent container", "Blue cardboard box"),
            correctIndex = 1L,
            rationale = "Yellow non-chlorinated plastic bags are designated for human/animal anatomical waste, soiled waste (items contaminated with blood/body fluids like dressings and cotton swabs), and expired cytotoxic drugs.",
            accessTier = AccessTiers.FREE,
            testId = "test_norcet_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_fon_03",
            subject = NursingSubjects.FUNDAMENTALS,
            examTag = "ESIC",
            questionText = "What is the standard insertion depth of a suction catheter for an adult during oropharyngeal suctioning?",
            options = listOf("Measure from tip of nose to earlobe", "Fixed 25 cm regardless of stature", "Until the patient coughs strongly", "Measure from tip of nose to xiphoid process"),
            correctIndex = 0L,
            rationale = "Tip of the nose to the earlobe (approx. 10–15 cm) approximates the distance to the pharynx safely without stimulating deep tracheal trauma or vagal bradycardia.",
            accessTier = AccessTiers.PRO,
            testId = "test_norcet_pro_full",
            difficulty = "MEDIUM"
        ),
        // Medical-Surgical Nursing
        Question(
            id = "q_msn_01",
            subject = NursingSubjects.MED_SURG,
            examTag = "NORCET",
            questionText = "A patient with serum potassium of 6.8 mEq/L shows peaked T waves on ECG. Which medication does the nurse anticipate administering FIRST to stabilize the cardiac membrane?",
            options = listOf("Sodium polystyrene sulfonate", "Regular insulin with D50W", "IV Calcium gluconate 10%", "Furosemide IV bolus"),
            correctIndex = 2L,
            rationale = "IV calcium gluconate acts within 1–3 minutes to antagonize potassium's effect on myocardial excitability and prevent lethal ventricular arrhythmias. It does not lower serum K+, so shifting/removal therapies follow.",
            accessTier = AccessTiers.FREE,
            testId = "test_norcet_free_01",
            difficulty = "MEDIUM"
        ),
        Question(
            id = "q_msn_02",
            subject = NursingSubjects.MED_SURG,
            examTag = "DSSSB",
            questionText = "Which ABG reading indicates uncompensated respiratory acidosis?",
            options = listOf(
                "pH 7.30, PaCO2 52 mmHg, HCO3− 24 mEq/L",
                "pH 7.49, PaCO2 30 mmHg, HCO3− 24 mEq/L",
                "pH 7.28, PaCO2 38 mmHg, HCO3− 16 mEq/L",
                "pH 7.36, PaCO2 54 mmHg, HCO3− 30 mEq/L"
            ),
            correctIndex = 0L,
            rationale = "pH < 7.35 indicates acidosis; elevated PaCO2 > 45 mmHg identifies the primary respiratory cause. Normal HCO3− (22–26 mEq/L) confirms no renal compensation has occurred yet.",
            accessTier = AccessTiers.FREE,
            testId = "test_msn_subject_01",
            difficulty = "MEDIUM"
        ),
        Question(
            id = "q_msn_03",
            subject = NursingSubjects.MED_SURG,
            examTag = "NORCET",
            questionText = "Using the Rule of Nines, what is the estimated Total Body Surface Area (TBSA) burned in an adult with burns over the anterior trunk and entire right arm?",
            options = listOf("18%", "27%", "36%", "45%"),
            correctIndex = 1L,
            rationale = "Anterior trunk = 18% and entire right arm (anterior + posterior) = 9%. Total TBSA = 18% + 9% = 27%, which guides Parkland fluid resuscitation.",
            accessTier = AccessTiers.PRO,
            testId = "test_norcet_pro_full",
            difficulty = "EASY"
        ),
        // OBG & Midwifery
        Question(
            id = "q_obg_01",
            subject = NursingSubjects.OBG,
            examTag = "NORCET",
            questionText = "A client receiving IV Magnesium Sulfate for severe preeclampsia has a respiratory rate of 10/min and absent deep tendon reflexes. Which antidote must be prepared immediately?",
            options = listOf("Protamine sulfate", "Calcium gluconate", "Naloxone", "Vitamin K"),
            correctIndex = 1L,
            rationale = "Loss of deep tendon reflexes (earliest sign) and respiratory depression (< 12/min) indicate magnesium toxicity. The specific antidote is IV Calcium gluconate 1 g (10 mL of 10% solution) over 3–10 minutes.",
            accessTier = AccessTiers.FREE,
            testId = "test_norcet_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_obg_02",
            subject = NursingSubjects.OBG,
            examTag = "CHO",
            questionText = "Using Naegele's Rule, if a woman's Last Menstrual Period (LMP) started on March 10, what is her Expected Date of Delivery (EDD)?",
            options = listOf("December 17", "December 10", "November 17", "January 17"),
            correctIndex = 0L,
            rationale = "Naegele's Rule: Add 9 calendar months + 7 days to the first day of LMP. March 10 + 9 months = December 10; + 7 days = December 17.",
            accessTier = AccessTiers.FREE,
            testId = "test_obg_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_obg_03",
            subject = NursingSubjects.OBG,
            examTag = "ESIC",
            questionText = "Which maneuver in Leopold's palpation determines the fetal attitude and descent/engagement of the presenting part in the pelvis?",
            options = listOf("First maneuver (Fundal grip)", "Second maneuver (Umbilical grip)", "Third maneuver (Pawlik's grip)", "Fourth maneuver (Pelvic grip)"),
            correctIndex = 3L,
            rationale = "The fourth (pelvic) grip faces the mother's feet to assess the degree of flexion (attitude) and engagement of the fetal presenting part in the pelvic inlet.",
            accessTier = AccessTiers.PRO,
            testId = "test_norcet_pro_full",
            difficulty = "MEDIUM"
        ),
        // Pediatric Nursing
        Question(
            id = "q_ped_01",
            subject = NursingSubjects.PEDIATRICS,
            examTag = "RRB",
            questionText = "At what age does the anterior fontanelle (bregma) normally close in a healthy infant?",
            options = listOf("6–8 weeks", "4–6 months", "12–18 months", "24–36 months"),
            correctIndex = 2L,
            rationale = "The diamond-shaped anterior fontanelle closes between 12 and 18 months of age. The triangular posterior fontanelle closes much earlier at 6–8 weeks.",
            accessTier = AccessTiers.FREE,
            testId = "test_norcet_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_ped_02",
            subject = NursingSubjects.PEDIATRICS,
            examTag = "NORCET",
            questionText = "A newborn has a heart rate of 112 bpm, slow irregular cry, some flexion of extremities, grimace on suctioning, and pink body with blue extremities. What is the APGAR score?",
            options = listOf("5", "6", "7", "8"),
            correctIndex = 1L,
            rationale = "Appearance (pink body, blue extremities = 1) + Pulse (112 bpm > 100 = 2) + Grimace (grimace on suction = 1) + Activity (some flexion = 1) + Respiration (slow/irregular = 1) = Total 6/10.",
            accessTier = AccessTiers.FREE,
            testId = "test_obg_free_01",
            difficulty = "MEDIUM"
        ),
        Question(
            id = "q_ped_03",
            subject = NursingSubjects.PEDIATRICS,
            examTag = "DSSSB",
            questionText = "Which vaccine is strictly contraindicated in a child receiving high-dose corticosteroid therapy or with severe immunodeficiency?",
            options = listOf("IPV (Inactivated Polio)", "Hepatitis B vaccine", "MMR (Measles-Mumps-Rubella)", "Tdap vaccine"),
            correctIndex = 2L,
            rationale = "MMR is a live attenuated viral vaccine and is contraindicated in severely immunocompromised children because of the risk of disseminated vaccine-strain infection.",
            accessTier = AccessTiers.PRO,
            testId = "test_norcet_pro_full",
            difficulty = "EASY"
        ),
        // Community Health Nursing
        Question(
            id = "q_chn_01",
            subject = NursingSubjects.COMMUNITY,
            examTag = "CHO",
            questionText = "What is the recommended cold-chain storage temperature for most routine UIP vaccines at the Ice-Lined Refrigerator (ILR) level?",
            options = listOf("−20°C to −15°C", "+2°C to +8°C", "+10°C to +15°C", "0°C to +2°C"),
            correctIndex = 1L,
            rationale = "Most Universal Immunization Programme (UIP) vaccines including BCG, Pentavalent, DPT, TT/Td, and Hep B are stored at +2°C to +8°C in an ILR. OPV is stored at −15°C to −25°C at state/regional levels.",
            accessTier = AccessTiers.FREE,
            testId = "test_norcet_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_chn_02",
            subject = NursingSubjects.COMMUNITY,
            examTag = "CHO",
            questionText = "In India's Rural Health System, a Primary Health Centre (PHC) in plain areas serves approximately what population?",
            options = listOf("5,000", "20,000", "30,000", "1,20,000"),
            correctIndex = 2L,
            rationale = "Population norms (plain/hilly-tribal): Sub-Centre 5,000 / 3,000; PHC 30,000 / 20,000; CHC 1,20,000 / 80,000.",
            accessTier = AccessTiers.FREE,
            testId = "test_chn_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_chn_03",
            subject = NursingSubjects.COMMUNITY,
            examTag = "ESIC",
            questionText = "Which epidemiological measure is most useful for determining the risk of developing a disease in a defined population over time?",
            options = listOf("Point prevalence", "Incidence rate", "Case fatality rate", "Proportional mortality ratio"),
            correctIndex = 1L,
            rationale = "Incidence measures NEW cases occurring in an at-risk population over a specific time period, making it the primary indicator of disease risk and etiologic association.",
            accessTier = AccessTiers.PRO,
            testId = "test_norcet_pro_full",
            difficulty = "MEDIUM"
        ),
        // Pharmacology
        Question(
            id = "q_pha_01",
            subject = NursingSubjects.PHARMACOLOGY,
            examTag = "NORCET",
            questionText = "Which laboratory parameter must the nurse monitor to assess therapeutic anticoagulation in a patient receiving unfractionated heparin (UFH) infusion?",
            options = listOf("PT / INR", "aPTT (Activated Partial Thromboplastin Time)", "Bleeding time", "Serum fibrinogen"),
            correctIndex = 1L,
            rationale = "Heparin prolongs aPTT (target 1.5–2.5× control, typically 60–80 sec). Warfarin is monitored via PT/INR (target 2.0–3.0). Protamine sulfate reverses heparin.",
            accessTier = AccessTiers.FREE,
            testId = "test_norcet_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_pha_02",
            subject = NursingSubjects.PHARMACOLOGY,
            examTag = "RRB",
            questionText = "A nurse prepares to administer Digoxin to an adult patient. Which apical pulse finding requires holding the dose and notifying the physician?",
            options = listOf("Apical pulse 74 bpm", "Apical pulse 66 bpm", "Apical pulse 52 bpm", "Apical pulse 88 bpm"),
            correctIndex = 2L,
            rationale = "Hold Digoxin if the adult apical pulse is below 60 bpm (below 70 in children, below 90 in infants) due to increased vagal tone and risk of severe bradyarrhythmia/heart block.",
            accessTier = AccessTiers.FREE,
            testId = "test_msn_subject_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_pha_03",
            subject = NursingSubjects.PHARMACOLOGY,
            examTag = "NORCET",
            questionText = "What is the specific antidote for acute acetaminophen (paracetamol) hepatotoxicity?",
            options = listOf("Flumazenil", "N-acetylcysteine (NAC)", "Atropine sulfate", "Deferoxamine"),
            correctIndex = 1L,
            rationale = "N-acetylcysteine replenishes hepatic glutathione stores, binding the toxic metabolite NAPQI and preventing centrilobular hepatic necrosis.",
            accessTier = AccessTiers.PRO,
            testId = "test_norcet_pro_full",
            difficulty = "EASY"
        ),
        // Psychiatric Nursing
        Question(
            id = "q_psy_01",
            subject = NursingSubjects.PSYCHIATRY,
            examTag = "NORCET",
            questionText = "What is the normal therapeutic serum lithium level for maintenance therapy in Bipolar Affective Disorder?",
            options = listOf("0.1–0.4 mEq/L", "0.6–1.2 mEq/L", "1.5–2.0 mEq/L", "2.2–3.0 mEq/L"),
            correctIndex = 1L,
            rationale = "Maintenance lithium level is 0.6–1.2 mEq/L (acute mania up to 1.5 mEq/L). Toxicity begins above 1.5 mEq/L with coarse tremor, ataxia, vomiting, and confusion.",
            accessTier = AccessTiers.FREE,
            testId = "test_norcet_free_01",
            difficulty = "EASY"
        ),
        Question(
            id = "q_psy_02",
            subject = NursingSubjects.PSYCHIATRY,
            examTag = "DSSSB",
            questionText = "A patient started on Haloperidol develops fever (40°C), lead-pipe muscle rigidity, autonomic instability, and altered consciousness. What condition is suspected?",
            options = listOf("Akathisia", "Neuroleptic Malignant Syndrome (NMS)", "Acute dystonia", "Tardive dyskinesia"),
            correctIndex = 1L,
            rationale = "NMS is a life-threatening emergency caused by dopamine blockade. Classic tetrad: fever, lead-pipe rigidity, autonomic instability, altered mental status. Stop antipsychotic immediately; treat with Dantrolene/Bromocriptine.",
            accessTier = AccessTiers.PRO,
            testId = "test_norcet_pro_full",
            difficulty = "MEDIUM"
        ),
        Question(
            id = "q_psy_03",
            subject = NursingSubjects.PSYCHIATRY,
            examTag = "ESIC",
            questionText = "A client says, 'I saw snakes crawling across the floor' when nothing is there. Which perceptual disturbance is this?",
            options = listOf("Illusion", "Visual hallucination", "Delusion of persecution", "Flight of ideas"),
            correctIndex = 1L,
            rationale = "A hallucination is a false sensory perception WITHOUT any real external stimulus. An illusion is a misinterpretation of a REAL external stimulus.",
            accessTier = AccessTiers.FREE,
            testId = "test_chn_free_01",
            difficulty = "EASY"
        )
    )

    val mockTests: List<MockTest> = listOf(
        MockTest(
            id = "test_norcet_free_01",
            title = "NORCET Starter Grand Mock",
            subject = "Full Syllabus",
            examTag = "NORCET",
            durationMinutes = 15L,
            questionCount = 8L,
            negativeMarking = true,
            accessTier = AccessTiers.FREE,
            description = "High-yield mixed clinical MCQs across all 7 nursing subjects with −1/3 negative marking."
        ),
        MockTest(
            id = "test_obg_free_01",
            title = "Maternal & Child Health Rapid Test",
            subject = NursingSubjects.OBG,
            examTag = "CHO",
            durationMinutes = 10L,
            questionCount = 5L,
            negativeMarking = false,
            accessTier = AccessTiers.FREE,
            description = "Focused OBG, APGAR, Naegele's Rule, and UIP immunization practice with instant review."
        ),
        MockTest(
            id = "test_msn_subject_01",
            title = "Critical Care, ABG & Cardio Mock",
            subject = NursingSubjects.MED_SURG,
            examTag = "DSSSB",
            durationMinutes = 12L,
            questionCount = 6L,
            negativeMarking = true,
            accessTier = AccessTiers.FREE,
            description = "Master acid-base interpretation, potassium emergencies, and cardiac drug safety."
        ),
        MockTest(
            id = "test_norcet_pro_full",
            title = "AIIMS NORCET Pro Rank Booster",
            subject = "Full Syllabus",
            examTag = "NORCET",
            durationMinutes = 25L,
            questionCount = 12L,
            negativeMarking = true,
            accessTier = AccessTiers.PRO,
            description = "Clinical scenario-based tough questions designed to simulate real AIIMS NORCET CBT pattern."
        ),
        MockTest(
            id = "test_rrb_pro_01",
            title = "RRB & ESIC Nursing Officer Pro Set",
            subject = NursingSubjects.PHARMACOLOGY,
            examTag = "RRB",
            durationMinutes = 20L,
            questionCount = 10L,
            negativeMarking = true,
            accessTier = AccessTiers.PRO,
            description = "High-probability pharmacology antidotes, emergency drug doses, and BMW guidelines."
        )
    )

    val notes: List<StudyNote> = listOf(
        StudyNote(
            id = "note_lab_values",
            title = "Normal Laboratory Reference Values",
            subject = NursingSubjects.MED_SURG,
            examTag = "NORCET",
            summary = "Must-memorize serum electrolytes, CBC, ABG, renal & coagulation ranges for CBT exams.",
            content = """
• Serum Sodium (Na+): 135 – 145 mEq/L
• Serum Potassium (K+): 3.5 – 5.0 mEq/L (Critical <3.0 or >6.0)
• Serum Calcium (Ca2+): 8.5 – 10.5 mg/dL
• Serum Magnesium (Mg2+): 1.5 – 2.5 mEq/L
• Serum Chloride (Cl−): 96 – 106 mEq/L

ABG Normal Values:
• pH: 7.35 – 7.45
• PaCO2: 35 – 45 mmHg
• HCO3−: 22 – 26 mEq/L
• PaO2: 80 – 100 mmHg | SpO2: 95 – 100%

Renal & Coagulation:
• BUN: 10 – 20 mg/dL | Creatinine: 0.6 – 1.2 mg/dL
• PT: 11 – 13.5 sec | INR: 0.8 – 1.2 (Warfarin target 2.0–3.0)
• aPTT: 25 – 35 sec (Heparin target 60–80 sec)
• Platelets: 1,50,000 – 4,50,000 /mm³
• Hemoglobin: M 13.5–17.5 g/dL | F 12.0–15.5 g/dL
            """.trimIndent(),
            accessTier = AccessTiers.FREE
        ),
        StudyNote(
            id = "note_bmw_codes",
            title = "Biomedical Waste (BMW) Color Coding",
            subject = NursingSubjects.FUNDAMENTALS,
            examTag = "RRB",
            summary = "Updated BMW Management Rules (India): Yellow, Red, White, and Blue segregation chart.",
            content = """
🟡 YELLOW BAG (Non-chlorinated plastic):
• Human & animal anatomical waste
• Soiled waste (blood-soaked cotton, dressings, plaster casts)
• Expired/discarded cytotoxic medicines
• Microbiology & lab cultures (pre-treated)
Treatment: Incineration / Plasma pyrolysis / Deep burial

🔴 RED BAG (Non-chlorinated plastic):
• Contaminated recyclable plastic waste
• IV tubing, bottles, catheters, urine bags, syringes WITHOUT needles, gloves
Treatment: Autoclaving / Microwaving → Shredding & Recycling

⚪ WHITE TRANSLUCENT (Puncture-proof, leak-proof):
• Waste sharps including metals: needles, scalpels, blades, fixed-needle syringes
Treatment: Autoclaving / Dry heat sterilization → Shredding / Encapsulation

🔵 BLUE CARDBOARD BOX / MARKED CONTAINER:
• Broken/contaminated glassware, medicine vials, ampoules (except cytotoxic)
• Metallic body implants
Treatment: Disinfection / Autoclaving → Recycling
            """.trimIndent(),
            accessTier = AccessTiers.FREE
        ),
        StudyNote(
            id = "note_antidotes",
            title = "High-Yield Antidotes Quick Sheet",
            subject = NursingSubjects.PHARMACOLOGY,
            examTag = "NORCET",
            summary = "Classic drug toxicity and antidote pairings asked repeatedly in NORCET, ESIC & RRB.",
            content = """
• Heparin → Protamine Sulfate
• Warfarin → Vitamin K (Phytonadione)
• Opioids / Morphine → Naloxone (Narcan)
• Benzodiazepines → Flumazenil
• Acetaminophen (Paracetamol) → N-Acetylcysteine (NAC)
• Magnesium Sulfate → Calcium Gluconate 10%
• Digoxin → Digoxin Immune Fab (Digibind)
• Organophosphates / Cholinergics → Atropine + Pralidoxime (2-PAM)
• Iron Toxicity → Deferoxamine
• Beta-Blocker Overdose → Glucagon
• Cyanide → Hydroxocobalamin / Sodium Thiosulfate
• Lead / Heavy Metals → EDTA / Dimercaprol (BAL)
• Methanol / Ethylene Glycol → Fomepizole / Ethanol
• Atropine / Anticholinergics → Physostigmine
            """.trimIndent(),
            accessTier = AccessTiers.FREE
        ),
        StudyNote(
            id = "note_vitals_ranges",
            title = "Normal Vital Signs Across Age Groups",
            subject = NursingSubjects.PEDIATRICS,
            examTag = "CHO",
            summary = "Newborn, infant, toddler, child, and adult HR, RR, BP, and temperature norms.",
            content = """
• Newborn (0–28 days): HR 110–160 bpm | RR 30–60 /min | BP 60–80 / 40–50 mmHg
• Infant (1–12 months): HR 100–160 bpm | RR 30–50 /min | BP 70–100 / 50–65 mmHg
• Toddler (1–3 yrs): HR 90–140 bpm | RR 24–40 /min | BP 80–110 / 55–70 mmHg
• School Age (6–12 yrs): HR 70–110 bpm | RR 18–25 /min | BP 90–120 / 60–75 mmHg
• Adult: HR 60–100 bpm | RR 12–20 /min | BP <120/80 mmHg

Temperature Conversions & Norms:
• Normal Oral: 37°C (98.6°F) | Range 36.5°C – 37.5°C
• Axillary ≈ 0.5°C lower | Rectal ≈ 0.5°C higher than oral
• Pyrexia threshold: > 38°C (100.4°F)
• Formula: °F = (°C × 9/5) + 32
            """.trimIndent(),
            accessTier = AccessTiers.FREE
        ),
        StudyNote(
            id = "note_obg_pph",
            title = "AMTSL & PPH Management Protocol",
            subject = NursingSubjects.OBG,
            examTag = "NORCET",
            summary = "Active Management of Third Stage of Labor and the 4 Ts of Postpartum Hemorrhage.",
            content = """
AMTSL (Active Management of Third Stage of Labor):
1. Uterotonic drug: Oxytocin 10 IU IM within 1 minute of delivery.
2. Controlled Cord Traction (CCT) with counter-traction over symphysis pubis.
3. Fundal massage after placenta delivery; check uterine tone q15 min.

PPH Definition: Blood loss ≥ 500 mL (vaginal) or ≥ 1000 mL (CS).
4 Ts Etiology:
• Tone (70%): Uterine atony — #1 cause! Massage + Oxytocin/Misoprostol
• Trauma (20%): Cervical/vaginal lacerations, uterine rupture
• Tissue (10%): Retained placenta/membranes
• Thrombin (<1%): Coagulopathy / DIC
            """.trimIndent(),
            accessTier = AccessTiers.PRO
        ),
        StudyNote(
            id = "note_psych_emergencies",
            title = "Lithium Toxicity & NMS Comparison",
            subject = NursingSubjects.PSYCHIATRY,
            examTag = "DSSSB",
            summary = "Differentiate Lithium toxicity, Serotonin Syndrome, and Neuroleptic Malignant Syndrome.",
            content = """
Lithium Therapeutic Window: 0.6 – 1.2 mEq/L
• Mild (1.5–2.0): Fine → coarse tremor, nausea, diarrhea, polyuria
• Moderate (2.0–2.5): Ataxia, slurred speech, confusion, tinnitus
• Severe (>2.5): Seizures, coma, arrhythmias → Hemodialysis!
Teaching: Maintain steady sodium & fluid intake (2–3 L/day).

NMS vs Serotonin Syndrome:
• NMS: Dopamine antagonists (Haloperidol); slow onset (days); "Lead-pipe" rigidity; treat with Dantrolene/Bromocriptine.
• Serotonin Syndrome: SSRIs/MAOIs; rapid onset (hours); Hyperreflexia & Clonus; treat with Cyproheptadine.
            """.trimIndent(),
            accessTier = AccessTiers.PRO
        ),
        StudyNote(
            id = "note_chn_uip",
            title = "National Immunization Schedule (India)",
            subject = NursingSubjects.COMMUNITY,
            examTag = "CHO",
            summary = "Exact dose, route, site, and maximum age for UIP childhood vaccines.",
            content = """
• At Birth: BCG (0.05 mL ID, left upper arm), Hep B birth dose (0.5 mL IM), OPV-0 (2 drops oral)
• 6, 10, 14 Weeks: OPV 1/2/3, Pentavalent 1/2/3 (0.5 mL IM anterolateral thigh), Rotavirus (oral), fIPV (6 & 14 wks ID), PCV (6 & 14 wks IM)
• 9–12 Months: MR-1 (0.5 mL SC right upper arm), JE-1 (endemic), Vitamin A 1st dose (1 lakh IU), PCV booster
• 16–24 Months: MR-2, DPT Booster-1, OPV Booster, Vitamin A (2 lakh IU q6m up to 5 yrs)
• 5–6 Years: DPT Booster-2
• 10 & 16 Years: Td (0.5 mL IM)
            """.trimIndent(),
            accessTier = AccessTiers.FREE
        ),
        StudyNote(
            id = "note_ecg_blocks",
            title = "Emergency ECG Rhythms & Defibrillation",
            subject = NursingSubjects.MED_SURG,
            examTag = "NORCET",
            summary = "Shockable vs non-shockable arrest rhythms and ACLS drug intervals.",
            content = """
Shockable Rhythms (Defibrillate immediately!):
• Ventricular Fibrillation (VF): Chaotic baseline, no P/QRS
• Pulseless Ventricular Tachycardia (pVT): Wide regular QRS, no pulse

Non-Shockable Rhythms (High-quality CPR + Epinephrine):
• Asystole: Flat line (confirm in 2 leads!)
• PEA: Organized electrical activity without palpable pulse

Key ACLS Doses:
• Epinephrine: 1 mg IV/IO every 3–5 minutes
• Amiodarone (refractory VF/pVT): 300 mg IV 1st dose, 150 mg 2nd dose
• Atropine (symptomatic bradycardia): 1 mg IV q3–5 min (max 3 mg)
            """.trimIndent(),
            accessTier = AccessTiers.PRO
        )
    )

    val videos: List<VideoLecture> = listOf(
        VideoLecture(
            id = "vid_01",
            title = "ABG Interpretation in 10 Minutes (Tic-Tac-Toe Method)",
            subject = NursingSubjects.MED_SURG,
            examTag = "NORCET",
            durationLabel = "11:40",
            videoUrl = "https://www.youtube.com/results?search_query=ABG+interpretation+nursing+NORCET",
            description = "Step-by-step respiratory vs metabolic acidosis/alkalosis mastery with rapid exam drills.",
            accessTier = AccessTiers.FREE
        ),
        VideoLecture(
            id = "vid_02",
            title = "BMW Management Color Coding — Zero Error Revision",
            subject = NursingSubjects.FUNDAMENTALS,
            examTag = "RRB",
            durationLabel = "09:15",
            videoUrl = "https://www.youtube.com/results?search_query=biomedical+waste+management+nursing+india",
            description = "Visual memory hooks for Yellow, Red, White, and Blue waste bins updated for Indian hospitals.",
            accessTier = AccessTiers.FREE
        ),
        VideoLecture(
            id = "vid_03",
            title = "High-Alert Antidotes & Drug Calculations Crash Class",
            subject = NursingSubjects.PHARMACOLOGY,
            examTag = "ESIC",
            durationLabel = "18:25",
            videoUrl = "https://www.youtube.com/results?search_query=nursing+drug+antidotes+and+IV+drip+rate+calculation",
            description = "Covers IV drop factor formulas, mcg/kg/min infusions, and top 20 exam antidotes.",
            accessTier = AccessTiers.FREE
        ),
        VideoLecture(
            id = "vid_04",
            title = "Leopold's Maneuvers & Partograph Interpretation",
            subject = NursingSubjects.OBG,
            examTag = "NORCET",
            durationLabel = "22:10",
            videoUrl = "https://www.youtube.com/results?search_query=leopold+maneuvers+partograph+nursing+lecture",
            description = "Clinical labor room walkthrough focusing on alert/action lines and fetal station.",
            accessTier = AccessTiers.PRO
        ),
        VideoLecture(
            id = "vid_05",
            title = "Pediatric Fluid Resuscitation & Neonatal APGAR Drills",
            subject = NursingSubjects.PEDIATRICS,
            examTag = "CHO",
            durationLabel = "16:05",
            videoUrl = "https://www.youtube.com/results?search_query=APGAR+score+pediatric+nursing+NORCET",
            description = "Holliday-Segar maintenance fluids, IMNCI danger signs, and APGAR clinical scoring.",
            accessTier = AccessTiers.FREE
        ),
        VideoLecture(
            id = "vid_06",
            title = "ACLS Code Blue: ECG Rhythms & Crash Cart Drugs",
            subject = NursingSubjects.MED_SURG,
            examTag = "NORCET",
            durationLabel = "27:45",
            videoUrl = "https://www.youtube.com/results?search_query=ACLS+shockable+rhythms+nursing+revision",
            description = "Shockable vs non-shockable rhythms, defibrillation energy, and Epinephrine/Amiodarone timing.",
            accessTier = AccessTiers.PRO
        ),
        VideoLecture(
            id = "vid_07",
            title = "Community Health Biostatistics & Cold Chain Equipment",
            subject = NursingSubjects.COMMUNITY,
            examTag = "DSSSB",
            durationLabel = "19:30",
            videoUrl = "https://www.youtube.com/results?search_query=cold+chain+ILR+vaccine+community+health+nursing",
            description = "ILR temperature monitoring, VVM stages, shake test, and epidemiology formulas.",
            accessTier = AccessTiers.PRO
        ),
        VideoLecture(
            id = "vid_08",
            title = "Antipsychotics, EPS & Lithium Safety for NORCET",
            subject = NursingSubjects.PSYCHIATRY,
            examTag = "NORCET",
            durationLabel = "21:15",
            videoUrl = "https://www.youtube.com/results?search_query=lithium+toxicity+EPS+NMS+psychiatric+nursing",
            description = "High-yield psychiatric pharmacology and therapeutic communication scenarios.",
            accessTier = AccessTiers.PRO
        )
    )

    val flashcards: List<Flashcard> = listOf(
        // Normal Lab Values
        Flashcard(
            id = "fc_lab_01",
            category = FlashcardCategories.NORMAL_LAB_VALUES,
            front = "Normal Serum Potassium (K+)?",
            back = "3.5 – 5.0 mEq/L",
            keyPoint = "Hyperkalemia (>5.5) → peaked T waves, give IV Calcium Gluconate first!",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_lab_02",
            category = FlashcardCategories.NORMAL_LAB_VALUES,
            front = "Normal Serum Sodium (Na+)?",
            back = "135 – 145 mEq/L",
            keyPoint = "Hyponatremia (<135) risks cerebral edema & seizures; correct slowly.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_lab_03",
            category = FlashcardCategories.NORMAL_LAB_VALUES,
            front = "Normal ABG Values (pH, PaCO2, HCO3−)?",
            back = "pH 7.35–7.45\nPaCO2 35–45 mmHg\nHCO3− 22–26 mEq/L",
            keyPoint = "ROME: Respiratory Opposite, Metabolic Equal.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_lab_04",
            category = FlashcardCategories.NORMAL_LAB_VALUES,
            front = "Therapeutic INR Range for Warfarin?",
            back = "2.0 – 3.0\n(2.5 – 3.5 for mechanical heart valves)",
            keyPoint = "Normal INR without anticoagulants is 0.8–1.2.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_lab_05",
            category = FlashcardCategories.NORMAL_LAB_VALUES,
            front = "Normal Serum Calcium (Ca2+) & Magnesium (Mg2+)?",
            back = "Calcium: 8.5 – 10.5 mg/dL\nMagnesium: 1.5 – 2.5 mEq/L",
            keyPoint = "Low Ca2+ causes Chvostek's & Trousseau's signs.",
            accessTier = AccessTiers.PRO
        ),
        // Emergency Drugs
        Flashcard(
            id = "fc_emg_01",
            category = FlashcardCategories.EMERGENCY_DRUGS,
            front = "Epinephrine Dose in Adult Cardiac Arrest (ACLS)?",
            back = "1 mg IV/IO every 3–5 minutes\n(1:10,000 concentration)",
            keyPoint = "For anaphylaxis: 0.3–0.5 mg IM (1:1,000) in vastus lateralis.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_emg_02",
            category = FlashcardCategories.EMERGENCY_DRUGS,
            front = "Atropine Dose for Symptomatic Bradycardia?",
            back = "1 mg IV push every 3–5 minutes\n(Maximum total dose: 3 mg)",
            keyPoint = "Ineffective in Mobitz II & 3rd-degree heart block — prepare pacing.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_emg_03",
            category = FlashcardCategories.EMERGENCY_DRUGS,
            front = "Amiodarone Dose for Refractory VF / Pulseless VT?",
            back = "1st dose: 300 mg IV/IO bolus\n2nd dose: 150 mg IV/IO bolus",
            keyPoint = "Administer after the 3rd defibrillation attempt if shockable rhythm persists.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_emg_04",
            category = FlashcardCategories.EMERGENCY_DRUGS,
            front = "Adenosine Rapid Push Protocol (SVT)?",
            back = "1st dose: 6 mg rapid IV push\n2nd dose: 12 mg rapid IV push\nFollow with 20 mL NS flush",
            keyPoint = "Very short half-life (<10 sec); warn patient of brief chest flushing/impending doom.",
            accessTier = AccessTiers.PRO
        ),
        Flashcard(
            id = "fc_emg_05",
            category = FlashcardCategories.EMERGENCY_DRUGS,
            front = "Magnesium Sulfate Loading Dose in Eclampsia?",
            back = "4–6 g IV over 15–20 min\nMaintenance: 1–2 g/hr IV",
            keyPoint = "Monitor BURP: BP/Breathing (≥12), Urine output (≥30 mL/hr), Reflexes (DTR), Patellar check.",
            accessTier = AccessTiers.FREE
        ),
        // Biomedical Waste Guidelines
        Flashcard(
            id = "fc_bmw_01",
            category = FlashcardCategories.BIOMEDICAL_WASTE,
            front = "YELLOW BMW Bag — What goes inside?",
            back = "Anatomical waste, blood-soaked cotton/dressings, soiled plaster casts, expired cytotoxic drugs, lab cultures",
            keyPoint = "Disposal: Incineration / Deep burial (Non-chlorinated bag).",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_bmw_02",
            category = FlashcardCategories.BIOMEDICAL_WASTE,
            front = "RED BMW Bag — What goes inside?",
            back = "Contaminated recyclable plastic: IV sets, catheters, urine bags, gloves, syringes WITHOUT needles",
            keyPoint = "Disposal: Autoclaving/Microwaving → Shredding → Recycling.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_bmw_03",
            category = FlashcardCategories.BIOMEDICAL_WASTE,
            front = "WHITE Translucent Container — What goes inside?",
            back = "Sharp metallic waste: needles, scalpels, blades, fixed-needle syringes",
            keyPoint = "Must be puncture-proof, leak-proof & tamper-proof.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_bmw_04",
            category = FlashcardCategories.BIOMEDICAL_WASTE,
            front = "BLUE Cardboard Box — What goes inside?",
            back = "Broken/discarded glassware, medicine vials, ampoules & metallic body implants",
            keyPoint = "Do NOT put cytotoxic drug vials in Blue — those go in Yellow!",
            accessTier = AccessTiers.FREE
        ),
        // Antidotes & Toxins
        Flashcard(
            id = "fc_ant_01",
            category = FlashcardCategories.ANTIDOTES,
            front = "Antidote for Heparin vs Warfarin?",
            back = "Heparin → Protamine Sulfate\nWarfarin → Vitamin K (Phytonadione)",
            keyPoint = "Monitor aPTT for Heparin, PT/INR for Warfarin.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_ant_02",
            category = FlashcardCategories.ANTIDOTES,
            front = "Antidote for Acetaminophen (Paracetamol) Toxicity?",
            back = "N-Acetylcysteine (NAC)",
            keyPoint = "Most effective when given within 8–10 hours of ingestion.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_ant_03",
            category = FlashcardCategories.ANTIDOTES,
            front = "Antidote for Opioid Overdose?",
            back = "Naloxone (Narcan)",
            keyPoint = "May wear off before long-acting opioids — monitor respiratory rate closely.",
            accessTier = AccessTiers.FREE
        ),
        Flashcard(
            id = "fc_ant_04",
            category = FlashcardCategories.ANTIDOTES,
            front = "Antidote for Organophosphate Poisoning?",
            back = "Atropine Sulfate + Pralidoxime (2-PAM)",
            keyPoint = "Endpoint of atropinization: clear bronchial secretions & dry lungs.",
            accessTier = AccessTiers.PRO
        )
    )
}
