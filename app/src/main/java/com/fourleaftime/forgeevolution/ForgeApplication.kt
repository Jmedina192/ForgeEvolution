package com.fourleaftime.forgeevolution

import android.app.Application
import com.fourleaftime.forgeevolution.data.sensors.AndroidDirectStepCounterSource
import com.fourleaftime.forgeevolution.data.sensors.AndroidHealthConnectSource
import com.fourleaftime.forgeevolution.platform.GymFeedbackController
import com.fourleaftime.forgeevolution.shared.data.local.ForgeDatabase
import com.fourleaftime.forgeevolution.shared.data.local.buildForgeDatabase
import com.fourleaftime.forgeevolution.shared.data.local.getForgeDatabaseBuilder
import com.fourleaftime.forgeevolution.shared.data.repository.ForgeRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ForgeApplication : Application() {

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: ForgeDatabase by lazy {
        buildForgeDatabase(getForgeDatabaseBuilder(this))
    }

    val repository: ForgeRepository by lazy {
        ForgeRepository(database)
    }

    val feedbackController: GymFeedbackController by lazy {
        GymFeedbackController(this)
    }

    val healthConnectSource: AndroidHealthConnectSource by lazy {
        AndroidHealthConnectSource(this)
    }

    val directStepCounterSource: AndroidDirectStepCounterSource by lazy {
        AndroidDirectStepCounterSource(this)
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.ensureSeeded()
        }
    }
}
