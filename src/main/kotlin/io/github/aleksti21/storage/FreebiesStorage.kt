package io.github.aleksti21.storage

interface FreebiesStorage {

    fun load(): Set<String>
    fun save(ids: Set<String>)
}