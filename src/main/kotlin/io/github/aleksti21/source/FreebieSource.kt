package io.github.aleksti21.source

import io.github.aleksti21.domain.Freebie

interface FreebieSource {

    fun get(): List<Freebie>
}