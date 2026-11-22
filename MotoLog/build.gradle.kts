plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.ksp) apply false
}

allprojects {
    layout.buildDirectory.set(java.io.File("C:/gradle-builds/MotoLog", name))
}
