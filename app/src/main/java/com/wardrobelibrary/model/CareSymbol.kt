package com.wardrobelibrary.model

/** The sections of the care symbol picker, in the order they appear on a care label. */
enum class CareGroup(val label: String) {
    WASH("Wash"),
    BLEACH("Bleach"),
    DRY("Dry"),
    IRON("Iron"),
    PROFESSIONAL("Professional care"),
}

/**
 * Symbols in the same slot exclude each other: a label shows at most one of them (you can't both
 * "machine wash cold" and "do not wash"). A group can hold more than one slot: under Dry, a label can say
 * both "tumble dry low" and "dry flat"; under Professional care, both a dry-cleaning and a wet-cleaning symbol.
 */
enum class CareSlot(val group: CareGroup) {
    WASH(CareGroup.WASH),
    BLEACH(CareGroup.BLEACH),
    TUMBLE_DRY(CareGroup.DRY),
    NATURAL_DRY(CareGroup.DRY),
    IRON(CareGroup.IRON),
    STEAM(CareGroup.IRON),
    DRY_CLEAN(CareGroup.PROFESSIONAL),
    WET_CLEAN(CareGroup.PROFESSIONAL),
}

/**
 * Laundry care symbols (ASTM D5489 / ISO 3758 style), each with the words TalkBack reads out.
 *
 * NEVER CHANGE an existing [code]: codes are saved in the database for every item, and the phase 3 scan model
 * will output them. The enum names and the order of entries may change (order only affects display);
 * the codes may not. To add a symbol, add a new entry with a new code. Guarded by `CareSymbolTest`.
 */
enum class CareSymbol(val code: String, val slot: CareSlot, val label: String) {
    // Wash. Dots in the tub: 1 = 30 °C, 2 = 40 °C, 3 = 50 °C, 4 = 60 °C, 5 = 70 °C, 6 = 95 °C.
    // One bar under the tub: permanent press cycle. Two bars: gentle (delicate) cycle.
    WASH_30("wash_30", CareSlot.WASH, "Machine wash cold, 30 °C"),
    WASH_30_PERMANENT_PRESS("wash_30_permanent_press", CareSlot.WASH, "Machine wash cold, 30 °C, permanent press cycle"),
    WASH_30_GENTLE("wash_30_gentle", CareSlot.WASH, "Machine wash cold, 30 °C, gentle cycle"),
    WASH_40("wash_40", CareSlot.WASH, "Machine wash warm, 40 °C"),
    WASH_40_PERMANENT_PRESS("wash_40_permanent_press", CareSlot.WASH, "Machine wash warm, 40 °C, permanent press cycle"),
    WASH_40_GENTLE("wash_40_gentle", CareSlot.WASH, "Machine wash warm, 40 °C, gentle cycle"),
    WASH_50("wash_50", CareSlot.WASH, "Machine wash hot, 50 °C"),
    WASH_50_PERMANENT_PRESS("wash_50_permanent_press", CareSlot.WASH, "Machine wash hot, 50 °C, permanent press cycle"),
    WASH_60("wash_60", CareSlot.WASH, "Machine wash hot, 60 °C"),
    WASH_60_PERMANENT_PRESS("wash_60_permanent_press", CareSlot.WASH, "Machine wash hot, 60 °C, permanent press cycle"),
    WASH_70("wash_70", CareSlot.WASH, "Machine wash very hot, 70 °C"),
    WASH_95("wash_95", CareSlot.WASH, "Machine wash very hot, 95 °C"),
    WASH_HAND("wash_hand", CareSlot.WASH, "Hand wash"),
    DO_NOT_WASH("wash_no", CareSlot.WASH, "Do not wash"),

    // Bleach
    BLEACH_ANY("bleach_any", CareSlot.BLEACH, "Any bleach when needed"),
    BLEACH_NON_CHLORINE("bleach_non_chlorine", CareSlot.BLEACH, "Only non-chlorine bleach when needed"),
    DO_NOT_BLEACH("bleach_no", CareSlot.BLEACH, "Do not bleach"),

    // Tumble dry. Dots in the circle: 1 = low, 2 = medium, 3 = high heat. A filled circle: no heat.
    TUMBLE_DRY_NORMAL("tumble_normal", CareSlot.TUMBLE_DRY, "Tumble dry, normal"),
    TUMBLE_DRY_LOW("tumble_low", CareSlot.TUMBLE_DRY, "Tumble dry, low heat"),
    TUMBLE_DRY_MEDIUM("tumble_medium", CareSlot.TUMBLE_DRY, "Tumble dry, medium heat"),
    TUMBLE_DRY_HIGH("tumble_high", CareSlot.TUMBLE_DRY, "Tumble dry, high heat"),
    TUMBLE_DRY_NO_HEAT("tumble_no_heat", CareSlot.TUMBLE_DRY, "Tumble dry, no heat"),
    DO_NOT_TUMBLE_DRY("tumble_no", CareSlot.TUMBLE_DRY, "Do not tumble dry"),

    // Natural drying
    LINE_DRY("dry_line", CareSlot.NATURAL_DRY, "Line dry"),
    DRIP_DRY("dry_drip", CareSlot.NATURAL_DRY, "Drip dry"),
    DRY_FLAT("dry_flat", CareSlot.NATURAL_DRY, "Dry flat"),
    DRY_IN_SHADE("dry_shade", CareSlot.NATURAL_DRY, "Dry in shade"),

    // Iron. Dots: 1 = low (110 °C), 2 = medium (150 °C), 3 = high (200 °C).
    IRON_ANY("iron_any", CareSlot.IRON, "Iron, any temperature"),
    IRON_LOW("iron_low", CareSlot.IRON, "Iron low, up to 110 °C"),
    IRON_MEDIUM("iron_medium", CareSlot.IRON, "Iron medium, up to 150 °C"),
    IRON_HIGH("iron_high", CareSlot.IRON, "Iron high, up to 200 °C"),
    DO_NOT_IRON("iron_no", CareSlot.IRON, "Do not iron"),
    DO_NOT_STEAM("steam_no", CareSlot.STEAM, "Do not steam"),

    // Professional care
    DRY_CLEAN("dryclean_any", CareSlot.DRY_CLEAN, "Dry clean"),
    DRY_CLEAN_P("dryclean_p", CareSlot.DRY_CLEAN, "Dry clean, any solvent except trichloroethylene"),
    DRY_CLEAN_F("dryclean_f", CareSlot.DRY_CLEAN, "Dry clean, petroleum solvent only"),
    DO_NOT_DRY_CLEAN("dryclean_no", CareSlot.DRY_CLEAN, "Do not dry clean"),
    WET_CLEAN("wetclean", CareSlot.WET_CLEAN, "Professional wet clean"),
    DO_NOT_WET_CLEAN("wetclean_no", CareSlot.WET_CLEAN, "Do not wet clean");

    val group: CareGroup get() = slot.group

    companion object {
        /** The symbol saved under [code], or null if this version of the app doesn't know it. */
        fun fromCode(code: String): CareSymbol? = entries.firstOrNull { it.code == code }

        fun inGroup(group: CareGroup): List<CareSymbol> = entries.filter { it.group == group }

        /**
         * The picker's rule. Tapping a chosen symbol removes it; tapping a new one adds it and removes any
         * other symbol in the same slot.
         */
        fun toggle(current: Set<CareSymbol>, tapped: CareSymbol): Set<CareSymbol> =
            if (tapped in current) {
                current - tapped
            } else {
                current.filterTo(mutableSetOf()) { it.slot != tapped.slot } + tapped
            }

        /** Symbols in care-label order (wash, bleach, dry, iron, professional care). */
        fun sorted(symbols: Collection<CareSymbol>): List<CareSymbol> = symbols.sortedBy { it.ordinal }
    }
}
