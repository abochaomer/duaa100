package com.omerosman.duaa100.data

data class Section(
    val id: Int,
    val title: String,
    val short: String,
    val key: String,
)

data class Dua(
    val id: Int,
    val section: Int,
    val text: String,
    val note: String,
    val ref: String,
) {
    /** يحتوي على آية قرآنية */
    val hasQuran: Boolean get() = text.contains('﴿')

    /** الأدعية من ١ إلى ١٠٠ مرقمة في الكتاب، والتوسلات بدون رقم */
    val isNumbered: Boolean get() = id <= 100

    /** نص مُهيأ للبحث: بلا تشكيل وبحروف موحدة */
    val searchKey: String by lazy { Arabic.normalize(text + " " + note) }
}

data class Book(
    val title: String,
    val author: String,
    val publisher: String,
    val intro: String,
    val closing: String,
    val sections: List<Section>,
    val duas: List<Dua>,
) {
    private val byId = duas.associateBy { it.id }
    private val bySection = duas.groupBy { it.section }

    fun dua(id: Int): Dua? = byId[id]
    fun section(id: Int): Section? = sections.firstOrNull { it.id == id }
    fun duasOf(sectionId: Int): List<Dua> = bySection[sectionId].orEmpty()

    /** دعاء اليوم: يتغير كل يوم بالترتيب */
    fun duaOfDay(epochDay: Long): Dua = duas[Math.floorMod(epochDay, duas.size.toLong()).toInt()]
}
