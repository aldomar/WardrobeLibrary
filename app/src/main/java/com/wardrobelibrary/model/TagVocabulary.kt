package com.wardrobelibrary.model

/**
 * Word lists for reading clothing tags in English, Spanish and French. All entries are lowercase and without
 * accents, because the parser compares them against text cleaned the same way (see [TagText.normalize]).
 * Plain data, so adding a word is a one-line change.
 */
internal object TagVocabulary {

    /** Fiber names and synonyms in the three languages, mapped to the one word saved with the item. */
    val fibers: Map<String, String> = buildMap {
        fun add(saved: String, vararg names: String) {
            put(saved, saved)
            names.forEach { put(it, saved) }
        }
        add("cotton", "algodon", "coton")
        add("polyester", "poliester")
        add("spandex", "elastane", "lycra", "elastano", "elasthanne") // owner: the word US tags use
        add("nylon", "polyamide", "poliamida", "nailon")
        add("acrylic", "acrilico", "acrylique")
        add("wool", "lana", "laine")
        add("merino wool", "merino", "lana merino", "laine merinos")
        add("viscose", "rayon", "viscosa")
        add("linen", "lino", "lin")
        add("silk", "seda", "soie")
        add("cashmere", "cachemira", "cachemire")
        add("leather", "cuero", "cuir")
        add("suede", "gamuza")
        add("polyurethane", "poliuretano")
        add("modal")
        add("lyocell", "tencel")
        add("hemp", "canamo", "chanvre")
        add("alpaca", "alpaga")
        add("mohair")
        add("angora")
        add("acetate", "acetato")
        add("polypropylene", "polipropileno")
        add("metallic fiber", "metallic", "fibra metalica", "fibre metallique", "fibre metallisee")
        add("other fiber", "other fibre", "otra fibra", "otras fibras", "autre fibre", "autres fibres")
    }

    /** Words before or after a fiber that stay with it: "38% recycled polyester". Mapped to English. */
    val fiberModifiers: Map<String, String> = mapOf(
        "recycled" to "recycled", "reciclado" to "recycled", "reciclada" to "recycled", "recycle" to "recycled",
        "organic" to "organic", "organico" to "organic", "organica" to "organic", "biologique" to "organic",
    )

    /**
     * Part headings mapped to the names in [MaterialParts.common]. A heading only counts when a colon or a
     * number follows it ("Lining: 100% cotton", "SHELL 100 %"), so the same words in a sentence are ignored.
     */
    val parts: Map<String, String> = buildMap {
        fun add(part: String, vararg names: String) = names.forEach { put(it, part) }
        add("Shell", "shell", "outer shell", "outer", "main fabric", "self", "exterior", "armazon", "tejido principal",
            "exterieur", "tissu principal")
        add("Lining", "lining", "forro", "doublure")
        add("Body", "body", "cuerpo", "corps")
        add("Trim", "trim", "ribete", "garniture")
        add("Contrast", "contrast", "contraste")
        add("Filling", "filling", "filler", "fill", "padding", "relleno", "rembourrage", "garnissage")
        add("Pocketing", "pocketing", "pockets", "pocket", "bolsillos", "bolsillo", "poches", "poche")
    }

    /** Words just before a heading that stay with it: "Front lining", "Sleeve lining". */
    val partQualifiers: Set<String> = setOf("front", "back", "sleeve", "sleeves", "upper", "lower", "inner", "hood")

    /**
     * Words that mark a phrase as English, Spanish or French. Leftover phrases that look Spanish or French are the
     * tag's translations of the English text, so they are dropped from "other lines" (counted once).
     */
    val englishWords: Set<String> = setOf(
        // Not "color": it's Spanish too.
        "the", "with", "do", "not", "wash", "dry", "iron", "inside", "out", "colors", "colour", "colours",
        "only", "if", "needed", "and", "of", "or", "by", "made", "size", "turn", "remove", "promptly", "garment",
        "on", "in", "for", "cold", "cool", "warm", "excluding", "embroidery", "labels", "reverse", "care",
        "necessary", "clean", "professionally", "like", "separately", "before", "use",
    )
    val foreignWords: Set<String> = setOf(
        // Spanish
        "y", "de", "del", "el", "los", "las", "con", "en", "sobre", "agua", "usar", "lavar", "secar", "planchar",
        "colores", "hecho", "fabricacion", "talla", "otras", "fibras", "excepto", "por", "al", "para", "si", "es",
        "necesario", "limpieza", "experto", "reves", "similares", "pais", "fecha", "decoracion", "exclusivo",
        // French
        "le", "les", "des", "du", "avec", "pas", "ne", "sur", "laver", "secher", "repasser", "repassez", "nettoyer",
        "couleurs", "envers", "taille", "matiere", "fabrique", "utiliser", "similaires", "basse", "froid", "clous",
        "lavage", "entretien",
    )

    /** Leftover phrases starting like this are labelling boilerplate, not something to keep in the notes. */
    val boilerplate: Regex = Regex(
        """^(made in|hecho en|fabricado en|fabrique en|rn ?\d|ca ?\d|vn ?\d|upc|style|sku|manufactured|""" +
            """country of|reverse for care|see reverse|care on reverse)""",
    )
}
