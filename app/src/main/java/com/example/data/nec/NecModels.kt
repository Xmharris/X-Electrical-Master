package com.example.data.nec

enum class NecCategory(
    val displayName: String,
    val shortLabel: String,
    val chapterRange: String
) {
    GENERAL_SAFETY("Working Space & Safety", "Art. 110", "Ch. 1"),
    BRANCH_CIRCUITS("Branch Circuits & GFCI/AFCI", "Art. 210", "Ch. 2"),
    SERVICES_FEEDERS("Services, Loads & OCPD", "Art. 220–240", "Ch. 2"),
    GROUNDING_BONDING("Grounding & Bonding", "Art. 250", "Ch. 2"),
    WIRING_AMPACITY("Wiring & Ampacity", "Art. 300–310", "Ch. 3"),
    BOX_CONDUIT_FILL("Box & Conduit Fill", "Art. 314 / Ch. 9", "Ch. 3/9"),
    MOTORS_EQUIPMENT("Motors & Equipment", "Art. 430", "Ch. 4")
}

enum class DiagramType(val title: String) {
    WORKING_CLEARANCE("NEC 110.26 Working Clearance Envelope"),
    GFCI_CURRENT_BALANCE("NEC 210.8 GFCI Differential Current Sensing"),
    BRANCH_CIRCUIT_SPACING("NEC 210.52 Dwelling Wall & Countertop Spacing"),
    GROUNDING_BONDING("NEC 250.24 Service Bonding vs. Subpanel Isolation"),
    GROUNDING_ELECTRODE("NEC 250.52 Grounding Electrode System & 6-ft Rule"),
    AMPACITY_DERATING("NEC 310.15 / 110.14(C) Terminal & Bundling Derating"),
    BOX_FILL_VOLUME("NEC 314.16(B) Box Fill Allowance Breakdown"),
    MOTOR_CIRCUIT_430("NEC Art. 430 Four-Part Motor Circuit Sizing")
}

data class MikeHoltInsight(
    val whyItMatters: String,
    val commonMisconception: String,
    val diagramType: DiagramType,
    val diagramCaption: String,
    val visualCallouts: List<String>
)

data class TomHenryExample(
    val keywordIndexPath: String,
    val examTip: String,
    val scenario: String,
    val calculationSteps: List<String>,
    val finalAnswer: String
)

data class NecArticle(
    val id: String,
    val articleNumber: String,
    val title: String,
    val chapter: String,
    val category: NecCategory,
    val necEditionTag: String,
    val summary: String,
    val keyRequirements: List<String>,
    val quickTableTitle: String,
    val quickTableRows: List<Pair<String, String>>,
    val mikeHoltInsight: MikeHoltInsight,
    val tomHenryExample: TomHenryExample
)

data class NecQuizQuestion(
    val id: String,
    val category: NecCategory,
    val articleRef: String,
    val difficulty: String,
    val questionText: String,
    val options: List<String>,
    val correctIndex: Int,
    val mikeHoltWhy: String,
    val tomHenryLookup: String,
    val diagramType: DiagramType? = null
)

data class NecFlashcard(
    val id: String,
    val articleRef: String,
    val category: NecCategory,
    val frontPrompt: String,
    val frontHint: String,
    val backAnswer: String,
    val mikeHoltTakeaway: String,
    val tomHenryKeyword: String
)
