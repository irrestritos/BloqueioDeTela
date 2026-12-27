package com.irrestritos.bloqueio

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.PowerManager
import android.os.SystemClock
import android.view.accessibility.AccessibilityEvent

class LockService : AccessibilityService(), SensorEventListener {
    private val sensores by lazy { getSystemService(SensorManager::class.java) }
    private var desde = 0L
    // Só bloqueia de novo depois que o celular for desvirado
    private var armado = false

    private val tela = object : BroadcastReceiver() {
        override fun onReceive(c: Context, i: Intent) {
            if (i.action == Intent.ACTION_SCREEN_ON) ligar() else desligar()
        }
    }

    override fun onServiceConnected() {
        registerReceiver(tela, IntentFilter().apply {
            addAction(Intent.ACTION_SCREEN_ON)
            addAction(Intent.ACTION_SCREEN_OFF)
        })
        if (getSystemService(PowerManager::class.java).isInteractive) ligar()
    }

    private fun ligar() {
        desligar()
        armado = false
        desde = 0L
        sensores.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let {
            sensores.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    private fun desligar() = sensores.unregisterListener(this)

    override fun onSensorChanged(e: SensorEvent) {
        val p = getSharedPreferences("config", MODE_PRIVATE)
        val z = e.values[2]
        if (z > 0f) armado = true
        if (!p.getBoolean("ativo", true) || !armado || z > -8.5f) {
            desde = 0L
            return
        }
        val agora = SystemClock.elapsedRealtime()
        if (desde == 0L) desde = agora
        if (agora - desde >= p.getInt("atraso", 800)) {
            armado = false
            performGlobalAction(GLOBAL_ACTION_LOCK_SCREEN)
        }
    }

    override fun onAccuracyChanged(s: Sensor?, a: Int) {}
    override fun onAccessibilityEvent(e: AccessibilityEvent?) {}
    override fun onInterrupt() {}

    override fun onUnbind(intent: Intent?): Boolean {
        desligar()
        unregisterReceiver(tela)
        return super.onUnbind(intent)
    }
}
