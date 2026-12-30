package com.expressivetv.launcher.data

import org.json.JSONArray
import org.json.JSONObject

object BackupSerializer {
    private const val SCHEMA_VERSION = 1

    fun exportToJson(settings: LauncherSettings): String {
        val root = JSONObject()
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("app", "ExpressiveTV-Launcher")
        root.put("pinnedPackages", JSONArray(settings.pinnedPackages))
        root.put("hiddenPackages", JSONArray(settings.hiddenPackages.toList().sorted()))
        root.put("customOrderPackages", JSONArray(settings.customOrderPackages))
        root.put("dynamicColorEnabled", settings.dynamicColorEnabled)
        root.put("paletteId", settings.paletteId.name)
        root.put("cornerStyle", settings.cornerStyle.name)
        root.put("typographyScale", settings.typographyScale.name)
        root.put("animationSpeed", settings.animationSpeed.name)
        root.put("focusScaleStrength", settings.focusScaleStrength.name)
        root.put("iconFitMode", settings.iconFitMode.name)
        root.put("iconPaddingMode", settings.iconPaddingMode.name)
        root.put("monochromeIcons", settings.monochromeIcons)
        root.put("showFavoritesLabels", settings.showFavoritesLabels)
        root.put("showAppsAndToolsRow", settings.showAppsAndToolsRow)
        root.put("showDateOnHome", settings.showDateOnHome)
        root.put("clockFormatMode", settings.clockFormatMode.name)
        root.put("gridColumnMode", settings.gridColumnMode.name)
        root.put("privateDnsHostname", settings.privateDnsHostname)
        return root.toString(2)
    }

    fun importFromJson(
        rawJson: String,
        currentSettings: LauncherSettings
    ): Result<LauncherSettings> = runCatching {
        val trimmed = rawJson.trim()
        require(trimmed.startsWith("{")) { "Backup file is not a valid JSON object." }
        val root = JSONObject(trimmed)

        val version = root.optInt("schemaVersion", 1)
        require(version in 1..SCHEMA_VERSION) {
            "Unsupported backup schema version: $version"
        }

        val pinned = root.optStringList("pinnedPackages") ?: currentSettings.pinnedPackages
        val hidden = root.optStringList("hiddenPackages")?.toSet() ?: currentSettings.hiddenPackages
        val order = root.optStringList("customOrderPackages") ?: currentSettings.customOrderPackages

        val palette = root.optEnum<ExpressivePaletteId>("paletteId") ?: currentSettings.paletteId
        val corner = root.optEnum<CornerStyle>("cornerStyle") ?: currentSettings.cornerStyle
        val typo = root.optEnum<TypographyScale>("typographyScale") ?: currentSettings.typographyScale
        val anim = root.optEnum<AnimationSpeed>("animationSpeed") ?: currentSettings.animationSpeed
        val focus = root.optEnum<FocusScaleStrength>("focusScaleStrength")
            ?: currentSettings.focusScaleStrength
        val iconFit = root.optEnum<IconFitMode>("iconFitMode") ?: currentSettings.iconFitMode
        val iconPad = root.optEnum<IconPaddingMode>("iconPaddingMode")
            ?: currentSettings.iconPaddingMode
        val clock = root.optEnum<ClockFormatMode>("clockFormatMode")
            ?: currentSettings.clockFormatMode
        val gridCols = root.optEnum<GridColumnMode>("gridColumnMode")
            ?: currentSettings.gridColumnMode
        val dnsHost = root.optString("privateDnsHostname", currentSettings.privateDnsHostname)
            .trim()
            .ifBlank { "dns.adguard-dns.com" }

        currentSettings.copy(
            pinnedPackages = pinned.distinct(),
            hiddenPackages = hidden,
            customOrderPackages = order.distinct(),
            hasSeededFavorites = true,
            dynamicColorEnabled = root.optBoolean(
                "dynamicColorEnabled",
                currentSettings.dynamicColorEnabled
            ),
            paletteId = palette,
            cornerStyle = corner,
            typographyScale = typo,
            animationSpeed = anim,
            focusScaleStrength = focus,
            iconFitMode = iconFit,
            iconPaddingMode = iconPad,
            monochromeIcons = root.optBoolean("monochromeIcons", currentSettings.monochromeIcons),
            showFavoritesLabels = root.optBoolean(
                "showFavoritesLabels",
                currentSettings.showFavoritesLabels
            ),
            showAppsAndToolsRow = root.optBoolean(
                "showAppsAndToolsRow",
                currentSettings.showAppsAndToolsRow
            ),
            showDateOnHome = root.optBoolean("showDateOnHome", currentSettings.showDateOnHome),
            clockFormatMode = clock,
            gridColumnMode = gridCols,
            privateDnsHostname = dnsHost
        )
    }

    private fun JSONObject.optStringList(key: String): List<String>? {
        val arr = optJSONArray(key) ?: return null
        return buildList {
            for (i in 0 until arr.length()) {
                val value = arr.optString(i, "").trim()
                if (value.isNotEmpty()) add(value)
            }
        }
    }

    private inline fun <reified T : Enum<T>> JSONObject.optEnum(key: String): T? {
        val raw = optString(key, "")
        if (raw.isEmpty()) return null
        return enumValues<T>().firstOrNull { it.name == raw }
    }
}
