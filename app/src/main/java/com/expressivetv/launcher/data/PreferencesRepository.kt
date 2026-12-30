package com.expressivetv.launcher.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.io.IOException

private val Context.launcherDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "expressive_tv_prefs"
)

class PreferencesRepository(private val context: Context) {

    private object Keys {
        val PINNED_PACKAGES = stringPreferencesKey("pinned_packages_json")
        val HIDDEN_PACKAGES = stringPreferencesKey("hidden_packages_json")
        val CUSTOM_ORDER_PACKAGES = stringPreferencesKey("custom_order_packages_json")
        val HAS_SEEDED_FAVORITES = booleanPreferencesKey("has_seeded_favorites")
        val DYNAMIC_COLOR_ENABLED = booleanPreferencesKey("dynamic_color_enabled")
        val PALETTE_ID = stringPreferencesKey("palette_id")
        val CORNER_STYLE = stringPreferencesKey("corner_style")
        val TYPOGRAPHY_SCALE = stringPreferencesKey("typography_scale")
        val ANIMATION_SPEED = stringPreferencesKey("animation_speed")
        val FOCUS_SCALE_STRENGTH = stringPreferencesKey("focus_scale_strength")
        val WALLPAPER_PATH = stringPreferencesKey("wallpaper_path")
        val WALLPAPER_LABEL = stringPreferencesKey("wallpaper_label")
        val DYN_PRIMARY = longPreferencesKey("dyn_primary")
        val DYN_SECONDARY = longPreferencesKey("dyn_secondary")
        val DYN_BG = longPreferencesKey("dyn_bg")
        val DYN_SURFACE = longPreferencesKey("dyn_surface")
        val DYN_SURFACE_HIGH = longPreferencesKey("dyn_surface_high")
        val ICON_FIT_MODE = stringPreferencesKey("icon_fit_mode")
        val ICON_PADDING_MODE = stringPreferencesKey("icon_padding_mode")
        val MONOCHROME_ICONS = booleanPreferencesKey("monochrome_icons")
        val SHOW_FAVORITES_LABELS = booleanPreferencesKey("show_favorites_labels")
        val SHOW_APPS_TOOLS_ROW = booleanPreferencesKey("show_apps_tools_row")
        val SHOW_DATE_ON_HOME = booleanPreferencesKey("show_date_on_home")
        val CLOCK_FORMAT_MODE = stringPreferencesKey("clock_format_mode")
        val GRID_COLUMN_MODE = stringPreferencesKey("grid_column_mode")
        val PRIVATE_DNS_HOSTNAME = stringPreferencesKey("private_dns_hostname")
        val HAS_COMPLETED_ONBOARDING = booleanPreferencesKey("has_completed_onboarding")
        val UPDATE_SNOOZE_UNTIL = longPreferencesKey("update_snooze_until_millis")
        val UPDATE_SNOOZED_TAG = stringPreferencesKey("update_snoozed_tag")
        val UPDATE_SNOOZE_MINUTES = longPreferencesKey("update_snooze_minutes")
        val LAST_UPDATE_CHECK = longPreferencesKey("last_update_check_millis")
    }

    val settingsFlow: Flow<LauncherSettings> = context.launcherDataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { prefs -> prefs.toLauncherSettings() }

    suspend fun updatePinnedPackages(packages: List<String>, seeded: Boolean = true) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PINNED_PACKAGES] = encodeList(packages.distinct())
            prefs[Keys.HAS_SEEDED_FAVORITES] = seeded
        }
    }

    suspend fun updateHiddenPackages(packages: Set<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.HIDDEN_PACKAGES] = encodeList(packages.toList().sorted())
        }
    }

    suspend fun updateCustomOrder(packages: List<String>) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_ORDER_PACKAGES] = encodeList(packages.distinct())
        }
    }

    suspend fun setDynamicColorEnabled(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.DYNAMIC_COLOR_ENABLED] = enabled
        }
    }

    suspend fun setPalette(paletteId: ExpressivePaletteId) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PALETTE_ID] = paletteId.name
        }
    }

    suspend fun setCornerStyle(style: CornerStyle) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.CORNER_STYLE] = style.name
        }
    }

    suspend fun setTypographyScale(scale: TypographyScale) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.TYPOGRAPHY_SCALE] = scale.name
        }
    }

    suspend fun setAnimationSpeed(speed: AnimationSpeed) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ANIMATION_SPEED] = speed.name
        }
    }

    suspend fun setFocusScaleStrength(strength: FocusScaleStrength) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.FOCUS_SCALE_STRENGTH] = strength.name
        }
    }

    suspend fun setWallpaper(
        path: String?,
        label: String?,
        dynamicColors: DynamicPaletteColors?
    ) {
        context.launcherDataStore.edit { prefs ->
            if (path == null) {
                prefs.remove(Keys.WALLPAPER_PATH)
                prefs.remove(Keys.WALLPAPER_LABEL)
                prefs.remove(Keys.DYN_PRIMARY)
                prefs.remove(Keys.DYN_SECONDARY)
                prefs.remove(Keys.DYN_BG)
                prefs.remove(Keys.DYN_SURFACE)
                prefs.remove(Keys.DYN_SURFACE_HIGH)
            } else {
                prefs[Keys.WALLPAPER_PATH] = path
                if (label != null) prefs[Keys.WALLPAPER_LABEL] = label
                else prefs.remove(Keys.WALLPAPER_LABEL)

                if (dynamicColors != null) {
                    prefs[Keys.DYN_PRIMARY] = dynamicColors.primaryArgb
                    prefs[Keys.DYN_SECONDARY] = dynamicColors.secondaryArgb
                    prefs[Keys.DYN_BG] = dynamicColors.backgroundArgb
                    prefs[Keys.DYN_SURFACE] = dynamicColors.surfaceArgb
                    prefs[Keys.DYN_SURFACE_HIGH] = dynamicColors.surfaceContainerHighArgb
                }
            }
        }
    }

    suspend fun setIconFitMode(mode: IconFitMode) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ICON_FIT_MODE] = mode.name
        }
    }

    suspend fun setIconPaddingMode(mode: IconPaddingMode) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.ICON_PADDING_MODE] = mode.name
        }
    }

    suspend fun setMonochromeIcons(enabled: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.MONOCHROME_ICONS] = enabled
        }
    }

    suspend fun setShowFavoritesLabels(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_FAVORITES_LABELS] = show
        }
    }

    suspend fun setShowAppsAndToolsRow(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_APPS_TOOLS_ROW] = show
        }
    }

    suspend fun setShowDateOnHome(show: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.SHOW_DATE_ON_HOME] = show
        }
    }

    suspend fun setClockFormatMode(mode: ClockFormatMode) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.CLOCK_FORMAT_MODE] = mode.name
        }
    }

    suspend fun setGridColumnMode(mode: GridColumnMode) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.GRID_COLUMN_MODE] = mode.name
        }
    }

    suspend fun setPrivateDnsHostname(hostname: String) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PRIVATE_DNS_HOSTNAME] = hostname
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.HAS_COMPLETED_ONBOARDING] = completed
        }
    }

    suspend fun setUpdateSnooze(versionTag: String, snoozeUntilMillis: Long, minutes: Int) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.UPDATE_SNOOZED_TAG] = versionTag
            prefs[Keys.UPDATE_SNOOZE_UNTIL] = snoozeUntilMillis
            prefs[Keys.UPDATE_SNOOZE_MINUTES] = minutes.toLong()
        }
    }

    suspend fun clearUpdateSnooze() {
        context.launcherDataStore.edit { prefs ->
            prefs.remove(Keys.UPDATE_SNOOZE_UNTIL)
            prefs.remove(Keys.UPDATE_SNOOZED_TAG)
        }
    }

    suspend fun setUpdateSnoozeMinutes(minutes: Int) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.UPDATE_SNOOZE_MINUTES] = minutes.toLong()
        }
    }

    suspend fun setLastUpdateCheckMillis(timestampMillis: Long) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.LAST_UPDATE_CHECK] = timestampMillis
        }
    }

    suspend fun applyImportedSettings(settings: LauncherSettings) {
        context.launcherDataStore.edit { prefs ->
            prefs[Keys.PINNED_PACKAGES] = encodeList(settings.pinnedPackages.distinct())
            prefs[Keys.HIDDEN_PACKAGES] = encodeList(settings.hiddenPackages.toList().sorted())
            prefs[Keys.CUSTOM_ORDER_PACKAGES] = encodeList(settings.customOrderPackages.distinct())
            prefs[Keys.HAS_SEEDED_FAVORITES] = true
            prefs[Keys.DYNAMIC_COLOR_ENABLED] = settings.dynamicColorEnabled
            prefs[Keys.PALETTE_ID] = settings.paletteId.name
            prefs[Keys.CORNER_STYLE] = settings.cornerStyle.name
            prefs[Keys.TYPOGRAPHY_SCALE] = settings.typographyScale.name
            prefs[Keys.ANIMATION_SPEED] = settings.animationSpeed.name
            prefs[Keys.FOCUS_SCALE_STRENGTH] = settings.focusScaleStrength.name
            prefs[Keys.ICON_FIT_MODE] = settings.iconFitMode.name
            prefs[Keys.ICON_PADDING_MODE] = settings.iconPaddingMode.name
            prefs[Keys.MONOCHROME_ICONS] = settings.monochromeIcons
            prefs[Keys.SHOW_FAVORITES_LABELS] = settings.showFavoritesLabels
            prefs[Keys.SHOW_APPS_TOOLS_ROW] = settings.showAppsAndToolsRow
            prefs[Keys.SHOW_DATE_ON_HOME] = settings.showDateOnHome
            prefs[Keys.CLOCK_FORMAT_MODE] = settings.clockFormatMode.name
            prefs[Keys.GRID_COLUMN_MODE] = settings.gridColumnMode.name
            prefs[Keys.PRIVATE_DNS_HOSTNAME] = settings.privateDnsHostname
        }
    }

    private fun Preferences.toLauncherSettings(): LauncherSettings {
        val dynPrimary = this[Keys.DYN_PRIMARY]
        val dynSecondary = this[Keys.DYN_SECONDARY]
        val dynBg = this[Keys.DYN_BG]
        val dynSurface = this[Keys.DYN_SURFACE]
        val dynSurfaceHigh = this[Keys.DYN_SURFACE_HIGH]

        val dynamicPalette = if (
            dynPrimary != null &&
            dynSecondary != null &&
            dynBg != null &&
            dynSurface != null &&
            dynSurfaceHigh != null
        ) {
            DynamicPaletteColors(
                primaryArgb = dynPrimary,
                secondaryArgb = dynSecondary,
                backgroundArgb = dynBg,
                surfaceArgb = dynSurface,
                surfaceContainerHighArgb = dynSurfaceHigh
            )
        } else {
            null
        }

        return LauncherSettings(
            pinnedPackages = decodeList(this[Keys.PINNED_PACKAGES]),
            hiddenPackages = decodeList(this[Keys.HIDDEN_PACKAGES]).toSet(),
            customOrderPackages = decodeList(this[Keys.CUSTOM_ORDER_PACKAGES]),
            hasSeededFavorites = this[Keys.HAS_SEEDED_FAVORITES] ?: false,
            dynamicColorEnabled = this[Keys.DYNAMIC_COLOR_ENABLED] ?: false,
            paletteId = enumByName(this[Keys.PALETTE_ID], ExpressivePaletteId.CORAL_SUNSET),
            cornerStyle = enumByName(this[Keys.CORNER_STYLE], CornerStyle.SQUIRCLE),
            typographyScale = enumByName(
                this[Keys.TYPOGRAPHY_SCALE],
                TypographyScale.EXPRESSIVE_BOLD
            ),
            animationSpeed = enumByName(this[Keys.ANIMATION_SPEED], AnimationSpeed.FAST),
            focusScaleStrength = enumByName(
                this[Keys.FOCUS_SCALE_STRENGTH],
                FocusScaleStrength.EXPRESSIVE
            ),
            wallpaperPath = this[Keys.WALLPAPER_PATH],
            wallpaperLabel = this[Keys.WALLPAPER_LABEL],
            dynamicPalette = dynamicPalette,
            iconFitMode = enumByName(this[Keys.ICON_FIT_MODE], IconFitMode.CONTAIN),
            iconPaddingMode = enumByName(this[Keys.ICON_PADDING_MODE], IconPaddingMode.STANDARD),
            monochromeIcons = this[Keys.MONOCHROME_ICONS] ?: false,
            showFavoritesLabels = this[Keys.SHOW_FAVORITES_LABELS] ?: true,
            showAppsAndToolsRow = this[Keys.SHOW_APPS_TOOLS_ROW] ?: true,
            showDateOnHome = this[Keys.SHOW_DATE_ON_HOME] ?: true,
            clockFormatMode = enumByName(this[Keys.CLOCK_FORMAT_MODE], ClockFormatMode.SYSTEM),
            gridColumnMode = enumByName(this[Keys.GRID_COLUMN_MODE], GridColumnMode.AUTO),
            privateDnsHostname = this[Keys.PRIVATE_DNS_HOSTNAME] ?: "dns.adguard-dns.com",
            hasCompletedOnboarding = this[Keys.HAS_COMPLETED_ONBOARDING] ?: false,
            updateSnoozeUntilMillis = this[Keys.UPDATE_SNOOZE_UNTIL] ?: 0L,
            updateSnoozedTag = this[Keys.UPDATE_SNOOZED_TAG],
            updateSnoozeMinutes = (this[Keys.UPDATE_SNOOZE_MINUTES] ?: 10L).toInt().let {
                if (it == 30) 30 else 10
            },
            lastUpdateCheckMillis = this[Keys.LAST_UPDATE_CHECK] ?: 0L
        )
    }

    private fun encodeList(values: List<String>): String = JSONArray(values).toString()

    private fun decodeList(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i, "")
                    if (item.isNotEmpty()) add(item)
                }
            }
        }.getOrDefault(emptyList())
    }

    private inline fun <reified T : Enum<T>> enumByName(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return enumValues<T>().firstOrNull { it.name == raw } ?: fallback
    }
}
