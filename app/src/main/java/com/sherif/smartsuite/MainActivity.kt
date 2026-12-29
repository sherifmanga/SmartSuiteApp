package com.sherif.smartsuite

import android.os.Bundle
import android.view.WindowManager
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.platform.ComposeView
import androidx.core.os.LocaleListCompat
import com.sherif.smartsuite.ui.AppRoot
import com.sherif.smartsuite.ui.theme.SmartSuiteTheme

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // The vault graph and the capture screen must not be recorded by other apps.
        window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        setContentView(ComposeView(this).apply {
            setContent {
                SmartSuiteTheme {
                    AppRoot(onToggleLanguage = ::toggleLanguage)
                }
            }
        })
    }

    private fun toggleLanguage() {
        val current = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        val next = if (current.startsWith("ar")) "en" else "ar"
        AppCompatDelegate.setApplicationLocales(LocaleListCompat.forLanguageTags(next))
    }
}
