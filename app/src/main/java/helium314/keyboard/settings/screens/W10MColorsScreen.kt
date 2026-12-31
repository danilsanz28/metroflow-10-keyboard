// SPDX-License-Identifier: GPL-3.0-only
package helium314.keyboard.settings.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.edit
import helium314.keyboard.keyboard.KeyboardSwitcher
import helium314.keyboard.keyboard.KeyboardTheme
import helium314.keyboard.keyboard.KeyboardTypeface
import helium314.keyboard.latin.R
import helium314.keyboard.latin.settings.Defaults
import helium314.keyboard.latin.settings.Settings
import helium314.keyboard.latin.utils.Log
import helium314.keyboard.latin.utils.ResourceUtils
import helium314.keyboard.latin.utils.Theme
import helium314.keyboard.latin.utils.getActivity
import helium314.keyboard.latin.utils.prefs
import helium314.keyboard.latin.utils.previewDark
import helium314.keyboard.settings.SettingsActivity
import helium314.keyboard.settings.initPreview
import kotlin.math.cos
import kotlin.math.sin

/**
 * Windows 10 Mobile "Colors" screen:
 * - Authentic Metro header bar with accent-colored wireframe gear icon + "Colors"
 * - Dark / Light mode Metro radio buttons
 * - "Choose your accent color" subtitle
 * - 6-column sharp 0dp square grid with all 49 Windows 10 Mobile accent colors
 * - Authentic W10M selection border + top-right corner checkmark badge
 */
@Composable
fun W10MColorsScreen(
    onClickBack: () -> Unit,
) {
    BackHandler(onBack = onClickBack)

    val ctx = LocalContext.current
    val prefs = ctx.prefs()
    val b = (ctx.getActivity() as? SettingsActivity)?.prefChanged?.collectAsState()
    if ((b?.value ?: 0) < 0)
        Log.v("irrelevant", "recompose on pref change")

    val selawik = KeyboardTypeface.selawikFontFamily

    fun readIsDarkTheme(): Boolean {
        val autoDayNight = prefs.getBoolean(Settings.PREF_THEME_DAY_NIGHT, Defaults.PREF_THEME_DAY_NIGHT)
        val systemNight = ResourceUtils.isNight(ctx.resources)
        val activeTheme = if (autoDayNight && systemNight) {
            prefs.getString(Settings.PREF_THEME_COLORS_NIGHT, Defaults.PREF_THEME_COLORS_NIGHT)
        } else {
            prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS)
        }
        return activeTheme != KeyboardTheme.THEME_W10M_LIGHT && activeTheme != KeyboardTheme.THEME_LIGHT
    }

    var isDark by remember { mutableStateOf(readIsDarkTheme()) }
    var selectedAccent by remember {
        mutableIntStateOf(prefs.getInt(Settings.PREF_W10M_ACCENT_COLOR, Defaults.PREF_W10M_ACCENT_COLOR))
    }

    fun applyMode(dark: Boolean) {
        isDark = dark
        val currentDay = prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS)
        val targetDarkTheme = if (currentDay == KeyboardTheme.THEME_W10M_AMOLED) {
            KeyboardTheme.THEME_W10M_AMOLED
        } else {
            KeyboardTheme.THEME_W10M_DARK
        }
        val targetTheme = if (dark) targetDarkTheme else KeyboardTheme.THEME_W10M_LIGHT
        prefs.edit {
            putBoolean(Settings.PREF_THEME_DAY_NIGHT, false)
            putString(Settings.PREF_THEME_COLORS, targetTheme)
            putString(Settings.PREF_THEME_COLORS_NIGHT, targetTheme)
        }
        KeyboardSwitcher.getInstance().setThemeNeedsReload()
    }

    fun applyAccent(colorInt: Int) {
        selectedAccent = colorInt
        val currentTheme = prefs.getString(Settings.PREF_THEME_COLORS, Defaults.PREF_THEME_COLORS)
        val targetTheme = when {
            !isDark -> KeyboardTheme.THEME_W10M_LIGHT
            currentTheme == KeyboardTheme.THEME_W10M_AMOLED -> KeyboardTheme.THEME_W10M_AMOLED
            else -> KeyboardTheme.THEME_W10M_DARK
        }
        prefs.edit {
            putInt(Settings.PREF_W10M_ACCENT_COLOR, colorInt)
            putBoolean(Settings.PREF_THEME_DAY_NIGHT, false)
            putString(Settings.PREF_THEME_COLORS, targetTheme)
            putString(Settings.PREF_THEME_COLORS_NIGHT, targetTheme)
        }
        KeyboardSwitcher.getInstance().setThemeNeedsReload()
    }

    val pageBg = if (isDark) Color.Black else Color.White
    val headerBg = if (isDark) Color(0xFF171717) else Color(0xFFEBEBEB)
    val fgColor = if (isDark) Color.White else Color.Black
    val accentComposeColor = Color(selectedAccent)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(pageBg)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        // Authentic Windows 10 Mobile Settings Header Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(58.dp)
                .background(headerBg)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            W10MWireframeGearIcon(
                tint = accentComposeColor,
                modifier = Modifier
                    .size(28.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onClickBack
                    )
            )
            Spacer(Modifier.width(14.dp))
            Text(
                text = stringResource(R.string.w10m_colors_title),
                fontFamily = selawik,
                fontWeight = FontWeight.SemiBold,
                fontSize = 20.sp,
                color = fgColor,
                modifier = Modifier.weight(1f)
            )
            // Subtle Windows 10 Mobile thin back arrow for devices without hardware/gesture back
            W10MBackArrowIcon(
                tint = fgColor,
                modifier = Modifier
                    .size(32.dp)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.Button,
                        onClick = onClickBack
                    )
                    .padding(5.dp)
            )
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(top = 14.dp, bottom = 32.dp)
        ) {
            // Dark / Light mode Metro radio row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                W10MRadioButtonOption(
                    label = stringResource(R.string.w10m_mode_dark),
                    selected = isDark,
                    accentColor = accentComposeColor,
                    fgColor = fgColor,
                    onClick = { applyMode(true) },
                    modifier = Modifier.weight(1f)
                )
                W10MRadioButtonOption(
                    label = stringResource(R.string.w10m_mode_light),
                    selected = !isDark,
                    accentColor = accentComposeColor,
                    fgColor = fgColor,
                    onClick = { applyMode(false) },
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(Modifier.height(28.dp))

            // Subtitle: "Choose your accent color"
            Text(
                text = stringResource(R.string.w10m_choose_accent_color),
                fontFamily = selawik,
                fontWeight = FontWeight.Normal,
                fontSize = 18.sp,
                color = fgColor,
                modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
            )

            // 6-column Windows 10 Mobile square tile grid (48 official + 49th signature tile)
            val palette = KeyboardTheme.W10M_ACCENT_COLORS
            val columns = 6
            val rows = (palette.size + columns - 1) / columns
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 48.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                for (rowIdx in 0 until rows) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        for (colIdx in 0 until columns) {
                            val idx = rowIdx * columns + colIdx
                            if (idx < palette.size) {
                                val tileColorInt = palette[idx]
                                W10MAccentColorTile(
                                    color = Color(tileColorInt),
                                    selected = tileColorInt == selectedAccent,
                                    selectionBorderColor = fgColor,
                                    selectionCheckColor = pageBg,
                                    onClick = { applyAccent(tileColorInt) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun W10MRadioButtonOption(
    label: String,
    selected: Boolean,
    accentColor: Color,
    fgColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Canvas(modifier = Modifier.size(23.dp)) {
            val strokePx = 2.1.dp.toPx()
            val radius = (size.minDimension - strokePx) / 2f
            drawCircle(
                color = if (selected) accentColor else fgColor,
                radius = radius,
                style = Stroke(width = strokePx)
            )
            if (selected) {
                drawCircle(
                    color = fgColor.copy(alpha = 0.88f),
                    radius = size.minDimension * 0.22f
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            fontFamily = KeyboardTypeface.selawikFontFamily,
            fontWeight = FontWeight.Normal,
            fontSize = 18.sp,
            color = fgColor
        )
    }
}

@Composable
private fun W10MAccentColorTile(
    color: Color,
    selected: Boolean,
    selectionBorderColor: Color,
    selectionCheckColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .aspectRatio(1f)
            .background(color)
            .clickable(onClick = onClick)
    ) {
        if (selected) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val borderPx = 2.4.dp.toPx()
                val halfBorder = borderPx / 2f
                // Outer square border
                drawRect(
                    color = selectionBorderColor,
                    topLeft = Offset(halfBorder, halfBorder),
                    size = Size(size.width - borderPx, size.height - borderPx),
                    style = Stroke(width = borderPx)
                )
                // Top-right corner solid square badge
                val badgeSize = size.width * 0.43f
                val badgeLeft = size.width - badgeSize
                drawRect(
                    color = selectionBorderColor,
                    topLeft = Offset(badgeLeft, 0f),
                    size = Size(badgeSize, badgeSize)
                )
                // Crisp Metro checkmark inside top-right badge
                val checkPath = Path().apply {
                    moveTo(badgeLeft + badgeSize * 0.22f, badgeSize * 0.54f)
                    lineTo(badgeLeft + badgeSize * 0.43f, badgeSize * 0.74f)
                    lineTo(badgeLeft + badgeSize * 0.80f, badgeSize * 0.30f)
                }
                drawPath(
                    path = checkPath,
                    color = selectionCheckColor,
                    style = Stroke(
                        width = 1.8.dp.toPx(),
                        cap = StrokeCap.Square,
                        join = StrokeJoin.Miter
                    )
                )
            }
        }
    }
}

@Composable
private fun W10MWireframeGearIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val cx = size.width / 2f
        val cy = size.height / 2f
        val rOuter = size.minDimension * 0.46f
        val rBase = size.minDimension * 0.34f
        val rInner = size.minDimension * 0.16f
        val strokePx = 1.5.dp.toPx()

        val teeth = 8
        val step = (2.0 * Math.PI) / teeth
        val halfToothBase = step * 0.25
        val halfToothTip = step * 0.17

        val gearPath = Path()
        for (i in 0 until teeth) {
            val a = i * step
            val a1 = a - halfToothBase
            val a2 = a - halfToothTip
            val a3 = a + halfToothTip
            val a4 = a + halfToothBase
            val nextA1 = (i + 1) * step - halfToothBase

            val p1x = cx + (rBase * cos(a1)).toFloat()
            val p1y = cy + (rBase * sin(a1)).toFloat()
            val p2x = cx + (rOuter * cos(a2)).toFloat()
            val p2y = cy + (rOuter * sin(a2)).toFloat()
            val p3x = cx + (rOuter * cos(a3)).toFloat()
            val p3y = cy + (rOuter * sin(a3)).toFloat()
            val p4x = cx + (rBase * cos(a4)).toFloat()
            val p4y = cy + (rBase * sin(a4)).toFloat()
            val p5x = cx + (rBase * cos(nextA1)).toFloat()
            val p5y = cy + (rBase * sin(nextA1)).toFloat()

            if (i == 0) gearPath.moveTo(p1x, p1y) else gearPath.lineTo(p1x, p1y)
            gearPath.lineTo(p2x, p2y)
            gearPath.lineTo(p3x, p3y)
            gearPath.lineTo(p4x, p4y)
            gearPath.lineTo(p5x, p5y)
        }
        gearPath.close()

        drawPath(
            path = gearPath,
            color = tint,
            style = Stroke(width = strokePx, join = StrokeJoin.Miter)
        )
        drawCircle(
            color = tint,
            radius = rInner,
            center = Offset(cx, cy),
            style = Stroke(width = strokePx)
        )
    }
}

@Composable
private fun W10MBackArrowIcon(
    tint: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        val strokePx = 1.6.dp.toPx()
        val midY = size.height / 2f
        val leftX = size.width * 0.14f
        val rightX = size.width * 0.86f
        val head = size.width * 0.34f

        drawLine(
            color = tint,
            start = Offset(leftX, midY),
            end = Offset(rightX, midY),
            strokeWidth = strokePx,
            cap = StrokeCap.Square
        )
        val arrowHead = Path().apply {
            moveTo(leftX + head, midY - head)
            lineTo(leftX, midY)
            lineTo(leftX + head, midY + head)
        }
        drawPath(
            path = arrowHead,
            color = tint,
            style = Stroke(width = strokePx, cap = StrokeCap.Square, join = StrokeJoin.Miter)
        )
    }
}

@Preview
@Composable
private fun PreviewW10MColorsScreen() {
    initPreview(LocalContext.current)
    Theme(previewDark) {
        W10MColorsScreen { }
    }
}
