package com.fox.robloxiconswitcher

import android.app.Activity
import android.content.Intent
import android.os.Bundle

class LauncherRouterActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val prefs = getSharedPreferences("icon_switcher_prefs", MODE_PRIVATE)
        val hasPickedBefore = prefs.getBoolean("has_picked_before", false)

        if (!hasPickedBefore) {
            prefs.edit().putBoolean("has_picked_before", true).apply()
            startActivity(Intent(this, SwitcherActivity::class.java))
            finish()
            return
        }

        val robloxIntent = packageManager.getLaunchIntentForPackage("com.roblox.client")
        if (robloxIntent != null) {
            robloxIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(robloxIntent)
        } else {
            // Fallback to switcher if Roblox isn't installed yet
            startActivity(Intent(this, SwitcherActivity::class.java))
        }
        finish()
    }
}
