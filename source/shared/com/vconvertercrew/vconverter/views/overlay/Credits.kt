package com.vconvertercrew.vconverter.views.overlay

data class Credit(val name: String, val role: String, val url: String)

object Credits {
    val people = listOf(
        Credit("Brenninho", "做了 V-转换器。", "https://github.com/Brenninho123"),
        Credit("FLA_Max", "提出了触摸光标的想法，并做了 LuaSlice。", "https://github.com/Fla-man-Max")
    )

    fun submenu(open: (String) -> Unit): MenuOption = MenuOption.Submenu("Credits", "V-转换器背后的人，以及里面那些点子的来源。") {
        people.map { person -> MenuOption.Action(person.name, "${person.role} Enter opens their GitHub profile.") { open(person.url) } }
    }
}
