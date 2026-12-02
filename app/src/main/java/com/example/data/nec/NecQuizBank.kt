package com.example.data.nec

object NecQuizBank {
    val allQuestions: List<NecQuizQuestion> = listOf(
        // Working Space & Safety (Art. 110)
        NecQuizQuestion(
            id = "q_110_1",
            category = NecCategory.GENERAL_SAFETY,
            articleRef = "NEC 110.26(A)(1)",
            difficulty = "Journeyman",
            questionText = "A 480Y/277V panelboard is installed directly across from a bare concrete block wall. What is the minimum required depth of clear working space in front of the panel?",
            options = listOf("3 feet", "3½ feet", "4 feet", "4½ feet"),
            correctIndex = 1,
            mikeHoltWhy = "Voltage to ground on a 480Y/277V wye system is 277V (151–600V row). Concrete, brick, and tile walls are classified as grounded surfaces (Condition 2), requiring 3½ ft so an electrician cannot simultaneously contact energized parts and a grounded wall.",
            tomHenryLookup = "Index → Working Space → Table 110.26(A)(1): 277V to ground = 151–600V row; Concrete wall = Condition 2 → 3½ ft.",
            diagramType = DiagramType.WORKING_CLEARANCE
        ),
        NecQuizQuestion(
            id = "q_110_2",
            category = NecCategory.GENERAL_SAFETY,
            articleRef = "NEC 110.14(C)(1)",
            difficulty = "Journeyman",
            questionText = "Equipment terminals are NOT marked with a temperature rating on a 60A circuit. Which temperature column of Table 310.16 must be used to determine the final conductor ampacity?",
            options = listOf("60°C column", "75°C column", "90°C column", "Whichever matches the wire insulation"),
            correctIndex = 0,
            mikeHoltWhy = "For circuits rated 100A or less (or marked for 14–1 AWG), terminals default to 60°C unless explicitly listed and identified for 75°C. The terminal lug is the thermal bottleneck.",
            tomHenryLookup = "Index → Terminals → Temperature Limitations → 110.14(C)(1)(a): ≤ 100A unmarked defaults strictly to 60°C column.",
            diagramType = DiagramType.AMPACITY_DERATING
        ),
        NecQuizQuestion(
            id = "q_110_3",
            category = NecCategory.GENERAL_SAFETY,
            articleRef = "NEC 110.26(A)(2)&(3)",
            difficulty = "Apprentice",
            questionText = "What are the minimum required width and headroom height for clear working space in front of a 20-inch-wide 120/240V residential panelboard?",
            options = listOf(
                "20 in. wide × 6 ft high",
                "30 in. wide × 6 ft high",
                "30 in. wide × 6½ ft high",
                "36 in. wide × 7 ft high"
            ),
            correctIndex = 2,
            mikeHoltWhy = "Even if a panel is only 14–20 inches wide, an electrician needs shoulder room (30 inches minimum width) and standing clearance (6½ ft headroom) to service equipment safely and swing the door open 90°.",
            tomHenryLookup = "NEC 110.26(A)(2) = 30 in. min width (or equipment width); 110.26(A)(3) = 6½ ft min headroom.",
            diagramType = DiagramType.WORKING_CLEARANCE
        ),

        // Branch Circuits & GFCI/AFCI (Art. 210)
        NecQuizQuestion(
            id = "q_210_1",
            category = NecCategory.BRANCH_CIRCUITS,
            articleRef = "NEC 210.8(A)(6)",
            difficulty = "Journeyman",
            questionText = "Under the 2023 NEC, which receptacles in a dwelling unit kitchen require Class A GFCI protection?",
            options = listOf(
                "Only receptacles serving countertop surfaces",
                "Only receptacles within 6 ft of the kitchen sink",
                "All 125V through 250V receptacles in the kitchen",
                "All 125V receptacles except the dedicated refrigerator outlet"
            ),
            correctIndex = 2,
            mikeHoltWhy = "The 2023 NEC removed the old 'countertop surfaces' limitation in 210.8(A)(6). Every 125V–250V receptacle in a dwelling kitchen — including refrigerators, dishwashers, and 240V ranges — now requires GFCI protection.",
            tomHenryLookup = "Index → GFCI → Dwelling Units → 210.8(A)(6) (2023): Kitchens — ALL 125V–250V receptacles.",
            diagramType = DiagramType.GFCI_CURRENT_BALANCE
        ),
        NecQuizQuestion(
            id = "q_210_2",
            category = NecCategory.BRANCH_CIRCUITS,
            articleRef = "NEC 210.52(C)(1)",
            difficulty = "Apprentice",
            questionText = "Along a dwelling kitchen countertop wall line, what is the maximum horizontal distance any point may be from a receptacle outlet?",
            options = listOf("12 inches", "18 inches", "24 inches", "36 inches"),
            correctIndex = 2,
            mikeHoltWhy = "Countertop small appliances have 2-ft cords. Keeping receptacles within 24 inches of every point (max 48 inches apart) ensures appliances never drape cords across hot burners or wet sinks.",
            tomHenryLookup = "Index → Receptacles → Kitchen Countertops → 210.52(C)(1): Max 24 in. from any point along wall line.",
            diagramType = DiagramType.BRANCH_CIRCUIT_SPACING
        ),
        NecQuizQuestion(
            id = "q_210_3",
            category = NecCategory.BRANCH_CIRCUITS,
            articleRef = "NEC 210.12(B)",
            difficulty = "Journeyman",
            questionText = "Which dwelling unit area is NOT required by NEC 210.12 to have Arc-Fault Circuit-Interrupter (AFCI) protection on its 120V, 20A receptacle circuits?",
            options = listOf("Laundry area", "Hallway", "Bathroom", "Kitchen"),
            correctIndex = 2,
            mikeHoltWhy = "Bathrooms, garages, and outdoors require GFCI protection (210.8) for shock hazards, but are NOT on the 210.12 AFCI list. Kitchens and laundry areas require BOTH AFCI and GFCI!",
            tomHenryLookup = "Tom Henry Tip: 'B-G-O' (Bathrooms, Garages, Outdoors) are excluded from 210.12 AFCI list.",
            diagramType = DiagramType.BRANCH_CIRCUIT_SPACING
        ),
        NecQuizQuestion(
            id = "q_210_4",
            category = NecCategory.BRANCH_CIRCUITS,
            articleRef = "NEC 210.52(A)",
            difficulty = "Apprentice",
            questionText = "What is the minimum width of an isolated wall space (such as between two doorways) in a living room that requires a receptacle outlet?",
            options = listOf("12 inches", "18 inches", "24 inches (2 feet)", "36 inches (3 feet)"),
            correctIndex = 2,
            mikeHoltWhy = "Any wall space 2 ft or wider can hold a nightstand, end table, or lamp. Without a receptacle there, occupants run extension cords across doorways.",
            tomHenryLookup = "NEC 210.52(A)(2)(1): Any space 2 ft (600 mm) or more in width unbroken along floor line requires a receptacle.",
            diagramType = DiagramType.BRANCH_CIRCUIT_SPACING
        ),

        // Services, Loads & OCPD (Art. 220-240)
        NecQuizQuestion(
            id = "q_220_1",
            category = NecCategory.SERVICES_FEEDERS,
            articleRef = "NEC 210.20(A)",
            difficulty = "Journeyman",
            questionText = "A commercial branch circuit supplies 24A of continuous lighting load (runs 10 hours/day) and 10A of noncontinuous load. What is the minimum standard breaker rating required?",
            options = listOf("35A", "40A", "45A", "50A"),
            correctIndex = 1,
            mikeHoltWhy = "Standard breakers can only carry 80% of their rating continuously to prevent thermal overheating. Sizing at 125% of continuous load + 100% noncontinuous gives the required thermal margin.",
            tomHenryLookup = "Step 1: (24A × 1.25) = 30A. Step 2: 30A + 10A = 40A. Step 3: 240.6(A) standard breaker = 40A.",
            diagramType = DiagramType.AMPACITY_DERATING
        ),
        NecQuizQuestion(
            id = "q_220_2",
            category = NecCategory.SERVICES_FEEDERS,
            articleRef = "NEC 240.4(D)",
            difficulty = "Apprentice",
            questionText = "Unless specifically permitted elsewhere (such as for motors or HVAC), what is the maximum overcurrent protection allowed for a 10 AWG copper branch-circuit conductor?",
            options = listOf("20A", "25A", "30A", "35A"),
            correctIndex = 2,
            mikeHoltWhy = "Even though 10 AWG THHN copper has a 75°C ampacity of 35A and 90°C ampacity of 40A in Table 310.16, NEC 240.4(D) strictly limits general branch-circuit OCPD to 15A (#14), 20A (#12), and 30A (#10).",
            tomHenryLookup = "Index → Overcurrent Protection → Small Conductors → 240.4(D)(7): 10 AWG Copper = 30 Amperes max.",
            diagramType = DiagramType.AMPACITY_DERATING
        ),
        NecQuizQuestion(
            id = "q_220_3",
            category = NecCategory.SERVICES_FEEDERS,
            articleRef = "NEC 220.82(B)",
            difficulty = "Master",
            questionText = "Using the Dwelling Unit Optional Calculation (220.82), a home's combined general lighting, small-appliance, laundry, and fixed nameplate appliance load totals 35,000 VA. What is the net general demand load BEFORE adding HVAC?",
            options = listOf("14,000 VA", "20,000 VA", "21,000 VA", "25,000 VA"),
            correctIndex = 1,
            mikeHoltWhy = "The optional dwelling calculation recognizes residential load diversity: 100% of the first 10,000 VA plus 40% of the remaining general pool, then adds the single largest heating or cooling load.",
            tomHenryLookup = "220.82(B): 10,000 VA @ 100% = 10,000 VA; remainder = 25,000 VA × 40% = 10,000 VA; Total = 20,000 VA.",
            diagramType = null
        ),

        // Grounding & Bonding (Art. 250)
        NecQuizQuestion(
            id = "q_250_1",
            category = NecCategory.GROUNDING_BONDING,
            articleRef = "NEC 250.24(A)(5)",
            difficulty = "Apprentice",
            questionText = "When wiring a 100A subpanel fed from a main service panel inside the same building, how must the neutral (grounded) bus and equipment grounding bus be configured in the subpanel?",
            options = listOf(
                "Bonded together using the green bonding screw",
                "Bonded together only if fed by EMT conduit",
                "Kept completely isolated; green bonding screw removed",
                "Connected to a separate ground rod instead of a feeder EGC"
            ),
            correctIndex = 2,
            mikeHoltWhy = "Bonding neutral to ground downstream of the service disconnect puts objectionable neutral return current on metal conduit, water pipes, and enclosures — creating shock hazards and stray voltage.",
            tomHenryLookup = "Index → Grounded Conductor → Load Side of Service → 250.24(A)(5): Shall NOT be connected to EGC or metal enclosures.",
            diagramType = DiagramType.GROUNDING_BONDING
        ),
        NecQuizQuestion(
            id = "q_250_2",
            category = NecCategory.GROUNDING_BONDING,
            articleRef = "NEC 250.66(A)",
            difficulty = "Master",
            questionText = "A 400A service is supplied by parallel 250 kcmil copper service-entrance conductors (total 500 kcmil). What is the minimum size copper Grounding Electrode Conductor (GEC) required if it connects SOLELY to two driven 8-ft ground rods?",
            options = listOf("8 AWG Cu", "6 AWG Cu", "2 AWG Cu", "1/0 AWG Cu"),
            correctIndex = 1,
            mikeHoltWhy = "Because soil resistance around a driven rod inherently limits current flow, NEC 250.66(A) caps the GEC running solely to a rod, pipe, or plate electrode at 6 AWG copper — regardless of how massive the service is!",
            tomHenryLookup = "Trap Alert! Skip Table 250.66 (which would say 1/0) and apply 250.66(A): Sole connection to rod/pipe/plate = max 6 AWG Cu.",
            diagramType = DiagramType.GROUNDING_ELECTRODE
        ),
        NecQuizQuestion(
            id = "q_250_3",
            category = NecCategory.GROUNDING_BONDING,
            articleRef = "NEC 250.122(F)",
            difficulty = "Master",
            questionText = "A 400A feeder is protected by a 400A breaker and installed in TWO parallel PVC conduits. What minimum size copper Equipment Grounding Conductor (EGC) is required in EACH conduit?",
            options = listOf("6 AWG Cu", "4 AWG Cu", "3 AWG Cu", "2 AWG Cu"),
            correctIndex = 2,
            mikeHoltWhy = "A ground fault inside one conduit can send the full 400A fault current through that single conduit's EGC before the 400A breaker trips. Therefore, EACH parallel raceway must contain a FULL-SIZED EGC!",
            tomHenryLookup = "Table 250.122: 400A OCPD → 3 AWG Cu. Per 250.122(F)(1)(a), install a full-sized 3 AWG Cu EGC in EACH parallel PVC conduit.",
            diagramType = DiagramType.GROUNDING_BONDING
        ),
        NecQuizQuestion(
            id = "q_250_4",
            category = NecCategory.GROUNDING_BONDING,
            articleRef = "NEC 250.53(A)(3)",
            difficulty = "Apprentice",
            questionText = "When two 8-ft ground rods are driven to satisfy the grounding electrode requirement, what is the minimum horizontal spacing required between the two rods?",
            options = listOf("4 feet", "6 feet", "8 feet", "10 feet"),
            correctIndex = 1,
            mikeHoltWhy = "Each rod radiates a sphere of electrical resistance in the earth. Driving them closer than 6 ft overlaps their resistance spheres and reduces the effectiveness of the second rod.",
            tomHenryLookup = "NEC 250.53(A)(3): Supplemental electrode shall not be less than 6 ft (1.8 m) apart.",
            diagramType = DiagramType.GROUNDING_ELECTRODE
        ),

        // Wiring & Ampacity (Art. 300-310)
        NecQuizQuestion(
            id = "q_310_1",
            category = NecCategory.WIRING_AMPACITY,
            articleRef = "NEC 310.15(C)(1)",
            difficulty = "Journeyman",
            questionText = "Six current-carrying 10 AWG copper THHN (90°C) conductors are pulled in a 50-ft run of EMT at 30°C ambient temperature. What is the adjusted ampacity of each conductor?",
            options = listOf("24A", "28A", "32A", "35A"),
            correctIndex = 2,
            mikeHoltWhy = "You start in the 90°C column (40A for 10 AWG THHN) and apply the 4–6 conductor bundling factor (0.80) = 32A. Remember, for general branch circuits, 240.4(D) still caps the breaker at 30A!",
            tomHenryLookup = "Table 310.16 (10 AWG Cu 90°C) = 40A × Table 310.15(C)(1) (4–6 CCCs = 0.80) = 32A.",
            diagramType = DiagramType.AMPACITY_DERATING
        ),
        NecQuizQuestion(
            id = "q_310_2",
            category = NecCategory.WIRING_AMPACITY,
            articleRef = "NEC Table 300.5",
            difficulty = "Apprentice",
            questionText = "What is the minimum burial cover depth for direct-burial UF-B cable installed across a residential backyard on a 120V, 20A circuit WITH GFCI protection?",
            options = listOf("6 inches", "12 inches", "18 inches", "24 inches"),
            correctIndex = 1,
            mikeHoltWhy = "Normally direct-burial UF cable needs 24 inches of cover, but Table 300.5 Column 4 rewards residential 120V ≤20A GFCI-protected branch circuits with a reduced 12-inch minimum cover.",
            tomHenryLookup = "Table 300.5 → Column 4 (Residential 120V ≤20A w/ GFCI) → All Locations Not Specified Below = 12 inches.",
            diagramType = DiagramType.GROUNDING_ELECTRODE
        ),
        NecQuizQuestion(
            id = "q_310_3",
            category = NecCategory.WIRING_AMPACITY,
            articleRef = "NEC 310.15(C)(1)(b)",
            difficulty = "Journeyman",
            questionText = "Ten current-carrying 12 AWG THHN conductors pass through an 18-inch EMT nipple connecting a panelboard to an auxiliary gutter. What bundling derating factor applies?",
            options = listOf("50%", "70%", "80%", "100% (No bundling derating required)"),
            correctIndex = 3,
            mikeHoltWhy = "Short raceway nipples (24 inches or less) dissipate heat out both open ends into the connected enclosures, so NEC 310.15(C)(1)(b) exempts them from bundling derating — and Ch. 9 Note 4 allows 60% conduit fill!",
            tomHenryLookup = "NEC 310.15(C)(1)(b): Raceway nipples not exceeding 24 in. require NO ampacity adjustment.",
            diagramType = DiagramType.AMPACITY_DERATING
        ),

        // Box & Conduit Fill (Art. 314 / Ch. 9)
        NecQuizQuestion(
            id = "q_314_1",
            category = NecCategory.BOX_CONDUIT_FILL,
            articleRef = "NEC 314.16(B)",
            difficulty = "Journeyman",
            questionText = "A metal outlet box with internal cable clamps contains two 12/2 NM-B cables (with ground), two 12 AWG pigtails wholly inside the box, and one duplex receptacle. What is the minimum required box volume?",
            options = listOf("15.75 cu. in.", "18.00 cu. in.", "20.25 cu. in.", "22.50 cu. in."),
            correctIndex = 1,
            mikeHoltWhy = "Pigtails that stay completely inside the box count as ZERO! Tally: 4 current-carrying wires + 1 internal clamp allowance + 2 receptacle yoke allowances + 1 EGC allowance = 8 allowances × 2.25 cu. in. = 18.00 cu. in.",
            tomHenryLookup = "4 wires + 1 clamp + 2 device + 1 EGC (pigtails = 0) = 8 × Table 314.16(B) (2.25 cu. in.) = 18.00 cu. in.",
            diagramType = DiagramType.BOX_FILL_VOLUME
        ),
        NecQuizQuestion(
            id = "q_314_2",
            category = NecCategory.BOX_CONDUIT_FILL,
            articleRef = "NEC Chapter 9, Table 1",
            difficulty = "Apprentice",
            questionText = "What is the maximum allowable percentage of cross-sectional area fill when pulling exactly TWO conductors into a 60-ft run of EMT conduit?",
            options = listOf("31%", "40%", "53%", "60%"),
            correctIndex = 0,
            mikeHoltWhy = "Two conductors have the strictest fill percentage (31%) because two equal-diameter wires can wedge side-by-side inside a 90° bend and jam during the pull.",
            tomHenryLookup = "Chapter 9 Table 1: 1 wire = 53% | 2 wires = 31% | 3+ wires = 40% | Nipple ≤ 24\" = 60%.",
            diagramType = DiagramType.BOX_FILL_VOLUME
        ),

        // Motors & Equipment (Art. 430)
        NecQuizQuestion(
            id = "q_430_1",
            category = NecCategory.MOTORS_EQUIPMENT,
            articleRef = "NEC 430.6(A) & 430.32",
            difficulty = "Journeyman",
            questionText = "When sizing a 3-phase motor branch circuit, which component is sized using the motor NAMEPLATE Full-Load Amperes (FLA) instead of Table 430.250 FLC?",
            options = listOf(
                "Branch-circuit conductors",
                "Inverse-time circuit breaker",
                "Separate thermal overload protection",
                "Motor disconnecting means"
            ),
            correctIndex = 2,
            mikeHoltWhy = "Table 430.250 FLC provides standardized conservative current values for wiring, breakers, and disconnects so swapping motor brands never violates code. Overload relays protect the specific motor windings installed, so they use the exact motor nameplate FLA.",
            tomHenryLookup = "NEC 430.6(A)(1) & (2): Table FLC = Wire, OCPD, Disconnect; Nameplate FLA = Separate Overloads ONLY!",
            diagramType = DiagramType.MOTOR_CIRCUIT_430
        ),
        NecQuizQuestion(
            id = "q_430_2",
            category = NecCategory.MOTORS_EQUIPMENT,
            articleRef = "NEC 430.22 & Table 430.52",
            difficulty = "Master",
            questionText = "A 10 HP, 230V, 3-phase squirrel-cage motor has a Table 430.250 FLC of 28A. What is the MINIMUM branch-circuit conductor ampacity and MAXIMUM standard inverse-time circuit breaker size?",
            options = listOf(
                "28A wire / 50A breaker",
                "35A wire / 70A breaker",
                "35A wire / 60A breaker",
                "40A wire / 80A breaker"
            ),
            correctIndex = 1,
            mikeHoltWhy = "Conductors must handle 125% of Table FLC (28A × 1.25 = 35A) for continuous motor running heat, while the inverse-time breaker is sized up to 250% of Table FLC (28A × 2.50 = 70A) to ride through locked-rotor starting inrush without nuisance tripping.",
            tomHenryLookup = "Conductors (430.22): 28A × 1.25 = 35A. Inverse-Time Breaker (Table 430.52): 28A × 2.50 = 70A (exact standard size in 240.6(A)).",
            diagramType = DiagramType.MOTOR_CIRCUIT_430
        )
    )

    fun questionsForCategory(category: NecCategory?): List<NecQuizQuestion> =
        if (category == null) allQuestions else allQuestions.filter { it.category == category }
}
