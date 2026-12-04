package com.wardrobelibrary.backup

import com.wardrobelibrary.data.ItemEntity
import com.wardrobelibrary.model.MaterialPart
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Assert.fail
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

class BackupFormatTest {

    @get:Rule
    val folder = TemporaryFolder()

    private val shirtPhoto = "0b6f3c1e-5d2a-4c8e-9a71-2f4d8e6b1a01.jpg"
    private val shirtTag = "7e2a9d44-1c3b-4f6a-8b5e-93d0c2a7f412.jpg"
    private val shoesPhoto = "c41d8e2f-6a7b-4d90-a3c5-1e8f2b9d7c63.jpg"

    private val shirt = BackupItem(
        id = 3,
        name = "Blue linen shirt",
        categoryId = "tops",
        colors = listOf("blue"),
        brand = "Sample Brand",
        size = "M",
        materials = listOf(MaterialPart("linen", 100.0), MaterialPart("cotton", 100.0, "Lining")),
        careCodes = listOf("wash_30", "iron_no", "a_code_from_the_future"),
        notes = "Back of the closet.",
        photoFile = shirtPhoto,
        tagPhotoFile = shirtTag,
        createdAt = 1_796_000_000_000,
        updatedAt = 1_796_100_000_000,
    )
    private val shoes = BackupItem(
        id = 7,
        name = "Running shoes",
        categoryId = "shoes",
        size = "42",
        photoFile = shoesPhoto,
        createdAt = 1_796_200_000_000,
        updatedAt = 1_796_200_000_000,
    )

    private fun info(items: Int = 2, photos: Int = 3, format: Int = BackupFormat.FORMAT_VERSION) = BackupInfo(
        app = BackupFormat.APP,
        formatVersion = format,
        databaseVersion = 2,
        appVersion = "0.2",
        appBuild = 2,
        savedAt = 1_796_400_000_000,
        itemCount = items,
        photoCount = photos,
    )

    /** The photos folder of the phone: one small file per name, its bytes made from the name. */
    private fun phonePhotos(vararg names: String): File {
        val dir = folder.newFolder("phone")
        names.forEach { File(dir, it).writeText("photo $it") }
        return dir
    }

    private fun write(info: BackupInfo, items: List<BackupItem>, photos: File): ByteArray {
        val out = ByteArrayOutputStream()
        BackupArchive.write(out, info, items, photoFile = { File(photos, it) })
        return out.toByteArray()
    }

    private fun read(bytes: ByteArray, unpackTo: File? = null): BackupContents =
        BackupArchive.read(ByteArrayInputStream(bytes), unpackTo)

    /** A zip with exactly these entries (name to text), as a PC or a crafted file might make. */
    private fun zip(vararg entries: Pair<String, String>): ByteArray {
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            entries.forEach { (name, text) ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(text.toByteArray())
                zip.closeEntry()
            }
        }
        return out.toByteArray()
    }

    private fun assertProblem(problem: BackupException.Problem, block: () -> Unit) {
        try {
            block()
            fail("Expected $problem")
        } catch (e: BackupException) {
            assertEquals(problem, e.problem)
        }
    }

    // ---- Round trip ---------------------------------------------------------------------------------------

    @Test
    fun saveThenReadGivesBackEveryItemAndPhoto() {
        val phone = phonePhotos(shirtPhoto, shirtTag, shoesPhoto)
        val bytes = write(info(), listOf(shirt, shoes), phone)

        val unpacked = folder.newFolder("unpacked")
        val contents = read(bytes, unpacked)
        BackupFormat.check(contents)

        assertEquals(info(), contents.info)
        assertEquals(listOf(shirt, shoes), contents.items)
        assertEquals(setOf(shirtPhoto, shirtTag, shoesPhoto), contents.photos)
        listOf(shirtPhoto, shirtTag, shoesPhoto).forEach {
            assertArrayEquals(File(phone, it).readBytes(), File(unpacked, it).readBytes())
        }
    }

    @Test
    fun readingWithoutAFolderOnlyChecks() {
        val bytes = write(info(), listOf(shirt, shoes), phonePhotos(shirtPhoto, shirtTag, shoesPhoto))
        val contents = read(bytes, unpackTo = null)
        BackupFormat.check(contents)
        assertEquals(3, contents.photos.size)
    }

    @Test
    fun emptyClosetRoundTrips() {
        val bytes = write(info(items = 0, photos = 0), emptyList(), phonePhotos())
        val contents = read(bytes)
        BackupFormat.check(contents)
        assertTrue(contents.items.isEmpty())
    }

    @Test
    fun itemEntityRoundTripsThroughTheBackup() {
        val row = ItemEntity(
            id = 12, name = "Coat", categoryId = "outerwear", colors = listOf("black", "grey"), brand = "B",
            size = "L", materials = listOf(MaterialPart("wool", 80.0)), careCodes = listOf("dry_clean"),
            notes = "n", photoFile = "a.jpg", tagPhotoFile = null, tagPhotoBackFile = "b.jpg",
            createdAt = 1, updatedAt = 2,
        )
        assertEquals(row, BackupItem.from(row).toEntity())
    }

    @Test
    fun missingPhotosOnThePhoneAreLeftOutOfTheItem() {
        val kept = shirt.keepPhotosThat { it == shirtPhoto }
        assertEquals(shirtPhoto, kept.photoFile)
        assertNull(kept.tagPhotoFile)
    }

    // ---- The committed sample: old backups must always restore ---------------------------------------------

    @Test
    fun committedFormat1SampleStillRestores() {
        val sample = File(checkNotNull(javaClass.classLoader?.getResource("backup/format1")) { "missing sample" }.toURI())
        val out = ByteArrayOutputStream()
        ZipOutputStream(out).use { zip ->
            listOf(BackupFormat.INFO_ENTRY, BackupFormat.ITEMS_ENTRY).forEach { name ->
                zip.putNextEntry(ZipEntry(name))
                zip.write(File(sample, name).readBytes())
                zip.closeEntry()
            }
            File(sample, "photos").listFiles()!!.sortedBy { it.name }.forEach { photo ->
                zip.putNextEntry(ZipEntry(BackupFormat.PHOTOS_FOLDER + photo.name))
                zip.write(photo.readBytes())
                zip.closeEntry()
            }
        }

        val contents = read(out.toByteArray())
        BackupFormat.check(contents)
        assertEquals(info(), contents.info)
        assertEquals(listOf(shirt, shoes), contents.items)
        assertEquals(setOf(shirtPhoto, shirtTag, shoesPhoto), contents.photos)
    }

    // ---- Files that must not restore --------------------------------------------------------------------------

    @Test
    fun aNewerFormatIsRefused() {
        val bytes = write(info(format = BackupFormat.FORMAT_VERSION + 1), listOf(shirt, shoes), phonePhotos(shirtPhoto, shirtTag, shoesPhoto))
        assertProblem(BackupException.Problem.TOO_NEW) { read(bytes) }
    }

    @Test
    fun aNewerFileWithUnknownFieldsInTheSameFormatStillReads() {
        val itemWithExtra = BackupFormat.encodeItems(listOf(shoes)).replaceFirst("{", "{\n\"season\": \"summer\",")
        val infoWithExtra = BackupFormat.encodeInfo(info(items = 1, photos = 1)).replaceFirst("{", "{\n\"phone\": \"x\",")
        val contents = read(
            zip(
                BackupFormat.INFO_ENTRY to infoWithExtra,
                BackupFormat.ITEMS_ENTRY to itemWithExtra,
                BackupFormat.PHOTOS_FOLDER + shoesPhoto to "p",
            ),
        )
        BackupFormat.check(contents)
        assertEquals(listOf(shoes), contents.items)
    }

    @Test
    fun aZipThatIsNotABackupIsRefused() {
        assertProblem(BackupException.Problem.NOT_A_BACKUP) { read(zip("holiday.txt" to "hello")) }
    }

    @Test
    fun anotherAppsBackupJsonIsRefused() {
        val other = BackupFormat.encodeInfo(info()).replace(BackupFormat.APP, "Some Other App")
        assertProblem(BackupException.Problem.NOT_A_BACKUP) {
            read(zip(BackupFormat.INFO_ENTRY to other, BackupFormat.ITEMS_ENTRY to "[]"))
        }
    }

    @Test
    fun aFileThatIsNotAZipIsRefused() {
        assertProblem(BackupException.Problem.NOT_A_BACKUP) { read("just some text".toByteArray()) }
    }

    @Test
    fun aCutOffFileIsDamaged() {
        val bytes = write(info(), listOf(shirt, shoes), phonePhotos(shirtPhoto, shirtTag, shoesPhoto))
        try {
            val contents = read(bytes.copyOf(bytes.size * 2 / 3))
            BackupFormat.check(contents)
            fail("A cut-off file must not pass")
        } catch (e: BackupException) {
            assertEquals(BackupException.Problem.DAMAGED, e.problem)
        }
    }

    @Test
    fun aMissingPhotoIsDamaged() {
        val contents = read(
            zip(
                BackupFormat.INFO_ENTRY to BackupFormat.encodeInfo(info()),
                BackupFormat.ITEMS_ENTRY to BackupFormat.encodeItems(listOf(shirt, shoes)),
                BackupFormat.PHOTOS_FOLDER + shirtPhoto to "p",
            ),
        )
        try {
            BackupFormat.check(contents)
            fail("Missing photos must not pass")
        } catch (e: BackupException) {
            assertEquals(BackupException.Problem.DAMAGED, e.problem)
            assertTrue(e.message!!, e.message!!.contains("2 photos are missing"))
        }
    }

    @Test
    fun aPhotoNameThatPointsOutsideTheFolderIsNeverWrittenAndFailsTheCheck() {
        val sneaky = shoes.copy(photoFile = "../evil.jpg")
        val unpacked = folder.newFolder("unpacked")
        val contents = read(
            zip(
                BackupFormat.INFO_ENTRY to BackupFormat.encodeInfo(info(items = 1, photos = 1)),
                BackupFormat.ITEMS_ENTRY to BackupFormat.encodeItems(listOf(sneaky)),
                BackupFormat.PHOTOS_FOLDER + "../evil.jpg" to "x",
            ),
            unpacked,
        )
        assertTrue(contents.photos.isEmpty())
        assertTrue(!File(unpacked.parentFile, "evil.jpg").exists())
        assertProblem(BackupException.Problem.DAMAGED) { BackupFormat.check(contents) }
    }

    @Test
    fun duplicateIdsAreDamaged() {
        val contents = BackupContents(info(), listOf(shirt, shoes.copy(id = shirt.id)), setOf(shirtPhoto, shirtTag, shoesPhoto))
        assertProblem(BackupException.Problem.DAMAGED) { BackupFormat.check(contents) }
    }

    @Test
    fun anItemCountThatDoesNotMatchIsDamaged() {
        val contents = BackupContents(info(items = 5), listOf(shirt, shoes), setOf(shirtPhoto, shirtTag, shoesPhoto))
        assertProblem(BackupException.Problem.DAMAGED) { BackupFormat.check(contents) }
    }

    @Test
    fun unreadableItemListIsDamaged() {
        assertProblem(BackupException.Problem.DAMAGED) {
            read(zip(BackupFormat.INFO_ENTRY to BackupFormat.encodeInfo(info()), BackupFormat.ITEMS_ENTRY to "not json"))
        }
    }

    // ---- Small helpers --------------------------------------------------------------------------------------

    @Test
    fun photoNamesAreOnlyPlainJpegNames() {
        assertTrue(BackupFormat.isPhotoName(shirtPhoto))
        listOf("", "../a.jpg", "a/b.jpg", "a.png", ".jpg", "a b.jpg", "..\\a.jpg").forEach {
            assertTrue(it, !BackupFormat.isPhotoName(it))
        }
    }

    @Test
    fun suggestedFileNameHasTheDate() {
        assertEquals("wardrobe-backup-2026-12-04.zip", BackupFormat.suggestedFileName("2026-12-04"))
    }

    @Test
    fun countsAreWords() {
        assertEquals("1 item", BackupFormat.count(1, "item"))
        assertEquals("0 photos", BackupFormat.count(0, "photo"))
    }
}
