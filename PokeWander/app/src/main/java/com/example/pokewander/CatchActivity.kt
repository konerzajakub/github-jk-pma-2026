package com.example.pokewander

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.pokewander.data.PokemonRepository
import com.example.pokewander.data.Species
import com.example.pokewander.databinding.ActivityCatchBinding
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class CatchActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCatchBinding
    private lateinit var repository: PokemonRepository

    private var species: Species? = null

    // 40 % at the start, +5 % after every failed throw
    private var chance = GameRules.CATCH_BASE_CHANCE

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        binding = ActivityCatchBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        repository = PokemonRepository(this)
        binding.header.textHeaderTitle.text = getString(R.string.action_catch)
        showChance()

        binding.btnThrow.setOnClickListener { throwPokeball() }
        binding.btnRun.setOnClickListener { finish() }

        lifecycleScope.launch {
            repository.pokeballs.collect { count ->
                binding.header.textHeaderPill.text = (count ?: 0).toString()
            }
        }

        // The species is already in the database, Wander saved it
        val speciesId = intent.getIntExtra("species_id", 0)
        lifecycleScope.launch {
            val loaded = repository.getSpecies(speciesId)
            species = loaded
            binding.imagePokemon.loadArtwork(loaded.artworkUrl ?: loaded.spriteUrl)
            binding.textName.text = loaded.name
            TypeChips.show(binding.textType1, binding.textType2, loaded.types, false)
            binding.btnThrow.isEnabled = true
        }
    }

    private fun throwPokeball() {
        val current = species
        if (current == null) {
            return
        }
        // Disabled right away, so a double tap throws only once
        binding.btnThrow.isEnabled = false

        lifecycleScope.launch {
            if (!repository.usePokeball()) {
                binding.textStatus.text = getString(R.string.no_pokeballs)
                return@launch
            }

            binding.btnRun.isEnabled = false
            binding.textStatus.text = getString(R.string.throwing)
            wobble()

            if (Random.nextDouble() < chance) {
                repository.catch(current)
                showSuccess(current.name)
                return@launch
            }

            chance += GameRules.CATCH_CHANCE_STEP
            if (chance > 1.0) {
                chance = 1.0
            }
            showChance()
            binding.btnRun.isEnabled = true

            if (repository.getPokeballs() == 0) {
                binding.textStatus.text = getString(R.string.no_pokeballs)
            } else {
                binding.textStatus.text = getString(R.string.broke_free, current.name)
                binding.btnThrow.isEnabled = true
            }
        }
    }

    // The Pokémon shakes in the ball for 1.5 s
    private suspend fun wobble() {
        for (i in 1..5) {
            if (i % 2 == 1) {
                binding.imagePokemon.rotation = -15f
            } else {
                binding.imagePokemon.rotation = 15f
            }
            delay(250)
        }
        binding.imagePokemon.rotation = 0f
        delay(250)
    }

    private fun showChance() {
        val percent = Math.round(chance * 100).toInt()
        binding.textChance.text = getString(R.string.catch_chance, percent)
        binding.progressChance.progress = percent
    }

    private fun showSuccess(name: String) {
        AlertDialog.Builder(this)
            .setTitle(R.string.catch_success_title)
            .setMessage(getString(R.string.catch_success_message, name))
            .setPositiveButton(R.string.ok) { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }
}
