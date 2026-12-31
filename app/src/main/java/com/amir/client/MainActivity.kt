package com.amir.client

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.view.Gravity
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {

    private val prefs by lazy {
        getSharedPreferences("amir_client", MODE_PRIVATE)
    }

    private lateinit var buttonName: EditText
    private lateinit var customText: EditText
    private lateinit var enabled: Switch

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(28, 36, 28, 24)
        }

        layout.addView(TextView(this).apply {
            text = "AMIR CLIENT"
            textSize = 25f
        })

        enabled = Switch(this).apply {
            text = "Enable Auto Text"
            isChecked = prefs.getBoolean("enabled", false)
        }

        layout.addView(enabled)

        layout.addView(TextView(this).apply {
            text = "Button Name"
        })

        buttonName = EditText(this).apply {
            hint = "Text"
            setText(prefs.getString("button_name", "Text"))
        }

        layout.addView(buttonName)

        layout.addView(TextView(this).apply {
            text = "Custom Text"
        })

        customText = EditText(this).apply {
            hint = "Write your text..."
            minLines = 3
            setText(prefs.getString("custom_text", ""))
        }

        layout.addView(customText)

        layout.addView(Button(this).apply {
            text = "Save Settings"

            setOnClickListener {
                prefs.edit()
                    .putBoolean("enabled", enabled.isChecked)
                    .putString("button_name", buttonName.text.toString())
                    .putString("custom_text", customText.text.toString())
                    .apply()

                updateOverlay()

                Toast.makeText(
                    this@MainActivity,
                    "Saved!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        layout.addView(Button(this).apply {
            text = "Open Minecraft"

            setOnClickListener {
                val game = packageManager
                    .getLaunchIntentForPackage("com.mojang.minecraftpe")

                if (game != null) {
                    startActivity(game)
                } else {
                    Toast.makeText(
                        this@MainActivity,
                        "Minecraft not found!",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        })

        layout.addView(Button(this).apply {
            text = "Set Button Position"

            setOnClickListener {
                enabled.isChecked = true
                prefs.edit().putBoolean("enabled", true).apply()
                updateOverlay()
            }
        })

        setContentView(
            ScrollView(this).apply {
                addView(layout)
            }
        )
    }

    private fun updateOverlay() {
        if (enabled.isChecked) {

            if (!Settings.canDrawOverlays(this)) {
                val intent = Intent(
                    Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                    Uri.parse("package:$packageName")
                )

                startActivity(intent)
                return
            }

            startService(
                Intent(this, OverlayService::class.java)
            )

        } else {
            stopService(
                Intent(this, OverlayService::class.java)
            )
        }
    }

    override fun onResume() {
        super.onResume()

        if (::enabled.isInitialized &&
            enabled.isChecked &&
            Settings.canDrawOverlays(this)
        ) {
            startService(
                Intent(this, OverlayService::class.java)
            )
        }
    }
}
