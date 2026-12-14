package io.github.aleksti21.notifier

import io.github.aleksti21.domain.Freebie

interface Notifier {

    fun post(chatId: Long, freebie: Freebie)
}