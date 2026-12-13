package com.example.domain

import kotlin.random.Random

object CompanionMessages {

    fun homeGreeting(childName: String): String {
        val options = listOf(
            "$childName جان، سفینه نور آماده سفر به سیاره‌های قرآن است!",
            "چه روز زیبایی برای کشف یک سیاره جدید قرآنی است!",
            "من همراه فضایی تو هستم! با هم بازی می‌کنیم و آیات زیبا را یاد می‌گیریم.",
            "هر سیاره‌ای که دوست داری انتخاب کن، همه مسیرها باز هستند!"
        )
        return options[Random.nextInt(options.size)]
    }

    fun stageSuccess(childName: String, useName: Boolean = Random.nextBoolean()): String {
        return if (useName) {
            listOf(
                "آفرین قهرمان! $childName جان، عالی پیش میری!",
                "فوق‌العاده بود $childName جان! یک ستاره روشن گرفتی!",
                "$childName جان! تو یک قدم دیگه به گنجینه قرآن نزدیک‌تر شدی!"
            ).random()
        } else {
            listOf(
                "مأموریت با موفقیت انجام شد!",
                "فوق‌العاده بود قهرمان! بهت افتخار می‌کنم!",
                "تو امروز خیلی قشنگ تلاش کردی، آفرین!"
            ).random()
        }
    }

    fun surahCompleted(childName: String, surahPersianName: String): String {
        val options = listOf(
            "آفرین $childName جان! مأموریت‌های سوره $surahPersianName در گنجینه ثبت شد!",
            "$childName جان! تو سیاره سوره $surahPersianName را با موفقیت کشف و کامل کردی!",
            "فوق‌العاده بود قهرمان! نور سوره $surahPersianName به سفینه اضافه شد!"
        )
        return options.random()
    }

    fun gentleRetry(childName: String): String {
        val options = listOf(
            "اشکالی نداره قهرمان! دوباره امتحان کن، من بهت ایمان دارم!",
            "$childName جان! هر تلاشی تو را باهوش‌تر می‌کنه، یک بار دیگه امتحان کنیم!",
            "نزدیک بود! نفس عمیق بکش و دوباره تلاش کن قهرمان!"
        )
        return options.random()
    }
}
