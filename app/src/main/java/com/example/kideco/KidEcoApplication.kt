package com.example.kideco

import android.app.Application
import com.example.kideco.di.AppContainer

class KidEcoApplication : Application() {
    val container: AppContainer by lazy { AppContainer(this) }
}
