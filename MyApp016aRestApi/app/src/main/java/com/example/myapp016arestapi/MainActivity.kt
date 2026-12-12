package com.example.myapp016arestapi

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.myapp016arestapi.databinding.ActivityMainBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // posledni nactene vtipy, nejnovejsi je prvni
    private val history = mutableListOf<String>()

    // text aktualniho vtipu pro sdileni
    private var currentJoke = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLoadJoke.setOnClickListener {
            loadJoke()
        }

        binding.btnShare.setOnClickListener {
            shareJoke()
        }

        // prvni vtip se nacte hned po spusteni
        loadJoke()
    }

    private fun loadJoke() {
        // korutina se sama zrusi, kdyz se aktivita zavre
        lifecycleScope.launch {
            // pred stahovanim: ukazat kolecko a zakazat tlacitka
            binding.progressBar.visibility = View.VISIBLE
            binding.btnLoadJoke.isEnabled = false
            binding.btnShare.isEnabled = false

            try {
                // sitovy pozadavek bezi na vlakne na pozadi
                val joke = withContext(Dispatchers.IO) {
                    RetrofitInstance.api.getProgrammingJoke()
                }

                // tady uz jsme zpet na hlavnim vlakne
                if (!joke.error) {
                    binding.tvSetup.text = joke.setup
                    binding.tvDelivery.text = joke.delivery
                    currentJoke = joke.setup + "\n" + joke.delivery
                    addToHistory(currentJoke)
                } else {
                    binding.tvSetup.text = getString(R.string.server_error)
                    binding.tvDelivery.text = ""
                    currentJoke = ""
                }
            } catch (e: Exception) {
                // napr. vypnuty internet nebo server neodpovida
                binding.tvSetup.text = getString(R.string.load_error)
                binding.tvDelivery.text = getString(R.string.check_internet)
                currentJoke = ""
                Toast.makeText(
                    this@MainActivity,
                    getString(R.string.error_toast, e.localizedMessage),
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                // provede se vzdy, pri uspechu i pri chybe
                binding.progressBar.visibility = View.GONE
                binding.btnLoadJoke.isEnabled = true
                if (currentJoke != "") {
                    binding.btnShare.isEnabled = true
                }
            }
        }
    }

    private fun addToHistory(joke: String) {
        history.add(0, joke)

        // nechame jen 5 poslednich vtipu
        if (history.size > 5) {
            history.removeAt(history.size - 1)
        }

        binding.tvHistory.text = history.joinToString("\n\n")
    }

    private fun shareJoke() {
        val sendIntent = Intent(Intent.ACTION_SEND)
        sendIntent.type = "text/plain"
        sendIntent.putExtra(Intent.EXTRA_TEXT, currentJoke)

        val chooser = Intent.createChooser(sendIntent, getString(R.string.share_chooser))
        startActivity(chooser)
    }
}
