package com.privacyguard.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Bundle
import android.provider.ContactsContract
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var editContactName: EditText
    private lateinit var editInstagramContact: EditText
    private lateinit var editInstagramAccount: EditText
    private lateinit var editUnlockCode: EditText
    private lateinit var textContactList: TextView
    private lateinit var textInstagramList: TextView

    private val pickContactLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val contactUri = result.data?.data ?: return@registerForActivityResult
            val cursor = contentResolver.query(contactUri, null, null, null, null)
            cursor?.use {
                if (it.moveToFirst()) {
                    val nameIndex = it.getColumnIndex(ContactsContract.Contacts.DISPLAY_NAME)
                    if (nameIndex >= 0) {
                        val name = it.getString(nameIndex)
                        editContactName.setText(name)
                        Toast.makeText(this, "Contacto elegido: $name", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        }
    }

    private val requestContactsPermission = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) openContactPicker() else
            Toast.makeText(this, "Necesitas dar permiso de Contactos para elegir uno", Toast.LENGTH_LONG).show()
    }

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
            findViewById(R.id.btnPickContact),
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
            Toast.makeText(
                this,
                "Busca 'RBD-INFINITY' en la lista y actívalo (OJO: hay que volver a activarlo cada vez que reinstalas la app)",
                Toast.LENGTH_LONG
            ).show()
        }

        findViewById<Button>(R.id.btnPickContact).setOnClickListener {
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.READ_CONTACTS)
                == PackageManager.PERMISSION_GRANTED
            ) {
                openContactPicker()
            } else {
                requestContactsPermission.launch(Manifest.permission.READ_CONTACTS)
            }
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

    private fun openContactPicker() {
        val intent = Intent(Intent.ACTION_PICK, ContactsContract.Contacts.CONTENT_URI)
        pickContactLauncher.launch(intent)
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
