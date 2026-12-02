package com.example.data.nec

internal val necArticlesPart1: List<NecArticle> = listOf(
    NecArticle(
        id = "nec_110_26",
        articleNumber = "110.26",
        title = "Spaces About Electrical Equipment",
        chapter = "Chapter 1 — General",
        category = NecCategory.GENERAL_SAFETY,
        necEditionTag = "2023 NEC",
        summary = "Establishes mandatory clear working space in front of electrical equipment likely to require examination, adjustment, servicing, or maintenance while energized.",
        keyRequirements = listOf(
            "Width: Minimum 30 in. or the width of the equipment, whichever is greater (110.26(A)(2)).",
            "Height (Headroom): Minimum 6½ ft (6 ft 6 in.) or height of equipment, whichever is greater (110.26(A)(3)).",
            "Depth (Table 110.26(A)(1)): 0–150V to ground requires 3 ft for Conditions 1, 2, and 3; 151–600V requires 3 ft (Cond. 1), 3½ ft (Cond. 2), or 4 ft (Cond. 3).",
            "Dedicated Equipment Space: Footprint of panelboard extends floor-to-structural ceiling (or 6 ft above) with no foreign pipes or ducts directly above (110.26(E)).",
            "Panel doors must open at least 90 degrees without obstruction."
        ),
        quickTableTitle = "Table 110.26(A)(1) — Working Space Depth",
        quickTableRows = listOf(
            "0–150V to Ground (Cond. 1 / 2 / 3)" to "3 ft / 3 ft / 3 ft",
            "151–600V — Cond. 1 (Insulated opp. wall)" to "3 ft (914 mm)",
            "151–600V — Cond. 2 (Grounded concrete/brick)" to "3½ ft (1.07 m)",
            "151–600V — Cond. 3 (Exposed live both sides)" to "4 ft (1.22 m)",
            "Min Width × Min Headroom" to "30 in. W × 6½ ft H"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Working space isn't storage space — it's an electrician's survival envelope. If an arc flash or involuntary muscle shock throws you backward, concrete or masonry behind you (Condition 2) creates a grounded path, and live switchgear across the aisle (Condition 3) turns a slip into a phase-to-phase fatality.",
            commonMisconception = "Many apprentices assume a 480/277V panel facing drywall only needs 3 ft, forgetting that concrete block, tile, and brick are explicitly defined as grounded surfaces (Condition 2 = 3½ ft). Also remember: the 30-inch width does NOT have to be centered on the panel!",
            diagramType = DiagramType.WORKING_CLEARANCE,
            diagramCaption = "Clear 30\" W × 6½' H × 3'–4' D working envelope with 90° door swing and dedicated vertical footprint.",
            visualCallouts = listOf(
                "30 in. min width (can be offset left/right)",
                "3 ft / 3.5 ft / 4 ft depth per voltage & opposing wall",
                "6 ft 6 in. clear headroom — no foreign piping above"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Working Space → About Electrical Equipment → Table 110.26(A)(1)",
            examTip = "Always read TWO facts in the question first: (1) Voltage TO GROUND (not line-to-line! 480Y/277V is 277V to ground → 151–600V row), and (2) What material is on the opposite wall.",
            scenario = "A 480Y/277V, 3-phase panelboard is installed in a mechanical room directly across from a painted cinder-block masonry wall. What is the minimum working clearance depth required?",
            calculationSteps = listOf(
                "Step 1: Determine voltage to ground. For 480Y/277V, voltage to ground = 277V (falls in 151–600V row).",
                "Step 2: Identify opposite wall condition. Concrete, brick, and tile (cinder block) are grounded parts per 110.26(A)(1) Condition 2.",
                "Step 3: Cross-reference Table 110.26(A)(1): 151–600V row × Condition 2 column = 3½ ft."
            ),
            finalAnswer = "3½ feet (42 inches) minimum depth, 30 in. width, 6½ ft headroom."
        )
    ),
    NecArticle(
        id = "nec_110_14_c",
        articleNumber = "110.14(C)",
        title = "Temperature Limitations & Terminal Ratings",
        chapter = "Chapter 1 — General",
        category = NecCategory.GENERAL_SAFETY,
        necEditionTag = "2023 NEC",
        summary = "Limits conductor ampacity to the lowest temperature rating of any connected termination, conductor, or device in the circuit — the #1 most tested rule alongside Table 310.16.",
        keyRequirements = listOf(
            "Circuits rated 100A or less (or marked for 14–1 AWG): Use the 60°C column of Table 310.16 unless equipment terminals are explicitly listed and identified for 75°C (110.14(C)(1)(a)).",
            "Circuits rated over 100A (or marked for larger than 1 AWG): Use the 75°C column of Table 310.16 (110.14(C)(1)(b)).",
            "You MAY start in the 90°C column (e.g., THHN/THWN-2) strictly for ambient temperature correction and conduit bundling derating, provided the final ampacity does NOT exceed the terminal rating (60°C or 75°C)."
        ),
        quickTableTitle = "NEC 110.14(C) Terminal Column Selection",
        quickTableRows = listOf(
            "≤ 100A or #14–#1 AWG (unmarked)" to "60°C Column (Table 310.16)",
            "≤ 100A with listed 75°C terminals" to "75°C Column (Table 310.16)",
            "> 100A or larger than #1 AWG" to "75°C Column (Table 310.16)",
            "THHN / XHHW-2 Derating Start" to "90°C Column, cap at 75°C/60°C"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "A circuit breaker's thermal trip element is calibrated assuming the copper wire pulls heat away from the breaker lug. Even though THHN insulation survives 90°C, running 90°C current into a 75°C breaker lug bakes the breaker mechanism and causes nuisance tripping or melted bus connections.",
            commonMisconception = "Students often pick the 90°C column of Table 310.16 simply because the wire is THHN. Never select final wire size from the 90°C column! Only use 90°C as your starting number before applying temperature/bundling derating factors.",
            diagramType = DiagramType.AMPACITY_DERATING,
            diagramCaption = "Weakest-link thermal chain: 90°C THHN insulation can derate from 90°C, but final load is capped by the 75°C (or 60°C) terminal rating.",
            visualCallouts = listOf(
                "Breaker lug = 75°C max (thermal bottleneck)",
                "THHN copper = 90°C starting value for derating math",
                "Final allowable ampacity = MIN(derated 90°C, terminal rating)"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Terminals → Temperature Limitations → 110.14(C)",
            examTip = "If an exam question does NOT state the terminal temperature rating: ≤100A = 60°C column; >100A = 75°C column. Memorize this rule cold!",
            scenario = "What is the minimum size copper THHN conductor required to supply a 125A non-continuous feeder if terminal temperature ratings are NOT specified?",
            calculationSteps = listOf(
                "Step 1: Load is 125A (>100A). Per NEC 110.14(C)(1)(b), use the 75°C column when terminals aren't specified.",
                "Step 2: Open Table 310.16 → Copper → 75°C column.",
                "Step 3: 2 AWG = 115A (too small); 1 AWG = 130A (meets 125A requirement)."
            ),
            finalAnswer = "1 AWG Copper THHN (130A at 75°C; NOT 2 AWG even though 2 AWG THHN is 130A at 90°C!)."
        )
    ),
    NecArticle(
        id = "nec_210_8_a",
        articleNumber = "210.8(A)",
        title = "GFCI Protection for Personnel — Dwelling Units",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.BRANCH_CIRCUITS,
        necEditionTag = "2023 NEC Update",
        summary = "Mandates Class A Ground-Fault Circuit-Interrupter (GFCI) protection (trips at 4–6 mA) for 125V through 250V receptacles in damp, wet, and conductive dwelling locations.",
        keyRequirements = listOf(
            "Applies to ALL 125V through 250V receptacles supplied by single-phase branch circuits rated 150V or less to ground (covers 240V dryers, ranges, EV chargers in listed locations).",
            "2023 NEC Expansion: ALL kitchen receptacles now require GFCI protection (not just countertop surfaces — includes refrigerator and under-sink disposals!).",
            "Required locations: Bathrooms, Garages & accessory buildings, Outdoors, Crawl spaces, Basements (finished and unfinished), Kitchens, Within 6 ft of ANY sink, Boathouses, Within 6 ft of bathtub/shower stall, Laundry areas, Indoor damp/wet locations.",
            "Distance measurement: Measured as the shortest path a supply cord would follow without piercing a floor, wall, ceiling, or fixed barrier."
        ),
        quickTableTitle = "NEC 210.8(A) Key Dwelling GFCI Locations",
        quickTableRows = listOf(
            "Class A GFCI Trip Threshold" to "4 mA – 6 mA imbalance",
            "Voltage Scope (2020/2023)" to "125V–250V (≤150V to ground)",
            "Kitchens (2023 Update)" to "ALL receptacles in kitchen",
            "Sinks / Tubs / Showers" to "Within 6 ft of outside edge",
            "Basements & Garages" to "All receptacles (finished too)"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "A standard 20A circuit breaker protects wires from melting, NOT humans — just 50–100 mA across the heart can cause ventricular fibrillation. A Class A GFCI continuously compares hot outgoing current against neutral returning current through a differential toroid and opens in ~25 milliseconds if more than 5 mA leaks through a person to ground.",
            commonMisconception = "A GFCI does NOT require an Equipment Grounding Conductor (ground wire) to operate! It detects the difference between Hot and Neutral current. That's why NEC 406.4(D)(2) allows replacing ungrounded 2-wire receptacles with GFCI receptacles marked 'No Equipment Ground'.",
            diagramType = DiagramType.GFCI_CURRENT_BALANCE,
            diagramCaption = "Differential current transformer compares I(Hot) vs I(Neutral). Leakage ≥ 5 mA through a person trips the solenoid immediately.",
            visualCallouts = listOf(
                "Normal: I_hot (10.000A) = I_neutral (10.000A) → Balanced",
                "Fault: I_hot (10.006A) vs I_neutral (10.000A) → 6 mA leak",
                "Differential CT triggers trip coil in ~25 ms"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Ground-Fault Circuit-Interrupters → Dwelling Units → 210.8(A)",
            examTip = "Watch for the 2023 trick question: 'Does a dedicated 120V refrigerator receptacle or a 240V electric range in a dwelling kitchen require GFCI protection?' Under 2023 NEC 210.8(A)(6), YES — ALL kitchen receptacles 125V–250V!",
            scenario = "A wet bar sink is located in a finished recreation room. A 125V duplex receptacle is mounted 5 ft horizontally from the outside edge of the sink bowl, around a 90-degree wall corner with no door. Is GFCI protection required?",
            calculationSteps = listOf(
                "Step 1: Check 210.8(A)(7) — Sinks: Required within 6 ft of the top inside edge of the bowl of the sink.",
                "Step 2: Check 210.8 measurement rule — shortest path a supply cord follows without piercing a wall/door.",
                "Step 3: Going around an open corner is unobstructed and equals 5 ft (≤ 6 ft)."
            ),
            finalAnswer = "YES — GFCI protection is required per NEC 210.8(A)(7)."
        )
    ),
    NecArticle(
        id = "nec_210_12",
        articleNumber = "210.12",
        title = "Arc-Fault Circuit-Interrupter (AFCI) Protection",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.BRANCH_CIRCUITS,
        necEditionTag = "2023 NEC",
        summary = "Protects dwelling living areas from electrical fires caused by dangerous parallel and series arcing in damaged cords, loose connections, or punctured cables.",
        keyRequirements = listOf(
            "Applies to all 120V, single-phase, 10A, 15A, and 20A branch circuits supplying outlets or devices in dwelling units (2023 added 10A lighting circuits!).",
            "Covered rooms: Kitchens, family rooms, dining rooms, living rooms, parlors, libraries, dens, bedrooms, sunrooms, recreation rooms, closets, hallways, laundry areas, and similar rooms.",
            "NOT required by 210.12 in: Bathrooms, garages, unfinished basements, or outdoors (those are GFCI zones, though dual-function AFCI/GFCI is required in kitchens and laundry areas!).",
            "Branch-circuit extensions/modifications over 6 ft in covered dwelling rooms must add AFCI protection (210.12(E))."
        ),
        quickTableTitle = "AFCI vs. GFCI — Quick Dwelling Matrix",
        quickTableRows = listOf(
            "Kitchen & Laundry" to "BOTH AFCI + GFCI (Dual-Function)",
            "Bedrooms, Living, Hallways, Closets" to "AFCI Required (210.12)",
            "Bathrooms, Garages, Outdoors" to "GFCI Required (210.8(A))",
            "Protected Circuit Rating" to "120V, 1Ø, 10A / 15A / 20A",
            "Modification Trigger" to "Extension > 6 ft or new outlets"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "A frayed lamp cord pinched under a sofa leg creates a high-resistance series arc reaching 5,000°F while drawing only 8 amps — completely invisible to a 15A breaker and balanced between hot and neutral (invisible to a GFCI). An AFCI microprocessor analyzes current waveform harmonics to detect arc signatures and trip before insulation ignites.",
            commonMisconception = "Students often confuse AFCI and GFCI coverage. Remember: GFCI = Water & Shock (people); AFCI = Living Spaces & Fire (wiring/cords). Kitchens and laundry rooms have BOTH water AND living-space fire risk, so they need Dual-Function AFCI/GFCI!",
            diagramType = DiagramType.BRANCH_CIRCUIT_SPACING,
            diagramCaption = "Dwelling branch-circuit protection zones: living spaces require AFCI, wet zones require GFCI, and kitchens/laundry need both.",
            visualCallouts = listOf(
                "120V 15A/20A outlets & lighting in habitable rooms = AFCI",
                "Kitchens & laundry = Dual-Function AFCI + GFCI",
                "Bathrooms, garages, outdoors = GFCI (no AFCI mandate)"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Arc-Fault Circuit-Interrupter (AFCI) → Dwelling Units → 210.12",
            examTip = "Remember the acronym 'B-G-O' (Bathrooms, Garages, Outdoors) — the classic dwelling areas that are NOT listed in 210.12 for AFCI protection.",
            scenario = "Which of the following 120V, 20A dwelling branch circuits requires BOTH AFCI and GFCI protection under the 2023 NEC: (A) Bathroom vanity, (B) Bedroom closet, (C) Laundry room receptacle, (D) Exterior porch?",
            calculationSteps = listOf(
                "Step 1: Check 210.8(A) GFCI list → Bathroom (yes), Closet (no), Laundry (yes), Exterior (yes).",
                "Step 2: Check 210.12(B) AFCI list → Bathroom (no), Closet (yes), Laundry (yes), Exterior (no).",
                "Step 3: Intersection of both lists = Laundry room receptacle."
            ),
            finalAnswer = "(C) Laundry room receptacle requires BOTH AFCI and GFCI protection."
        )
    ),
    NecArticle(
        id = "nec_210_52",
        articleNumber = "210.52",
        title = "Dwelling Unit Receptacle Outlets (Spacing Rules)",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.BRANCH_CIRCUITS,
        necEditionTag = "2023 NEC Update",
        summary = "Defines exact placement and spacing of wall, countertop, bathroom, outdoor, and garage receptacles so occupants never have to stretch hazardous extension cords.",
        keyRequirements = listOf(
            "Wall Space Rule (210.52(A)): No point measured horizontally along the floor line of any wall space shall be more than 6 ft from a receptacle (max 12 ft between receptacles). Any unbroken wall ≥ 2 ft wide needs a receptacle.",
            "Kitchen Countertops (210.52(C)(1)): No point along the wall line more than 24 in. from a receptacle (max 48 in. apart). Any countertop wall space ≥ 12 in. wide needs one. Served by at least TWO 20A small-appliance branch circuits.",
            "2023 Kitchen Island/Peninsula Change (210.52(C)(2)): Receptacles are now OPTIONAL on islands/peninsulas — if omitted, provisions (conduit/box) must be installed for future addition, and receptacles are NO LONGER allowed below the countertop work surface!",
            "Bathroom (210.52(D)): At least one receptacle within 3 ft of the outside edge of each basin on a dedicated 20A circuit.",
            "Outdoors (210.52(E)): Front and back grade-level receptacles (≤ 6½ ft above grade)."
        ),
        quickTableTitle = "NEC 210.52 Spacing Cheat Sheet",
        quickTableRows = listOf(
            "Habitable Wall Space (6/12 Rule)" to "≤ 6 ft from door; ≤ 12 ft apart",
            "Min Wall Width Requiring Outlet" to "2 ft (24 in.) unbroken wall",
            "Kitchen Countertop (2/4 Rule)" to "≤ 24 in. from edge; ≤ 48 in. apart",
            "Min Countertop Width" to "12 in. or wider",
            "Hallways (210.52(H))" to "At least 1 if length ≥ 10 ft",
            "Bathroom Basin (210.52(D))" to "Within 3 ft of outside edge"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Every spacing number in 210.52 comes directly from standard appliance cord lengths! Table lamps and TVs have 6-ft cords (so 6 ft from any doorway / 12 ft between outlets means a cord reaches from either side). Toasters and coffee makers have 2-ft cords (24 in. from edge / 48 in. apart). The 2023 island rule banned below-countertop outlets after burn injuries from children pulling appliance cords.",
            commonMisconception = "Floor receptacles count toward the 6/12 wall rule ONLY if located within 18 inches of the wall (210.52(A)(3)), and wall receptacles mounted higher than 5½ ft above the floor do NOT count!",
            diagramType = DiagramType.BRANCH_CIRCUIT_SPACING,
            diagramCaption = "6-ft/12-ft habitable wall rule (6 ft lamp cord) and 24-in./48-in. countertop spacing (2 ft appliance cord).",
            visualCallouts = listOf(
                "Max 6 ft from doorway/opening; max 12 ft center-to-center",
                "Any isolated wall ≥ 2 ft wide requires 1 receptacle",
                "Countertop: ≤ 24 in. from sink/range edge; ≤ 48 in. apart"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Receptacles → Dwelling Units → 210.52",
            examTip = "For a continuous unbroken wall between two doors of length L: divide L by 12 and round UP — e.g., a 14-ft wall between doors needs 2 receptacles (1 at 5 ft, 1 at 11 ft — never > 6 ft from either end).",
            scenario = "A living room has an unbroken wall measuring 15 feet between a doorway and an inside corner, followed around the corner by an 8-foot wall to a sliding glass door (fixed panel is 4 ft). What is the MINIMUM number of receptacles along that 23-ft continuous wall line?",
            calculationSteps = listOf(
                "Step 1: Remember corners do NOT break wall space, and fixed glass panels ARE counted as wall space (210.52(A)(2)). Total wall line = 15 ft + 8 ft = 23 ft.",
                "Step 2: First receptacle must be ≤ 6 ft from doorway (e.g., at 6 ft).",
                "Step 3: Second receptacle ≤ 12 ft from first (at 18 ft). Remaining distance to sliding opening = 23 - 18 = 5 ft (≤ 6 ft)."
            ),
            finalAnswer = "Minimum 2 receptacles (placed at 6 ft and 18 ft along the continuous 23-ft wall line)."
        )
    ),
    NecArticle(
        id = "nec_210_19_20",
        articleNumber = "210.19 & 210.20",
        title = "Continuous Loads (125% Rule) & OCPD Sizing",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.SERVICES_FEEDERS,
        necEditionTag = "2023 NEC",
        summary = "Requires branch-circuit conductors and overcurrent protective devices (breakers/fuses) to be sized at 100% of noncontinuous loads plus 125% of continuous loads (3+ hours).",
        keyRequirements = listOf(
            "Definition (Art. 100): A continuous load is one where the maximum current is expected to continue for 3 hours or more (e.g., commercial store lighting, EV chargers, electric space heating).",
            "Branch Circuit OCPD (210.20(A)): Rating ≥ 100% noncontinuous + 125% continuous load (unless assembly is 100%-rated).",
            "Branch Circuit Conductors (210.19(A)): Ampacity before derating must be ≥ 100% noncontinuous + 125% continuous, AND after derating must be ≥ actual load (100%).",
            "Same 125% rule applies to Feeders in NEC 215.2(A)(1) and 215.3!"
        ),
        quickTableTitle = "125% Continuous Load Quick Reference",
        quickTableRows = listOf(
            "Continuous Load Threshold" to "3 hours or more (Art. 100)",
            "Standard Breaker Continuous Limit" to "80% of rating (1 / 1.25)",
            "20A Circuit Max Continuous Load" to "16A (20A × 0.80)",
            "50A EV Charger Circuit Max Load" to "40A (40A × 1.25 = 50A)",
            "Formula" to "(1.25 × Cont.) + (1.00 × Noncont.)"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Standard molded-case circuit breakers are tested in open air at 40°C, NOT packed side-by-side inside a closed panelboard. Running a breaker at 100% for over 3 hours traps thermal energy and causes premature tripping. Sizing at 125% gives a 20% thermal headroom margin.",
            commonMisconception = "Do NOT multiply the load by 125% AND also derate the wire after multiplying by 125%! You check two separate conditions and pick the larger wire: (1) Unadjusted ampacity at terminal rating ≥ 125% cont + 100% noncont, AND (2) Adjusted/derated ampacity ≥ 100% actual load.",
            diagramType = DiagramType.AMPACITY_DERATING,
            diagramCaption = "Two-gate conductor sizing: pass both the 125% continuous terminal check and the 100% ambient/bundling derating check.",
            visualCallouts = listOf(
                "Gate 1: Unadjusted 75°C ampacity ≥ 125% Cont + 100% Noncont",
                "Gate 2: Derated 90°C ampacity ≥ 100% actual total load",
                "Choose whichever AWG size is larger"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Continuous Load → Branch Circuits → 210.19(A) / 210.20(A)",
            examTip = "Whenever you see 'store lighting', 'office lighting', 'EVSE charger', or 'runs 4 hours continuously' in an exam question, immediately flag it × 1.25!",
            scenario = "A commercial feeder supplies 32A of continuous LED store lighting and 18A of noncontinuous receptacle load. What is the minimum standard OCPD (breaker) size?",
            calculationSteps = listOf(
                "Step 1: Apply 125% to continuous load: 32A × 1.25 = 40A.",
                "Step 2: Add 100% of noncontinuous load: 40A + 18A = 58A.",
                "Step 3: Check NEC 240.6(A) standard ampere ratings: 50A is too small; next standard size is 60A."
            ),
            finalAnswer = "60A overcurrent protective device (breaker) per NEC 215.3 & 240.6(A)."
        )
    ),
    NecArticle(
        id = "nec_220_82",
        articleNumber = "220.82",
        title = "Dwelling Unit Optional Service Load Calculation",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.SERVICES_FEEDERS,
        necEditionTag = "2023 NEC",
        summary = "Provides the fast, accurate Optional Calculation method for sizing single-dwelling services/feeders (100A or greater, 120/240V) using 100% of the first 10 kVA plus 40% of the remainder.",
        keyRequirements = listOf(
            "General Lighting & Receptacles: 3 VA per sq ft (outside dimensions; exclude open porches, garages, unused spaces).",
            "Small Appliance Circuits: 1,500 VA each (minimum 2 = 3,000 VA). Laundry Circuit: 1,500 VA.",
            "Fixed Appliances (range, water heater, dishwasher, disposal, dryer at nameplate VA): Add ALL nameplate ratings into the general load bucket.",
            "Apply Demand Factor: First 10,000 VA at 100%, remaining general load at 40%.",
            "Heating vs. Air Conditioning (220.82(C)): Take the LARGEST of: 100% A/C, 100% Heat Pump, 65% central electric heat, or 40%/65% separately controlled space heaters."
        ),
        quickTableTitle = "NEC 220.82 Optional Dwelling Formula",
        quickTableRows = listOf(
            "General Lighting" to "3 VA × living sq. ft.",
            "Small Appliance + Laundry" to "(2 × 1,500 VA) + 1,500 VA = 4,500 VA",
            "Nameplate Appliances" to "100% added to general pool",
            "General Demand Factor" to "First 10 kVA @ 100% + rest @ 40%",
            "HVAC (Largest Only)" to "100% A/C vs 65% central heat",
            "240V Service Amps" to "Total Demand VA ÷ 240V"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Homeowners never run every burner on the range, the dryer, the dishwasher, the microwave, and every lamp simultaneously. Article 220 demand factors reflect diversity so utilities and homeowners don't oversize transformers and copper needlessly — while heating and A/C are non-coincident (you don't heat and cool simultaneously), so only the larger load counts.",
            commonMisconception = "In the OPTIONAL method (220.82), you use nameplate rating for the dryer (NOT the 5,000 VA minimum from the Standard method) and add the range at nameplate VA (NOT Table 220.55!). Keep Standard vs. Optional rules strictly separated on exams.",
            diagramType = DiagramType.GROUNDING_BONDING,
            diagramCaption = "Service entrance sizing feeds the main disconnect — 83% residential service sizing rule (310.12) applies once total calculated amps are found.",
            visualCallouts = listOf(
                "Step A: Pool lighting (3 VA/sqft) + 4,500 VA + appliances",
                "Step B: 10,000 VA + 0.40 × (Pool − 10,000 VA)",
                "Step C: Add largest HVAC load → Divide by 240V"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Optional Calculations → Dwelling Units → 220.82",
            examTip = "Always read whether the exam says 'Standard Calculation' or 'Optional Calculation' — Optional is 3x faster and is a huge time-saver when specified!",
            scenario = "Calculate the minimum 120/240V service ampacity using the OPTIONAL method for a 2,000 sq ft home with 2 small-appliance circuits, 1 laundry circuit, 12 kVA range, 4.5 kVA water heater, 5.5 kVA dryer, and a 6 kVA air conditioner (no electric heat).",
            calculationSteps = listOf(
                "Step 1: General Lighting = 2,000 sq ft × 3 VA = 6,000 VA.",
                "Step 2: Small Appliance + Laundry = 3,000 + 1,500 = 4,500 VA.",
                "Step 3: Appliances = 12,000 + 4,500 + 5,500 = 22,000 VA.",
                "Step 4: Total General Pool = 6,000 + 4,500 + 22,000 = 32,500 VA.",
                "Step 5: Apply 100%/40% demand: 10,000 + (22,500 × 0.40) = 10,000 + 9,000 = 19,000 VA.",
                "Step 6: Add 100% A/C = 19,000 + 6,000 = 25,000 VA → 25,000 ÷ 240V = 104.2 A."
            ),
            finalAnswer = "104.2 Amps → Requires a 125A (or 150A/200A) standard service."
        )
    ),
    NecArticle(
        id = "nec_240_4_d",
        articleNumber = "240.4(D) & 240.6(A)",
        title = "Small Conductors & Standard Ampere Ratings",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.SERVICES_FEEDERS,
        necEditionTag = "2023 NEC",
        summary = "Caps maximum overcurrent protection on small copper conductors (14, 12, and 10 AWG) regardless of higher insulation ampacity, and lists all standard fuse/breaker sizes.",
        keyRequirements = listOf(
            "Small Conductor OCPD Ceiling (240.4(D)): 14 AWG Cu = max 15A; 12 AWG Cu = max 20A; 10 AWG Cu = max 30A (unless specifically permitted for motors, HVAC, or welders!).",
            "Next Size Up Rule (240.4(B)): Permitted for circuits ≤ 800A when conductor ampacity doesn't match a standard OCPD rating — EXCEPT on multioutlet receptacle branch circuits!",
            "Standard OCPD Sizes (240.6(A)): 10 (new 2023!), 15, 20, 25, 30, 35, 40, 45, 50, 60, 70, 80, 90, 100, 110, 125, 150, 175, 200, 225, 250, 300, 350, 400..."
        ),
        quickTableTitle = "NEC 240.4(D) Small Conductor Limits",
        quickTableRows = listOf(
            "14 AWG Copper (Table 310.16 = 25A @ 90°C)" to "Max 15A OCPD",
            "12 AWG Copper (Table 310.16 = 30A @ 90°C)" to "Max 20A OCPD",
            "10 AWG Copper (Table 310.16 = 40A @ 90°C)" to "Max 30A OCPD",
            "Next Size Up Rule (240.4(B))" to "Allowed ≤ 800A (not multi-receptacle)",
            "New 2023 Standard Breaker" to "10 Ampere (240.6(A))"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Look at Table 310.16: 12 AWG THHN copper is rated 25A at 75°C and 30A at 90°C! Why can't you put it on a 25A breaker for general outlets? Because small branch-circuit wires endure mechanical abuse, backstabbed receptacles, and high short-circuit heating — 240.4(D) enforces a strict safety ceiling. However, for a 240V A/C compressor (Art. 440) or motor (Art. 430), 240.4(G) explicitly exempts you from 240.4(D)!",
            commonMisconception = "Many electricians forget that 240.4(D) ONLY caps the breaker size — you STILL start with the full 90°C ampacity (e.g., 30A for 12 AWG THHN) when derating for conduit bundling! So 6 current-carrying 12 AWG THHN wires in EMT = 30A × 0.80 = 24A, which still easily handles a 20A breaker!",
            diagramType = DiagramType.AMPACITY_DERATING,
            diagramCaption = "12 AWG THHN starts at 30A (90°C) for derating, but 240.4(D) caps general branch-circuit OCPD at 20A.",
            visualCallouts = listOf(
                "14 AWG → 15A max | 12 AWG → 20A max | 10 AWG → 30A max",
                "Still derate from 90°C (25A / 30A / 40A) first!",
                "Motors & HVAC (240.4(G)) are exempt from 240.4(D)"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Overcurrent Protection → Small Conductors → 240.4(D)",
            examTip = "Memorize the gap in 240.6(A) standard breaker sizes! There is NO 55A, 65A, 75A, 85A, 95A, 105A, 115A, or 120A standard breaker — jumps are 50→60→70→80→90→100→110→125!",
            scenario = "A single non-receptacle feeder uses 3 AWG copper THWN (75°C = 100A) derated to 85A due to ambient temperature. If the calculated load is 82A, what is the maximum standard OCPD allowed per 240.4(B)?",
            calculationSteps = listOf(
                "Step 1: Verify circuit ≤ 800A and NOT supplying multioutlet receptacles → 240.4(B) Next Size Up applies.",
                "Step 2: Derated ampacity is 85A, which is NOT a standard OCPD rating in 240.6(A).",
                "Step 3: Check 240.6(A): 80A is below 85A; next standard size UP is 90A."
            ),
            finalAnswer = "90A overcurrent protective device (per NEC 240.4(B) and 240.6(A))."
        )
    )
)
