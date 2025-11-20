package com.example.cocktailbar

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import android.graphics.Bitmap
import android.graphics.BitmapFactory

object CocktailNetwork {

    // Поиск коктейлей по названию
    suspend fun searchCocktails(query: String): List<Cocktail> = withContext(Dispatchers.IO) {
        try {
            val urlString = "https://www.thecocktaildb.com/api/json/v1/1/search.php?s=$query"
            println("Запрос к: $urlString")

            val url = URL(urlString)
            val connection = url.openConnection() as HttpURLConnection
            connection.requestMethod = "GET"
            connection.connectTimeout = 10000
            connection.readTimeout = 10000
            connection.connect()

            val responseCode = connection.responseCode
            println("Код ответа: $responseCode")

            if (responseCode == HttpURLConnection.HTTP_OK) {
                val inputStream = connection.inputStream
                val response = inputStream.bufferedReader().use { it.readText() }
                println("Ответ: $response")

                val cocktails = parseCocktailsResponse(response)
                println("Распаршено коктейлей: ${cocktails.size}")
                return@withContext cocktails
            } else {
                println("Ошибка HTTP: $responseCode")
                return@withContext emptyList()
            }
        } catch (e: Exception) {
            println("Ошибка сети: ${e.message}")
            e.printStackTrace()
            return@withContext emptyList()
        }
    }

    // Парсинг JSON ответа
    private fun parseCocktailsResponse(jsonResponse: String): List<Cocktail> {
        val cocktails = mutableListOf<Cocktail>()
        try {
            val jsonObject = JSONObject(jsonResponse)
            val drinksArray = jsonObject.optJSONArray("drinks")

            if (drinksArray != null) {
                for (i in 0 until drinksArray.length()) {
                    val drink = drinksArray.getJSONObject(i)
                    val cocktail = Cocktail(
                        id = drink.getLong("idDrink").toLong(),
                        name = drink.getString("strDrink"),
                        imageUrl = drink.getString("strDrinkThumb"),
                        instructions = drink.getString("strInstructions") ?: "No instructions"
                    )
                    cocktails.add(cocktail)
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
        return cocktails
    }

    // Загрузка картинки
    suspend fun downloadImage(url: String): Bitmap? = withContext(Dispatchers.IO) {
        return@withContext try {
            val connection = URL(url).openConnection() as HttpURLConnection
            connection.doInput = true
            connection.connect()
            val inputStream = connection.inputStream
            BitmapFactory.decodeStream(inputStream)
        } catch (e: Exception) {
            null
        }
    }
}