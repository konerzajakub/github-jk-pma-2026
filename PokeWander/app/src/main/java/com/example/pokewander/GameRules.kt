package com.example.pokewander

object GameRules {
    const val TOTAL_POKEMON = 151
    const val START_POKEBALLS = 10
    const val POKEBALLS_PER_DROP = 3
    const val INVENTORY_CAPACITY = 30

    const val EVENT_MIN_DELAY_MS = 10_000L
    const val EVENT_MAX_DELAY_MS = 30_000L
    const val POKEMON_EVENT_CHANCE = 0.7
    const val EVENT_DURATION_MS = 10_000L

    const val CATCH_BASE_CHANCE = 0.40
    const val CATCH_CHANCE_STEP = 0.05
    const val THROW_DURATION_MS = 1_500L
}
