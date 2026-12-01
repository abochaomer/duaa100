package com.omerosman.duaa100.ui.components

import androidx.annotation.DrawableRes
import com.omerosman.duaa100.R
import java.time.LocalDate

data class BgSpec(
    val key: String,
    val name: String,
    @param:DrawableRes val full: Int,
    @param:DrawableRes val blur: Int,
    @param:DrawableRes val thumb: Int,
)

object Backgrounds {
    val all = listOf(
        BgSpec("dawn_lake", "بحيرة الفجر", R.drawable.bg_dawn_lake, R.drawable.bg_dawn_lake_blur, R.drawable.thumb_dawn_lake),
        BgSpec("mountain_valley", "وادي الجبال", R.drawable.bg_mountain_valley, R.drawable.bg_mountain_valley_blur, R.drawable.thumb_mountain_valley),
        BgSpec("ocean_twilight", "أفق البحر", R.drawable.bg_ocean_twilight, R.drawable.bg_ocean_twilight_blur, R.drawable.thumb_ocean_twilight),
        BgSpec("starry_night", "ليلة قمرية", R.drawable.bg_starry_night, R.drawable.bg_starry_night_blur, R.drawable.thumb_starry_night),
        BgSpec("desert_sunset", "غروب الصحراء", R.drawable.bg_desert_sunset, R.drawable.bg_desert_sunset_blur, R.drawable.thumb_desert_sunset),
        BgSpec("forest_light", "نور الغابة", R.drawable.bg_forest_light, R.drawable.bg_forest_light_blur, R.drawable.thumb_forest_light),
    )

    /** "auto" = خلفية تتغير كل يوم. أي مفتاح قديم غير موجود يرجع للتلقائي */
    fun resolve(key: String): BgSpec =
        all.firstOrNull { it.key == key }
            ?: all[Math.floorMod(LocalDate.now().toEpochDay(), all.size.toLong()).toInt()]
}
