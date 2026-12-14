package io.github.aleksti21.source

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SearchDto(val items: List<AppInSearchDto> = emptyList())

@Serializable
data class AppInSearchDto(val logo: String)

@Serializable
data class FullGameDto(@SerialName("appid") val id: String)

@Serializable
data class CategoriesDto(val id: Int)

@Serializable
data class DataDto(val data: ItemDto? = null)

@Serializable
data class ItemDto(val type: String,
                   val name: String,
                   @SerialName("short_description") val desc: String = "",
                   val fullgame: FullGameDto? = null,
                   @SerialName("supported_languages") val languages: String?=null,
                   @SerialName("header_image") val image: String,
                   val categories: List<CategoriesDto> = emptyList())