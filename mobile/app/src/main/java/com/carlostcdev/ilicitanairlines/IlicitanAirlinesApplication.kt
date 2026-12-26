package com.carlostcdev.ilicitanairlines

import android.app.Application
import com.stripe.android.PaymentConfiguration
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class IlicitanAirlinesApplication: Application() {
    override fun onCreate() {
        super.onCreate()
        val key = getString(R.string.stripe_publishable_key)
        if (key.startsWith("pk_test_") && key != "pk_test_REEMPLAZAR") {
            PaymentConfiguration.init(this, key)
        }
    }
}