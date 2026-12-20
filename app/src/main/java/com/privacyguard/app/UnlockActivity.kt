package com.privacyguard.app

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class UnlockActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_unlock)

        val editCode = findViewById<EditText>(R.id.editCode)

        findViewById<Button>(R.id.btnUnlock).setOnClickListener {
            val entered = editCode.text.toString()
            val real = PrefsManager.getUnlockCode(this)

            if (entered == real && real.isNotEmpty()) {
                PrefsManager.setLocked(this, false)
                Toast.makeText(this, "Desbloqueado", Toast.LENGTH_SHORT).show()
                finish()
            } else {
                Toast.makeText(this, "Código incorrecto", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
