package com.example.data.nec

object NecFlashcardBank {
    val allCards: List<NecFlashcard> = listOf(
        NecFlashcard(
            id = "fc_110_26_depth",
            articleRef = "NEC Table 110.26(A)(1)",
            category = NecCategory.GENERAL_SAFETY,
            frontPrompt = "Working space depths for 151–600V to ground across Conditions 1, 2, and 3?",
            frontHint = "Think: Insulated wall → Concrete/brick → Live parts both sides",
            backAnswer = "Condition 1: 3 ft\nCondition 2: 3½ ft (concrete/brick/tile)\nCondition 3: 4 ft (exposed live both sides)",
            mikeHoltTakeaway = "Voltage is TO GROUND (480Y/277V = 277V → 151–600V row). Width is always ≥ 30 in. and headroom ≥ 6½ ft.",
            tomHenryKeyword = "Working Space → Table 110.26(A)(1)"
        ),
        NecFlashcard(
            id = "fc_110_14_c",
            articleRef = "NEC 110.14(C)(1)",
            category = NecCategory.GENERAL_SAFETY,
            frontPrompt = "Default Table 310.16 temperature column for ≤ 100A vs. > 100A circuits when terminals are unmarked?",
            frontHint = "Terminal rating = thermal bottleneck",
            backAnswer = "≤ 100A (or 14–1 AWG): 60°C column\n> 100A (or > 1 AWG): 75°C column",
            mikeHoltTakeaway = "You can start in the 90°C column for THHN derating, but your final allowable ampacity can NEVER exceed the terminal rating.",
            tomHenryKeyword = "Terminals → Temperature Limitations → 110.14(C)"
        ),
        NecFlashcard(
            id = "fc_210_8_trip",
            articleRef = "NEC 210.8(A)",
            category = NecCategory.BRANCH_CIRCUITS,
            frontPrompt = "What current imbalance trips a Class A GFCI, and what is the 2023 NEC kitchen update?",
            frontHint = "Milliamps & receptacle scope",
            backAnswer = "Trips at 4–6 mA imbalance.\n2023 Update: ALL 125V–250V receptacles in a dwelling kitchen require GFCI (not just countertops!).",
            mikeHoltTakeaway = "A GFCI measures Hot vs. Neutral balance via a differential CT — it does NOT need a ground wire to trip!",
            tomHenryKeyword = "GFCI → Dwelling Units → 210.8(A)(6)"
        ),
        NecFlashcard(
            id = "fc_210_12_afci",
            articleRef = "NEC 210.12(B)",
            category = NecCategory.BRANCH_CIRCUITS,
            frontPrompt = "Which 3 common dwelling areas are NOT required to have AFCI protection under NEC 210.12?",
            frontHint = "Remember the acronym B-G-O",
            backAnswer = "Bathrooms, Garages, and Outdoors (B-G-O).\nKitchens & Laundry require BOTH AFCI and GFCI.",
            mikeHoltTakeaway = "AFCI detects hazardous arcing waveforms that cause fires; GFCI detects 5 mA ground leaks that electrocute people.",
            tomHenryKeyword = "Arc-Fault Circuit-Interrupter → 210.12"
        ),
        NecFlashcard(
            id = "fc_210_52_wall",
            articleRef = "NEC 210.52(A) & (C)",
            category = NecCategory.BRANCH_CIRCUITS,
            frontPrompt = "Dwelling receptacle spacing rules for (1) Habitable Walls and (2) Kitchen Countertops?",
            frontHint = "Think of lamp cord length (6 ft) vs. toaster cord length (2 ft)",
            backAnswer = "Walls: ≤ 6 ft from door / ≤ 12 ft apart (min 2 ft wall).\nCountertops: ≤ 24 in. from edge / ≤ 48 in. apart (min 12 in. counter).",
            mikeHoltTakeaway = "2023 Update: Kitchen island/peninsula receptacles are now optional (provision required if omitted) and banned below the countertop!",
            tomHenryKeyword = "Receptacles → Dwelling Units → 210.52"
        ),
        NecFlashcard(
            id = "fc_210_20_cont",
            articleRef = "NEC 210.20(A) & Art. 100",
            category = NecCategory.SERVICES_FEEDERS,
            frontPrompt = "What defines a Continuous Load, and what multiplier is applied to standard breakers & conductors?",
            frontHint = "Duration in hours + percentage",
            backAnswer = "Maximum current expected to continue for 3 hours or more.\nSize OCPD & unadjusted wire at 125% continuous + 100% noncontinuous.",
            mikeHoltTakeaway = "A 20A circuit can carry max 16A continuous (20 × 0.80); a 50A EV circuit can supply max 40A continuous.",
            tomHenryKeyword = "Continuous Load → 210.19(A) / 210.20(A)"
        ),
        NecFlashcard(
            id = "fc_220_82_opt",
            articleRef = "NEC 220.82",
            category = NecCategory.SERVICES_FEEDERS,
            frontPrompt = "What are the demand percentages in the Dwelling Unit Optional Service Calculation?",
            frontHint = "General lighting + appliances pool, then HVAC",
            backAnswer = "First 10,000 VA @ 100%\nRemainder of general load @ 40%\n+ 100% of A/C OR 65% central electric heat (largest only).",
            mikeHoltTakeaway = "General lighting is 3 VA/sq ft + two 1,500 VA small-appliance + one 1,500 VA laundry + all nameplate fixed appliances.",
            tomHenryKeyword = "Optional Calculations → Dwelling → 220.82"
        ),
        NecFlashcard(
            id = "fc_240_4_d",
            articleRef = "NEC 240.4(D)",
            category = NecCategory.SERVICES_FEEDERS,
            frontPrompt = "Maximum standard OCPD ratings for 14, 12, and 10 AWG copper small conductors?",
            frontHint = "General branch-circuit ceiling (exemptions for motors/HVAC)",
            backAnswer = "14 AWG Cu = 15A max\n12 AWG Cu = 20A max\n10 AWG Cu = 30A max",
            mikeHoltTakeaway = "You STILL use the full 90°C ampacity (25A / 30A / 40A) when performing temperature/bundling derating before applying 240.4(D)!",
            tomHenryKeyword = "Overcurrent Protection → Small Conductors → 240.4(D)"
        ),
        NecFlashcard(
            id = "fc_250_24_mbj",
            articleRef = "NEC 250.24 & 250.142",
            category = NecCategory.GROUNDING_BONDING,
            frontPrompt = "Where MUST the neutral be bonded to the enclosure, and where MUST it be isolated?",
            frontHint = "Main Bonding Jumper (MBJ) location",
            backAnswer = "BONDED: Only at the Service Disconnecting Means (via MBJ).\nISOLATED: Every downstream subpanel (remove green bonding screw).",
            mikeHoltTakeaway = "The earth does NOT clear ground faults! The low-impedance metallic EGC → MBJ → Source Neutral loop trips the breaker.",
            tomHenryKeyword = "Main Bonding Jumper → 250.24 / 250.28"
        ),
        NecFlashcard(
            id = "fc_250_52_rods",
            articleRef = "NEC 250.52 & 250.53",
            category = NecCategory.GROUNDING_BONDING,
            frontPrompt = "Ground rod minimum soil contact length, resistance threshold, and minimum spacing between two rods?",
            frontHint = "Three numbers: ft / ohms / ft",
            backAnswer = "8 ft minimum in contact with soil.\n≤ 25 ohms (otherwise drive a 2nd rod).\n≥ 6 ft spacing between rods.",
            mikeHoltTakeaway = "A metal underground water pipe (≥10 ft in earth) ALWAYS requires a supplemental grounding electrode.",
            tomHenryKeyword = "Grounding Electrodes → Rod → 250.52(A)(5)"
        ),
        NecFlashcard(
            id = "fc_250_66_caps",
            articleRef = "NEC 250.66(A) & (B)",
            category = NecCategory.GROUNDING_BONDING,
            frontPrompt = "Maximum required copper GEC size when connected SOLELY to (1) Ground Rods or (2) Concrete-Encased Electrode (Ufer)?",
            frontHint = "Classic Master Exam cap exceptions!",
            backAnswer = "Ground Rod / Pipe / Plate: Never larger than 6 AWG Copper.\nConcrete-Encased (Ufer): Never larger than 4 AWG Copper.",
            mikeHoltTakeaway = "Even on a 1,200A commercial service, the GEC running solely to driven ground rods caps out at 6 AWG Cu!",
            tomHenryKeyword = "Grounding Electrode Conductor → 250.66(A)/(B)"
        ),
        NecFlashcard(
            id = "fc_250_122_table",
            articleRef = "NEC Table 250.122",
            category = NecCategory.GROUNDING_BONDING,
            frontPrompt = "Copper Equipment Grounding Conductor (EGC) sizes for 15A, 20A, 60A, 100A, and 200A breakers?",
            frontHint = "Table 250.122 = sized by OCPD rating",
            backAnswer = "15A → 14 AWG Cu\n20A → 12 AWG Cu\n60A → 10 AWG Cu\n100A → 8 AWG Cu\n200A → 6 AWG Cu",
            mikeHoltTakeaway = "If phase wires are upsized for voltage drop, 250.122(B) requires upsizing the EGC by the SAME circular mil ratio!",
            tomHenryKeyword = "Equipment Grounding Conductor → Table 250.122"
        ),
        NecFlashcard(
            id = "fc_300_5_cover",
            articleRef = "NEC Table 300.5",
            category = NecCategory.WIRING_AMPACITY,
            frontPrompt = "Minimum earth cover depths (general yard) for RMC, Res. GFCI 120V/20A, PVC, and Direct-Burial UF?",
            frontHint = "The '6 – 12 – 18 – 24' burial ladder",
            backAnswer = "RMC / IMC: 6 in.\nRes. 120V ≤20A w/ GFCI: 12 in.\nPVC Conduit: 18 in.\nDirect-Burial UF Cable: 24 in.",
            mikeHoltTakeaway = "Cover is measured from finished grade to the TOP of the cable or conduit — not the bottom of the trench!",
            tomHenryKeyword = "Underground → Cover Requirements → Table 300.5"
        ),
        NecFlashcard(
            id = "fc_310_15_bundle",
            articleRef = "NEC Table 310.15(C)(1)",
            category = NecCategory.WIRING_AMPACITY,
            frontPrompt = "Conduit bundling ampacity adjustment factors for 4–6, 7–9, and 10–20 current-carrying conductors?",
            frontHint = "More than 3 CCCs in a raceway > 24 in. long",
            backAnswer = "4–6 CCCs: 80%\n7–9 CCCs: 70%\n10–20 CCCs: 50%\nNipples ≤ 24 in.: 100% (No derating!)",
            mikeHoltTakeaway = "Equipment grounds NEVER count as CCCs, and balanced 3-wire 1Ø neutrals don't count either!",
            tomHenryKeyword = "Ampacity → Adjustment Factors → 310.15(C)(1)"
        ),
        NecFlashcard(
            id = "fc_314_16_vol",
            articleRef = "NEC Table 314.16(B)",
            category = NecCategory.BOX_CONDUIT_FILL,
            frontPrompt = "Box-fill volume allowance (cu. in.) for 14, 12, 10, 8, and 6 AWG conductors?",
            frontHint = "Starts at 2.00 cu. in. and rises in clean steps",
            backAnswer = "14 AWG = 2.00 cu. in.\n12 AWG = 2.25 cu. in.\n10 AWG = 2.50 cu. in.\n8 AWG = 3.00 cu. in.\n6 AWG = 5.00 cu. in.",
            mikeHoltTakeaway = "Count: Wires (1×), Internal clamps (1× total), Device yokes (2× each), 1–4 EGCs (1× total + 0.25× each extra), Pigtails (0×).",
            tomHenryKeyword = "Boxes → Fill Calculations → Table 314.16(B)"
        ),
        NecFlashcard(
            id = "fc_ch9_fill",
            articleRef = "NEC Chapter 9, Table 1",
            category = NecCategory.BOX_CONDUIT_FILL,
            frontPrompt = "Maximum conduit fill percentages for 1 wire, 2 wires, 3+ wires, and nipples ≤ 24 inches?",
            frontHint = "4 percentages to memorize cold",
            backAnswer = "1 conductor: 53%\n2 conductors: 31% (anti-jam)\n3+ conductors: 40%\nNipple ≤ 24 in.: 60% (Ch. 9 Note 4)",
            mikeHoltTakeaway = "If all conductors are identical size/type, jump straight to Annex C tables instead of doing Table 4 & 5 math!",
            tomHenryKeyword = "Conduit Fill → Chapter 9 Table 1 / Annex C"
        ),
        NecFlashcard(
            id = "fc_430_four_parts",
            articleRef = "NEC Article 430",
            category = NecCategory.MOTORS_EQUIPMENT,
            frontPrompt = "Four key multipliers for a single 3-phase motor: Conductors, Overloads, Inverse-Time Breaker, Dual-Element Fuse?",
            frontHint = "Know which one uses Nameplate FLA vs. Table 430.250 FLC!",
            backAnswer = "Conductors (430.22): 125% × Table FLC\nOverloads (430.32): 115% or 125% × Nameplate FLA\nInverse-Time Breaker: 250% × Table FLC\nDual-Element Fuse: 175% × Table FLC",
            mikeHoltTakeaway = "The oversized breaker clears short circuits while letting locked-rotor starting current pass; the thermal overload protects against running overload!",
            tomHenryKeyword = "Motors → 430.22 / 430.32 / Table 430.52"
        ),
        NecFlashcard(
            id = "fc_430_insight",
            articleRef = "NEC Art. 100 & 430.102",
            category = NecCategory.MOTORS_EQUIPMENT,
            frontPrompt = "What does 'In Sight From' mean in the NEC for a motor disconnecting means?",
            frontHint = "Visibility + maximum distance in feet",
            backAnswer = "Visible AND not more than 50 feet distant from the motor/controller.\nDisconnect must be rated ≥ 115% of Table FLC.",
            mikeHoltTakeaway = "If the disconnect isn't visible within 50 ft, it must be capable of being locked in the open position per 430.102(B) Exception.",
            tomHenryKeyword = "In Sight From → Article 100 Definitions"
        )
    )

    fun cardsForCategory(category: NecCategory?): List<NecFlashcard> =
        if (category == null) allCards else allCards.filter { it.category == category }
}
