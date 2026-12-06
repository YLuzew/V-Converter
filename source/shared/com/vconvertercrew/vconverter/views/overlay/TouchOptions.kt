package com.vconvertercrew.vconverter.views.overlay

import com.vconvertercrew.vtouch.VTouch
import com.vconvertercrew.vtouch.VTouchMode

object TouchOptions {
    const val MODE = "touchMode"
    const val OPACITY = "touchOpacity"
    const val GESTURES = "editorGestures"
    const val SWIPE = "swipeBack"
    const val FLICK = "touchFlick"

    fun load(fallbackMode: VTouchMode = VTouchMode.HITBOX, get: (String) -> String?) {
        VTouch.mode = get(MODE)?.takeIf { it.isNotBlank() }?.let { VTouchMode.parse(it) } ?: fallbackMode
        get(OPACITY)?.toFloatOrNull()?.let { VTouch.opacity = it.coerceIn(0f, 1f) }
        get(GESTURES)?.toBooleanStrictOrNull()?.let { VTouch.editorGestures = it }
        get(SWIPE)?.toBooleanStrictOrNull()?.let { VTouch.swipeBack = it }
        get(FLICK)?.toBooleanStrictOrNull()?.let { VTouch.flick = it }
    }

    fun submenu(save: (String, String) -> Unit): MenuOption.Submenu = MenuOption.Submenu(
        "触摸操作",
        "试玩的判定区或虚拟按键、编辑器里的双指缩放和双指拖动，以及菜单里右滑返回。"
    ) {
        listOf(
            MenuOption.Stepper("试玩操作方式", "判定区会把屏幕分成 4 条轨道，和 FNF 手机版一样；虚拟按键显示 4 个方向按钮；关闭后只剩键盘。", { VTouch.mode.label }) { direction ->
                val all = VTouchMode.entries
                VTouch.mode = all[((VTouch.mode.ordinal + direction) % all.size + all.size) % all.size]
                save(MODE, VTouch.mode.name)
            },
            MenuOption.Stepper("按键透明度", "游玩时判定区或按键有多明显。", { VTouch.opacityLabel }) { direction ->
                VTouch.changeOpacity(direction)
                save(OPACITY, VTouch.opacity.toString())
            },
            MenuOption.Toggle("编辑器手势", "在谱面、舞台和角色编辑器里双指缩放、双指拖动画面。长按音符或事件可以调出它的菜单。", { VTouch.editorGestures }) {
                VTouch.editorGestures = it
                save(GESTURES, it.toString())
            },
            MenuOption.Toggle("右滑返回", "在菜单里向右滑返回。", { VTouch.swipeBack }) {
                VTouch.swipeBack = it
                save(SWIPE, it.toString())
            },
            MenuOption.Toggle("快速滑动翻页", "在菜单里快速一划，会再多滚几项。", { VTouch.flick }) {
                VTouch.flick = it
                save(FLICK, it.toString())
            },
            MenuOption.Action("Touch Engine: ${VTouch.backend}", "V-Touch 在它的 C++ 引擎里读取每一根手指；网页版跑的是同一套引擎的 Kotlin 实现。") {}
        )
    }
}
