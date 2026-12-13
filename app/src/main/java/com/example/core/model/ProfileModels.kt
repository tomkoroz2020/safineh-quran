package com.example.core.model

import com.squareup.moshi.JsonClass

enum class Gender(val labelFa: String) {
    GIRL("دختر"),
    BOY("پسر")
}

enum class AppThemeStyle(
    val id: String,
    val labelFa: String,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val spaceDeepHex: Long
) {
    COSMIC_TEAL("cosmic_teal", "فیروزه‌ای فضایی", 0xFF00B4D8, 0xFF4CC9F0, 0xFFFFD166, 0xFF0B132B),
    ROSE_AURORA("rose_aurora", "شفق گلبهی", 0xFFE56B9F, 0xFF9D4EDD, 0xFFFFD166, 0xFF1A1033),
    ROYAL_INDIGO("royal_indigo", "نیلی کهکشانی", 0xFF4361EE, 0xFF3A86FF, 0xFF06D6A0, 0xFF0E1A40),
    SUNSET_GOLD("sunset_gold", "طلایی خورشیدی", 0xFFF77F00, 0xFFFCBF49, 0xFF2EC4B6, 0xFF1B1931),
    EMERALD_GARDEN("emerald_garden", "زمردی بهشتی", 0xFF10B981, 0xFF34D399, 0xFFFBBF24, 0xFF082026)
}

enum class DifficultyLevel(val labelFa: String, val ageRangeFa: String) {
    AGE_3_5("سطح ۱ (آسان)", "۳ تا ۵ سال"),
    AGE_6_9("سطح ۲ (متوسط)", "۶ تا ۹ سال"),
    AGE_10_14("سطح ۳ (پیشرفته)", "۱۰ تا ۱۴ سال")
}

@JsonClass(generateAdapter = true)
data class SpaceshipConfig(
    val bodyColorId: String = "body_gold",
    val wingStyleId: String = "wing_standard",
    val engineStyleId: String = "engine_plasma",
    val lightStyleId: String = "light_star",
    val interiorDecorId: String = "decor_crescent",
    val robotSkinId: String = "robot_classic",
    val flagStyleId: String = "flag_noor",
    val badgeStyleId: String = "badge_explorer"
)

enum class UpgradeCategory(val labelFa: String) {
    BODY_COLOR("رنگ بدنه سفینه"),
    WINGS("بال‌های سفینه"),
    ENGINES("موتورهای فضایی"),
    LIGHTS("چراغ‌ها و نورهای فضایی"),
    INTERIOR("تزئینات داخلی"),
    ROBOT_SKIN("ظاهر همراه فضایی"),
    FLAG("پرچم اختصاصی"),
    BADGE("نشان و نماد")
}

data class ShipUpgradeItem(
    val id: String,
    val category: UpgradeCategory,
    val titleFa: String,
    val descriptionFa: String,
    val costPoints: Int,
    val colorHex: Long,
    val isDefaultUnlocked: Boolean = false
)

@JsonClass(generateAdapter = true)
data class ChildProfile(
    val id: Long,
    val name: String,
    val gender: Gender,
    val themeStyle: AppThemeStyle,
    val difficultyLevel: DifficultyLevel,
    val points: Int,
    val spaceshipConfig: SpaceshipConfig,
    val totalUsageSeconds: Long,
    val createdAtMs: Long
)
