// ============================================================
//  build.gradle.kts (PROJECT / ROOT level)
//  Ye society ka OFFICE hai 🏢 — yahan plugins sirf REGISTER
//  hote hain (apply false), LAGTE flat (module) mein hain.
//  Yahan koi dependency, koi setting nahi aati!
// ============================================================
plugins {
    // Android app banane wala plugin — declare only
    alias(libs.plugins.android.application) apply false

    // Jetpack Compose ka compiler support — declare only
    alias(libs.plugins.kotlin.compose) apply false

    // KSP = code generator (Room iske through apna code likhta hai)
    // apply false = "sab modules ko pata ho ye available hai,
    //                par chale sirf wahan jahan explicitly bola jaye"
    alias(libs.plugins.ksp) apply false
 //firebase
    id("com.google.gms.google-services") version "4.4.2" apply false


}