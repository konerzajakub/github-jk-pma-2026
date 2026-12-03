package com.example.myapp011aimagetoapp

import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp011aimagetoapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    // Jestli už je nějaký obrázek vybraný
    private var hasImage = false

    // Jestli je obrázek právě černobílý
    private var isBlackWhite = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Systémový výběr obrázku, vrátí Uri nebo null, když uživatel výběr zruší
        val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
            if (uri != null) {
                binding.ivImage.setImageURI(uri)
                hasImage = true

                // Nový obrázek začíná rovně a barevně
                binding.ivImage.rotation = 0f
                setBlackWhite(false)
            }
        }

        binding.btnTakeImage.setOnClickListener {
            getContent.launch("image/*")
        }

        // Rozšíření 1: otočení obrázku o 90 stupňů
        binding.btnRotate.setOnClickListener {
            if (hasImage) {
                binding.ivImage.rotation = binding.ivImage.rotation + 90f
            } else {
                Toast.makeText(this, getString(R.string.no_image), Toast.LENGTH_SHORT).show()
            }
        }

        // Rozšíření 2: přepínání černobílého a barevného obrázku
        binding.btnBlackWhite.setOnClickListener {
            if (hasImage) {
                setBlackWhite(!isBlackWhite)
            } else {
                Toast.makeText(this, getString(R.string.no_image), Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setBlackWhite(blackWhite: Boolean) {
        isBlackWhite = blackWhite

        if (isBlackWhite) {
            // Sytost 0 = žádné barvy, jen odstíny šedi
            val matrix = ColorMatrix()
            matrix.setSaturation(0f)
            binding.ivImage.colorFilter = ColorMatrixColorFilter(matrix)
            binding.btnBlackWhite.text = getString(R.string.btn_color)
        } else {
            binding.ivImage.clearColorFilter()
            binding.btnBlackWhite.text = getString(R.string.btn_black_white)
        }
    }
}
