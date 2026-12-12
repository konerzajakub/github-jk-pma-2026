package com.example.pokewander

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.pokewander.data.PokemonRepository
import com.example.pokewander.data.Species
import com.example.pokewander.databinding.FragmentWanderBinding
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.random.Random

class WanderFragment : Fragment() {

    private var _binding: FragmentWanderBinding? = null
    private val binding get() = _binding!!

    private lateinit var repository: PokemonRepository

    private val pokeballImageUrl =
        "https://raw.githubusercontent.com/PokeAPI/sprites/master/sprites/items/poke-ball.png"

    // The running wander loop, so it can be stopped
    private var wanderJob: Job? = null

    // Set to true by the button on the event card
    private var clicked = false

    // Which way the walker is tilting right now (+ right, - left)
    private var tiltStep = 0.3f

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentWanderBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.header.textHeaderTitle.text = getString(R.string.tab_wander)

        repository = PokemonRepository(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            repository.pokeballs.collect { count ->
                binding.header.textHeaderPill.text = (count ?: 0).toString()
            }
        }
    }

    // The tab is visible: start wandering
    override fun onStart() {
        super.onStart()
        wanderJob = viewLifecycleOwner.lifecycleScope.launch {
            wanderLoop()
        }
    }

    // The tab is not visible (other screen, home button, screen off): stop wandering
    override fun onStop() {
        super.onStop()
        wanderJob?.cancel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // Every 10–30 s a Pokémon (70 %) or Pokéballs (30 %) show up for 10 s
    private suspend fun wanderLoop() {
        while (true) {
            showWandering()
            walk(Random.nextLong(GameRules.EVENT_MIN_DELAY_MS, GameRules.EVENT_MAX_DELAY_MS + 1))

            if (Random.nextDouble() < GameRules.POKEMON_EVENT_CHANCE) {
                val id = Random.nextInt(1, GameRules.TOTAL_POKEMON + 1)
                var species: Species? = null
                try {
                    species = repository.getSpecies(id)
                } catch (e: Exception) {
                    showMessage(getString(R.string.no_connection))
                }
                if (species != null) {
                    val caught = pokemonEncounter(species)
                    if (!caught) {
                        showMessage(getString(R.string.pokemon_fled, species.name))
                    }
                }
            } else {
                val pickedUp = pokeballDrop()
                if (!pickedUp) {
                    showMessage(getString(R.string.pokeball_gone))
                }
            }
        }
    }

    // Returns true when the player went to catch it, false when it fled
    private suspend fun pokemonEncounter(species: Species): Boolean {
        binding.imageEvent.loadArtwork(species.artworkUrl ?: species.spriteUrl)
        binding.textStatus.text = getString(R.string.wild_pokemon_appeared, species.name)
        TypeChips.show(binding.textType1, binding.textType2, species.types, false)
        binding.btnAction.text = getString(R.string.action_catch)

        binding.btnAction.setOnClickListener {
            viewLifecycleOwner.lifecycleScope.launch {
                if (repository.isInventoryFull()) {
                    toast(getString(R.string.inventory_full, GameRules.INVENTORY_CAPACITY))
                } else if (repository.getPokeballs() == 0) {
                    toast(getString(R.string.no_pokeballs))
                } else if (!clicked) {
                    // clicked also stops a double tap from opening two catch screens
                    clicked = true
                    val intent = Intent(requireContext(), CatchActivity::class.java)
                    intent.putExtra("species_id", species.id)
                    startActivity(intent)
                }
            }
        }
        return showEventCard()
    }

    // Returns true when the player picked the Pokéballs up
    private suspend fun pokeballDrop(): Boolean {
        binding.imageEvent.loadSprite(pokeballImageUrl)
        binding.textStatus.text = getString(R.string.pokeball_found)
        TypeChips.hide(binding.textType1, binding.textType2)
        binding.btnAction.text = getString(R.string.action_pick_up)

        binding.btnAction.setOnClickListener {
            if (!clicked) {
                clicked = true
                viewLifecycleOwner.lifecycleScope.launch {
                    repository.pickUpPokeballs()
                    showPickupBubble()
                }
            }
        }
        return showEventCard()
    }

    // Shows the card and counts down 10 s. True if the button was clicked in time.
    private suspend fun showEventCard(): Boolean {
        clicked = false
        binding.groupWandering.visibility = View.INVISIBLE
        binding.progressTime.progress = 100
        popUpCard()

        // 10 s in steps of 50 ms
        val steps = GameRules.EVENT_DURATION_MS / 50
        for (i in 0 until steps) {
            if (clicked) {
                return true
            }
            binding.progressTime.progress = (100 - i * 100 / steps).toInt()
            delay(50)
        }
        return clicked
    }

    // The card grows a bit over its size and back, like it jumped out
    private suspend fun popUpCard() {
        val card = binding.cardEvent
        card.alpha = 0f
        card.visibility = View.VISIBLE
        val sizes = listOf(0.6f, 0.75f, 0.9f, 1.02f, 1.08f, 1.04f, 1f)
        for (i in sizes.indices) {
            card.scaleX = sizes[i]
            card.scaleY = sizes[i]
            card.alpha = (i + 1) / sizes.size.toFloat()
            delay(40)
        }
    }

    private fun showWandering() {
        binding.btnAction.setOnClickListener(null)
        binding.cardEvent.visibility = View.INVISIBLE
        binding.groupWandering.visibility = View.VISIBLE
        binding.textWandering.text = getString(R.string.wandering)
    }

    // Clouds and grass move, the walker tilts left and right; one step every 30 ms
    private suspend fun walk(durationMs: Long) {
        val steps = durationMs / 30
        for (i in 0 until steps) {
            moveBackground()
            tiltWalker()
            delay(30)
        }
        binding.imageWalker.rotation = 0f
    }

    // Each picture is made of 4 identical pieces. After moving by one piece
    // it jumps back, which cannot be seen, so the field seems endless.
    private fun moveBackground() {
        val density = resources.displayMetrics.density

        val grass = binding.imageGrass
        grass.translationX -= 2 * density
        if (grass.translationX < -grass.width / 4f) {
            grass.translationX += grass.width / 4f
        }

        val clouds = binding.imageClouds
        clouds.translationX -= 0.5f * density
        if (clouds.translationX < -clouds.width / 4f) {
            clouds.translationX += clouds.width / 4f
        }
    }

    private fun tiltWalker() {
        val walker = binding.imageWalker
        walker.rotation += tiltStep
        if (walker.rotation > 6f || walker.rotation < -6f) {
            tiltStep = -tiltStep
        }
    }

    private suspend fun showMessage(message: String) {
        showWandering()
        binding.textWandering.text = message
        delay(2_000)
    }

    // "+3 Pokébally" floats up and fades out
    private suspend fun showPickupBubble() {
        val bubble = binding.textBubble
        val density = resources.displayMetrics.density
        bubble.text = getString(R.string.pokeballs_picked_up, GameRules.POKEBALLS_PER_DROP)
        bubble.translationY = 0f
        bubble.alpha = 1f
        bubble.visibility = View.VISIBLE
        delay(300)
        for (i in 1..25) {
            bubble.translationY = -6 * density * i
            bubble.alpha = 1f - i / 25f
            delay(40)
        }
        bubble.visibility = View.GONE
    }

    private fun toast(message: String) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }
}
