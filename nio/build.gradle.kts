plugins {
    id("com.android.library")
}

group="com.github.topjohnwu.libsu"

android {
    namespace = "com.topjohnwu.superuser.nio"
    defaultConfig {
        minSdk = 21
    }
    buildFeatures {
        aidl = true
    }
}

dependencies {
    compileOnly("androidx.annotation:annotation:1.6.0")
    javadocDeps("androidx.annotation:annotation:1.6.0")
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.robolectric:robolectric:4.12.2")
}
