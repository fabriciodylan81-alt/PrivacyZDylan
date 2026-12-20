package com.privacyguard.app

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var editContactName: EditText
    private lateinit var editInstagramContact: EditText
    private lateinit var editInstagramAccount: EditText
    private lateinit var editUnlockCode: EditText
    private lateinit var textContactList: TextView
    private lateinit var textInstagramList: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        editContactName = findViewById(R.id.editContactName)
        editInstagramContact = findViewById(R.id.editInstagramContact)
        editInstagramAccount = findViewById(R.id.editInstagramAccount)
        editUnlockCode = findViewById(R.id.editUnlockCode)
        textContactList = findViewById(R.id.textContactList)
        textInstagramList = findViewById(R.id.textInstagramList)

        val allButtons = listOf<Button>(
            findViewById(R.id.btnOverlayPermission),
            findViewById(R.id.btnAccessibilityPermission),
            findViewById(R.id.btnAddContact),
            findViewById(R.id.btnAddInstagramContact),
            findViewById(R.id.btnSaveInstagramAccount),
            findViewById(R.id.btnSaveCode),
            findViewById(R.id.btnStartMonitor)
        )
        allButtons.forEach { it.applyPressAnimation() }

        findViewById<Button>(R.id.btnOverlayPermission).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                startActivity(
                    Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:$packageName"))
                )
            } else {
                Toast.makeText(this, "Ya está activo", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnAccessibilityPermission).setOnClickListener {
            startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            Toast.makeText(this, "Busca 'RBD-INFINITY' en la lista y actívalo", Toast.LENGTH_LONG).show()
        }

        findViewById<Button>(R.id.btnAddContact).setOnClickListener {
            val name = editContactName.text.toString().trim()
            if (name.isNotEmpty()) {
                PrefsManager.addRestrictedContact(this, name, days = 7)
                editContactName.text.clear()
                refreshLists()
            }
        }

        findViewById<Button>(R.id.btnAddInstagramContact).setOnClickListener {
            val name = editInstagramContact.text.toString().trim()
            if (name.isNotEmpty()) {
                PrefsManager.addRestrictedInstagramContact(this, name)
                editInstagramContact.text.clear()
                refreshLists()
            }
        }

        findViewById<Button>(R.id.btnSaveInstagramAccount).setOnClickListener {
            val account = editInstagramAccount.text.toString().trim()
            if (account.isNotEmpty()) {
                PrefsManager.setInstagramAccount(this, account)
                Toast.makeText(this, "Cuenta guardada: $account", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnSaveCode).setOnClickListener {
            val code = editUnlockCode.text.toString()
            if (code.isNotEmpty()) {
                PrefsManager.setUnlockCode(this, code)
                Toast.makeText(this, "Código guardado", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnStartMonitor).setOnClickListener {
            if (!Settings.canDrawOverlays(this)) {
                Toast.makeText(this, "Primero activa 'Mostrar sobre otras apps'", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }
            ScreenLockService.start(this)
            Toast.makeText(this, "Protección activada", Toast.LENGTH_SHORT).show()
        }

        refreshLists()
    }

    private fun refreshLists() {
        val waList = PrefsManager.getRestrictedContacts(this)
        textContactList.text = if (waList.isEmpty()) "(sin restricciones activas)"
        else waList.joinToString("\n") { "• $it (hasta 7 días)" }

        val igList = PrefsManager.getRestrictedInstagramContacts(this)
        textInstagramList.text = if (igList.isEmpty()) "(sin cuentas silenciadas aún)"
        else igList.joinToString("\n") { "• $it" }
    }
}
