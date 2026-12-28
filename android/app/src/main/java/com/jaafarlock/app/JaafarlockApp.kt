package com.jaafarlock.app

import android.app.Application
import com.jaafarlock.app.core.data.VaultStore
import com.jaafarlock.app.core.feedback.AppleFeedback

class JaafarlockApp : Application() {
    lateinit var vault: VaultStore
        private set
    lateinit var feedback: AppleFeedback
        private set

    override fun onCreate() {
        super.onCreate()
        vault = VaultStore(this)
        feedback = AppleFeedback(this)
        val settings = vault.loadSettings()
        feedback.soundEnabled = settings.soundEnabled
        feedback.hapticsEnabled = settings.hapticsEnabled
    }
}
