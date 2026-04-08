plugins {
    alias(libs.plugins.android.application)
    alias(libs.plugins.kotlin.android)
    alias(libs.plugins.dagger.hilt)
    alias(libs.plugins.kotlin.kapt)
    alias(libs.plugins.google.service)
    alias(libs.plugins.firebase.crashlytics)
    alias(libs.plugins.firebase.perf)
}

android {
    namespace = "com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad"
    compileSdk = 35

    defaultConfig {
        applicationId = "com.contacts.book.phonedialer.calllog.phonecall.contactsdialer.dialpad"
        minSdk = 24
        targetSdk = 35
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    buildFeatures {
        viewBinding = true
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_11
        targetCompatibility = JavaVersion.VERSION_11
    }
    kotlinOptions {
        jvmTarget = "11"
    }

    lint {
        checkReleaseBuilds = false
        abortOnError = false
    }
}

dependencies {

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.appcompat)
    implementation(libs.material)
    implementation(libs.androidx.constraintlayout)

    //ktx
    implementation(libs.activity.ktx)
    implementation(libs.fragment.ktx)

    //lifecycle
    implementation(libs.lifecycle.extension)

    //Hilt
    implementation(libs.dagger.hilt.android)
    implementation(libs.androidx.activity)
    kapt(libs.hilt.compiler)

    //Gson
    implementation(libs.gson)

    //Room
    implementation(libs.room)
    kapt(libs.room.compiler)

    //sspSdp
    implementation(libs.sdp)
    implementation(libs.ssp)

    //LibPhone
    implementation(libs.libPhonenumber)

    //EventBus
    implementation(libs.eventbus)

    //Dexter
    implementation(libs.dexter)
    implementation("com.github.getActivity:XXPermissions:20.0")

    //Glide
    implementation(libs.glide)

    //Swipe
    implementation(libs.swipe.button)

    //Scroller
    implementation(libs.consecutive.scroller)

    implementation(project(":ad-sdk"))
}