package com.example.story

/**
 * Physical objects collected during the post-contact journey (club & lighthouse beach).
 * Preserved across scenes and persisted offline alongside collected clues.
 */
enum class CollectedItem(
    val id: String,
    val arabicName: String,
    val descriptionArabic: String
) {
    GHAITH_PHONE(
        id = "item_ghaith_phone",
        arabicName = "هاتف غيث",
        descriptionArabic = "هاتف غيث المتروك داخل مقر نادي المنارة"
    ),
    FLASHLIGHT(
        id = "item_flashlight",
        arabicName = "مصباح يدوي",
        descriptionArabic = "مصباح يدوي من قارب غيث"
    ),
    COAT(
        id = "item_coat",
        arabicName = "معطف",
        descriptionArabic = "معطف متروك داخل القارب"
    ),
    RING(
        id = "item_ring",
        arabicName = "خاتم",
        descriptionArabic = "خاتم أهدته بشرى لغيث"
    );

    companion object {
        fun fromId(id: String): CollectedItem? = entries.firstOrNull { it.id == id }

        val boatItems: List<CollectedItem> = listOf(FLASHLIGHT, COAT, RING)
    }
}

enum class DestinationChoice(
    val id: String,
    val arabicLabel: String
) {
    UNIVERSITY("university", "الجامعة"),
    EL_MANARAH_CLUB("club", "مقر نادي المنارة"),
    ARZEW_LIGHTHOUSE("lighthouse", "منارة أرزيو")
}

enum class DestinationRouteStep {
    CHOOSE_DESTINATION,
    UNIVERSITY_BUS_TRAVELLING,
    UNIVERSITY_BUS_BROKEN,
    CLUB_INTERIOR_DISCOVERY,
    CLUB_PHONE_PASSWORD,
    CLUB_PHONE_MESSAGES,
    LIGHTHOUSE_BEACH_BOAT,
    LIGHTHOUSE_ENTRANCE,
    LIGHTHOUSE_NO_RETURN,
    LIGHTHOUSE_INSIDE
}

enum class OldManEncounterStep {
    INITIAL_QUESTION,
    WAEL_RESPONSE,
    WHO_ARE_YOU_RESPONSE,
    GHAITH_LAUGH_AND_ASK,
    GHAITH_NO_CONSEQUENCE,
    GHAITH_YES_WARNING,
    GHAITH_FOLLOW_ME,
    FINAL_WALK_AND_BLACKOUT
}
