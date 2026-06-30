package com.reynoteja.cajaherramientas.data

import com.reynoteja.cajaherramientas.data.model.AgeResponse
import com.reynoteja.cajaherramientas.data.model.GenderResponse
import com.reynoteja.cajaherramientas.data.model.PokemonResponse
import com.reynoteja.cajaherramientas.data.model.University
import com.reynoteja.cajaherramientas.data.model.WeatherResponse
import com.reynoteja.cajaherramientas.data.model.WpPost
import retrofit2.http.GET
import retrofit2.http.Query
import retrofit2.http.Url

interface ApiService {

    @GET("https://api.genderize.io/")
    suspend fun getGender(@Query("name") name: String): GenderResponse

    @GET("https://api.agify.io/")
    suspend fun getAge(@Query("name") name: String): AgeResponse

    // Proxy de adamix que devuelve las universidades (formato hipolabs)
    @GET("https://adamix.net/proxy.php")
    suspend fun getUniversities(@Query("country") country: String): List<University>

    // Open-Meteo: clima actual de Santo Domingo, RD
    @GET("https://api.open-meteo.com/v1/forecast")
    suspend fun getWeather(
        @Query("latitude") lat: Double = 18.4861,
        @Query("longitude") lon: Double = -69.9312,
        @Query("current_weather") current: Boolean = true,
        @Query("timezone") timezone: String = "America/Santo_Domingo"
    ): WeatherResponse

    @GET
    suspend fun getPokemon(@Url url: String): PokemonResponse

    // WordPress REST API (Kinsta) - últimas noticias
    @GET("https://kinsta.com/wp-json/wp/v2/posts")
    suspend fun getWpPosts(
        @Query("per_page") perPage: Int = 3,
        @Query("_fields") fields: String = "id,link,title,excerpt"
    ): List<WpPost>
}
