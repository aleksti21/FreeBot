package io.github.aleksti21

import io.github.aleksti21.source.SteamGamesSource

fun main() {
    val cl = SteamGamesSource()
    cl.get().forEach {
        println("${it.id} --- ${it.name}")
    }
}