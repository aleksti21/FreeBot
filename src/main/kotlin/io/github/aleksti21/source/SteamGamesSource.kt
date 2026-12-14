package io.github.aleksti21.source

import io.github.aleksti21.domain.Freebie
import io.github.aleksti21.domain.FreebieType
import kotlinx.serialization.json.Json
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Duration

class SteamGamesSource(val countryCode: String = "ru", val language: String = "russian") : FreebieSource {

    private val client = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10)).build()
    private val json = Json { ignoreUnknownKeys = true }

    private fun connect(link: String): String? {
        val request = HttpRequest.newBuilder(URI.create(link)).GET().timeout(
            Duration.ofSeconds(15)
        ).build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        if (response.statusCode() != 200) {
            System.err.println("HTTP ${response.statusCode()}")
            return null
        }
        return response.body()
    }

    override fun get(): List<Freebie> {
        val list = mutableListOf<Freebie>()

        val body =
            connect("https://store.steampowered.com/search/results/?query&maxprice=free&specials=1&cc=$countryCode&json=1")
                ?: return emptyList()
        val search = json.decodeFromString<SearchDto>(body)

        for ((logo) in search.items) {
            val id = appIdRegex.find(logo)?.groupValues?.get(1) ?: continue
            try {
                val body =
                    connect("https://store.steampowered.com/api/appdetails?appids=$id&l=$language&cc=$countryCode")
                        ?: continue
                val map = json.decodeFromString<Map<String, DataDto>>(body)
                val wrapper = map[id]?.data ?: continue

                val type = when (wrapper.type) {
                    "game" -> FreebieType.GAME
                    "dlc" -> FreebieType.DLC
                    else -> null
                } ?: continue

                val (languages, voiceActing) = parseLanguages(wrapper.languages)

                list.add(
                    Freebie(
                        id = id,
                        type = type,
                        link = "https://store.steampowered.com/app/$id/",
                        imageLink = wrapper.image,
                        name = wrapper.name,
                        description = wrapper.desc,
                        baseGameNameId = wrapper.fullgame?.id,
                        coop = wrapper.categories.any { it.id == ONLINE_COOP_CATEGORY_ID },
                        languages = languages,
                        voiceActing = voiceActing
                    )
                )
            } catch (e: Exception) {
                System.err.println("Failed to load app $id: ${e.message}")
            }
        }
        return list
    }

    companion object {
        private val appIdRegex = Regex("""/apps/(\d+)/""")
        private const val ONLINE_COOP_CATEGORY_ID = 38

        internal fun parseLanguages(raw: String?): Pair<Set<String>, Set<String>> {
            if (raw.isNullOrBlank()) return Pair(emptySet(), emptySet())

            val languages = mutableSetOf<String>()
            val voiceActing = mutableSetOf<String>()

            val items = raw.substringBefore("<br>").split(',')
            for (item in items) {
                var t = item.trim()
                if (t.contains("<strong>*</strong>")) {
                    t = t.replace("<strong>*</strong>", "")
                    if (t.isNotEmpty()) voiceActing.add(t)
                }
                if (t.isNotEmpty()) languages.add(t)
            }

            return Pair(languages, voiceActing)
        }
    }
}