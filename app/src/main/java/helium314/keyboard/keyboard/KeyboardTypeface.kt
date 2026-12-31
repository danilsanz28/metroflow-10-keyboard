// SPDX-License-Identifier: GPL-3.0-only

package helium314.keyboard.keyboard

import android.content.Context
import android.graphics.Typeface
import android.widget.TextView
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.core.content.res.ResourcesCompat
import helium314.keyboard.latin.R
import helium314.keyboard.latin.common.isEmoji
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.prefs

object KeyboardTypeface {
    private val lock = Any()

    val selawikFontFamily: FontFamily = FontFamily(
        Font(R.font.selawik_light, FontWeight.Light),
        Font(R.font.selawik_regular, FontWeight.Normal),
        Font(R.font.selawik_semibold, FontWeight.Medium),
        Font(R.font.selawik_semibold, FontWeight.SemiBold),
        Font(R.font.selawik_bold, FontWeight.Bold),
    )

    private var cachedCustomTypeface: Typeface? = null
    private var cachedCustomFontFamily: FontFamily? = null
    @Volatile
    private var customTypefaceLoaded = false

    private var cachedMetroRegularTypeface: Typeface? = null
    private var cachedMetroSemiboldTypeface: Typeface? = null
    @Volatile
    private var metroTypefaceLoaded = false

    private var cachedEmojiTypeface: Typeface? = null
    @Volatile
    private var emojiTypefaceLoaded = false

    private fun loadCustomTypeface(context: Context): Typeface? {
        return runCatching {
            val file = Settings.getCustomFontFile(context)
            if (file.exists()) Typeface.createFromFile(file) else null
        }.getOrNull()
    }

    private fun loadCustomEmojiTypeface(context: Context): Typeface? {
        return runCatching {
            val file = Settings.getCustomEmojiFontFile(context)
            if (file.exists()) Typeface.createFromFile(file) else null
        }.getOrNull()
    }

    private fun ensureMetroTypefaceLoaded(context: Context) {
        if (metroTypefaceLoaded) return
        synchronized(lock) {
            if (!metroTypefaceLoaded) {
                cachedMetroRegularTypeface = runCatching {
                    ResourcesCompat.getFont(context, R.font.selawik_regular)
                }.getOrNull()
                cachedMetroSemiboldTypeface = runCatching {
                    ResourcesCompat.getFont(context, R.font.selawik_semibold)
                }.getOrNull() ?: cachedMetroRegularTypeface
                metroTypefaceLoaded = true
            }
        }
    }

    private fun isMetroStyle(): Boolean {
        runCatching {
            Settings.getValues()?.mColors?.themeStyle?.let { return it == KeyboardTheme.STYLE_METRO }
        }
        val context = runCatching { Settings.getCurrentContext() }.getOrNull() ?: return true
        return runCatching {
            context.prefs().getString(Settings.PREF_THEME_STYLE, Defaults.PREF_THEME_STYLE) == KeyboardTheme.STYLE_METRO
        }.getOrDefault(true)
    }

    @JvmStatic
    fun metroTypeface(bold: Boolean = false): Typeface? {
        val context = runCatching { Settings.getCurrentContext() }.getOrNull() ?: return null
        ensureMetroTypefaceLoaded(context)
        return if (bold) cachedMetroSemiboldTypeface else cachedMetroRegularTypeface
    }

    @JvmStatic
    fun customTypeface(): Typeface? {
        if (customTypefaceLoaded) return cachedCustomTypeface
        val context = runCatching { Settings.getCurrentContext() }.getOrNull() ?: return null
        synchronized(lock) {
            if (!customTypefaceLoaded) {
                cachedCustomTypeface = loadCustomTypeface(context)
                cachedCustomFontFamily = cachedCustomTypeface?.let(::FontFamily)
                customTypefaceLoaded = true
            }
            return cachedCustomTypeface
        }
    }

    @JvmStatic
    fun effectiveTypeface(): Typeface? {
        return customTypeface() ?: if (isMetroStyle()) metroTypeface(false) else null
    }

    @JvmStatic
    fun emojiTypeface(): Typeface? {
        if (emojiTypefaceLoaded) return cachedEmojiTypeface
        val context = runCatching { Settings.getCurrentContext() }.getOrNull() ?: return null
        synchronized(lock) {
            if (!emojiTypefaceLoaded) {
                cachedEmojiTypeface = loadCustomEmojiTypeface(context)
                emojiTypefaceLoaded = true
            }
            return cachedEmojiTypeface
        }
    }

    @JvmStatic
    fun customFontFamily(): FontFamily? {
        if (!customTypefaceLoaded) customTypeface()
        return cachedCustomFontFamily ?: if (isMetroStyle()) selawikFontFamily else null
    }

    @JvmStatic
    fun resolve(
        text: CharSequence?,
        defaultTypeface: Typeface = Typeface.DEFAULT,
    ): Typeface {
        val emojiTypeface = emojiTypeface()
        if (emojiTypeface != null && text != null && isEmoji(text)) {
            return emojiTypeface
        }
        customTypeface()?.let { return it }
        if (isMetroStyle()) {
            metroTypeface(defaultTypeface.isBold)?.let { return it }
        }
        return defaultTypeface
    }

    @JvmStatic
    fun applyToTextView(textView: TextView) {
        val base = textView.typeface ?: Typeface.DEFAULT
        applyToTextView(textView, textView.text, base)
    }

    @JvmStatic
    fun applyToTextView(textView: TextView, text: CharSequence?, defaultTypeface: Typeface) {
        textView.typeface = resolve(text, defaultTypeface = defaultTypeface)
    }

    @JvmStatic
    fun clearCache() {
        synchronized(lock) {
            cachedCustomTypeface = null
            cachedCustomFontFamily = null
            customTypefaceLoaded = false
            cachedEmojiTypeface = null
            emojiTypefaceLoaded = false
        }
    }
}
