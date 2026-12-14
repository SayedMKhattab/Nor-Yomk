package com.nooryawmak

import android.app.Application
import com.nooryawmak.data.local.db.NoorDatabase
import com.nooryawmak.domain.scheduler.NotificationChannels
import com.nooryawmak.domain.scheduler.NoorSchedulers
import com.nooryawmak.domain.scheduler.NoorWorkManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class NoorYawmakApp : Application() {
    override fun onCreate() {
        super.onCreate()
        NotificationChannels.createAll(this)
        NoorWorkManager.enqueuePeriodicMaintenance(this)
        CoroutineScope(Dispatchers.IO).launch {
            NoorDatabase.getInstance(this@NoorYawmakApp).ensureSeeded()
            NoorSchedulers.rescheduleAll(this@NoorYawmakApp)
        }
    }
}
