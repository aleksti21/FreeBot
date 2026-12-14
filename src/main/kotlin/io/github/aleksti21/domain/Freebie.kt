package io.github.aleksti21.domain

data class Freebie(
    val id: String,
    val type: FreebieType,
    val link: String,
    val imageLink: String,
    val name: String,
    val description: String,
    val baseGameNameId: String? = null,
    val coop: Boolean? = null,
    val languages: Set<String> = emptySet(),
    val voiceActing: Set<String> = emptySet(),
)
