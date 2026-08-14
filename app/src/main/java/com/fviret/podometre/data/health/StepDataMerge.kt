package com.fviret.podometre.data.health

import java.time.LocalDate

/**
 * Fusionne deux sources de pas/jour par priorité : [primary] gagne pour chaque jour où elle a
 * une valeur exploitable (> 0), [secondary] ne comble que les jours où [primary] n'a rien.
 *
 * Depuis KAN-156 (élargissement), le capteur local (`SensorStepHistoryRepository`) est la source
 * **primaire** — accès direct au hardware, sans dépendre d'une app tierce. Health Connect n'est
 * plus que la source secondaire, utilisée pour combler les jours sans relevé capteur (avant la
 * première capture, permission `ACTIVITY_RECOGNITION` refusée temporairement…). Cette inversion
 * corrige le cas des OEM (Honor, Huawei, Xiaomi…) qui n'écrivent jamais dans Health Connect —
 * plutôt que de dépendre d'eux en source par défaut, l'app ne s'y fie qu'en secours.
 *
 * Factorisé depuis `ActivityViewModel` (KAN-164) pour être partagé avec `SettingsViewModel` sans
 * dupliquer le pattern de fusion capteur+HC.
 */
fun mergeStepsByDay(
    primary: Map<LocalDate, Long>,
    secondary: Map<LocalDate, Long>,
): Map<LocalDate, Long> {
    val allDates = primary.keys + secondary.keys
    return allDates.associateWith { date ->
        val primarySteps = primary[date] ?: 0L
        if (primarySteps > 0L) primarySteps else (secondary[date] ?: 0L)
    }
}

/**
 * Calcule le streak de jours consécutifs où les pas >= [goalSteps], depuis [today] en remontant.
 * Version pure de [HealthConnectRepository.computeStreak] qui accepte une map déjà fusionnée
 * (Health Connect + fallback capteur) au lieu de lire directement Health Connect.
 *
 * Factorisé depuis `ActivityViewModel` (KAN-164) — unique implémentation partagée par l'écran
 * Activité et l'écran Paramètres, pour éviter deux calculs de streak potentiellement incohérents.
 */
fun computeStreakFromMap(
    stepsByDay: Map<LocalDate, Long>,
    goalSteps: Long,
    today: LocalDate,
): Int {
    var streak = 0
    var day = today
    val limit = today.minusDays(364)
    while (day >= limit) {
        val steps = stepsByDay[day] ?: 0L
        if (steps >= goalSteps) {
            streak++
            day = day.minusDays(1)
        } else {
            break
        }
    }
    return streak
}
