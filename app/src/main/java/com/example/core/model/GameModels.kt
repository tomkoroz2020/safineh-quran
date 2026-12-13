package com.example.core.model

enum class GameCategory(val labelFa: String) {
    MEMORIZATION("بازی‌های حفظ قرآن"),
    RECREATIONAL("بازی‌های تفریحی و امتیازی")
}

enum class GameGroup(val labelFa: String) {
    ADVENTURE("ماجراجویی و اکتشافی"),
    PUZZLE("فکری و معمایی"),
    BUILDING("ساخت‌وساز"),
    SPEED_SKILL("سرعت و مهارت"),
    CREATIVE("خلاقانه و سرگرمی")
}

enum class GameMechanic {
    UNDERWATER_TREASURE,
    SMART_FISHING,
    ISLAND_DISCOVERY,
    ALIEN_RESCUE,
    SPACE_CAVE_NAV,
    UNKNOWN_PLANET_EXPLORE,
    SPACE_MAZE,
    QURAN_JIGSAW,
    CONNECT_PIECES,
    SORT_ITEMS,
    SPOT_DIFFERENCES,
    VISUAL_MEMORY,
    CODE_DECODER,
    LOGIC_PUZZLE,
    BUILD_SPACE_BRIDGE,
    BUILD_ISLAND,
    REPAIR_SPACESHIP,
    BUILD_SPACE_BASE,
    PLANET_GARDEN,
    BUILD_OBSTACLE_PATH,
    SPACESHIP_RACE,
    DODGE_OBSTACLES,
    COLLECT_STARS,
    PRECISION_THROW,
    GUIDE_ROBOT,
    PRECISION_LANDING,
    COLORING_STUDIO,
    DECORATE_SHIP,
    HIDDEN_OBJECTS,
    MOSAIC_BUILDER
}

data class GameDefinition(
    val id: String,
    val titleFa: String,
    val descriptionFa: String,
    val category: GameCategory,
    val group: GameGroup,
    val mechanic: GameMechanic,
    val minAge: Int,
    val rewardPerStage: Int,
    val completionBonus: Int,
    val defaultActiveMemorization: Boolean = false
)

data class SurahStageSpec(
    val surahNumber: Int,
    val ayahNumber: Int,
    val biomeLabelFa: String,
    val collectibleLabelFa: String,
    val obstacleLabelFa: String,
    val missionGoalFa: String,
    val primaryHex: Long,
    val accentHex: Long,
    val seed: Int
)
