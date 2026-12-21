package com.example.rideagent

import java.util.Locale

object RideMatcher {
    val defaultCities = listOf("Lahore", "Islamabad", "Rawalpindi", "Karachi", "Faisalabad", "Multan", "Peshawar")
    fun cityFor(address: String, cities: List<String>): String? {
        val text = address.lowercase(Locale.ROOT)
        return cities.map { it.trim().lowercase(Locale.ROOT) }.filter { it.isNotEmpty() }
            .distinct().filter { city ->
                Regex("(?<![\\p{L}\\p{N}])" + Regex.escape(city) + "(?![\\p{L}\\p{N}])").containsMatchIn(text)
            }.singleOrNull()
    }
    fun isIntercity(pickup: String, destination: String, cities: List<String>): Boolean {
        val from = cityFor(pickup, cities) ?: return false
        val to = cityFor(destination, cities) ?: return false
        return from != to
    }
}
