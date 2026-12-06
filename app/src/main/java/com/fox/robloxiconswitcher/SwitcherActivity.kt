package com.fox.robloxiconswitcher

import android.app.Activity
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.util.TypedValue
import android.view.Gravity
import android.widget.Button
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.widget.Toast

class SwitcherActivity : Activity() {

    data class IconOption(
        val aliasClass: String,
        val title: String,
        val drawableRes: Int
    )

    private val options = listOf(
        IconOption("com.fox.robloxiconswitcher.Alias2017Red", "2017 Red", R.mipmap.ic_2017_red),
        IconOption("com.fox.robloxiconswitcher.AliasClassicR", "Classic R", R.mipmap.ic_classic_r),
        IconOption("com.fox.robloxiconswitcher.Alias2019Silver", "2019 Silver", R.mipmap.ic_2019_silver),
        IconOption("com.fox.robloxiconswitcher.Alias2025Blue", "2025 Blue", R.mipmap.ic_2025_blue),
        IconOption("com.fox.robloxiconswitcher.AliasNoob", "Noob", R.mipmap.ic_noob),
        IconOption("com.fox.robloxiconswitcher.AliasDoge1", "Santa Doge 1", R.mipmap.ic_doge_1),
        IconOption("com.fox.robloxiconswitcher.AliasDoge2", "Santa Doge 2", R.mipmap.ic_doge_2)
    )

    private lateinit var gridLayout: GridLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        getSharedPreferences("icon_switcher_prefs", MODE_PRIVATE)
            .edit()
            .putBoolean("has_picked_before", true)
            .apply()

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.parseColor("#121318"))
            setPadding(dp(18), dp(24), dp(18), dp(18))
        }

        val header = TextView(this).apply {
            text = "Roblox Icon Switcher"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 24f)
            typeface = Typeface.DEFAULT_BOLD
        }
        root.addView(header)

        val subtitle = TextView(this).apply {
            text = "Tap an icon below to update your App Drawer icon. Long-press the Roblox icon anytime and tap "Change Icon" to reopen this menu."
            setTextColor(Color.parseColor("#B0B5C3"))
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
            setPadding(0, dp(6), 0, dp(16))
        }
        root.addView(subtitle)

        val scrollView = ScrollView(this).apply {
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                0,
                1f
            )
        }

        gridLayout = GridLayout(this).apply {
            columnCount = 2
            useDefaultMargins = true
        }
        scrollView.addView(gridLayout)
        root.addView(scrollView)

        val launchBtn = Button(this).apply {
            text = "Launch Roblox Now"
            setTextColor(Color.WHITE)
            setTextSize(TypedValue.COMPLEX_UNIT_SP, 16f)
            typeface = Typeface.DEFAULT_BOLD
            background = GradientDrawable().apply {
                setColor(Color.parseColor("#E2231A"))
                cornerRadius = dp(14).toFloat()
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                dp(52)
            ).apply {
                topMargin = dp(12)
            }
            setOnClickListener {
                val launchIntent = packageManager.getLaunchIntentForPackage("com.roblox.client")
                if (launchIntent != null) {
                    startActivity(launchIntent)
                    finish()
                } else {
                    Toast.makeText(this@SwitcherActivity, "Official Roblox app not found!", Toast.LENGTH_SHORT).show()
                }
            }
        }
        root.addView(launchBtn)

        setContentView(root)
        renderGrid()
    }

    private fun getActiveAlias(): String {
        val prefs = getSharedPreferences("icon_switcher_prefs", MODE_PRIVATE)
        return prefs.getString("active_alias", options[0].aliasClass) ?: options[0].aliasClass
    }

    private fun renderGrid() {
        gridLayout.removeAllViews()
        val activeAlias = getActiveAlias()

        for (item in options) {
            val isSelected = item.aliasClass == activeAlias

            val card = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(12), dp(16), dp(12), dp(16))
                background = GradientDrawable().apply {
                    setColor(if (isSelected) Color.parseColor("#1F2A38") else Color.parseColor("#1B1D24"))
                    cornerRadius = dp(16).toFloat()
                    setStroke(
                        dp(if (isSelected) 2 else 1),
                        if (isSelected) Color.parseColor("#38BDF8") else Color.parseColor("#2B2E3A")
                    )
                }
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(dp(6), dp(6), dp(6), dp(6))
                }
                setOnClickListener {
                    switchIcon(item)
                }
            }

            val iconView = ImageView(this).apply {
                setImageResource(item.drawableRes)
                layoutParams = LinearLayout.LayoutParams(dp(84), dp(84))
            }
            card.addView(iconView)

            val titleView = TextView(this).apply {
                text = if (isSelected) "${item.title} ✓" else item.title
                setTextColor(if (isSelected) Color.parseColor("#38BDF8") else Color.WHITE)
                setTextSize(TypedValue.COMPLEX_UNIT_SP, 14f)
                typeface = if (isSelected) Typeface.DEFAULT_BOLD else Typeface.DEFAULT
                gravity = Gravity.CENTER
                setPadding(0, dp(10), 0, 0)
            }
            card.addView(titleView)

            gridLayout.addView(card)
        }
    }

    private fun switchIcon(selected: IconOption) {
        val pm = packageManager
        for (option in options) {
            val state = if (option.aliasClass == selected.aliasClass) {
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED
            } else {
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            }
            pm.setComponentEnabledSetting(
                ComponentName(this, option.aliasClass),
                state,
                PackageManager.DONT_KILL_APP
            )
        }

        getSharedPreferences("icon_switcher_prefs", MODE_PRIVATE)
            .edit()
            .putString("active_alias", selected.aliasClass)
            .apply()

        renderGrid()
        Toast.makeText(
            this,
            "Switched App Drawer icon to ${selected.title}! One UI may take 1-2 seconds to refresh.",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun dp(value: Int): Int {
        return TypedValue.applyDimension(
            TypedValue.COMPLEX_UNIT_DIP,
            value.toFloat(),
            resources.displayMetrics
        ).toInt()
    }
}
