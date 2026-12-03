// AGP 9 (built-in Kotlin) tem runtime dependency no KGP; fixamos uma versão alta
// para casar com o Compose Compiler do runtime 1.13 e com os plugins abaixo.
buildscript {
    dependencies {
        classpath("org.jetbrains.kotlin:kotlin-gradle-plugin:2.4.21")
    }
}

plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
}
