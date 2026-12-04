package com.carlostcdev.ilicitanairlines

import android.app.Application
import com.carlostcdev.ilicitanairlines.data.AppContainer
import com.carlostcdev.ilicitanairlines.data.DefaultAppContainer

class IlicitanAirlinesApplication : Application() {

    val container: AppContainer by lazy {
        DefaultAppContainer()
    }
}