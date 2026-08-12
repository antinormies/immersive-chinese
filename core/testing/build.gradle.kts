plugins {
    id("immersion.android.library")
}

dependencies {
    implementation(project(":core:model"))
    implementation(project(":core:data"))
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.junit)

    implementation(libs.hilt.android)
    ksp(libs.hilt.compiler)
}
