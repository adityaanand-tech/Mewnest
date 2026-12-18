package com.mewnest.pet.game

/**
 * Available food items and their stat effects from [GameBalance].
 * Pure Kotlin (no Android imports).
 */
enum class FoodType(
    val label: String,
    val hungerGain: Float,
    val happinessGain: Float,
    val energyCost: Float
) {
    TREAT(
        label = "Treat",
        hungerGain = GameBalance.FOOD_TREAT_HUNGER_GAIN,
        happinessGain = GameBalance.FOOD_TREAT_HAPPINESS_GAIN,
        energyCost = GameBalance.FOOD_TREAT_ENERGY_COST
    ),
    KIBBLE(
        label = "Kibble",
        hungerGain = GameBalance.FOOD_KIBBLE_HUNGER_GAIN,
        happinessGain = GameBalance.FOOD_KIBBLE_HAPPINESS_GAIN,
        energyCost = GameBalance.FOOD_KIBBLE_ENERGY_COST
    ),
    FISH(
        label = "Fish",
        hungerGain = GameBalance.FOOD_FISH_HUNGER_GAIN,
        happinessGain = GameBalance.FOOD_FISH_HAPPINESS_GAIN,
        energyCost = GameBalance.FOOD_FISH_ENERGY_COST
    )
}

object FeedAction {
    fun apply(stats: PetStats, food: FoodType): PetStats = stats.copy(
        hunger = stats.hunger + food.hungerGain,
        happiness = stats.happiness + food.happinessGain,
        energy = stats.energy - food.energyCost
    ).clamped()
}
