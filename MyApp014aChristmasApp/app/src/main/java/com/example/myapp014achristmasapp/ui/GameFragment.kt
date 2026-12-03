package com.example.myapp014achristmasapp.ui

import android.annotation.SuppressLint
import android.os.Bundle
import android.os.SystemClock
import android.view.LayoutInflater
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import androidx.datastore.preferences.core.edit
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.myapp014achristmasapp.BEST_TIME_KEY
import com.example.myapp014achristmasapp.CARP_COUNT_KEY
import com.example.myapp014achristmasapp.R
import com.example.myapp014achristmasapp.databinding.FragmentGameBinding
import com.example.myapp014achristmasapp.dataStore
import kotlinx.coroutines.launch
import kotlin.math.sqrt
import kotlin.random.Random

class GameFragment : Fragment() {

    private var _binding: FragmentGameBinding? = null
    private val binding get() = _binding!!

    // kolik šupin je na kaprovi na začátku hry
    private val scaleCount = 30

    // kolik šupin ještě zbývá
    private var scalesLeft = 0

    // jak daleko (v dp) se musí šupina odtáhnout, aby odletěla
    private val flyDistanceDp = 90

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentGameBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Rozměry kapra známe až po vykreslení, proto post
        binding.gameArea.post {
            addScales()
            binding.chronometer.base = SystemClock.elapsedRealtime()
            binding.chronometer.start()
        }
    }

    // Náhodně rozmístí šupiny na tělo kapra
    private fun addScales() {
        val carp = binding.ivCarp
        val density = resources.displayMetrics.density

        // Tělo kapra je zhruba elipsa, střed a poloměry jsou v poměru k obrázku
        val centerX = carp.x + carp.width * 0.49f
        val centerY = carp.y + carp.height * 0.42f
        val radiusX = carp.width * 0.24f
        val radiusY = carp.height * 0.18f

        for (i in 1..scaleCount) {
            // Losujeme bod v obdélníku, dokud nepadne dovnitř elipsy
            var x: Float
            var y: Float
            do {
                x = Random.nextFloat() * 2 - 1
                y = Random.nextFloat() * 2 - 1
            } while (x * x + y * y > 1)

            // náhodná velikost 28 až 42 dp
            val size = ((28 + Random.nextInt(15)) * density).toInt()

            val scale = ImageView(requireContext())
            scale.setImageResource(R.drawable.scale)
            scale.contentDescription = getString(R.string.scale_description)
            scale.layoutParams = FrameLayout.LayoutParams(size, size)
            scale.x = centerX + x * radiusX - size / 2
            scale.y = centerY + y * radiusY - size / 2

            // oblá strana šupiny míří k ocasu (doprava), trochu náhodně natočená
            scale.rotation = -90f + Random.nextInt(-25, 26)

            setDragListener(scale)
            binding.gameArea.addView(scale)
        }

        scalesLeft = scaleCount
        binding.tvScalesLeft.text = getString(R.string.scales_left, scalesLeft)
    }

    // Tažení šupiny prstem
    @SuppressLint("ClickableViewAccessibility")
    private fun setDragListener(scale: ImageView) {
        val flyDistance = flyDistanceDp * resources.displayMetrics.density

        // kde byl prst a šupina na začátku tažení
        var startTouchX = 0f
        var startTouchY = 0f
        var startScaleX = 0f
        var startScaleY = 0f

        scale.setOnTouchListener { view, event ->
            when (event.action) {
                MotionEvent.ACTION_DOWN -> {
                    startTouchX = event.rawX
                    startTouchY = event.rawY
                    startScaleX = view.x
                    startScaleY = view.y
                    // tažená šupina bude nahoře nad ostatními
                    view.bringToFront()
                }

                MotionEvent.ACTION_MOVE -> {
                    val dx = event.rawX - startTouchX
                    val dy = event.rawY - startTouchY
                    view.x = startScaleX + dx
                    view.y = startScaleY + dy

                    // Odtažená dost daleko: šupina odletí
                    val distance = sqrt(dx * dx + dy * dy)
                    if (distance > flyDistance) {
                        flyAway(view, dx, dy)
                    }
                }

                MotionEvent.ACTION_UP -> {
                    // Nebyla odtažená dost daleko: vrátí se zpátky na kapra
                    view.animate().x(startScaleX).y(startScaleY).setDuration(200).start()
                }
            }
            true
        }
    }

    // Šupina odletí ve směru tažení, otočí se a zmizí
    private fun flyAway(view: View, dx: Float, dy: Float) {
        // šupina už nejde chytit znovu
        view.setOnTouchListener(null)

        view.animate()
            .translationXBy(dx * 8)
            .translationYBy(dy * 8)
            .rotationBy(720f)
            .alpha(0f)
            .setDuration(600)
            .withEndAction {
                if (_binding != null) {
                    binding.gameArea.removeView(view)
                }
            }
            .start()

        scalesLeft--
        binding.tvScalesLeft.text = getString(R.string.scales_left, scalesLeft)

        if (scalesLeft == 0) {
            finishGame()
        }
    }

    // Všechny šupiny jsou pryč: uložíme statistiky a ukážeme výsledek
    private fun finishGame() {
        binding.chronometer.stop()
        val timeMs = SystemClock.elapsedRealtime() - binding.chronometer.base
        val appContext = requireContext().applicationContext

        viewLifecycleOwner.lifecycleScope.launch {
            var newRecord = false

            appContext.dataStore.edit { prefs ->
                val count = prefs[CARP_COUNT_KEY] ?: 0
                prefs[CARP_COUNT_KEY] = count + 1

                val bestTime = prefs[BEST_TIME_KEY]
                if (bestTime == null || timeMs < bestTime) {
                    prefs[BEST_TIME_KEY] = timeMs
                    newRecord = true
                }
            }

            // čas a rekord pošleme na obrazovku s výsledkem v Bundle
            val bundle = Bundle()
            bundle.putLong("timeMs", timeMs)
            bundle.putBoolean("newRecord", newRecord)
            findNavController().navigate(R.id.action_game_to_result, bundle)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
