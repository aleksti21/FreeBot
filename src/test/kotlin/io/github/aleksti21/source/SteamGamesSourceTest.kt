package io.github.aleksti21.source

import kotlin.test.Test
import kotlin.test.assertEquals

class SteamGamesSourceTest {
    @Test
    fun longstr() {
        assertEquals(
            Pair(
                setOf("турецкий", "арабский", "китайский (трад.)", "вьетнамский"),
                setOf("турецкий")
            ),
            SteamGamesSource.parseLanguages(" турецкий<strong>*</strong>, арабский, китайский (трад.), вьетнамский<br><strong>*</strong>озвучивание доступно на этих языках")
        )
    }

    @Test
    fun nobr() {
        assertEquals(
            Pair(
                setOf("арабский", "вьетнамский"),
                emptySet()
            ),
            SteamGamesSource.parseLanguages("арабский, вьетнамский")
        )
    }

    @Test
    fun nullstr() {
        assertEquals(
            Pair(
                emptySet(),
                emptySet()
            ),
            SteamGamesSource.parseLanguages(null)
        )
    }
}