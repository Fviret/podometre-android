package com.fviret.podometre.ui.activity

import com.fviret.podometre.data.weather.DailyForecast
import com.fviret.podometre.data.weather.HourlyForecast
import java.time.LocalDate

/**
 * Centralise toutes les valeurs mock retournées par [ActivityViewModel] quand l'app tourne
 * sur émulateur ([com.fviret.podometre.util.isEmulator]).
 *
 * Sur le modèle de `HealthConnectEmulatorMocks` (KAN-160), ce fichier regroupe les données
 * mock auparavant éparpillées en constantes/fonctions top-level et méthodes privées
 * d'[ActivityViewModel] (pas, météo, coordonnées Paris…).
 *
 * Aucune valeur mock n'a été modifiée par ce refactor (KAN-167) : uniquement leur organisation.
 */
internal object EmulatorActivityMocks {

    /** Pas mockés par décalage en jours (0 = aujourd'hui) pour l'émulateur. */
    val STEPS_BY_OFFSET = mapOf(
        0 to 7_430L,
        -1 to 6_200L,
        -2 to 9_100L,
        -3 to 4_850L,
        -4 to 11_200L,
        -5 to 7_760L,
        -6 to 3_100L,
    )

    /** Génère un nombre de pas réaliste pour un jour donné sur émulateur (déterministe par jour). */
    fun stepsForDay(date: LocalDate): Long {
        val seed = date.dayOfMonth + date.monthValue * 31
        val bases = longArrayOf(3_200, 8_500, 6_700, 11_200, 4_900, 9_800, 7_100, 5_500, 12_000, 2_800)
        return bases[seed % bases.size]
    }

    /** Coordonnées mockées pour l'émulateur (Paris). */
    const val LATITUDE = 48.8566
    const val LONGITUDE = 2.3522

    /**
     * Prévisions météo mock sur 7 jours glissants pour l'émulateur.
     * Codes WMO variés pour tester tous les emojis et cas de précipitations.
     */
    fun dailyForecasts(): List<DailyForecast> {
        val today = LocalDate.now()
        val codes  = listOf(0, 1, 3, 61, 80, 2, 95)
        val maxT   = listOf(24.0, 22.0, 19.0, 17.0, 21.0, 25.0, 23.0)
        val minT   = listOf(14.0, 13.0, 11.0, 10.0, 12.0, 15.0, 14.0)
        val precip = listOf(0.0, 0.0, 0.0, 5.2, 1.8, 0.0, 3.0)
        return List(7) { i ->
            DailyForecast(
                date = today.plusDays(i.toLong()),
                weatherCode = codes[i],
                tempMaxCelsius = maxT[i],
                tempMinCelsius = minT[i],
                precipitationMm = precip[i],
                hourlyForecasts = hourlyForecasts(codes[i], minT[i], maxT[i]),
            )
        }
    }

    /**
     * Génère des créneaux horaires mock (0h–23h) pour l'émulateur.
     * La température évolue entre [minT] et [maxT] selon une courbe sinusoïdale simplifiée.
     */
    fun hourlyForecasts(
        dayCode: Int,
        minT: Double,
        maxT: Double,
    ): List<HourlyForecast> = List(24) { h ->
        val ratio = ((h - 6).coerceIn(0, 12) / 12.0)
        val temp = minT + (maxT - minT) * ratio
        val precip = if (dayCode in 51..99) (20 + h % 3 * 10).coerceAtMost(80) else 0
        HourlyForecast(
            hour = h,
            tempCelsius = temp,
            weatherCode = dayCode,
            precipProbability = precip,
        )
    }
}
