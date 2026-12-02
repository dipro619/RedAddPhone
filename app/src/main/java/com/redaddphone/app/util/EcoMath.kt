package com.redaddphone.app.util

data class EcoChallenge(val id: String, val title: String, val points: Int)

object EcoMath {
    private const val STRIDE_KM = 0.00075      // ~0.75 m per step
    private const val CAR_G_PER_KM = 192.0     // average passenger car, grams CO2 / km

    val challenges = listOf(
        EcoChallenge("no_plastic", "Avoid single-use plastic today", 10),
        EcoChallenge("lights_off", "Switch off lights & standby devices", 5),
        EcoChallenge("short_shower", "Keep your shower under 5 minutes", 5),
        EcoChallenge("reusable", "Use a reusable bottle or bag", 5),
        EcoChallenge("plant_meal", "Eat a plant-based or local meal", 10),
        EcoChallenge("recycle", "Sort and recycle your waste", 5),
        EcoChallenge("walk_trip", "Walk or cycle instead of riding", 10)
    )

    fun walkKm(steps: Int): Double = steps * STRIDE_KM

    /** Estimated CO2 not emitted because the distance was walked/cycled rather than driven. */
    fun co2SavedGrams(steps: Int, cyclingKm: Float): Double = (walkKm(steps) + cyclingKm) * CAR_G_PER_KM

    fun movePoints(steps: Int): Int = steps / 100

    /** 0..1: 50% step goal, 30% focus time (goal 60 min), 20% green challenges (goal 30 pts). */
    fun treeProgress(steps: Int, stepGoal: Int, focusMin: Int, ecoPoints: Int): Float {
        val s = (steps.toFloat() / stepGoal.coerceAtLeast(1)).coerceIn(0f, 1f)
        val f = (focusMin / 60f).coerceIn(0f, 1f)
        val e = (ecoPoints / 30f).coerceIn(0f, 1f)
        return 0.5f * s + 0.3f * f + 0.2f * e
    }

    fun treeStage(p: Float): String = when {
        p < 0.05f -> "Seed"
        p < 0.3f -> "Sprout"
        p < 0.6f -> "Sapling"
        p < 0.95f -> "Young tree"
        else -> "Fully grown"
    }
}

fun formatDuration(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return when {
        h > 0 -> "${h}h ${m}m"
        totalMin > 0 -> "${m}m"
        ms > 0 -> "<1m"
        else -> "0m"
    }
}
