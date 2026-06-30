package com.reynoteja.cajaherramientas.data.model

import com.google.gson.annotations.SerializedName

/* ---------- Genderize ---------- */
data class GenderResponse(
    val name: String?,
    val gender: String?,        // "male" | "female" | null
    val probability: Double?,
    val count: Int?
)

/* ---------- Agify ---------- */
data class AgeResponse(
    val name: String?,
    val age: Int?,
    val count: Int?
)

/* ---------- Universities (adamix proxy) ---------- */
data class University(
    val name: String?,
    @SerializedName("alpha_two_code") val alphaTwoCode: String?,
    val country: String?,
    val domains: List<String>?,
    @SerializedName("web_pages") val webPages: List<String>?
)

/* ---------- Open-Meteo (clima) ---------- */
data class WeatherResponse(
    @SerializedName("current_weather") val currentWeather: CurrentWeather?
)

data class CurrentWeather(
    val temperature: Double?,
    val windspeed: Double?,
    @SerializedName("weathercode") val weatherCode: Int?,
    val time: String?
)

/* ---------- PokeAPI ---------- */
data class PokemonResponse(
    val id: Int?,
    val name: String?,
    @SerializedName("base_experience") val baseExperience: Int?,
    val sprites: Sprites?,
    val abilities: List<AbilitySlot>?,
    val cries: Cries?
)

data class Sprites(
    @SerializedName("front_default") val frontDefault: String?,
    val other: OtherSprites?
)

data class OtherSprites(
    @SerializedName("official-artwork") val officialArtwork: OfficialArtwork?
)

data class OfficialArtwork(
    @SerializedName("front_default") val frontDefault: String?
)

data class AbilitySlot(val ability: NamedApiResource?)
data class NamedApiResource(val name: String?, val url: String?)

data class Cries(
    val latest: String?,
    val legacy: String?
)

/* ---------- WordPress REST API ---------- */
data class WpPost(
    val id: Int?,
    val link: String?,
    val title: RenderedText?,
    val excerpt: RenderedText?
)

data class RenderedText(val rendered: String?)
