package com.example.data.nec

internal val necArticlesPart2: List<NecArticle> = listOf(
    NecArticle(
        id = "nec_250_24",
        articleNumber = "250.24 & 250.28",
        title = "Service Grounding vs. Subpanel Neutral-Ground Isolation",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.GROUNDING_BONDING,
        necEditionTag = "2023 NEC",
        summary = "Establishes the single point of connection (Main Bonding Jumper) between the grounded neutral conductor, equipment grounding, and the grounding electrode at the service disconnect — and strictly prohibits re-bonding downstream.",
        keyRequirements = listOf(
            "Main Bonding Jumper (250.24(B) / 250.28): Required AT the service disconnecting means to bond the neutral bus to the metallic service enclosure and grounding electrode conductor (GEC).",
            "Downstream Isolation (250.24(A)(5) & 250.142(B)): Neutral (grounded) and Equipment Grounding (EGC) bars MUST be completely isolated in every subpanel! Remove the green bonding screw in subpanels.",
            "Effective Ground-Fault Current Path (250.4(A)(5)): Must be low-impedance metallic path back to the source to rapidly trip the OCPD. The EARTH shall NOT be considered an effective ground-fault current path!",
            "4-Wire Feeder Rule: Feeders to subpanels require two hots, an insulated neutral, and a separate EGC."
        ),
        quickTableTitle = "Service Panel vs. Subpanel Bonding Rules",
        quickTableRows = listOf(
            "Service Disconnect (Main Panel)" to "MBJ INSTALLED (Neutral bonded to enclosure)",
            "Subpanel (Load Side of Service)" to "ISOLATED (Green bonding screw REMOVED)",
            "Path that Trips the Breaker" to "EGC → Main Bonding Jumper → Source Neutral",
            "Purpose of Ground Rod (Earth)" to "Stabilize voltage & dissipate lightning",
            "Earth as Fault Clearing Path?" to "PROHIBITED (250.4(A)(5))"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "This is Mike Holt's single most famous electrical principle: 'The earth does NOT clear a ground fault!' A 25-ohm ground rod on a 120V fault only passes 120V ÷ 25Ω = 4.8 amps — it will NEVER trip a 20A breaker! What trips the breaker is the low-impedance metallic EGC returning through the Main Bonding Jumper back to the transformer neutral. If you bond neutral to ground in a subpanel, normal return load current splits onto metal conduit, water pipes, and steel framing — creating shock hazards and stray electromagnetic fields!",
            commonMisconception = "Many beginners think electricity 'wants to go to earth.' Electricity wants to return to its SOURCE (the utility transformer). Grounding stabilizes voltage against lightning; BONDING creates the low-impedance loop that trips breakers.",
            diagramType = DiagramType.GROUNDING_BONDING,
            diagramCaption = "Service disconnect bonds Neutral-to-Case via MBJ; downstream subpanel keeps Neutral (floating) strictly isolated from Ground bus.",
            visualCallouts = listOf(
                "Service Panel: Green MBJ bonds Neutral ↔ Enclosure ↔ GEC",
                "Subpanel: Neutral bus on insulators; Ground bus bonded to can",
                "Fault loop returns via EGC → MBJ → Utility Neutral (trips OCPD!)"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Grounding → Service-Supplied AC Systems → 250.24",
            examTip = "Look for the words 'load side of the service disconnecting means' or 'subpanel' — the answer is ALWAYS isolated neutral, separate EGC, bonding screw removed!",
            scenario = "A 120V hot conductor accidentally contacts the metal enclosure of a commercial subpanel fed by a 4-wire feeder. Through which exact path does the fault current flow to trip the feeder breaker?",
            calculationSteps = listOf(
                "Step 1: Fault current energizes the metal subpanel enclosure.",
                "Step 2: Current flows onto the subpanel EGC bus → back through the feeder Equipment Grounding Conductor (EGC) to the main service panel.",
                "Step 3: At the main service panel, current crosses the Main Bonding Jumper (MBJ) onto the grounded service neutral → back to transformer X0."
            ),
            finalAnswer = "Subpanel case → Feeder EGC → Main Service Panel MBJ → Utility Service Neutral (NOT through the earth!)."
        )
    ),
    NecArticle(
        id = "nec_250_52",
        articleNumber = "250.52 & 250.53",
        title = "Grounding Electrode System (Rods, Ufer & 6-ft Rule)",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.GROUNDING_BONDING,
        necEditionTag = "2023 NEC",
        summary = "Requires all present grounding electrodes at a building to be bonded together to form the Grounding Electrode System, and sets installation standards for ground rods and concrete-encased (Ufer) electrodes.",
        keyRequirements = listOf(
            "All Present Electrodes Bonded (250.50): Metal underground water pipe (≥ 10 ft in earth), metal in-ground support structure, concrete-encased electrode (Ufer), ground ring — if present, MUST be bonded.",
            "Ground Rods (250.52(A)(5) & 250.53): Minimum 8 ft in soil contact, ≥ 5/8 in. stainless/copper-clad steel (or 1/2 in. listed). Must be supplemented by a 2nd rod unless proven ≤ 25 ohms to ground.",
            "Rod Spacing (250.53(A)(3)): Supplemental ground rods must be spaced at least 6 ft apart.",
            "Concrete-Encased Electrode / Ufer (250.52(A)(3)): At least 20 ft of ≥ 1/2 in. rebar OR ≥ 20 ft of bare 4 AWG copper encased in ≥ 2 in. of concrete near bottom of footing.",
            "GEC Sizing Caps (250.66(A)/(B)): GEC solely to a ground rod NEVER needs to exceed 6 AWG Cu; GEC solely to a concrete-encased electrode NEVER needs to exceed 4 AWG Cu!"
        ),
        quickTableTitle = "NEC 250.52 / 250.66 Electrode Reference",
        quickTableRows = listOf(
            "Ground Rod Length & Spacing" to "8 ft contact | ≥ 6 ft apart",
            "Single Rod Resistance Rule" to "≤ 25 Ω (else add 2nd rod)",
            "Max GEC to Rod/Pipe/Plate" to "6 AWG Copper (250.66(A))",
            "Max GEC to Ufer (Concrete)" to "4 AWG Copper (250.66(B))",
            "Water Pipe Requirement" to "≥ 10 ft in earth + supplemental"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "A single ground rod creates a hemisphere of soil resistance around it; placing two rods less than 6 ft apart overlaps their spheres of influence and wastes the second rod. Concrete footings (Ufer grounds) absorb moisture from soil and give dramatically lower resistance than driven rods — often under 5 ohms.",
            commonMisconception = "A metal underground water pipe can NEVER be the sole grounding electrode — NEC 250.53(D)(2) ALWAYS requires supplementing it with another electrode (like a ground rod or Ufer) because plumbers routinely splice in PEX or PVC pipe later!",
            diagramType = DiagramType.GROUNDING_ELECTRODE,
            diagramCaption = "Grounding Electrode System bonding water pipe (≥10 ft), Ufer rebar (≥20 ft), and dual 8-ft ground rods spaced ≥6 ft apart.",
            visualCallouts = listOf(
                "2 driven 8-ft rods spaced ≥ 6 ft apart (unless ≤ 25 Ω)",
                "GEC to rod capped at 6 AWG Cu; Ufer capped at 4 AWG Cu",
                "Water pipe electrode MUST have a supplemental electrode"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Grounding Electrode Conductor → Sizing → 250.66(A)",
            examTip = "This is a FAVORITE Master Exam trick! They give you a huge 400A service with parallel 500 kcmil conductors and ask for the GEC size TO A GROUND ROD. Don't pick 2/0 AWG from Table 250.66 — read 250.66(A): NEVER larger than 6 AWG Copper!",
            scenario = "A commercial building has a 400A service supplied by parallel 250 kcmil copper service-entrance conductors. The sole connection of a grounding electrode conductor goes directly to two 8-ft driven ground rods. What is the minimum size copper GEC required?",
            calculationSteps = listOf(
                "Step 1: Notice the GEC goes SOLELY to driven ground rods (not water pipe or structural steel).",
                "Step 2: Apply NEC 250.66(A) — Connections to Rod, Pipe, or Plate Electrodes.",
                "Step 3: That portion of the GEC shall NOT be required to be larger than 6 AWG copper wire."
            ),
            finalAnswer = "6 AWG Copper (per NEC 250.66(A), regardless of 500 kcmil total service area)."
        )
    ),
    NecArticle(
        id = "nec_250_66_122",
        articleNumber = "250.66 & 250.122",
        title = "Sizing GEC (Table 250.66) vs. EGC (Table 250.122)",
        chapter = "Chapter 2 — Wiring and Protection",
        category = NecCategory.GROUNDING_BONDING,
        necEditionTag = "2023 NEC",
        summary = "Distinguishes the two most confused tables in the entire NEC: Table 250.66 sizes the Grounding Electrode Conductor by SERVICE CONDUCTOR SIZE, whereas Table 250.122 sizes the Equipment Grounding Conductor by BREAKER/FUSE RATING.",
        keyRequirements = listOf(
            "Table 250.66 (GEC & Main Bonding Jumper): Sized by the circular mil area of the LARGEST ungrounded service-entrance conductor (sum of parallel sets!).",
            "Table 250.122 (Equipment Grounding Conductor): Sized by the rating of the OVERCURRENT PROTECTIVE DEVICE (breaker/fuse) ahead of the circuit.",
            "Voltage Drop Upsizing Rule (250.122(B)): If ungrounded phase conductors are increased in size for voltage drop, the wire-type EGC MUST be increased proportionately in circular mil area!",
            "Parallel Raceways (250.122(F)): A full-sized EGC based on the ENTIRE OCPD rating must be installed in EACH parallel raceway!"
        ),
        quickTableTitle = "Table 250.66 vs. Table 250.122 Snapshot",
        quickTableRows = listOf(
            "Table 250.66 Lookup Input" to "Ungrounded Service Conductor Size",
            "250.66: 2/0–3/0 AWG Cu Service" to "4 AWG Copper GEC / MBJ",
            "250.66: Over 3/0 thru 350 kcmil Cu" to "2 AWG Copper GEC / MBJ",
            "Table 250.122 Lookup Input" to "OCPD Rating (Breaker/Fuse Amps)",
            "250.122: 15A / 20A / 60A / 100A / 200A" to "#14 / #12 / #10 / #8 / #6 Cu EGC"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Why does Table 250.66 look at wire size while Table 250.122 looks at breaker size? Because on the LINE side of the main breaker (GEC/Supply-Side Bonding), there IS NO breaker protecting the service conductors — fault energy is limited only by the service wire size. On the LOAD side of a breaker (EGC), the breaker determines how much fault current and duration the ground wire must safely carry before opening.",
            commonMisconception = "Forgetting 250.122(B) on exam calculations! If you upsize a 100A feeder from 3 AWG to 1 AWG copper to fight voltage drop, you CANNOT leave an 8 AWG copper EGC in the conduit — you must increase the EGC by the exact circular mil ratio (1 AWG / 3 AWG).",
            diagramType = DiagramType.GROUNDING_BONDING,
            diagramCaption = "Line side of service disconnect = Table 250.66 (wire size). Load side of OCPD = Table 250.122 (breaker rating).",
            visualCallouts = listOf(
                "Line Side (No OCPD): Table 250.66 & 250.102(C)(1)",
                "Load Side (Protected by OCPD): Table 250.122",
                "Upsize phase wire for voltage drop → Upsize EGC by same cmil ratio!"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Equipment Grounding Conductor → Sizing → Table 250.122",
            examTip = "Write '66 = Service Wire | 122 = Breaker' at the top of your exam scratch sheet as soon as the test begins!",
            scenario = "A 200A feeder is protected by a 200A circuit breaker and run in TWO parallel PVC conduits. What minimum size copper Equipment Grounding Conductor must be pulled in EACH conduit?",
            calculationSteps = listOf(
                "Step 1: EGC is on the load side of an OCPD → use Table 250.122.",
                "Step 2: Look up 200A OCPD row in Table 250.122 → Copper column = 6 AWG.",
                "Step 3: Apply NEC 250.122(F) — Parallel Conductors: Each raceway must contain a FULL-SIZED EGC based on the 200A OCPD (do NOT split in half!)."
            ),
            finalAnswer = "6 AWG Copper EGC in EACH of the two parallel PVC conduits."
        )
    ),
    NecArticle(
        id = "nec_300_5",
        articleNumber = "300.5",
        title = "Underground Installations & Minimum Cover Depths",
        chapter = "Chapter 3 — Wiring Methods and Materials",
        category = NecCategory.WIRING_AMPACITY,
        necEditionTag = "2023 NEC",
        summary = "Specifies minimum earth cover depth (from top of cable/conduit to finished grade) for direct-burial cables and underground raceways across residential, commercial, and roadway zones.",
        keyRequirements = listOf(
            "Direct Burial Cables (UF, USE) general yard: 24 inches cover (Column 1).",
            "Rigid Metal Conduit (RMC) or IMC general yard: 6 inches cover (Column 2).",
            "Nonmetallic Raceways (Schedule 40/80 PVC) general yard: 18 inches cover (Column 3).",
            "Residential GFCI Exception (Column 4): 120V, ≤ 20A residential branch circuit with GFCI protection = 12 inches cover (even for direct-burial UF cable!).",
            "Under Streets, Highways, Driveways & Parking Lots (Non-residential): 24 inches minimum for ALL wiring methods.",
            "Under a Building: 0 inches cover (must be in a raceway if under slab)."
        ),
        quickTableTitle = "Table 300.5 — Minimum Cover (0–1000V)",
        quickTableRows = listOf(
            "Direct Burial UF/USE (General)" to "24 in. (600 mm)",
            "PVC Conduit (General Yard)" to "18 in. (450 mm)",
            "RMC / IMC Conduit (General)" to "6 in. (150 mm)",
            "Res. 120V ≤20A w/ GFCI" to "12 in. (300 mm)",
            "Streets / Parking / Commercial Drive" to "24 in. (All methods)",
            "Low-Voltage Landscape (≤30V)" to "6 in. (150 mm)"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Cover is measured from the TOP of the raceway/cable to finished grade — NOT to the bottom of the trench! A 24-inch trench with 4-inch PVC only leaves 20 inches of cover. And remember: PVC emerging from underground where subject to physical damage must be Schedule 80 PVC (300.5(D)(4)).",
            commonMisconception = "Don't assume the 12-inch GFCI exception (Column 4) works under a commercial parking lot or a residential driveway! Column 4 does NOT apply under streets/highways, and under a 1- or 2-family residential driveway UF/PVC still needs 18 inches (unless under 4-inch concrete slab).",
            diagramType = DiagramType.GROUNDING_ELECTRODE,
            diagramCaption = "Cover is strictly measured from finished grade down to the TOP surface of the buried cable or raceway.",
            visualCallouts = listOf(
                "RMC/IMC = 6\" | Res. GFCI = 12\" | PVC = 18\" | Direct UF = 24\"",
                "Measured from finished grade to TOP of conduit/cable",
                "Warning ribbon required 12\" above underground service laterals"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Underground → Minimum Cover Requirements → Table 300.5",
            examTip = "Memorize the '6 – 12 – 18 – 24' ladder: RMC = 6\", Res. GFCI 120V/20A = 12\", PVC = 18\", Direct Burial UF = 24\"!",
            scenario = "An electrician installs a 120V, 20A GFCI-protected UF cable across a residential backyard lawn to supply a detached gazebo. What is the minimum burial cover depth required?",
            calculationSteps = listOf(
                "Step 1: Open Table 300.5.",
                "Step 2: Check Column 4: Residential Branch Circuits Rated 120 Volts or Less with GFCI Protection and Maximum Overcurrent Protection of 20 Amperes.",
                "Step 3: Row 'All Locations Not Specified Below' × Column 4 = 12 inches."
            ),
            finalAnswer = "12 inches minimum cover (from top of UF cable to finished grade)."
        )
    ),
    NecArticle(
        id = "nec_310_16",
        articleNumber = "310.15 & Table 310.16",
        title = "Conductor Ampacity, Temperature & Bundling Adjustment",
        chapter = "Chapter 3 — Wiring Methods and Materials",
        category = NecCategory.WIRING_AMPACITY,
        necEditionTag = "2023 NEC",
        summary = "Determines allowable current-carrying capacity of insulated conductors in raceway, cable, or earth, adjusted for ambient temperature above 30°C (86°F) and more than 3 current-carrying conductors.",
        keyRequirements = listOf(
            "Base Table 310.16 assumes ≤ 3 current-carrying conductors (CCCs) at 30°C (86°F) ambient temperature.",
            "Bundling Adjustment (Table 310.15(C)(1)): 4–6 CCCs = 80%; 7–9 CCCs = 70%; 10–20 CCCs = 50%; 21–30 CCCs = 45%.",
            "Nipple Exception (310.15(C)(1)(b)): NO bundling adjustment required for raceway nipples ≤ 24 inches long!",
            "Ambient Temp Correction (Table 310.15(B)(1)): E.g., 40°C (104°F) attic → 90°C THHN factor = 0.91; 75°C THWN factor = 0.88.",
            "Equipment Grounding Conductors (EGC) NEVER count as current-carrying. Neutrals of balanced 3-wire 1Ø or 4-wire 3Ø wye circuits carrying mostly linear loads do NOT count (310.15(E))."
        ),
        quickTableTitle = "Table 310.16 (Cu 75°C/90°C) & Bundling Factors",
        quickTableRows = listOf(
            "12 AWG / 10 AWG / 8 AWG Cu (75°C | 90°C)" to "25/30A | 35/40A | 50/55A",
            "6 AWG / 4 AWG / 2 AWG Cu (75°C | 90°C)" to "65/75A | 85/95A | 115/130A",
            "1/0 / 2/0 / 3/0 / 4/0 Cu (75°C | 90°C)" to "150/170 | 175/195 | 200/225 | 230/260A",
            "4–6 Current-Carrying Conductors" to "80% (× 0.80)",
            "7–9 Current-Carrying Conductors" to "70% (× 0.70)",
            "10–20 Current-Carrying Conductors" to "50% (× 0.50)"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Copper wire generates I²R heat. Pack 9 energized conductors inside one conduit in a hot 104°F attic and heat cannot escape — insulation turns brittle and shorts phase-to-phase. Starting from the 90°C THHN column lets you absorb ambient and bundling derating while staying safely below the 75°C breaker lug cap!",
            commonMisconception = "Counting the green ground wire or a balanced 120/240V neutral! In a 3-wire 120/240V feeder (2 hots + 1 neutral + 1 EGC), only TWO conductors are current-carrying — the neutral only carries the unbalanced difference!",
            diagramType = DiagramType.AMPACITY_DERATING,
            diagramCaption = "Derating pipeline: Start at 90°C Table 310.16 → × Ambient Factor → × Bundling Factor → Cap at 75°C Terminal Rating.",
            visualCallouts = listOf(
                "4–6 CCCs = 80% | 7–9 CCCs = 70% | 10–20 CCCs = 50%",
                "Multiply BOTH Ambient × Bundling factors together",
                "Compare final derated value against 75°C terminal cap"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Ampacity → Adjustment Factors → 310.15(C)(1)",
            examTip = "Always multiply the 90°C value by BOTH factors in one step, then check it never exceeds the 75°C column (110.14(C)).",
            scenario = "Eight current-carrying 8 AWG copper THHN (90°C) conductors are installed in a single EMT conduit passing through a boiler room with an ambient temperature of 40°C (104°F). Terminals are rated 75°C. What is the adjusted ampacity of each conductor?",
            calculationSteps = listOf(
                "Step 1: Table 310.16 → 8 AWG Copper THHN at 90°C = 55A (75°C cap = 50A).",
                "Step 2: Table 310.15(B)(1) Ambient correction at 40°C (90°C col) = 0.91.",
                "Step 3: Table 310.15(C)(1) Bundling adjustment for 7–9 CCCs = 0.70.",
                "Step 4: Adjusted Ampacity = 55A × 0.91 × 0.70 = 35.035 A (≤ 50A 75°C cap)."
            ),
            finalAnswer = "35 Amps (35.04A adjusted ampacity; can be protected by a 35A breaker)."
        )
    ),
    NecArticle(
        id = "nec_314_16",
        articleNumber = "314.16",
        title = "Outlet Box Fill Volume Calculations",
        chapter = "Chapter 3 — Wiring Methods and Materials",
        category = NecCategory.BOX_CONDUIT_FILL,
        necEditionTag = "2023 NEC",
        summary = "Prevents crushed insulation and dangerous heat buildup inside junction and device boxes by assigning exact cubic-inch volume allowances to conductors, clamps, yokes/devices, and equipment grounding conductors.",
        keyRequirements = listOf(
            "Current-Carrying Conductors: Each conductor originating outside the box and spliced/terminated = 1 allowance (based on its own AWG).",
            "Pass-Through Unbroken Conductor: 1 allowance (or 2 if looped/coiled ≥ 12 in.). Pigtails staying wholly inside box = 0 allowance!",
            "Internal Cable Clamps: ALL internal clamps combined = 1 allowance (sized by LARGEST conductor in box).",
            "Support Fittings (Fixture Stud / Hickey): 1 allowance per type (sized by LARGEST conductor).",
            "Devices / Yokes (Switch or Receptacle): 2 allowances per strap/yoke (sized by LARGEST conductor connected to THAT device).",
            "Equipment Grounding Conductors (2020/2023 rule!): Up to FOUR EGCs = 1 allowance total (largest EGC); EACH additional EGC beyond 4 = +0.25 allowance!"
        ),
        quickTableTitle = "Table 314.16(B) Volume per Conductor",
        quickTableRows = listOf(
            "14 AWG Conductor" to "2.00 cu. in.",
            "12 AWG Conductor" to "2.25 cu. in.",
            "10 AWG Conductor" to "2.50 cu. in.",
            "8 AWG Conductor" to "3.00 cu. in.",
            "6 AWG Conductor" to "5.00 cu. in.",
            "4\" × 2⅛\" Square Box (Table 314.16(A))" to "30.3 cu. in. (4×1½ = 21.0 cu. in.)"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Jamming too many 12 AWG conductors and a bulky GFCI/dimmer yoke into a shallow 18 cu. in. box forces conductors against sharp clamp screws and strains wirenuts — a top cause of concealed wall fires. Every box is stamped with its cubic-inch rating for instant inspection.",
            commonMisconception = "Counting pigtails! Remember: a short pigtail that starts and ends INSIDE the box gets ZERO box-fill count. Also watch the 2020/2023 EGC update: 5 ground wires in a box are NO LONGER 1.0 allowance — they are 1.25 allowances (1 for the first 4 + 0.25 for the 5th)!",
            diagramType = DiagramType.BOX_FILL_VOLUME,
            diagramCaption = "Visual count of box-fill allowances: wires (1×), internal clamps (1× total), device yoke (2×), and EGCs (1× up to 4 + 0.25× each extra).",
            visualCallouts = listOf(
                "Insulated wires entering box = 1× each (pigtails = 0)",
                "All internal clamps combined = 1× largest wire",
                "Each switch/receptacle yoke = 2× largest wire on device",
                "1–4 EGCs = 1× largest EGC (+0.25× per extra EGC)"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Boxes → Volume Calculations → 314.16(B)",
            examTip = "Make a 4-line tally table on scratch paper: Conductors | Clamps | Devices (×2) | Grounds (1 up to 4). Sum the counts, then multiply by Table 314.16(B)!",
            scenario = "A metal device box with internal cable clamps contains two 12/2 NM-B cables (with ground) supplying one duplex receptacle. What is the minimum box volume required in cubic inches?",
            calculationSteps = listOf(
                "Step 1: Current-carrying conductors = 4 (two black + two white 12 AWG).",
                "Step 2: Internal cable clamps = 1 (all clamps combined count as one 12 AWG).",
                "Step 3: Duplex receptacle yoke = 2 (each strap counts as two 12 AWG).",
                "Step 4: Equipment grounds = 1 (two 12 AWG grounds ≤ 4 → count as one 12 AWG).",
                "Step 5: Total 12 AWG equivalents = 4 + 1 + 2 + 1 = 8 allowances.",
                "Step 6: Table 314.16(B) → 12 AWG = 2.25 cu. in. → 8 × 2.25 = 18.0 cu. in."
            ),
            finalAnswer = "18.0 cubic inches minimum box volume."
        )
    ),
    NecArticle(
        id = "nec_ch9_table1",
        articleNumber = "Chapter 9, Table 1",
        title = "Conduit & Tubing Fill Percentages (53 / 31 / 40 Rule)",
        chapter = "Chapter 9 — Tables",
        category = NecCategory.BOX_CONDUIT_FILL,
        necEditionTag = "2023 NEC",
        summary = "Controls maximum cross-sectional fill inside raceways so pulling tension never stretches copper or rips insulation, while preserving air space for heat dissipation.",
        keyRequirements = listOf(
            "1 Conductor in raceway: Max 53% fill.",
            "2 Conductors in raceway: Max 31% fill (lowest percentage to prevent two wires from wedging/jamming in bends!).",
            "3 or More Conductors: Max 40% fill (the everyday rule for feeders & branch circuits).",
            "Nipple Exception (Ch. 9, Note 4): Raceways ≤ 24 inches long between boxes/enclosures may be filled up to 60%!",
            "Annex C Shortcuts: When ALL conductors in a conduit are the SAME size and insulation type (e.g., all 12 AWG THHN in EMT), skip manual Table 4/5 math and look directly in Annex C!"
        ),
        quickTableTitle = "Chapter 9 Table 1 — Raceway Fill Limits",
        quickTableRows = listOf(
            "1 Conductor" to "53% max cross-sectional area",
            "2 Conductors" to "31% max (prevents jamming)",
            "3 or More Conductors" to "40% max fill",
            "Conduit Nipple (≤ 24 in.)" to "60% max fill (Ch. 9 Note 4)",
            "Rounding Rule (Ch. 9 Note 7)" to "≥ 0.80 rounds UP to next whole wire"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "Why is 2 conductors restricted to 31% while 3+ conductors get 40%? Pure geometry! Two round wires side-by-side in a bend can stack flat across the diameter and jam like a wedge, shredding insulation during a pull. And remember Chapter 9 Note 7: if your calculated max wire count ends in .80 or higher (e.g., 6.82), you round UP to 7 wires!",
            commonMisconception = "Forgetting to include the Equipment Grounding Conductor (EGC) in conduit fill! While an EGC does NOT count for ampacity derating (310.15), it ALWAYS takes up physical space and MUST be included in conduit fill (Ch. 9 Note 3)!",
            diagramType = DiagramType.BOX_FILL_VOLUME,
            diagramCaption = "Raceway cross-section fill limits: 53% (1 wire), 31% (2 wires), 40% (3+ wires), and 60% for nipples ≤ 24 in.",
            visualCallouts = listOf(
                "1 wire = 53% | 2 wires = 31% | 3+ wires = 40%",
                "Nipple ≤ 24 in. = 60% fill AND zero ampacity derating!",
                "EGC counts in conduit fill (physical area), NOT ampacity"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Conduit Fill → Chapter 9 Table 1 / Annex C",
            examTip = "Same wire size & type? Go straight to Annex C (Table C.1 for EMT, Table C.10 for Sch 40 PVC) in 10 seconds. Mixed wire sizes? Use Chapter 9 Table 5 (wire area) ÷ Table 4 (40% conduit area)!",
            scenario = "What is the minimum trade size EMT conduit required to house four 3 AWG copper THHN conductors and one 8 AWG copper THHN equipment ground?",
            calculationSteps = listOf(
                "Step 1: Mixed wire sizes → use Chapter 9 Table 5 (THHN area).",
                "Step 2: 3 AWG THHN = 0.0973 sq. in. × 4 = 0.3892 sq. in.",
                "Step 3: 8 AWG THHN = 0.0366 sq. in. × 1 = 0.0366 sq. in.",
                "Step 4: Total conductor area = 0.3892 + 0.0366 = 0.4258 sq. in.",
                "Step 5: Open Ch. 9 Table 4 (EMT, 40% col): 1\" EMT = 0.346 (too small); 1¼\" EMT = 0.598 sq. in. (fits!)."
            ),
            finalAnswer = "1¼-inch trade size EMT conduit."
        )
    ),
    NecArticle(
        id = "nec_430",
        articleNumber = "Article 430",
        title = "Motor Circuits, FLC, Overloads & Short-Circuit OCPD",
        chapter = "Chapter 4 — Equipment for General Use",
        category = NecCategory.MOTORS_EQUIPMENT,
        necEditionTag = "2023 NEC",
        summary = "Governs the four distinct sizing rules for electric motors: using NEC Table FLC (NOT nameplate) for conductors and breakers, while using motor NAMEPLATE FLA strictly for running overload protection.",
        keyRequirements = listOf(
            "FLC vs. Nameplate Rule (430.6(A)): ALWAYS use NEC Tables (430.248 1Ø / 430.250 3Ø) to size conductors, disconnects, and short-circuit OCPD. Use motor NAMEPLATE FLA ONLY for separate overload relays!",
            "Branch-Circuit Conductors (430.22): Single motor = 125% of Table FLC. Multi-motor feeder (430.24) = 125% of largest motor FLC + 100% of all other motors.",
            "Overload Protection (430.32): Motor with Service Factor (SF) ≥ 1.15 or Temp Rise ≤ 40°C = 125% of Nameplate FLA; all other motors = 115% of Nameplate FLA.",
            "Branch-Circuit Short-Circuit & Ground-Fault OCPD (Table 430.52): Inverse-Time Breaker = 250% of Table FLC; Dual-Element Time-Delay Fuse = 175% of Table FLC (next standard size UP allowed per 430.52(C)(1)!)."
        ),
        quickTableTitle = "Article 430 Motor Sizing Four-Part Map",
        quickTableRows = listOf(
            "1. Conductors (430.22)" to "125% × Table FLC (430.248 / 430.250)",
            "2. Overloads (430.32)" to "125% (SF≥1.15) or 115% × Nameplate FLA",
            "3. Inverse-Time Breaker (430.52)" to "250% × Table FLC (next size up OK)",
            "4. Dual-Element Fuse (430.52)" to "175% × Table FLC (next size up OK)",
            "Disconnect Rating (430.110)" to "≥ 115% × Table FLC (in sight ≤ 50 ft)"
        ),
        mikeHoltInsight = MikeHoltInsight(
            whyItMatters = "A 3-phase motor draws 600% locked-rotor inrush current for 1–3 seconds at startup! That's why Article 430 splits protection in two: the panel breaker is deliberately oversized (up to 250% FLC!) ONLY to clear short circuits/ground faults while letting the motor start, while dedicated thermal overloads at the motor starter protect the wire and motor windings against sustained overcurrent (115%–125% FLA)!",
            commonMisconception = "Panicking when a 12 AWG wire is protected by a 40A breaker on a motor circuit! That is 100% CODE COMPLIANT under NEC 240.4(G) and Article 430 because the thermal overload relay protects the 12 AWG wire from overloads, and the 40A breaker handles instantaneous short circuits.",
            diagramType = DiagramType.MOTOR_CIRCUIT_430,
            diagramCaption = "Article 430 four-stage motor circuit: 250% OCPD → 125% Conductors → Disconnect (115%) → 115%/125% Nameplate Overloads.",
            visualCallouts = listOf(
                "Table FLC (430.250): Sizes Breaker (250%), Wire (125%), Disconnect (115%)",
                "Nameplate FLA: Sizes ONLY the Overload Relay (115% or 125%)",
                "In-Sight Rule: Visible AND within 50 ft of motor/controller"
            )
        ),
        tomHenryExample = TomHenryExample(
            keywordIndexPath = "Keyword Index → Motors → Branch-Circuit Conductors (430.22) / Table 430.52 / Table 430.250",
            examTip = "Circle 'Nameplate' vs 'HP/Voltage' in every motor question. If they ask for Overload → Nameplate FLA! Anything else (Wire, Breaker, Fuse, Disconnect) → NEC Table FLC!",
            scenario = "A 15 HP, 460V, 3-phase induction motor (Design B, SF 1.15, nameplate FLA 19.5A) uses 75°C copper THWN conductors and an inverse-time circuit breaker. Find (a) min conductor ampacity, (b) max standard inverse-time breaker, and (c) max overload setting.",
            calculationSteps = listOf(
                "Step 1: Open Table 430.250 (3Ø motors): 15 HP at 460V → Table FLC = 21A (ignore 19.5A nameplate for wire & breaker!).",
                "Step 2: Conductors (430.22) = 21A × 1.25 = 26.25A → 10 AWG Cu THWN (35A at 75°C).",
                "Step 3: Inverse-Time Breaker (Table 430.52) = 21A × 2.50 = 52.5A → Next standard size UP (240.6(A)) = 60A breaker.",
                "Step 4: Overloads (430.32) — NOW use Nameplate FLA (19.5A) × 1.25 (since SF = 1.15) = 24.375A."
            ),
            finalAnswer = "Wire: 10 AWG Cu (26.25A min) | Breaker: 60A max | Overload: 24.4A max."
        )
    )
)

object NecArticleDatabase {
    val allArticles: List<NecArticle> = necArticlesPart1 + necArticlesPart2

    fun findById(id: String): NecArticle? = allArticles.firstOrNull { it.id == id }

    fun search(query: String, category: NecCategory?): List<NecArticle> {
        val trimmed = query.trim().lowercase()
        return allArticles.filter { article ->
            val categoryMatch = category == null || article.category == category
            if (!categoryMatch) return@filter false
            if (trimmed.isEmpty()) return@filter true
            article.articleNumber.lowercase().contains(trimmed) ||
                article.title.lowercase().contains(trimmed) ||
                article.summary.lowercase().contains(trimmed) ||
                article.category.displayName.lowercase().contains(trimmed) ||
                article.keyRequirements.any { it.lowercase().contains(trimmed) } ||
                article.tomHenryExample.keywordIndexPath.lowercase().contains(trimmed)
        }
    }
}
