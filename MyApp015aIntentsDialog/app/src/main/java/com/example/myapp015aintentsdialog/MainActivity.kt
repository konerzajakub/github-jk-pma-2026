package com.example.myapp015aintentsdialog

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import com.example.myapp015aintentsdialog.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // 1. potvrzovaci dialog a otevreni webu (ACTION_VIEW)
        binding.btnOpenWeb.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.web_title))
                .setMessage(getString(R.string.web_message))
                .setPositiveButton(getString(R.string.yes)) { _, _ ->
                    // implicitni intent, prohlizec vybere system
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://developer.android.com"))
                    startActivity(intent)
                }
                // null = dialog se jen zavre
                .setNegativeButton(getString(R.string.cancel), null)
                .show()
        }

        // 2. vyberovy dialog a ciselnik (ACTION_DIAL)
        binding.btnDial.setOnClickListener {
            val contacts = arrayOf(
                getString(R.string.contact_emergency),
                getString(R.string.contact_info),
                getString(R.string.contact_test)
            )
            val numbers = arrayOf("112", "1188", "+420123456789")

            AlertDialog.Builder(this)
                .setTitle(getString(R.string.dial_title))
                .setItems(contacts) { _, which ->
                    // which je index polozky, na kterou uzivatel klikl
                    val selectedNumber = numbers[which]

                    // ACTION_DIAL jen otevre ciselnik, nevola, proto nepotrebuje opravneni
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$selectedNumber"))
                    startActivity(intent)
                }
                .setNegativeButton(getString(R.string.close), null)
                .show()
        }

        // 3. informacni dialog a sdileni textu (ACTION_SEND)
        binding.btnShare.setOnClickListener {
            val message = binding.etMessage.text.toString().trim()

            if (message.isEmpty()) {
                AlertDialog.Builder(this)
                    .setTitle(getString(R.string.empty_title))
                    .setMessage(getString(R.string.empty_message))
                    .setPositiveButton(getString(R.string.ok), null)
                    .show()
                return@setOnClickListener
            }

            val sendIntent = Intent(Intent.ACTION_SEND)
            sendIntent.type = "text/plain"
            sendIntent.putExtra(Intent.EXTRA_TEXT, message)

            // createChooser vzdy ukaze vyber aplikace
            val chooser = Intent.createChooser(sendIntent, getString(R.string.share_chooser))
            startActivity(chooser)
        }

        // rozsireni: mapa na zadanem miste (geo:)
        binding.btnMap.setOnClickListener {
            val mapIntent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=" + getString(R.string.map_query)))
            startSafely(mapIntent)
        }

        // rozsireni: e-mail s predvyplnenym predmetem (mailto:)
        binding.btnEmail.setOnClickListener {
            val emailIntent = Intent(Intent.ACTION_SENDTO)
            emailIntent.data = Uri.parse("mailto:nekdo@example.com")
            emailIntent.putExtra(Intent.EXTRA_SUBJECT, getString(R.string.email_subject))
            startSafely(emailIntent)
        }
    }

    // kdyz na zarizeni neni aplikace pro mapu nebo e-mail, aplikace by spadla
    private fun startSafely(intent: Intent) {
        try {
            startActivity(intent)
        } catch (e: ActivityNotFoundException) {
            Toast.makeText(this, getString(R.string.no_app), Toast.LENGTH_SHORT).show()
        }
    }
}
