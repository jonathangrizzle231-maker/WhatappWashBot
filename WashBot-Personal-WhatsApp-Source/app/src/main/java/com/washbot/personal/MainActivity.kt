package com.washbot.personal

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {

    private lateinit var phone: EditText
    private lateinit var message: EditText
    private lateinit var statusBanner: TextView
    private lateinit var autoSend: Button
    private lateinit var prefill: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        phone = findViewById(R.id.phone)
        message = findViewById(R.id.message)
        statusBanner = findViewById(R.id.status_banner)
        autoSend = findViewById(R.id.auto_send)
        prefill = findViewById(R.id.prefill)

        autoSend.setOnClickListener {
            val p = phone.text.toString()
            val m = message.text.toString()
            if (!validateInputs(p, m)) return@setOnClickListener
            ensureServiceThenSend(p, m)
        }

        prefill.setOnClickListener {
            val p = phone.text.toString()
            val m = message.text.toString()
            if (!validateInputs(p, m)) return@setOnClickListener
            openWhatsAppPrefill(p, m)
        }
    }

    override fun onResume() {
        super.onResume()
        refreshStatus()
    }

    private fun validateInputs(phoneStr: String, messageStr: String): Boolean {
        val digits = phoneStr.filter { it.isDigit() }
        if (digits.length < 10) {
            Toast.makeText(this, "Enter a phone number with country code", Toast.LENGTH_SHORT).show()
            return false
        }
        if (messageStr.isBlank()) {
            Toast.makeText(this, "Enter a message", Toast.LENGTH_SHORT).show()
            return false
        }
        return true
    }

    private fun ensureServiceThenSend(phoneStr: String, messageStr: String) {
        if (!isServiceEnabled()) {
            AlertDialog.Builder(this)
                .setTitle("Enable auto-send")
                .setMessage("WashBot needs Accessibility permission to press WhatsApp's Send button for you. WhatsApp has no public API for sending messages, so this is the only way auto-send can work.")
                .setPositiveButton("Open Settings") { _, _ ->
                    startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
                }
                .setNegativeButton("Cancel", null)
                .show()
            return
        }

        val service = WhatsAppAccessibilityService.instance
        if (service == null) {
            Toast.makeText(this, "Accessibility service is starting. Try again in a moment.", Toast.LENGTH_LONG).show()
            return
        }

        if (service.send(phoneStr, messageStr)) {
            Toast.makeText(this, "Sending via WhatsApp…", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, "Could not open WhatsApp. Is it installed?", Toast.LENGTH_LONG).show()
        }
    }

    private fun openWhatsAppPrefill(phoneStr: String, messageStr: String) {
        val digits = phoneStr.filter { it.isDigit() }
        val pkg = when {
            isInstalled(WhatsAppAccessibilityService.WA_REGULAR) -> WhatsAppAccessibilityService.WA_REGULAR
            isInstalled(WhatsAppAccessibilityService.WA_BUSINESS) -> WhatsAppAccessibilityService.WA_BUSINESS
            else -> null
        }
        if (pkg == null) {
            Toast.makeText(this, "WhatsApp is not installed", Toast.LENGTH_SHORT).show()
            return
        }
        val uri = Uri.parse("https://wa.me/$digits?text=${Uri.encode(messageStr)}")
        val intent = Intent(Intent.ACTION_VIEW, uri).apply {
            setPackage(pkg)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        try {
            startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Could not open WhatsApp", Toast.LENGTH_SHORT).show()
        }
    }

    private fun refreshStatus() {
        if (isServiceEnabled()) {
            statusBanner.text = "✓ Auto-send is enabled"
            statusBanner.setTextColor(0xFF16A34A.toInt())
            statusBanner.isClickable = false
            statusBanner.setOnClickListener(null)
        } else {
            statusBanner.text = "⚠ Auto-send is disabled — tap to enable"
            statusBanner.setTextColor(0xFFDC2626.toInt())
            statusBanner.isClickable = true
            statusBanner.setOnClickListener {
                startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
            }
        }
    }

    private fun isServiceEnabled(): Boolean {
        val fullName = "${packageName}/${WhatsAppAccessibilityService::class.java.name}"
        val shortName = "$packageName/.${WhatsAppAccessibilityService::class.java.simpleName}"
        val enabled = Settings.Secure.getString(
            contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES
        ) ?: return false
        return enabled.split(':').any {
            it.equals(fullName, ignoreCase = true) || it.equals(shortName, ignoreCase = true)
        }
    }

    private fun isInstalled(pkg: String): Boolean = try {
        packageManager.getPackageInfo(pkg, 0)
        true
    } catch (_: Exception) {
        false
    }
}