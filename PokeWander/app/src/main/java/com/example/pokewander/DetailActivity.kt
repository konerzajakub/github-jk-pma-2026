package com.example.pokewander

import android.content.res.ColorStateList
import android.graphics.Color
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.LinearLayout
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
import com.example.pokewander.data.Species
import com.example.pokewander.data.SpeciesInfo
import com.google.android.material.button.MaterialButton
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.launch

/** Everything about one caught Pokémon, plus rename and release. */
class DetailActivity : AppCompatActivity() {

    private var current: CaughtWithSpecies? = null
    private var infoLoaded = false
    private var player: MediaPlayer? = null

    private lateinit var topSection: View
    private lateinit var statusScrim: View
    private lateinit var imageArtwork: PixelImageView
    private lateinit var textName: TextView
    private lateinit var textSubtitle: TextView
    private lateinit var containerTypes: LinearLayout
    private lateinit var textGenus: TextView
    private lateinit var textDescription: TextView
    private lateinit var containerInfo: LinearLayout
    private lateinit var containerStats: LinearLayout
    private lateinit var textAbilities: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_detail)

        topSection = findViewById(R.id.topSection)
        val topPadding = topSection.paddingTop
        val buttons = findViewById<View>(R.id.containerButtons)
        val bottomPadding = buttons.paddingBottom
        statusScrim = findViewById(R.id.statusScrim)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            statusScrim.layoutParams.height = systemBars.top
            statusScrim.requestLayout()
            topSection.setPadding(0, topPadding + systemBars.top, 0, topSection.paddingBottom)
            buttons.setPadding(buttons.paddingLeft, buttons.paddingTop, buttons.paddingRight, bottomPadding + systemBars.bottom)
            insets
        }

        imageArtwork = findViewById(R.id.imageArtwork)
        textName = findViewById(R.id.textName)
        textSubtitle = findViewById(R.id.textSubtitle)
        containerTypes = findViewById(R.id.containerTypes)
        textGenus = findViewById(R.id.textGenus)
        textDescription = findViewById(R.id.textDescription)
        containerInfo = findViewById(R.id.containerInfo)
        containerStats = findViewById(R.id.containerStats)
        textAbilities = findViewById(R.id.textAbilities)

        findViewById<View>(R.id.btnBack).setOnClickListener { finish() }
        findViewById<View>(R.id.btnCry).setOnClickListener { playCry() }
        findViewById<View>(R.id.btnRename).setOnClickListener { current?.let(::showRename) }
        findViewById<View>(R.id.btnRelease).setOnClickListener { current?.let(::showRelease) }

        val caughtId = intent.getLongExtra(EXTRA_CAUGHT_ID, 0)
        lifecycleScope.launch {
            repository.observeCaught(caughtId).collect { item ->
                if (item == null) {
                    finish()
                    return@collect
                }
                current = item
                showCaught(item)
                if (!infoLoaded) {
                    infoLoaded = true
                    loadInfo(item)
                }
            }
        }
    }

    private fun showCaught(item: CaughtWithSpecies) {
        val species = item.species
        val color = TypeChips.primaryColor(species.types)
        topSection.setBackgroundColor(color)
        statusScrim.setBackgroundColor(color)
        findViewById<MaterialButton>(R.id.btnRelease).backgroundTintList = ColorStateList.valueOf(color)

        imageArtwork.loadArtwork(species.artworkUrl ?: species.spriteUrl)
        textName.text = item.displayName
        textSubtitle.text = getString(R.string.pokedex_number, species.id) + " · " + species.name
        TypeChips.fill(containerTypes, species.types, onColor = true)
        textAbilities.text = species.abilities.replace("(hidden)", getString(R.string.ability_hidden))

        containerStats.removeViews(1, containerStats.childCount - 1)
        addStat(R.string.stat_hp, species.hp, color)
        addStat(R.string.stat_attack, species.attack, color)
        addStat(R.string.stat_defense, species.defense, color)
        addStat(R.string.stat_sp_attack, species.specialAttack, color)
        addStat(R.string.stat_sp_defense, species.specialDefense, color)
        addStat(R.string.stat_speed, species.speed, color)
    }

    private suspend fun loadInfo(item: CaughtWithSpecies) {
        val info = try {
            repository.getSpeciesInfo(item.species.id)
        } catch (e: Exception) {
            null
        }
        showInfo(item, info)
    }

    private fun showInfo(item: CaughtWithSpecies, info: SpeciesInfo?) {
        val species: Species = item.species
        textGenus.text = info?.genus.orEmpty()
        textGenus.visibility = if (info?.genus == null) View.GONE else View.VISIBLE
        textDescription.text = info?.description ?: getString(R.string.detail_offline)

        containerInfo.removeViews(1, containerInfo.childCount - 1)
        addInfo(R.string.detail_height, getString(R.string.value_height, Formats.decimal(species.height / 10.0)))
        addInfo(R.string.detail_weight, getString(R.string.value_weight, Formats.decimal(species.weight / 10.0)))
        if (info != null) {
            addInfo(R.string.detail_habitat, TypeChips.habitatName(info.habitat) ?: getString(R.string.unknown))
            addInfo(R.string.detail_generation, info.generation)
            addInfo(R.string.detail_capture_rate, getString(R.string.value_capture_rate, info.captureRate))
            if (info.isLegendary) addInfo(R.string.detail_legendary, "✓")
            if (info.isMythical) addInfo(R.string.detail_mythical, "✓")
        }
        addInfo(R.string.detail_base_exp, species.baseExperience?.toString() ?: getString(R.string.unknown))
        addInfo(
            R.string.detail_caught_at,
            Formats.dateTime(item.caught.caughtAt)
        )
    }

    private fun addInfo(label: Int, value: String) {
        val row = LayoutInflater.from(this).inflate(R.layout.item_info_row, containerInfo, false)
        row.findViewById<TextView>(R.id.textLabel).setText(label)
        row.findViewById<TextView>(R.id.textValue).text = value
        containerInfo.addView(row)
    }

    private fun addStat(label: Int, value: Int, color: Int) {
        val row = LayoutInflater.from(this).inflate(R.layout.item_stat, containerStats, false)
        row.findViewById<TextView>(R.id.textLabel).setText(label)
        row.findViewById<TextView>(R.id.textValue).text = value.toString()
        row.findViewById<LinearProgressIndicator>(R.id.progressStat).apply {
            setIndicatorColor(color)
            progress = value.coerceAtMost(max)
        }
        containerStats.addView(row)
    }

    private fun playCry() {
        val url = current?.species?.cryUrl ?: return
        player?.release()
        player = MediaPlayer().apply {
            setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).build())
            setDataSource(url)
            setOnPreparedListener { it.start() }
            setOnErrorListener { _, _, _ ->
                Toast.makeText(this@DetailActivity, R.string.no_connection, Toast.LENGTH_SHORT).show()
                true
            }
            prepareAsync()
        }
    }

    private fun showRename(item: CaughtWithSpecies) {
        val input = EditText(this).apply {
            hint = getString(R.string.rename_hint)
            setText(item.caught.nickname.orEmpty())
            setSingleLine()
        }
        val container = FrameLayout(this).apply {
            val padding = (20 * resources.displayMetrics.density).toInt()
            setPadding(padding, 0, padding, 0)
            addView(input)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.action_rename)
            .setView(container)
            .setPositiveButton(R.string.save) { _, _ ->
                lifecycleScope.launch { repository.rename(item.caught, input.text.toString()) }
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showRelease(item: CaughtWithSpecies) {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.release_confirm, item.displayName))
            .setPositiveButton(R.string.action_release) { _, _ ->
                lifecycleScope.launch {
                    repository.release(item.caught)
                    Toast.makeText(this@DetailActivity, getString(R.string.released, item.displayName), Toast.LENGTH_SHORT).show()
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

    companion object {
        const val EXTRA_CAUGHT_ID = "caught_id"
    }
}
