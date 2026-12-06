
package com.vconvertercrew.vconverter.convert.chart

object PsychEventIds {
    val vsliceEvents = setOf("FocusCamera", "PlayAnimation", "ScrollSpeed", "SetCameraBop", "SetHealthIcon", "SetTargetBopSpeed", "ZoomCamera")

    fun idFor(name: String): String {
        val pascal = name.split(Regex("[^A-Za-z0-9]+")).filter { it.isNotEmpty() }
            .joinToString("") { it.replaceFirstChar { c -> c.uppercaseChar() } }
            .ifEmpty { "PsychEvent" }
        val id = if (pascal.first().isDigit()) "Event$pascal" else pascal
        return if (id in vsliceEvents) "Psych$id" else id
    }

    val scriptedEvents = listOf("添加镜头缩放", "替换待机动画", "切换角色", "播放音效", "屏幕震动", "设置属性")

    private fun compact(name: String): String = name.trim().lowercase().filter { it != ' ' && it != '_' && it != '-' }

    fun scriptedName(name: String): String? = compact(name).let { key -> scriptedEvents.firstOrNull { compact(it) == key } }

    fun className(name: String): String = idFor(name).let { if (it.endsWith("事件")) it else it + "事件" }
}
