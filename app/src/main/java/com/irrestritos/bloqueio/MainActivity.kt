package com.irrestritos.bloqueio

import android.app.Activity
import android.content.ComponentName
import android.content.pm.PackageManager
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView

class MainActivity : Activity() {
    private lateinit var status: TextView

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        val p = getSharedPreferences("config", MODE_PRIVATE)
        status = TextView(this).apply { textSize = 18f }
        val chave = Switch(this).apply {
            text = "Bloquear ao virar"
            textSize = 20f
            isChecked = p.getBoolean("ativo", true)
            setOnCheckedChangeListener { _, v -> p.edit().putBoolean("ativo", v).apply() }
        }
        val rotulo = TextView(this)
        fun mostrar(ms: Int) { rotulo.text = "Tempo virado antes de bloquear: ${ms / 1000.0} s" }
        val barra = SeekBar(this).apply {
            min = 2
            max = 30
            progress = p.getInt("atraso", 800) / 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar, v: Int, u: Boolean) {
                    p.edit().putInt("atraso", v * 100).apply()
                    mostrar(v * 100)
                }
                override fun onStartTrackingTouch(s: SeekBar) {}
                override fun onStopTrackingTouch(s: SeekBar) {}
            })
        }
        mostrar(p.getInt("atraso", 800))
        val botao = Button(this).apply {
            text = "Abrir Acessibilidade"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val icone = ComponentName(this, "$packageName.Icone")
        val ocultar = Switch(this).apply {
            text = "Ocultar ícone da gaveta"
            textSize = 20f
            isChecked = packageManager.getComponentEnabledSetting(icone) ==
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            setOnCheckedChangeListener { _, v ->
                packageManager.setComponentEnabledSetting(
                    icone,
                    if (v) PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    else PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                    PackageManager.DONT_KILL_APP
                )
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 160, 48, 48)
            listOf(status, chave, rotulo, barra, botao, ocultar).forEach { addView(it) }
        })
    }

    override fun onResume() {
        super.onResume()
        val ligado = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("$packageName/") == true
        status.text = if (ligado) "Serviço: ativado" else "Serviço: desativado"
    }
}
