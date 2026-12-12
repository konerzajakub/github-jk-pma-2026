package com.example.pokewander

import android.content.res.ColorStateList
import android.graphics.Color
import android.media.MediaPlayer
import android.os.Bundle
import android.view.View
import android.widget.TextView
import android.widget.Toast
import androidx.activity.SystemBarStyle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.pokewander.data.CaughtWithSpecies
import com.example.pokewander.data.PokemonRepository
import com.example.pokewander.data.SpeciesInfo
import com.example.pokewander.databinding.ActivityDetailBinding
import com.example.pokewander.databinding.DialogRenameBinding
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Everything about one caught Pokémon, plus rename and release
class DetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailBinding
    private lateinit var repository: PokemonRepository

    private var current: CaughtWithSpecies? = null
    private var infoLoaded = false
    private var player: MediaPlayer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // dark = white icons in the status bar, the top of the screen is coloured
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))

        binding = ActivityDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // The bottom padding goes to the scroll view, so the buttons can scroll above the navigation bar
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            binding.scrollDetail.setPadding(0, 0, 0, systemBars.bottom)
            insets
        }

        repository = PokemonRepository(this)

        binding.btnBack.setOnClickListener { finish() }
        binding.btnCry.setOnClickListener { playCry() }
        binding.btnRename.setOnClickListener {
            val item = current
            if (item != null) {
                showRename(item)
            }
        }
        binding.btnRelease.setOnClickListener {
            val item = current
            if (item != null) {
                showRelease(item)
            }
        }

        // Flow from Room: after renaming the screen shows the new name by itself,
        // after releasing the item is null and the screen closes
        val caughtId = intent.getLongExtra("caught_id", 0)
        lifecycleScope.launch {
            repository.getCaught(caughtId).collect { item ->
                if (item == null) {
                    finish()
                } else {
                    current = item
                    showCaught(item)
                    if (!infoLoaded) {
                        infoLoaded = true
                        loadInfo(item)
                    }
                }
            }
        }
    }

    private fun showCaught(item: CaughtWithSpecies) {
        val species = item.species
        val color = TypeChips.primaryColor(species.types)
        binding.main.setBackgroundColor(color)
        binding.topSection.setBackgroundColor(color)
        binding.btnRelease.backgroundTintList = ColorStateList.valueOf(color)

        binding.imageArtwork.loadArtwork(species.artworkUrl ?: species.spriteUrl)
        binding.textName.text = item.displayName()
        binding.textSubtitle.text = getString(R.string.pokedex_number, species.id) + " · " + species.name
        TypeChips.show(binding.textType1, binding.textType2, species.types, true)
        binding.textAbilities.text = species.abilities.replace("(hidden)", getString(R.string.ability_hidden))

        showStat(binding.textHp, binding.progressHp, species.hp, color)
        showStat(binding.textAttack, binding.progressAttack, species.attack, color)
        showStat(binding.textDefense, binding.progressDefense, species.defense, color)
        showStat(binding.textSpAttack, binding.progressSpAttack, species.specialAttack, color)
        showStat(binding.textSpDefense, binding.progressSpDefense, species.specialDefense, color)
        showStat(binding.textSpeed, binding.progressSpeed, species.speed, color)

        binding.textHeight.text = getString(R.string.value_height, String.format("%.1f", species.height / 10.0))
        binding.textWeight.text = getString(R.string.value_weight, String.format("%.1f", species.weight / 10.0))
        if (species.baseExperience != null) {
            binding.textBaseExp.text = species.baseExperience.toString()
        } else {
            binding.textBaseExp.text = getString(R.string.unknown)
        }
        binding.textCaughtAt.text = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
            .format(Date(item.caught.caughtAt))
    }

    private fun showStat(text: TextView, bar: LinearProgressIndicator, value: Int, color: Int) {
        text.text = value.toString()
        bar.setIndicatorColor(color)
        bar.progress = value
    }

    // Description and other details are downloaded only when the detail is opened
    private suspend fun loadInfo(item: CaughtWithSpecies) {
        var info: SpeciesInfo? = null
        try {
            info = repository.getSpeciesInfo(item.species.id)
        } catch (e: Exception) {
            // no internet, the rows stay hidden
        }

        if (info == null) {
            binding.textGenus.visibility = View.GONE
            binding.textDescription.text = getString(R.string.detail_offline)
            return
        }

        if (info.genus != null) {
            binding.textGenus.text = info.genus
            binding.textGenus.visibility = View.VISIBLE
        } else {
            binding.textGenus.visibility = View.GONE
        }
        if (info.description != null) {
            binding.textDescription.text = info.description
        } else {
            binding.textDescription.text = getString(R.string.detail_offline)
        }

        if (info.habitat != null) {
            binding.textHabitat.text = TypeChips.habitatName(info.habitat)
        } else {
            binding.textHabitat.text = getString(R.string.unknown)
        }
        binding.textGeneration.text = info.generation
        binding.textCaptureRate.text = getString(R.string.value_capture_rate, info.captureRate)

        binding.rowHabitat.visibility = View.VISIBLE
        binding.rowGeneration.visibility = View.VISIBLE
        binding.rowCaptureRate.visibility = View.VISIBLE
        if (info.isLegendary) {
            binding.rowLegendary.visibility = View.VISIBLE
        }
        if (info.isMythical) {
            binding.rowMythical.visibility = View.VISIBLE
        }
    }

    private fun playCry() {
        val item = current
        if (item == null || item.species.cryUrl == null) {
            return
        }
        player?.release()

        // The sound is streamed from the internet, it plays when it is ready
        val newPlayer = MediaPlayer()
        newPlayer.setDataSource(item.species.cryUrl)
        newPlayer.setOnPreparedListener { newPlayer.start() }
        newPlayer.setOnErrorListener { _, _, _ ->
            Toast.makeText(this, R.string.no_connection, Toast.LENGTH_SHORT).show()
            true
        }
        newPlayer.prepareAsync()
        player = newPlayer
    }

    private fun showRename(item: CaughtWithSpecies) {
        val dialogBinding = DialogRenameBinding.inflate(layoutInflater)
        dialogBinding.editNickname.setText(item.caught.nickname ?: "")

        AlertDialog.Builder(this)
            .setTitle(R.string.action_rename)
            .setView(dialogBinding.root)
            .setPositiveButton(R.string.save) { _, _ ->
                val nickname = dialogBinding.editNickname.text.toString()
                lifecycleScope.launch {
                    repository.rename(item.caught, nickname)
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showRelease(item: CaughtWithSpecies) {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.release_confirm, item.displayName()))
            .setPositiveButton(R.string.action_release) { _, _ ->
                lifecycleScope.launch {
                    repository.release(item.caught)
                    Toast.makeText(
                        this@DetailActivity,
                        getString(R.string.released, item.displayName()),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    override fun onDestroy() {
        player?.release()
        player = null
        super.onDestroy()
    }
}
