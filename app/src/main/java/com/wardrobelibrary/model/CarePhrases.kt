package com.wardrobelibrary.model

/**
 * Care words on a tag, in English, Spanish and French, mapped to [CareSymbol]s. Phrases are matched on text
 * cleaned by [TagText.normalize] (lowercase, no accents), so they are written that way here.
 *
 * In a phrase, a space stands for any run of spaces, line breaks or punctuation ("non-chlorine" matches
 * "non chlorine", and a phrase can wrap onto the next line of the tag). Where phrases overlap, the parser keeps
 * the one that starts first, then the longest, so "do not tumble dry" wins over the "tumble dry" inside it.
 *
 * Every rule returns a [CareSymbol] value, never a code string, so a suggestion can only be a symbol the app
 * knows (checked again by `TagTextParserTest`).
 */
internal object CarePhrases {

    class Rule(val regex: Regex, val symbolFor: (MatchResult) -> CareSymbol?)

    private const val SEP = """[^\p{L}\d]+"""

    /** Builds a regex from a phrase where a space means [SEP], bounded so it only matches whole words. */
    private fun rx(phrase: String): Regex =
        Regex("""(?<![\p{L}\d])""" + phrase.replace(" ", SEP) + """(?![\p{L}\d])""")

    private fun rule(phrase: String, symbol: CareSymbol) = Rule(rx(phrase)) { symbol }

    // "if needed" and the like, swallowed with the phrase so it isn't left over as a note.
    private const val IF_NEEDED =
        "(?: (?:only )?(?:when|if|as) (?:needed|necessary|required)| si es necesario| si necessaire| au besoin)?"

    // Words that, after "do not iron", mean "not on this spot" rather than "never iron".
    private const val NOT_A_SPOT = """(?!$SEP(?:on|over|directly|decoration|print|prints|trim|label|labels|studs|""" +
        """embellishment|sobre|estampado|decoracion|adorno|sur|le|la|les|l|motif|decoration)(?![\p{L}\d]))"""

    private val temperatureWords = mapOf(
        "cold" to 30, "cool" to 30, "fria" to 30, "froid" to 30,
        "warm" to 40, "tibia" to 40, "tiede" to 40,
        "hot" to 50, "caliente" to 50, "chaud" to 50, "very hot" to 70,
    )

    /** Machine wash at a temperature (word or °C), with an optional gentle or permanent-press cycle. */
    private fun machineWash(temperature: String, cycle: String): CareSymbol? {
        val degrees = temperature.toIntOrNull() ?: temperatureWords[temperature.replace(Regex(SEP), " ")] ?: return null
        val gentle = cycle.isNotEmpty() && !cycle.startsWith("perm")
        val permanentPress = cycle.startsWith("perm")
        return when (degrees) {
            30 -> when {
                gentle -> CareSymbol.WASH_30_GENTLE
                permanentPress -> CareSymbol.WASH_30_PERMANENT_PRESS
                else -> CareSymbol.WASH_30
            }
            40 -> when {
                gentle -> CareSymbol.WASH_40_GENTLE
                permanentPress -> CareSymbol.WASH_40_PERMANENT_PRESS
                else -> CareSymbol.WASH_40
            }
            50 -> if (permanentPress) CareSymbol.WASH_50_PERMANENT_PRESS else CareSymbol.WASH_50
            60 -> if (permanentPress) CareSymbol.WASH_60_PERMANENT_PRESS else CareSymbol.WASH_60
            70 -> CareSymbol.WASH_70
            95 -> CareSymbol.WASH_95
            else -> null
        }
    }

    private const val TEMPERATURE = """(very hot|cold|cool|warm|hot|fria|tibia|caliente|froid|tiede|chaud|""" +
        """(\d{2})\s?°?\s?c)"""
    private const val CYCLE = """(gentle|delicate|permanent press|delicado|suave|delicat|programme delicat)"""

    private fun washRule(phrase: String) = Rule(rx(phrase)) { m ->
        val temperature = m.groups[2]?.value ?: m.groups[1]?.value ?: ""
        machineWash(temperature, m.groups[3]?.value ?: "")
    }

    private fun tumbleRule(phrase: String) = Rule(rx(phrase)) { m ->
        when (m.groups[1]?.value) {
            null, "normal" -> CareSymbol.TUMBLE_DRY_NORMAL
            "low", "cool", "baja", "basse" -> CareSymbol.TUMBLE_DRY_LOW
            "medium", "warm", "media", "moyenne" -> CareSymbol.TUMBLE_DRY_MEDIUM
            "high", "hot", "alta", "haute", "elevee" -> CareSymbol.TUMBLE_DRY_HIGH
            else -> CareSymbol.TUMBLE_DRY_NO_HEAT // "no heat", "sin calor", "sans chaleur"
        }
    }

    val rules: List<Rule> = listOf(
        // Wash
        washRule("(?:machine )?wash(?: in)? $TEMPERATURE(?: water)?(?: (?:on |in )?(?:a )?$CYCLE(?: cycle)?)?"),
        washRule("(?:lavar|lavado) (?:a|en) maquina(?: (?:en|con) agua| a)? $TEMPERATURE(?: (?:ciclo|programa) $CYCLE)?"),
        washRule("(?:laver|lavage) en machine(?: a l eau)?(?: a)? $TEMPERATURE(?: (?:cycle|programme) $CYCLE)?"),
        rule("hand wash(?: only)?(?: (?:in )?(?:cold|cool|warm|lukewarm)(?: water)?)?(?: only)?", CareSymbol.WASH_HAND),
        rule("wash by hand(?: (?:in )?(?:cold|cool|warm)(?: water)?)?", CareSymbol.WASH_HAND),
        rule("(?:lavar|lavado) a mano(?: (?:en|con) agua (?:fria|tibia))?", CareSymbol.WASH_HAND),
        rule("(?:laver|lavage) a la main(?: a \\p{L}+)?", CareSymbol.WASH_HAND),
        rule("do not wash", CareSymbol.DO_NOT_WASH),
        rule("no lavar(?!$SEP(?:en seco|a mano|a maquina|en maquina))", CareSymbol.DO_NOT_WASH),
        rule("ne pas laver(?!$SEP(?:a sec|a la main|en machine))", CareSymbol.DO_NOT_WASH),

        // Bleach
        rule("(?:use )?(?:only )?non chlorine bleach(?: only)?$IF_NEEDED", CareSymbol.BLEACH_NON_CHLORINE),
        rule("(?:usar )?(?:solo |solamente )?(?:blanqueador|lejia)(?:es)? sin cloro$IF_NEEDED", CareSymbol.BLEACH_NON_CHLORINE),
        rule("(?:utiliser )?(?:uniquement )?(?:un )?agent de blanchiment sans chlore$IF_NEEDED", CareSymbol.BLEACH_NON_CHLORINE),
        rule("(?:any )?bleach (?:when|if|as) needed", CareSymbol.BLEACH_ANY),
        rule("any bleach", CareSymbol.BLEACH_ANY),
        rule("(?:do not|no) bleach", CareSymbol.DO_NOT_BLEACH),
        rule("no (?:usar (?:blanqueador|lejia)|blanquear)", CareSymbol.DO_NOT_BLEACH),
        rule("ne pas (?:blanchir|javelliser|utiliser (?:d )?(?:agent de blanchi\\p{L}*|eau de javel|javel))", CareSymbol.DO_NOT_BLEACH),

        // Tumble dry
        rule("do not (?:tumble dry|machine dry|dry in (?:a )?dryer)", CareSymbol.DO_NOT_TUMBLE_DRY),
        rule("no secar en (?:secadora|maquina)", CareSymbol.DO_NOT_TUMBLE_DRY),
        rule("ne pas (?:secher en (?:machine|tambour)|utiliser de seche linge)", CareSymbol.DO_NOT_TUMBLE_DRY),
        tumbleRule("(?:tumble|machine) dry(?: (?:on|at|in))?(?: (low|medium|high|no heat|normal|cool|warm|hot))?(?: heat| setting)?"),
        tumbleRule("secar en (?:secadora|maquina)(?: (?:a|con) (?:temperatura )?(baja|media|alta|sin calor)(?: temperatura)?)?"),
        tumbleRule("(?:secher en (?:machine|tambour)|sechage en tambour)(?: a (?:temperature )?(basse|moyenne|haute|elevee)(?: temperature)?)?"),

        // Natural drying
        rule("(?:line dry|hang to dry|hang dry|dry on (?:a )?line)", CareSymbol.LINE_DRY),
        rule("(?:secar colgado|secar en tendedero|tender para secar)", CareSymbol.LINE_DRY),
        rule("(?:secher sur (?:un )?fil|suspendre pour secher)", CareSymbol.LINE_DRY),
        rule("(?:dry flat|lay flat to dry|secar en (?:plano|horizontal)|secar extendido|secher a plat)", CareSymbol.DRY_FLAT),
        rule("(?:drip dry|secar sin escurrir|egoutter)", CareSymbol.DRIP_DRY),
        rule("(?:dry in (?:the )?shade|secar a la sombra|secher a l ombre)", CareSymbol.DRY_IN_SHADE),

        // Iron
        rule("do not iron$NOT_A_SPOT", CareSymbol.DO_NOT_IRON),
        rule("no planchar$NOT_A_SPOT", CareSymbol.DO_NOT_IRON),
        rule("ne pas repasser$NOT_A_SPOT", CareSymbol.DO_NOT_IRON),
        rule("(?:cool iron|low iron|iron (?:on |at )?(?:a )?(?:low|cool)(?: heat| setting| temperature)?)$IF_NEEDED", CareSymbol.IRON_LOW),
        rule("planchar a (?:baja|poca) temperatura$IF_NEEDED", CareSymbol.IRON_LOW),
        rule("(?:repasser|repassez) a (?:basse|faible) temperature$IF_NEEDED", CareSymbol.IRON_LOW),
        rule("(?:warm iron|medium iron|iron (?:on |at )?(?:a )?(?:medium|warm)(?: heat| setting| temperature)?)$IF_NEEDED", CareSymbol.IRON_MEDIUM),
        rule("planchar a (?:media|mediana) temperatura$IF_NEEDED", CareSymbol.IRON_MEDIUM),
        rule("(?:repasser|repassez) a (?:moyenne|temperature moyenne)(?: temperature)?$IF_NEEDED", CareSymbol.IRON_MEDIUM),
        rule("(?:hot iron|iron (?:on |at )?(?:a )?(?:high|hot)(?: heat| setting| temperature)?)$IF_NEEDED", CareSymbol.IRON_HIGH),
        rule("planchar a alta temperatura$IF_NEEDED", CareSymbol.IRON_HIGH),
        rule("(?:repasser|repassez) a (?:haute|temperature elevee)(?: temperature)?$IF_NEEDED", CareSymbol.IRON_HIGH),
        rule("(?:do not steam|no (?:vaporizar|planchar al vapor)|ne pas (?:vaporiser|repasser a la vapeur))", CareSymbol.DO_NOT_STEAM),

        // Professional care
        rule("do not (?:dry clean|dryclean)", CareSymbol.DO_NOT_DRY_CLEAN),
        rule("no (?:lavar|limpiar) en seco", CareSymbol.DO_NOT_DRY_CLEAN),
        rule("ne pas (?:nettoyer|laver) a sec", CareSymbol.DO_NOT_DRY_CLEAN),
        rule("(?:professionally |professional )?(?:dry clean|dryclean)(?:ing)?(?: only)?", CareSymbol.DRY_CLEAN),
        rule("(?:lavar|limpiar|limpieza|lavado) en seco", CareSymbol.DRY_CLEAN),
        rule("(?:nettoyage|nettoyer) a sec", CareSymbol.DRY_CLEAN),
        rule("do not wet clean", CareSymbol.DO_NOT_WET_CLEAN),
        rule("(?:professional )?wet clean(?:ing)?", CareSymbol.WET_CLEAN),
    )
}
