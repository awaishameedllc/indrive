package com.example.rideagent

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.ViewGroup
import android.widget.*

class MainActivity : Activity() {
    private val prefs by lazy { getSharedPreferences("agent", MODE_PRIVATE) }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).toInt()
            setPadding(pad, pad, pad, pad)
        }
        fun add(view: android.view.View) {
            layout.addView(view, ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT))
        }
        add(TextView(this).apply { text = "Ride Agent"; textSize = 28f })
        add(TextView(this).apply {
            text = "Automation can trigger warnings or account suspension by inDrive. Review the platform rules and risks before enabling automatic acceptance. The service reads visible ride card text."
            textSize = 16f
        })
        val automatic = Switch(this).apply {
            text = "Automatic acceptance"
            isChecked = prefs.getBoolean("automatic", false)
        }
        var updating = false
        automatic.setOnCheckedChangeListener { _, checked ->
            if (updating) return@setOnCheckedChangeListener
            if (checked) {
                AlertDialog.Builder(this).setTitle("Enable automatic acceptance?")
                    .setMessage("The service may accept a ride without further confirmation. inDrive may warn or block your account.")
                    .setPositiveButton("Enable") { _, _ -> prefs.edit().putBoolean("automatic", true).apply() }
                    .setNegativeButton("Cancel") { _, _ -> updating = true; automatic.isChecked = false; updating = false }
                    .setOnCancelListener { updating = true; automatic.isChecked = false; updating = false }.show()
            } else prefs.edit().putBoolean("automatic", false).apply()
        }
        add(automatic)
        add(TextView(this).apply { text = "Cities (one per line)"; textSize = 18f })
        val cities = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE
            minLines = 5
            setText(prefs.getString("cities", RideMatcher.defaultCities.joinToString("\n")))
        }
        add(cities)
        add(Button(this).apply {
            text = "Save cities"
            setOnClickListener {
                val list = cities.text.toString().lines().map { it.trim() }.filter { it.isNotEmpty() }.distinct()
                if (list.size < 2) Toast.makeText(this@MainActivity, "Enter at least two cities", Toast.LENGTH_SHORT).show()
                else {
                    prefs.edit().putString("cities", list.joinToString("\n")).apply()
                    Toast.makeText(this@MainActivity, "Cities saved", Toast.LENGTH_SHORT).show()
                }
            }
        })
        add(Button(this).apply {
            text = "Open accessibility settings"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        })
        add(TextView(this).apply { text = "Enable Ride Agent in Accessibility. Verify matching against your inDrive version before enabling automatic acceptance. See README." })
        setContentView(ScrollView(this).apply { addView(layout) })
    }
}
