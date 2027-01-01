// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.latin

import kotlin.test.Test
import helium314.keyboard.latin.makedict.DictIO
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.io.File
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@RunWith(RobolectricTestRunner::class) // necessary because there is logging in writeBinaryDictionary
class DictionaryTest {
    // this is mostly for checking internals
    @Test fun readCombined() {
        val dict = DictIO.readCombinedDictionary("src/test/resources/somelist.combined")
        val pp = dict.first { it.mWord == "patty-pan" }
        assert(pp.mIsPossiblyOffensive)
        assertEquals(15, pp.probability)
        val i = dict.first { it.mWord == "i" }
        assert(!i.mIsPossiblyOffensive)
        assertEquals(15, i.mShortcutTargets!!.single().probability)
        assertEquals(16, i.probability)
        val ag = dict.first { it.mWord == "again" }
        assertEquals(168, ag.probability)
        assertEquals("when", ag.bigrams.first().mWord)
        assertEquals(1, ag.bigrams.first().mProbabilityInfo.mProbability)
        assertEquals("when", ag.mNgrams.first().mTargetWord.mWord)
    }

    @Test fun readAndWrite() {
        val dict = DictIO.readCombinedDictionary("src/test/resources/somelist.combined")
        val tempFile = "src/test/resources/somelist.temp"
        DictIO.writeCombinedDictionary(tempFile, dict)
        val dict2 = DictIO.readCombinedDictionary(tempFile)
        assertEquals(dict.count(), dict2.count())
        File(tempFile).delete()
        DictIO.writeBinaryDictionary(tempFile, dict)
        // can't read it without lib...
        File(tempFile).delete()
    }

    @Test fun readCombinedOutput() {
        val dict = DictIO.readCombinedDictionary("src/test/resources/somelist.combined")
        val tempFile = File("src/test/resources/somelist.temp")
        DictIO.writeCombinedDictionary(tempFile.absolutePath, dict)
        val dict2 = DictIO.readCombinedDictionary(tempFile.absolutePath)
        val tempFile2 = File("src/test/resources/somelist2.temp")
        DictIO.writeCombinedDictionary(tempFile2.absolutePath, dict2)
        assertEquals(tempFile.readText(), tempFile2.readText())
        assertTrue(tempFile.readText().contains("shortcut="))
        tempFile.delete()
        tempFile2.delete()
    }

    @Test fun readCombinedOutputForHistoryDict() {
        val dict = DictIO.readCombinedDictionary("src/test/resources/history_export.combined")
        val tempFile = File("src/test/resources/somelist.temp")
        DictIO.writeCombinedDictionary(tempFile.absolutePath, dict)
        val dict2 = DictIO.readCombinedDictionary(tempFile.absolutePath)
        val tempFile2 = File("src/test/resources/somelist2.temp")
        DictIO.writeCombinedDictionary(tempFile2.absolutePath, dict2)
        assertEquals(tempFile.readText(), tempFile2.readText())
        tempFile.delete()
        tempFile2.delete()
    }

    @Test fun bundledWayuunaikiDictionaryAndSubtype() {
        val dictFile = File("src/main/assets/dicts/main_guc.dict")
        assertTrue(dictFile.exists() && dictFile.length() > 100_000)
        val headerBytes = dictFile.inputStream().use { it.readNBytes(256) }
        // FormatSpec.VERSION202 magic (0x9BC13AFE) + version 202 (0x00CA)
        assertEquals(0x9B.toByte(), headerBytes[0])
        assertEquals(0xC1.toByte(), headerBytes[1])
        assertEquals(0x3A.toByte(), headerBytes[2])
        assertEquals(0xFE.toByte(), headerBytes[3])
        assertEquals(0x00.toByte(), headerBytes[4])
        assertEquals(0xCA.toByte(), headerBytes[5])
        val headerAscii = String(headerBytes, Charsets.ISO_8859_1)
        assertTrue(headerAscii.contains("dictionary\u001Fmain:guc\u001F"))
        assertTrue(headerAscii.contains("locale\u001Fguc\u001F"))

        val locale = helium314.keyboard.latin.dictionary.DictionaryInfoUtils.extractLocaleFromAssetsDictionaryFile("main_guc.dict")
        assertEquals("guc", locale.toLanguageTag())
        val app = org.robolectric.RuntimeEnvironment.getApplication()
        val displayName = with(helium314.keyboard.latin.common.LocaleUtils) {
            locale.localizedDisplayName(app.resources)
        }
        assertEquals("Wayuunaiki", displayName)

        val subtypes = helium314.keyboard.latin.utils.SubtypeSettings.getResourceSubtypesForLocale(locale)
        assertTrue(subtypes.isNotEmpty())

        val spacing = helium314.keyboard.latin.settings.SpacingAndPunctuations(
            helium314.keyboard.latin.utils.runInLocale(app.resources, locale) { it },
            false,
            locale
        )
        assertTrue(spacing.isWordConnector('\''.code))
        assertTrue(spacing.isWordConnector('’'.code))
        assertTrue(spacing.isWordConnector('ʼ'.code))
    }
}

