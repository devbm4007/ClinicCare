package com.deven1.cliniccare

// ---- IMPORTS: sirf jo chahiye — template ka faltu saman gaya! ----
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.deven1.cliniccare.ui.theme.ClinicCareTheme

/**
 * MAIN ACTIVITY — app ka DARWAZA 🚪
 *
 * Iska kaam sirf ITNA: darwaza kholo (setContent), theme pehnao,
 * aur navigation (ghar) ko andar bulao. BAS.
 * Asli app composables mein rehti hai — MainActivity hamesha
 * dubla-patla! (Movie Explorer wala hi rule)
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // App poori screen use karegi (status bar samet)
        enableEdgeToEdge()

        // setContent = "yahan se Compose ki duniya shuru"
        setContent {
            // App ki theme (colors, fonts) — sab kuch iske andar
            ClinicCareTheme {
                // GHAR ko bulao — teen kamron wala AppNavigation!
                // (Ye call kisi function ke ANDAR honi chahiye —
                //  file ke floor par akeli nahi!)
                AppNavigation()
            }
        }
    }
}