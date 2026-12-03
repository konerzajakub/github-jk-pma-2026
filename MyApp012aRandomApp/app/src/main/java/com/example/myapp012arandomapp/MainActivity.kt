package com.example.myapp012arandomapp

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp012arandomapp.databinding.ActivityMainBinding
import kotlin.random.Random

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // tajne cislo, ktere uzivatel hada
    private var secretNumber = 0

    // pocet pokusu v aktualnim kole
    private var attempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        newGame()

        binding.btnCheck.setOnClickListener {
            val guess = binding.etGuess.text.toString().toIntOrNull()

            if (guess == null) {
                Toast.makeText(this, getString(R.string.enter_number), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (guess < 1 || guess > 10) {
                Toast.makeText(this, getString(R.string.out_of_range), Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            attempts++

            if (guess == secretNumber) {
                Toast.makeText(this, getString(R.string.correct, attempts), Toast.LENGTH_SHORT).show()
                newGame()
            } else if (guess < secretNumber) {
                Toast.makeText(this, getString(R.string.go_higher), Toast.LENGTH_SHORT).show()
                showAttempts()
            } else {
                Toast.makeText(this, getString(R.string.go_lower), Toast.LENGTH_SHORT).show()
                showAttempts()
            }

            binding.etGuess.text.clear()
        }

        // navic: nova hra kdykoli uprostred hry
        binding.btnNewGame.setOnClickListener {
            newGame()
            Toast.makeText(this, getString(R.string.new_number), Toast.LENGTH_SHORT).show()
        }
    }

    private fun newGame() {
        // horni mez 11 se nepocita, takze cislo je 1 az 10
        secretNumber = Random.nextInt(1, 11)
        attempts = 0
        showAttempts()
    }

    // navic: pocet pokusu je videt na obrazovce, ne jen v Toastu
    private fun showAttempts() {
        binding.tvAttempts.text = getString(R.string.attempts, attempts)
    }
}
