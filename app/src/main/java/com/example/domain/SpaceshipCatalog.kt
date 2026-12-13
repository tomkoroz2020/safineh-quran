package com.example.domain

import com.example.core.model.ShipUpgradeItem
import com.example.core.model.UpgradeCategory

object SpaceshipCatalog {
    val allItems: List<ShipUpgradeItem> = listOf(
        // Body Colors
        ShipUpgradeItem("body_gold", UpgradeCategory.BODY_COLOR, "بدنه طلایی خورشید", "رنگ درخشان و گرم طلایی", 0, 0xFFFFB703, true),
        ShipUpgradeItem("body_teal", UpgradeCategory.BODY_COLOR, "بدنه فیروزه‌ای نور", "فیروزه‌ای آرام و فضایی", 40, 0xFF00B4D8),
        ShipUpgradeItem("body_emerald", UpgradeCategory.BODY_COLOR, "بدنه زمرد بهشتی", "سبز زمردی شاد و روشن", 60, 0xFF10B981),
        ShipUpgradeItem("body_indigo", UpgradeCategory.BODY_COLOR, "بدنه نیلی کهکشانی", "آبی سلطنتی اعماق فضا", 80, 0xFF4361EE),
        ShipUpgradeItem("body_rose", UpgradeCategory.BODY_COLOR, "بدنه گلبهی شفق", "رنگ لطیف و زیبا", 80, 0xFFE56B9F),

        // Wings
        ShipUpgradeItem("wing_standard", UpgradeCategory.WINGS, "بال‌های کلاسیک", "بال‌های متعادل کاوشگر", 0, 0xFF4CC9F0, true),
        ShipUpgradeItem("wing_crescent", UpgradeCategory.WINGS, "بال‌های هلالی", "الهام‌گرفته از هلال ماه", 70, 0xFFFFD166),
        ShipUpgradeItem("wing_phoenix", UpgradeCategory.WINGS, "بال‌های شهاب‌پرواز", "بال‌های کشیده سریع", 110, 0xFF06D6A0),

        // Engines
        ShipUpgradeItem("engine_plasma", UpgradeCategory.ENGINES, "موتور آبی پلاسما", "شعله ملایم آبی", 0, 0xFF4CC9F0, true),
        ShipUpgradeItem("engine_star", UpgradeCategory.ENGINES, "موتور ستاره‌افشان", "شعله طلایی پرستاره", 75, 0xFFFF9F1C),
        ShipUpgradeItem("engine_rainbow", UpgradeCategory.ENGINES, "موتور نور هفت‌رنگ", "درخشش رنگارنگ کیهانی", 130, 0xFF9D4EDD),

        // Lights
        ShipUpgradeItem("light_star", UpgradeCategory.LIGHTS, "چراغ‌های ستاره‌ای", "نور گرم و دلنشین", 0, 0xFFFFD166, true),
        ShipUpgradeItem("light_aurora", UpgradeCategory.LIGHTS, "نور شفق قطبی", "حلقه‌های نور فیروزه‌ای", 55, 0xFF00F5D4),
        ShipUpgradeItem("light_lantern", UpgradeCategory.LIGHTS, "فانوس کیهانی", "چراغ‌های طرح فانوس", 95, 0xFFFCBF49),

        // Interior Decor
        ShipUpgradeItem("decor_crescent", UpgradeCategory.INTERIOR, "کابین هلال نور", "طراحی ساده و دنج", 0, 0xFF90E0EF, true),
        ShipUpgradeItem("decor_garden", UpgradeCategory.INTERIOR, "گلخانه فضایی", "پر از گلدان‌های سبز", 65, 0xFF34D399),
        ShipUpgradeItem("decor_library", UpgradeCategory.INTERIOR, "کتابخانه قرآن", "قفسه نورانی تلاوت", 100, 0xFFFBBF24),

        // Robot Skins
        ShipUpgradeItem("robot_classic", UpgradeCategory.ROBOT_SKIN, "همراه فضایی کلاسیک", "ربات سفید و آبی مهربان", 0, 0xFF4CC9F0, true),
        ShipUpgradeItem("robot_gold", UpgradeCategory.ROBOT_SKIN, "همراه فضایی طلایی", "ربات با روکش طلایی", 90, 0xFFFFB703),
        ShipUpgradeItem("robot_emerald", UpgradeCategory.ROBOT_SKIN, "همراه فضایی زمردی", "ربات دوست‌داشتنی سبز", 90, 0xFF10B981),

        // Flags
        ShipUpgradeItem("flag_noor", UpgradeCategory.FLAG, "پرچم سفینه نور", "نشان رسمی سفینه", 0, 0xFF00B4D8, true),
        ShipUpgradeItem("flag_crescent", UpgradeCategory.FLAG, "پرچم هلال و ستاره", "پرچم درخشان امید", 50, 0xFFFFD166),
        ShipUpgradeItem("flag_kowsar", UpgradeCategory.FLAG, "پرچم گلستان", "پرچم سبز بهاری", 70, 0xFF06D6A0),

        // Badges
        ShipUpgradeItem("badge_explorer", UpgradeCategory.BADGE, "نشان کاوشگر", "مدال آغاز سفر قرآنی", 0, 0xFF4CC9F0, true),
        ShipUpgradeItem("badge_hafez", UpgradeCategory.BADGE, "نشان ستاره حافظ", "مدال قهرمانان تلاوت", 120, 0xFFFFD166),
        ShipUpgradeItem("badge_captain", UpgradeCategory.BADGE, "نشان کاپیتان کهکشان", "مدال پیشگامان سفینه", 150, 0xFF06D6A0)
    )

    fun findById(id: String): ShipUpgradeItem? = allItems.find { it.id == id }
}
