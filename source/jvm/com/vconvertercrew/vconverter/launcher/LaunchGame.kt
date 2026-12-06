package com.vconvertercrew.vconverter.launcher

enum class LaunchGame(
    val id: Int,
    val title: String,
    val engine: String,
    val packages: List<String>,
    val storePackage: String?,
    val download: String,
    val androidDownload: String,
    val metaFile: String
) {
    FUNKIN(
        0,
        "Friday Night Funkin'",
        "vslice",
        listOf("me.funkin.fnf"),
        "me.funkin.fnf",
        "https://ninja-muffin24.itch.io/funkin",
        "https://play.google.com/store/apps/details?id=me.funkin.fnf",
        "_polymod_meta.json"
    ),
    PSYCH(
        1,
        "Psych Engine",
        "psych",
        listOf("me.funkin.psychengine", "com.shadowmario.psychengine"),
        null,
        "https://github.com/ShadowMario/FNF-PsychEngine/releases",
        "https://github.com/BrenninhoTools/FNF-PsychEngine-Mobile/releases",
        "pack.json"
    ),
    LUASLICE(
        2,
        "LuaSlice",
        "luaslice",
        listOf("me.luaslice"),
        null,
        "https://github.com/Fla-man-Max/LuaSlice/releases/latest",
        "https://github.com/Fla-man-Max/LuaSlice/releases/latest",
        "_polymod_meta.json"
    );

    val testLabel: String get() = "在 $title 里试玩"

    val testNote: String get() = "把模组放进 $title 的 mods 文件夹并切到游戏。"

    val turnOn: String get() = when (this) {
        FUNKIN -> "在它的 Mods 菜单里把这个模组打开。"
        PSYCH -> "已经打开了；在主菜单进 Mods 可以调它的顺序。"
        LUASLICE -> "在 LuaSlice 的 Mods 菜单里打开这个模组，脚本才会加载。"
    }

    fun downloadFor(device: LaunchDevice): String = when (device) {
        LaunchDevice.ANDROID -> androidDownload
        LaunchDevice.WINDOWS, LaunchDevice.MAC, LaunchDevice.LINUX -> download
    }

    val androidDocuments: String? get() = when (this) {
        FUNKIN, LUASLICE -> "${packages.first()}.docprovider"
        PSYCH -> null
    }

    companion object {
        const val FUNKIN_PACKAGE = "me.funkin.fnf"

        fun forEngine(key: String): LaunchGame? = entries.firstOrNull { it.engine.equals(key, ignoreCase = true) }

        fun allPackages(): List<String> = entries.flatMap { it.packages }.distinct()
    }
}

enum class LaunchDevice {
    WINDOWS, MAC, LINUX, ANDROID;

    companion object {
        fun desktop(os: String = System.getProperty("os.name").orEmpty()): LaunchDevice = os.lowercase().let {
            when {
                it.contains("win") -> WINDOWS
                it.contains("mac") || it.contains("darwin") -> MAC
                else -> LINUX
            }
        }
    }
}
