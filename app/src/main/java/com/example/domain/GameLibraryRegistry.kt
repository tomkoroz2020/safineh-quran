package com.example.domain

import com.example.core.model.GameCategory
import com.example.core.model.GameDefinition
import com.example.core.model.GameGroup
import com.example.core.model.GameMechanic
import com.example.core.model.Surah
import com.example.core.model.SurahStageSpec

object GameLibraryRegistry {

    val allGames: List<GameDefinition> = listOf(
        // ۱ تا ۶: بازی‌های ماجراجویی و اکتشافی
        GameDefinition(
            id = "underwater_treasure",
            titleFa = "گنج‌یابی زیر آب",
            descriptionFa = "در اعماق آب‌های نورانی سیاره به دنبال گنج‌ها و صدف‌های آیه بگرد.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.ADVENTURE,
            mechanic = GameMechanic.UNDERWATER_TREASURE,
            minAge = 3,
            rewardPerStage = 12,
            completionBonus = 30,
            defaultActiveMemorization = true
        ),
        GameDefinition(
            id = "smart_fishing",
            titleFa = "ماهیگیری هوشمند",
            descriptionFa = "ماهی یا گوهر درست را مطابق راهنمای مرحله با تور فضایی صید کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.ADVENTURE,
            mechanic = GameMechanic.SMART_FISHING,
            minAge = 3,
            rewardPerStage = 12,
            completionBonus = 30,
            defaultActiveMemorization = true
        ),
        GameDefinition(
            id = "island_discovery",
            titleFa = "کشف جزیره",
            descriptionFa = "قسمت‌های ناشناخته جزیره سیاره را با پیداکردن نشانه‌ها روشن کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.ADVENTURE,
            mechanic = GameMechanic.ISLAND_DISCOVERY,
            minAge = 4,
            rewardPerStage = 14,
            completionBonus = 35
        ),
        GameDefinition(
            id = "alien_rescue",
            titleFa = "نجات موجودات فضایی",
            descriptionFa = "با بازکردن قفل‌های منطقی، مسیر دوستان مهربان فضایی را باز کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.ADVENTURE,
            mechanic = GameMechanic.ALIEN_RESCUE,
            minAge = 4,
            rewardPerStage = 14,
            completionBonus = 35
        ),
        GameDefinition(
            id = "space_cave",
            titleFa = "سفر در غارهای فضایی",
            descriptionFa = "از میان بلورهای درخشان غار عبور کن و مسیر درست را پیدا کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.ADVENTURE,
            mechanic = GameMechanic.SPACE_CAVE_NAV,
            minAge = 5,
            rewardPerStage = 10,
            completionBonus = 20
        ),
        GameDefinition(
            id = "unknown_planet",
            titleFa = "کاوش در سیاره ناشناخته",
            descriptionFa = "اشیای مخفی و سرنخ‌های نورانی سطح سیاره را کشف کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.ADVENTURE,
            mechanic = GameMechanic.UNKNOWN_PLANET_EXPLORE,
            minAge = 4,
            rewardPerStage = 10,
            completionBonus = 20
        ),

        // ۷ تا ۱۴: بازی‌های فکری و معمایی
        GameDefinition(
            id = "space_maze",
            titleFa = "هزارتوی فضایی",
            descriptionFa = "در هزارتوی کیهانی مسیر درست را از بین موانع تا ستاره مقصد پیدا کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.PUZZLE,
            mechanic = GameMechanic.SPACE_MAZE,
            minAge = 4,
            rewardPerStage = 15,
            completionBonus = 35,
            defaultActiveMemorization = true
        ),
        GameDefinition(
            id = "quran_jigsaw",
            titleFa = "جورچین قرآنی",
            descriptionFa = "قطعات زیبای تابلوی سیاره را سر جای درست بچین تا تصویر کامل شود.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.PUZZLE,
            mechanic = GameMechanic.QURAN_JIGSAW,
            minAge = 3,
            rewardPerStage = 15,
            completionBonus = 35,
            defaultActiveMemorization = true
        ),
        GameDefinition(
            id = "connect_pieces",
            titleFa = "اتصال قطعات",
            descriptionFa = "ارتباط درست بین قطعات هم‌شکل و هم‌رنگ سیاره را وصل کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.PUZZLE,
            mechanic = GameMechanic.CONNECT_PIECES,
            minAge = 4,
            rewardPerStage = 14,
            completionBonus = 30
        ),
        GameDefinition(
            id = "sort_items",
            titleFa = "مرتب‌سازی هوشمند",
            descriptionFa = "ستاره‌ها و اشیای فضایی را به ترتیب صحیح شماره‌گذاری و مرتب کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.PUZZLE,
            mechanic = GameMechanic.SORT_ITEMS,
            minAge = 4,
            rewardPerStage = 14,
            completionBonus = 30
        ),
        GameDefinition(
            id = "spot_differences",
            titleFa = "پیدا کردن تفاوت‌ها",
            descriptionFa = "دو صفحه سیاره را مقایسه کن و تفاوت‌های پنهان را پیدا کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.PUZZLE,
            mechanic = GameMechanic.SPOT_DIFFERENCES,
            minAge = 5,
            rewardPerStage = 12,
            completionBonus = 25
        ),
        GameDefinition(
            id = "visual_memory",
            titleFa = "حافظه تصویری",
            descriptionFa = "جای کارت‌های فضایی را به خاطر بسپار و جفت‌های همسان را پیدا کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.PUZZLE,
            mechanic = GameMechanic.VISUAL_MEMORY,
            minAge = 4,
            rewardPerStage = 14,
            completionBonus = 35
        ),
        GameDefinition(
            id = "code_decoder",
            titleFa = "رمزگشایی فضایی",
            descriptionFa = "با استفاده از سرنخ‌های رنگی و عددی، رمز صندوق نور را باز کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.PUZZLE,
            mechanic = GameMechanic.CODE_DECODER,
            minAge = 6,
            rewardPerStage = 15,
            completionBonus = 30
        ),
        GameDefinition(
            id = "logic_puzzle",
            titleFa = "معمای منطقی",
            descriptionFa = "الگوی دنباله ستاره‌ها را حدس بزن و خانه خالی را کامل کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.PUZZLE,
            mechanic = GameMechanic.LOGIC_PUZZLE,
            minAge = 6,
            rewardPerStage = 15,
            completionBonus = 30
        ),

        // ۱۵ تا ۲۰: بازی‌های ساخت‌وساز
        GameDefinition(
            id = "build_space_bridge",
            titleFa = "ساخت پل فضایی",
            descriptionFa = "قطعات پل نورانی را روی شکاف کهکشانی نصب کن تا ربات عبور کند.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.BUILDING,
            mechanic = GameMechanic.BUILD_SPACE_BRIDGE,
            minAge = 4,
            rewardPerStage = 14,
            completionBonus = 30
        ),
        GameDefinition(
            id = "build_island",
            titleFa = "ساخت جزیره",
            descriptionFa = "درخت، چشمه و فانوس دریایی را روی جزیره جدید سیاره بساز.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.BUILDING,
            mechanic = GameMechanic.BUILD_ISLAND,
            minAge = 3,
            rewardPerStage = 12,
            completionBonus = 25
        ),
        GameDefinition(
            id = "repair_spaceship",
            titleFa = "تعمیر سفینه",
            descriptionFa = "موتور، بال و سپر نوری سفینه نور را به بخش درست وصل کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.BUILDING,
            mechanic = GameMechanic.REPAIR_SPACESHIP,
            minAge = 3,
            rewardPerStage = 14,
            completionBonus = 35,
            defaultActiveMemorization = true
        ),
        GameDefinition(
            id = "build_space_base",
            titleFa = "ساخت پایگاه فضایی",
            descriptionFa = "ماژول‌های رصدخانه، گلخانه و آنتن ارتباطی پایگاه را برپا کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.BUILDING,
            mechanic = GameMechanic.BUILD_SPACE_BASE,
            minAge = 5,
            rewardPerStage = 12,
            completionBonus = 25
        ),
        GameDefinition(
            id = "planet_garden",
            titleFa = "طراحی باغ سیاره‌ای",
            descriptionFa = "بذرهای نورانی بکار و باغ سرسبز سیاره را آبیاری کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.BUILDING,
            mechanic = GameMechanic.PLANET_GARDEN,
            minAge = 3,
            rewardPerStage = 12,
            completionBonus = 25
        ),
        GameDefinition(
            id = "build_obstacle_path",
            titleFa = "ساخت مسیر عبور از موانع",
            descriptionFa = "تخته‌سنگ‌ها و سکوی پرش را بچین تا کاوشگر به هدف برسد.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.BUILDING,
            mechanic = GameMechanic.BUILD_OBSTACLE_PATH,
            minAge = 5,
            rewardPerStage = 12,
            completionBonus = 25
        ),

        // ۲۱ تا ۲۶: بازی‌های سرعت و مهارت
        GameDefinition(
            id = "spaceship_race",
            titleFa = "مسابقه سفینه",
            descriptionFa = "در مدار حلقه‌های نورانی حرکت کن و از شهاب‌های سنگی جاخالی بده.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.SPEED_SKILL,
            mechanic = GameMechanic.SPACESHIP_RACE,
            minAge = 4,
            rewardPerStage = 12,
            completionBonus = 25
        ),
        GameDefinition(
            id = "dodge_obstacles",
            titleFa = "عبور از موانع فضایی",
            descriptionFa = "سفینه را به موقع به چپ و راست ببر تا از دروازه‌های امن رد شوی.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.SPEED_SKILL,
            mechanic = GameMechanic.DODGE_OBSTACLES,
            minAge = 4,
            rewardPerStage = 12,
            completionBonus = 25
        ),
        GameDefinition(
            id = "collect_stars",
            titleFa = "جمع‌آوری ستاره‌ها",
            descriptionFa = "ستاره‌های طلایی در حال سقوط را با سبد نورانی جمع کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.SPEED_SKILL,
            mechanic = GameMechanic.COLLECT_STARS,
            minAge = 3,
            rewardPerStage = 12,
            completionBonus = 30
        ),
        GameDefinition(
            id = "precision_throw",
            titleFa = "پرتاب دقیق اشیا به هدف",
            descriptionFa = "توپ انرژی را دقیقاً به سمت حلقه‌های نورانی سیاره پرتاب کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.SPEED_SKILL,
            mechanic = GameMechanic.PRECISION_THROW,
            minAge = 5,
            rewardPerStage = 12,
            completionBonus = 25
        ),
        GameDefinition(
            id = "guide_robot",
            titleFa = "هدایت ربات در مسیر",
            descriptionFa = "با فلش‌های جهت‌نما همراه فضایی را تا سکوی شارژ هدایت کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.SPEED_SKILL,
            mechanic = GameMechanic.GUIDE_ROBOT,
            minAge = 4,
            rewardPerStage = 14,
            completionBonus = 30
        ),
        GameDefinition(
            id = "precision_landing",
            titleFa = "فرود دقیق سفینه",
            descriptionFa = "سرعت فرود سفینه را کنترل کن تا به نرمی روی سکوی سبز بنشیند.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.SPEED_SKILL,
            mechanic = GameMechanic.PRECISION_LANDING,
            minAge = 5,
            rewardPerStage = 14,
            completionBonus = 30
        ),

        // ۲۷ تا ۳۰: بازی‌های خلاقانه و سرگرمی
        GameDefinition(
            id = "coloring_studio",
            titleFa = "نقاشی و رنگ‌آمیزی",
            descriptionFa = "طرح‌های زیبای فضایی و سیاره‌ها را با رنگ‌های شاد رنگ‌آمیزی کن.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.CREATIVE,
            mechanic = GameMechanic.COLORING_STUDIO,
            minAge = 3,
            rewardPerStage = 10,
            completionBonus = 20
        ),
        GameDefinition(
            id = "decorate_ship",
            titleFa = "طراحی و تزئین سفینه",
            descriptionFa = "برچسب‌های ستاره‌ای و چراغ‌های زیبا روی بدنه سفینه بچسبان.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.CREATIVE,
            mechanic = GameMechanic.DECORATE_SHIP,
            minAge = 3,
            rewardPerStage = 10,
            completionBonus = 20
        ),
        GameDefinition(
            id = "hidden_objects",
            titleFa = "پیدا کردن اشیای مخفی",
            descriptionFa = "اشیای گمشده همراه فضایی را در صحنه شلوغ سیاره پیدا کن.",
            category = GameCategory.MEMORIZATION,
            group = GameGroup.CREATIVE,
            mechanic = GameMechanic.HIDDEN_OBJECTS,
            minAge = 4,
            rewardPerStage = 14,
            completionBonus = 30
        ),
        GameDefinition(
            id = "mosaic_builder",
            titleFa = "ساخت تصویر با قطعات مختلف",
            descriptionFa = "با کاشی‌های هندسی و اسلامی یک نقش زیبای کیهانی بساز.",
            category = GameCategory.RECREATIONAL,
            group = GameGroup.CREATIVE,
            mechanic = GameMechanic.MOSAIC_BUILDER,
            minAge = 4,
            rewardPerStage = 12,
            completionBonus = 25
        )
    )

    val defaultActiveMemorizationIds: Set<String> =
        allGames.filter { it.defaultActiveMemorization }.map { it.id }.toSet()

    val memorizationGames: List<GameDefinition> =
        allGames.filter { it.category == GameCategory.MEMORIZATION }

    val recreationalGames: List<GameDefinition> =
        allGames.filter { it.category == GameCategory.RECREATIONAL }

    fun findById(id: String): GameDefinition? = allGames.find { it.id == id }

    fun buildStageSpec(surah: Surah, ayahNumber: Int, game: GameDefinition): SurahStageSpec {
        val primary = parseColorLong(surah.primaryColorHex, 0xFF00B4D8)
        val accent = parseColorLong(surah.accentColorHex, 0xFFFFD166)
        val seed = surah.number * 97 + ayahNumber * 31 + game.id.hashCode()

        val collectible = when (surah.biomeId) {
            "garden", "forest", "grove", "peaks" -> "برگ نورانی و شکوفه ${surah.persianName}"
            "fountain", "oasis", "sky", "pearl" -> "مروارید آب زلال ${surah.persianName}"
            "solar", "sun", "dawn", "morning" -> "پرتو طلایی ${surah.persianName}"
            "sanctuary", "shield", "fortress", "citadel" -> "نگین آرامش ${surah.persianName}"
            else -> "ستاره نورانی ${surah.persianName}"
        }

        val obstacle = when (surah.biomeId) {
            "nebula", "crystal", "starlight", "towers" -> "ابر سنگی سرگردان"
            "fountain", "oasis", "pearl" -> "جلبک موج‌دار"
            "solar", "sun", "canyon" -> "صخره گرم فضایی"
            else -> "مربع ابری مزاحم"
        }

        val missionGoal = "${game.titleFa} در ${surah.biomeName} - مرحله آیه $ayahNumber از ${surah.ayahCount}"

        return SurahStageSpec(
            surahNumber = surah.number,
            ayahNumber = ayahNumber,
            biomeLabelFa = surah.biomeName,
            collectibleLabelFa = collectible,
            obstacleLabelFa = obstacle,
            missionGoalFa = missionGoal,
            primaryHex = primary,
            accentHex = accent,
            seed = seed
        )
    }

    private fun parseColorLong(hex: String, fallback: Long): Long {
        return try {
            val clean = hex.removePrefix("#")
            if (clean.length == 6) {
                ("FF$clean").toLong(16)
            } else {
                fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}
