package com.example.pokewander

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pokewander.data.PokemonRepository
import com.example.pokewander.data.Species
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random

/**
 * State of the catch screen. It lives outside the Activity, so rotating the phone
 * keeps the catch chance and does not interrupt a throw in progress.
 */
class CatchViewModel(
    private val repository: PokemonRepository,
    speciesId: Int
) : ViewModel() {

    enum class Status { LOADING, READY, THROWING, BROKE_FREE, NO_POKEBALLS, CAUGHT }

    data class State(
        val species: Species? = null,
        val chance: Double = GameRules.CATCH_BASE_CHANCE,
        val status: Status = Status.LOADING
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state.asStateFlow()

    private var throwJob: Job? = null

    init {
        viewModelScope.launch {
            val species = repository.getSpecies(speciesId)
            _state.update { it.copy(species = species, status = Status.READY) }
        }
    }

    fun throwPokeball() {
        val species = _state.value.species ?: return
        // One throw at a time, even when the button is tapped twice quickly.
        if (throwJob?.isActive == true) return

        throwJob = viewModelScope.launch {
            if (!repository.usePokeball()) {
                _state.update { it.copy(status = Status.NO_POKEBALLS) }
                return@launch
            }
            _state.update { it.copy(status = Status.THROWING) }
            delay(GameRules.THROW_DURATION_MS)

            if (Random.nextDouble() < _state.value.chance) {
                repository.catch(species)
                _state.update { it.copy(status = Status.CAUGHT) }
                return@launch
            }

            val left = repository.pokeballs.first() ?: 0
            _state.update {
                it.copy(
                    chance = (it.chance + GameRules.CATCH_CHANCE_STEP).coerceAtMost(1.0),
                    status = if (left == 0) Status.NO_POKEBALLS else Status.BROKE_FREE
                )
            }
        }
    }
}
