package com.irrestritos.bloqueio

import android.app.Activity
import android.app.AlertDialog
import android.app.admin.DevicePolicyManager
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.text.InputType
import android.widget.*

private enum class Tipo { ADMIN, ESPECIAL, RUNTIME, ADB }

private class Item(val titulo: String, val tipo: Tipo, val permissoes: Array<String> = arrayOf(),
                    val acao: (PermissionsActivity) -> Unit = {})

class PermissionsActivity : Activity() {
    private lateinit var dpm: DevicePolicyManager
    private lateinit var admin: ComponentName
    private lateinit var caixa: LinearLayout
    private val itens = mutableListOf<Item>()

    override fun onCreate(b: Bundle?) {
        super.onCreate(b)
        dpm = getSystemService(DevicePolicyManager::class.java)
        admin = ComponentName(this, AdminReceiver::class.java)
        montarLista()
        caixa = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(32, 32, 32, 32) }
        setContentView(ScrollView(this).apply { addView(caixa) })
        redesenhar()
    }

    override fun onResume() { super.onResume(); if (::caixa.isInitialized) redesenhar() }

    override fun onRequestPermissionsResult(c: Int, p: Array<out String>, r: IntArray) { redesenhar() }

    private fun admAtivo() = dpm.isAdminActive(admin)

    private fun pedirSenhaEntao(acao: () -> Unit) {
        val campo = EditText(this).apply { inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_VARIATION_PASSWORD }
        AlertDialog.Builder(this).setTitle("Digite a senha").setView(campo)
            .setPositiveButton("OK") { _, _ ->
                if (Senha.conferir(this, campo.text.toString())) acao()
                else Toast.makeText(this, "Senha incorreta", Toast.LENGTH_SHORT).show()
                redesenhar()
            }.setNegativeButton("Cancelar", null).show()
    }

    private fun montarLista() {
        itens.add(Item("Bloquear Forçar Parada", Tipo.ADMIN))
        itens.add(Item("Bloquear Desinstalar", Tipo.ADMIN))
        itens.add(Item("Acessibilidade", Tipo.ESPECIAL) { it.startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)) })
        itens.add(Item("Aparecer sobre outros apps", Tipo.ESPECIAL) {
            it.startActivity(Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${it.packageName}")))
        })
        itens.add(Item("Acesso ao Não perturbe", Tipo.ESPECIAL) { it.startActivity(Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)) })
        itens.add(Item("Modificar configurações do sistema", Tipo.ESPECIAL) {
            it.startActivity(Intent(Settings.ACTION_MANAGE_WRITE_SETTINGS, Uri.parse("package:${it.packageName}")))
        })
        itens.add(Item("Ignorar otimização de bateria", Tipo.ESPECIAL) {
            it.startActivity(Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
        })
        if (Build.VERSION.SDK_INT >= 31)
            itens.add(Item("Alarmes e lembretes exatos", Tipo.ESPECIAL) { it.startActivity(Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.parse("package:${it.packageName}"))) })
        if (Build.VERSION.SDK_INT >= 33)
            itens.add(Item("Notificações", Tipo.RUNTIME, arrayOf(android.Manifest.permission.POST_NOTIFICATIONS)))
        itens.add(Item("Microfone", Tipo.RUNTIME, arrayOf(android.Manifest.permission.RECORD_AUDIO)))
        itens.add(Item("Localização", Tipo.RUNTIME, arrayOf(android.Manifest.permission.ACCESS_FINE_LOCATION)))
        itens.add(Item("SMS", Tipo.RUNTIME, arrayOf(android.Manifest.permission.SEND_SMS)))
        itens.add(Item("Telefone", Tipo.RUNTIME, arrayOf(android.Manifest.permission.READ_PHONE_STATE, android.Manifest.permission.CALL_PHONE)))
        itens.add(Item("Contatos", Tipo.RUNTIME, arrayOf(android.Manifest.permission.READ_CONTACTS)))
        if (Build.VERSION.SDK_INT >= 31)
            itens.add(Item("Bluetooth", Tipo.RUNTIME, arrayOf(android.Manifest.permission.BLUETOOTH_CONNECT)))
        itens.add(Item("Alterar configurações seguras (ADB)", Tipo.ADB))
    }

    private fun concedida(p: Array<String>) = p.all { checkSelfPermission(it) == PackageManager.PERMISSION_GRANTED }

    private fun redesenhar() {
        caixa.removeAllViews()
        for (item in itens) {
            val linha = LinearLayout(this).apply { orientation = LinearLayout.HORIZONTAL; setPadding(0, 24, 0, 24) }
            linha.addView(TextView(this).apply {
                text = item.titulo
                textSize = 17f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            })
            val sw = Switch(this)
            when (item.tipo) {
                Tipo.ADMIN -> {
                    sw.isChecked = admAtivo()
                    sw.setOnClickListener {
                        val ligar = !admAtivo()
                        sw.isChecked = admAtivo()
                        pedirSenhaEntao {
                            if (ligar) startActivity(Intent(DevicePolicyManager.ACTION_ADD_DEVICE_ADMIN)
                                .putExtra(DevicePolicyManager.EXTRA_DEVICE_ADMIN, admin)
                                .putExtra(DevicePolicyManager.EXTRA_ADD_EXPLANATION,
                                    "Impede forçar parada e desinstalação sem a senha do app."))
                            else dpm.removeActiveAdmin(admin)
                        }
                    }
                }
                Tipo.ESPECIAL -> {
                    sw.isChecked = false
                    sw.setOnClickListener { sw.isChecked = false; item.acao(this) }
                }
                Tipo.RUNTIME -> {
                    sw.isChecked = concedida(item.permissoes)
                    sw.setOnClickListener {
                        if (!concedida(item.permissoes)) requestPermissions(item.permissoes, 1)
                        else startActivity(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:$packageName")))
                        sw.isChecked = concedida(item.permissoes)
                    }
                }
                Tipo.ADB -> {
                    sw.isChecked = checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
                    sw.setOnClickListener {
                        sw.isChecked = checkSelfPermission(android.Manifest.permission.WRITE_SECURE_SETTINGS) == PackageManager.PERMISSION_GRANTED
                        AlertDialog.Builder(this).setTitle("Comandos ADB")
                            .setMessage("Conceder:\nadb shell pm grant $packageName android.permission.WRITE_SECURE_SETTINGS\n\n" +
                                "Remover:\nadb shell pm revoke $packageName android.permission.WRITE_SECURE_SETTINGS")
                            .setPositiveButton("Fechar", null).show()
                    }
                }
            }
            linha.addView(sw)
            caixa.addView(linha)
        }
    }
}
