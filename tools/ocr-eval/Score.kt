import com.wardrobelibrary.model.TagSuggestions
import com.wardrobelibrary.model.TagTextParser
import java.io.File

// Scores OCR output against the parser's answer on the owner's typed text.
// Usage: Score <work dir> <typed tags dir> [photo:config to print its text]
// Each item's target is what the parser finds in the owner's typed copy of the tag (app/src/test/resources/tags).
val items = mapOf(
    "cardigan" to listOf("cardigan-front", "cardigan-back"),
    "sweater" to listOf("sweater-front", "sweater-back"),
    "shirt" to listOf("shirt"),
    "pants" to listOf("pants-front", "pants-back"),
    "leather-jacket" to listOf("leather-jacket-front", "leather-jacket-back"),
)

class Read(val text: String, val conf: Double, val words: Int)

fun read(dir: File, photo: String, config: String): Read? {
    val txt = File(dir, "$photo/$config.txt")
    val tsv = File(dir, "$photo/$config.tsv")
    if (!txt.exists()) return null
    val confs = if (!tsv.exists()) emptyList() else tsv.readLines().drop(1).map { it.split('\t') }
        .filter { it.size >= 12 && it[11].isNotBlank() && (it[10].toDoubleOrNull() ?: -1.0) >= 0 }
        .map { it[10].toDouble() }
    return Read(txt.readText(), if (confs.isEmpty()) 0.0 else confs.average(), confs.size)
}

fun score(found: TagSuggestions, target: TagSuggestions): Triple<Int, Int, Int> {
    val m = found.materials.count { it in target.materials }
    val c = found.careSymbols.count { it in target.careSymbols }
    val wrong = found.materials.count { it !in target.materials } + found.careSymbols.count { it !in target.careSymbols }
    return Triple(m, c, wrong)
}

fun main(args: Array<String>) {
    val dir = File(args[0])
    val typed = File(args[1])
    val targets = items.keys.associateWith { TagTextParser.parse(File(typed, "$it.txt").readText()) }
    val configs = File(dir, "shirt").listFiles()!!.filter { it.name.endsWith(".txt") }.map { it.name.removeSuffix(".txt") }.sorted()
    val totalM = targets.values.sumOf { it.materials.size }
    val totalC = targets.values.sumOf { it.careSymbols.size }
    println("Target: $totalM materials, $totalC care symbols over 5 items")
    println("%-26s %s".format("config", items.keys.joinToString(" ") { it.take(8).padEnd(8) } + "  TOTAL(mat care wrong)"))

    fun report(name: String, pick: (String) -> Read?) {
        var m = 0; var c = 0; var w = 0
        val cells = items.map { (item, photos) ->
            val text = photos.mapNotNull(pick).joinToString("\n") { it.text }
            val (mm, cc, ww) = score(TagTextParser.parse(text), targets.getValue(item))
            m += mm; c += cc; w += ww
            "$mm/${targets.getValue(item).materials.size} $cc/${targets.getValue(item).careSymbols.size}".padEnd(8)
        }
        println("%-26s %s  %d/%d %d/%d %d".format(name, cells.joinToString(" "), m, totalM, c, totalC, w))
    }

    for (config in configs) report(config) { read(dir, it, config) }
    // What the app could do on its own: try several, keep the most confident (mean word confidence x some words).
    fun auto(name: String, candidates: List<String>) = report(name) { photo ->
        candidates.mapNotNull { read(dir, photo, it) }.maxByOrNull { it.conf * minOf(it.words, 30) }
    }
    auto("AUTO up2s,b2o,b4o x 6,11", listOf("up2s","b2o","b4o").flatMap { v -> listOf(6, 11).map { "crop-$v-psm$it-t0" } })
    auto("AUTO up2s,b4o x 6,11", listOf("up2s","b4o").flatMap { v -> listOf(6, 11).map { "crop-$v-psm$it-t0" } })
    auto("AUTO up2s x 6,11", listOf(6, 11).map { "crop-up2s-psm$it-t0" })
    auto("AUTO up2s,b2o x 6,11", listOf("up2s","b2o").flatMap { v -> listOf(6, 11).map { "crop-$v-psm$it-t0" } })
    auto("AUTO up2s 11 + b4o 6", listOf("crop-up2s-psm11-t0", "crop-b4o-psm6-t0"))
    fun union(name: String, c: List<String>) = report(name) { photo -> c.mapNotNull { read(dir, photo, it) }.let { rs -> if (rs.isEmpty()) null else Read(rs.joinToString("\n") { it.text }, 0.0, 0) } }
    union("JOIN up2s 6+11", listOf(6, 11).map { "crop-up2s-psm$it-t0" })
    union("JOIN up2s 6+11, b2o 6+11", listOf("up2s","b2o").flatMap { v -> listOf(6, 11).map { "crop-$v-psm$it-t0" } })
    union("JOIN up2s 6+11, b4o 6", listOf("crop-up2s-psm6-t0", "crop-up2s-psm11-t0", "crop-b4o-psm6-t0"))
    union("JOIN uncropped up2s 3+11", listOf("up2s-psm3-t0", "up2s-psm11-t0"))
    auto("AUTO all crop psm6/11", configs.filter { it.startsWith("crop-") && !it.contains("psm3") })
    if (args.size > 2) {
        val (photo, config) = args[2].split(':')
        println(File(dir, "$photo/$config.txt").readText())
    }
}
