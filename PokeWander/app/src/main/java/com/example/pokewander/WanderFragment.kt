package com.example.pokewander

import android.animation.ObjectAnimator
import android.content.Intent
import android.graphics.Typeface
import android.os.Bundle
import android.os.SystemClock
import android.view.Gravity
import android.view.View
import android.view.animation.AccelerateDecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import coil3.imageLoader
import coil3.request.ImageRequest
import com.example.pokewander.data.Species
import com.google.android.material.progressindicator.LinearProgressIndicator
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.random.Random

class WanderFragment : Fragment(R.layout.fragment_wander) {

    private lateinit var header: Header
    private lateinit var fieldView: FieldView
    private lateinit var imageWalker: View
    private var walkerAnimator: ObjectAnimator? = null
    private lateinit var groupWandering: View
    private lateinit var textWandering: TextView
    private lateinit var cardEvent: View
    private lateinit var imageEvent: PixelImageView
    private lateinit var textStatus: TextView
    private lateinit var containerTypes: LinearLayout
    private lateinit var progressTime: LinearProgressIndicator
    private lateinit var btnAction: Button

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        header = Header(view.findViewById(R.id.header))
        header.setTitle(getString(R.string.tab_wander))
        fieldView = view.findViewById(R.id.fieldView)
        imageWalker = view.findViewById(R.id.imageWalker)
        groupWandering = view.findViewById(R.id.groupWandering)
        textWandering = view.findViewById(R.id.textWandering)
        cardEvent = view.findViewById(R.id.cardEvent)
        imageEvent = view.findViewById(R.id.imageEvent)
        textStatus = view.findViewById(R.id.textStatus)
        containerTypes = view.findViewById(R.id.containerTypes)
        progressTime = view.findViewById(R.id.progressTime)
        btnAction = view.findViewById(R.id.btnAction)

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                launch {
                    repository.pokeballs.collect { count ->
                        header.setPill(getString(R.string.pokeball_count_short, count ?: 0))
                    }
                }
                launch { wanderLoop() }
            }
        }
    }

    /** Every 10–30 s a Pokémon (70 %) or a Pokéball (30 %) shows up for 10 s. */
    private suspend fun wanderLoop() {
        while (true) {
            showWandering()
            delay(Random.nextLong(GameRules.EVENT_MIN_DELAY_MS, GameRules.EVENT_MAX_DELAY_MS + 1))

            if (Random.nextDouble() < GameRules.POKEMON_EVENT_CHANCE) {
                val species = try {
                    repository.getSpecies(Random.nextInt(1, GameRules.TOTAL_POKEMON + 1)).also {
                        preloadImage(it.artworkUrl ?: it.spriteUrl)
                    }
                } catch (e: Exception) {
                    showMessage(getString(R.string.no_connection))
                    continue
                }
                if (!pokemonEncounter(species)) {
                    showMessage(getString(R.string.pokemon_fled, species.name))
                }
            } else {
                if (!pokeballDrop()) {
                    showMessage(getString(R.string.pokeball_gone))
                }
            }
        }
    }

    /** Download the image before the card shows up, so it doesn't pop in late. */
    private suspend fun preloadImage(url: String?) {
        val context = requireContext()
        context.imageLoader.execute(ImageRequest.Builder(context).data(url).build())
    }

    /** Returns true when the player went to catch it, false when it fled. */
    private suspend fun pokemonEncounter(species: Species): Boolean {
        imageEvent.loadArtwork(species.artworkUrl ?: species.spriteUrl)
        textStatus.text = getString(R.string.wild_pokemon_appeared, species.name)
        TypeChips.fill(containerTypes, species.types)
        btnAction.text = getString(R.string.action_catch)

        val action = CompletableDeferred<Unit>()
        btnAction.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                when {
                    repository.isInventoryFull() -> toast(getString(R.string.inventory_full, GameRules.INVENTORY_CAPACITY))
                    (repository.pokeballs.first() ?: 0) == 0 -> toast(getString(R.string.no_pokeballs))
                    // complete() is true only for the first tap, so a double tap opens one catch screen.
                    action.complete(Unit) -> {
                        startActivity(
                            Intent(requireContext(), CatchActivity::class.java)
                                .putExtra(CatchActivity.EXTRA_SPECIES_ID, species.id)
                        )
                    }
                }
            }
        }
        return waitForAction(action)
    }

    /** Returns true when the player picked it up. */
    private suspend fun pokeballDrop(): Boolean {
        imageEvent.loadSprite(POKEBALL_IMAGE_URL)
        textStatus.text = getString(R.string.pokeball_found)
        containerTypes.removeAllViews()
        btnAction.text = getString(R.string.action_pick_up)

        val action = CompletableDeferred<Unit>()
        btnAction.setOnClickListener {
            if (action.complete(Unit)) {
                viewLifecycleOwner.lifecycleScope.launch { repository.pickUpPokeballs() }
                showPickupBubble()
            }
        }
        return waitForAction(action)
    }

    /** Shows the event with a countdown bar; true if the player acted in time. */
    private suspend fun waitForAction(action: CompletableDeferred<Unit>): Boolean {
        setWalking(false)
        groupWandering.visibility = View.INVISIBLE
        cardEvent.visibility = View.VISIBLE
        cardEvent.scaleX = 0.6f
        cardEvent.scaleY = 0.6f
        cardEvent.alpha = 0f
        cardEvent.animate().scaleX(1f).scaleY(1f).alpha(1f)
            .setDuration(350).setInterpolator(OvershootInterpolator()).start()

        val start = SystemClock.elapsedRealtime()
        val result = withTimeoutOrNull(GameRules.EVENT_DURATION_MS) {
            launch {
                while (true) {
                    val elapsed = SystemClock.elapsedRealtime() - start
                    progressTime.progress = (1000 - elapsed * 1000 / GameRules.EVENT_DURATION_MS).toInt()
                    delay(50)
                }
            }.also { ticker ->
                action.await()
                ticker.cancel()
            }
        }
        btnAction.setOnClickListener(null)
        return result != null
    }

    private fun showWandering() {
        cardEvent.animate().cancel()
        cardEvent.visibility = View.INVISIBLE
        groupWandering.visibility = View.VISIBLE
        textWandering.text = getString(R.string.wandering)
        setWalking(true)
    }

    /** Scrolling landscape and a walker tilting left and right while nothing is happening. */
    private fun setWalking(walking: Boolean) {
        fieldView.walking = walking
        if (walking) {
            if (walkerAnimator == null) {
                walkerAnimator = ObjectAnimator.ofFloat(imageWalker, View.ROTATION, -6f, 6f).apply {
                    duration = 1_200
                    repeatCount = ObjectAnimator.INFINITE
                    repeatMode = ObjectAnimator.REVERSE
                    interpolator = AccelerateDecelerateInterpolator()
                }
            }
            walkerAnimator?.start()
        } else {
            walkerAnimator?.cancel()
            imageWalker.rotation = 0f
        }
    }

    override fun onDestroyView() {
        walkerAnimator?.cancel()
        walkerAnimator = null
        super.onDestroyView()
    }

    private suspend fun showMessage(message: String) {
        showWandering()
        setWalking(false)
        textWandering.text = message
        delay(2_000)
    }

    /** "+1 Pokéball" that floats up from the button and fades out. */
    private fun showPickupBubble() {
        val container = requireView().findViewById<FrameLayout>(R.id.fieldContainer)
        val density = resources.displayMetrics.density
        val bubble = TextView(requireContext()).apply {
            text = getString(
                R.string.pokeballs_picked_up, Formats.pokeballs(context, GameRules.POKEBALLS_PER_DROP)
            )
            textSize = 20f
            setTypeface(typeface, Typeface.BOLD)
            setTextColor(ContextCompat.getColor(context, R.color.text_primary))
            setBackgroundResource(R.drawable.bg_pill)
            setPadding((14 * density).toInt(), (8 * density).toInt(), (14 * density).toInt(), (8 * density).toInt())
            compoundDrawablePadding = (8 * density).toInt()
            val icon = ContextCompat.getDrawable(context, R.drawable.ic_pokeball_color)
            icon?.setBounds(0, 0, (24 * density).toInt(), (24 * density).toInt())
            setCompoundDrawablesRelative(icon, null, null, null)
            gravity = Gravity.CENTER_VERTICAL
            elevation = 8 * density
        }
        container.addView(bubble, FrameLayout.LayoutParams(
            FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT, Gravity.CENTER
        ))
        bubble.animate()
            .translationY(-160 * density)
            .alpha(0f)
            .setStartDelay(300)
            .setDuration(1_000)
            .withEndAction { container.removeView(bubble) }
            .start()
    }

    private fun toast(message: String) =
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()

    companion object {
        const val POKEBALL_IMAGE_URL =
            "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/poke-ball.png"
    }
}
