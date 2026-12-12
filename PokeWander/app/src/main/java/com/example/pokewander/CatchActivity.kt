package com.example.pokewander

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.google.android.material.progressindicator.LinearProgressIndicator
import com.example.pokewander.CatchViewModel.Status
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/** Shows [CatchViewModel]'s state; the throwing logic itself lives in the ViewModel. */
class CatchActivity : AppCompatActivity() {

    private val viewModel: CatchViewModel by viewModels {
        viewModelFactory {
            initializer { CatchViewModel(repository, intent.getIntExtra(EXTRA_SPECIES_ID, 0)) }
        }
    }

    private var shownSpeciesId: Int? = null
    private var shownStatus: Status? = null

    private lateinit var header: Header
    private lateinit var imagePokemon: PixelImageView
    private lateinit var textName: TextView
    private lateinit var containerTypes: LinearLayout
    private lateinit var textChance: TextView
    private lateinit var progressChance: LinearProgressIndicator
    private lateinit var textStatus: TextView
    private lateinit var btnThrow: Button
    private lateinit var btnRun: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT))
        setContentView(R.layout.activity_catch)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        header = Header(findViewById(R.id.header))
        header.setTitle(getString(R.string.action_catch))
        textName = findViewById(R.id.textName)
        containerTypes = findViewById(R.id.containerTypes)
        progressChance = findViewById(R.id.progressChance)
        imagePokemon = findViewById(R.id.imagePokemon)
        textChance = findViewById(R.id.textChance)
        textStatus = findViewById(R.id.textStatus)
        btnThrow = findViewById(R.id.btnThrow)
        btnRun = findViewById(R.id.btnRun)

        btnThrow.setOnClickListener { viewModel.throwPokeball() }
        btnRun.setOnClickListener { finish() }

        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    repository.pokeballs.collect { count ->
                        header.setPill(getString(R.string.pokeball_count_short, count ?: 0))
                    }
                }
                launch {
                    viewModel.state.collect(::render)
                }
            }
        }
    }

    private fun render(state: CatchViewModel.State) {
        val species = state.species ?: return

        if (shownSpeciesId != species.id) {
            shownSpeciesId = species.id
            imagePokemon.loadArtwork(species.artworkUrl ?: species.spriteUrl)
            textName.text = species.name
            TypeChips.fill(containerTypes, species.types)
        }

        val percent = (state.chance * 100).roundToInt()
        textChance.text = getString(R.string.catch_chance, percent)
        progressChance.setProgressCompat(percent, true)

        btnThrow.isEnabled = state.status == Status.READY || state.status == Status.BROKE_FREE
        btnRun.isEnabled = state.status != Status.THROWING && state.status != Status.CAUGHT
        textStatus.text = when (state.status) {
            Status.LOADING, Status.READY, Status.CAUGHT -> ""
            Status.THROWING -> getString(R.string.throwing)
            Status.BROKE_FREE -> getString(R.string.broke_free, species.name)
            Status.NO_POKEBALLS -> getString(R.string.no_pokeballs)
        }

        // Effects run once per change of status, not on every redraw.
        if (shownStatus != state.status) {
            shownStatus = state.status
            when (state.status) {
                Status.THROWING -> wobble()
                Status.CAUGHT -> showSuccess(species.name)
                else -> Unit
            }
        }
    }

    private fun showSuccess(name: String) {
        AlertDialog.Builder(this)
            .setTitle(R.string.catch_success_title)
            .setMessage(getString(R.string.catch_success_message, name))
            .setPositiveButton(R.string.ok) { _, _ -> finish() }
            .setCancelable(false)
            .show()
    }

    private fun wobble() {
        imagePokemon.animate().rotation(-15f).setDuration(200).withEndAction {
            imagePokemon.animate().rotation(15f).setDuration(400).withEndAction {
                imagePokemon.animate().rotation(0f).setDuration(200)
            }
        }
    }

    companion object {
        const val EXTRA_SPECIES_ID = "species_id"
    }
}
