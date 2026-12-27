package com.irrestritos.bloqueio

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.view.Gravity
import android.widget.*

class ConfigActivity : Activity() {
    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        mostrarSenha()
    }

    override fun onResume() {
        super.onResume()
        if (::status.isInitialized) atualizarStatus()
    }

    private lateinit var status: TextView

    private fun mostrarSenha() {
        val campo = EditText(this).apply {
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD
            hint = "Senha"
        }
        val aviso = TextView(this)
        fun atualizarAviso() {
            val s = Senha.segundosRestantes(this)
            aviso.text = if (s > 0) "Tente novamente em ${formatar(s)}" else ""
            campo.isEnabled = s <= 0
        }
        atualizarAviso()
        val entrar = Button(this).apply {
            text = "Entrar"
            setOnClickListener {
                if (Senha.segundosRestantes(this@ConfigActivity) > 0) { atualizarAviso(); return@setOnClickListener }
                if (Senha.conferir(this@ConfigActivity, campo.text.toString())) mostrarConfig()
                else { campo.text.clear(); atualizarAviso() }
            }
        }
        setContentView(LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(64, 64, 64, 64)
            listOf(TextView(this@ConfigActivity).apply { text = "Configurações protegidas" }, campo, entrar, aviso)
                .forEach { addView(it) }
        })
    }

    private fun formatar(s: Long): String = when {
        s >= 3600 -> "${s / 3600} h"
        s >= 60 -> "${s / 60} min"
        else -> "$s s"
    }

    private fun mostrarConfig() {
        fun <T> lista(itens: List<T>) = Spinner(this).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, itens)
        }
        val gestos = lista(Gesto.values().map { it.nome })
        val funcoes = lista(Funcao.values().map { it.nome })
        val criadas = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL }
        fun atualizar() {
            criadas.removeAllViews()
            for (g in Gesto.values()) {
                val f = regras().getString(g.name, null) ?: continue
                criadas.addView(Button(this).apply {
                    isAllCaps = false
                    text = "${g.nome} → ${Funcao.valueOf(f).nome}   ✕"
                    setOnClickListener { regras().edit().remove(g.name).apply(); atualizar() }
                })
            }
        }
        val campoExtra = EditText(this).apply { hint = "Extra (site, número ou pacote do app), se a função pedir" }
        val criar = Button(this).apply {
            text = "Criar"
            setOnClickListener {
                val g = Gesto.values()[gestos.selectedItemPosition]
                regras().edit().putString(g.name, Funcao.values()[funcoes.selectedItemPosition].name).apply()
                extras().edit().putString(g.name, campoExtra.text.toString()).apply()
                campoExtra.text.clear()
                atualizar()
            }
        }
        atualizar()
        status = TextView(this).apply { textSize = 18f }
        val chave = Switch(this).apply {
            text = "Gestos ativados"
            textSize = 20f
            isChecked = getSharedPreferences("config", MODE_PRIVATE).getBoolean("ativo", true)
            setOnCheckedChangeListener { _, v -> getSharedPreferences("config", MODE_PRIVATE).edit().putBoolean("ativo", v).apply() }
        }
        val rotulo = TextView(this)
        val p = getSharedPreferences("config", MODE_PRIVATE)
        fun mostrarAtraso(ms: Int) { rotulo.text = "Tempo virado antes de bloquear: ${ms / 1000.0} s" }
        val barra = SeekBar(this).apply {
            min = 2; max = 30
            progress = p.getInt("atraso", 800) / 100
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(s: SeekBar, v: Int, u: Boolean) { p.edit().putInt("atraso", v * 100).apply(); mostrarAtraso(v * 100) }
                override fun onStartTrackingTouch(s: SeekBar) {}
                override fun onStopTrackingTouch(s: SeekBar) {}
            })
        }
        mostrarAtraso(p.getInt("atraso", 800))
        val botaoAcessibilidade = Button(this).apply {
            text = "Abrir Acessibilidade"
            setOnClickListener { startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) }
        }
        val icone = android.content.ComponentName(this, "$packageName.Icone")
        val ocultar = Switch(this).apply {
            text = "Ocultar ícone da gaveta"
            textSize = 20f
            isChecked = packageManager.getComponentEnabledSetting(icone) == android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
            setOnCheckedChangeListener { _, v ->
                packageManager.setComponentEnabledSetting(icone,
                    if (v) android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DISABLED
                    else android.content.pm.PackageManager.COMPONENT_ENABLED_STATE_DEFAULT,
                    android.content.pm.PackageManager.DONT_KILL_APP)
            }
        }
        val engrenagem = Button(this).apply {
            text = "⚙"
            textSize = 22f
            setOnClickListener { startActivity(Intent(this@ConfigActivity, PermissionsActivity::class.java)) }
        }
        val topo = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            addView(TextView(this@ConfigActivity).apply {
                text = "Bloqueio Virado"
                textSize = 22f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            addView(engrenagem)
        }
        val tudo = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 96, 48, 48)
            listOf(topo, status, chave, gestos, funcoes, campoExtra, criar, criadas, rotulo, barra, botaoAcessibilidade, ocultar)
                .forEach { addView(it) }
        }
        setContentView(ScrollView(this).apply { addView(tudo) })
        atualizarStatus()
    }

    private fun atualizarStatus() {
        val ligado = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?.contains("$packageName/") == true
        status.text = if (ligado) "Serviço: ativado" else "Serviço: desativado"
    }
}
