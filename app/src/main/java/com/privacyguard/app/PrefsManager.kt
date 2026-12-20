package com.privacyguard.app

import android.content.Context
import android.content.SharedPreferences

object PrefsManager {

    private const val PREFS_NAME = "privacy_guard_prefs"
    private const val KEY_CONTACTS_WA = "restricted_contacts_whatsapp"
    private const val KEY_CONTACTS_IG = "restricted_contacts_instagram"
    private const val KEY_IG_ACCOUNT = "instagram_target_account"
    private const val KEY_CODE = "unlock_code"
    private const val KEY_LOCKED = "is_locked"

    private fun prefs(context: Context): SharedPreferences =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getRestrictedContacts(context: Context): Set<String> {
        val raw = prefs(context).getStringSet(KEY_CONTACTS_WA, emptySet()) ?: emptySet()
        val now = System.currentTimeMillis()
        val stillValid = mutableSetOf<String>()
        val expired = mutableSetOf<String>()
        for (entry in raw) {
            val parts = entry.split("::")
            val name = parts.getOrNull(0) ?: continue
            val expiresAt = parts.getOrNull(1)?.toLongOrNull() ?: Long.MAX_VALUE
            if (now < expiresAt) stillValid.add(name) else expired.add(entry)
        }
        if (expired.isNotEmpty()) {
            prefs(context).edit().putStringSet(KEY_CONTACTS_WA, raw - expired).apply()
        }
        return stillValid
    }

    fun addRestrictedContact(context: Context, name: String, days: Long = 7) {
        val raw = (prefs(context).getStringSet(KEY_CONTACTS_WA, emptySet()) ?: emptySet()).toMutableSet()
        raw.removeAll { it.startsWith("${name.trim()}::") }
        val expiresAt = System.currentTimeMillis() + days * 24 * 60 * 60 * 1000
        raw.add("${name.trim()}::$expiresAt")
        prefs(context).edit().putStringSet(KEY_CONTACTS_WA, raw).apply()
    }

    fun removeRestrictedContact(context: Context, name: String) {
        val raw = (prefs(context).getStringSet(KEY_CONTACTS_WA, emptySet()) ?: emptySet()).toMutableSet()
        raw.removeAll { it.startsWith("${name.trim()}::") }
        prefs(context).edit().putStringSet(KEY_CONTACTS_WA, raw).apply()
    }

    fun getRestrictedInstagramContacts(context: Context): Set<String> =
        prefs(context).getStringSet(KEY_CONTACTS_IG, emptySet()) ?: emptySet()

    fun addRestrictedInstagramContact(context: Context, name: String) {
        val current = getRestrictedInstagramContacts(context).toMutableSet()
        current.add(name.trim())
        prefs(context).edit().putStringSet(KEY_CONTACTS_IG, current).apply()
    }

    fun removeRestrictedInstagramContact(context: Context, name: String) {
        val current = getRestrictedInstagramContacts(context).toMutableSet()
        current.remove(name)
        prefs(context).edit().putStringSet(KEY_CONTACTS_IG, current).apply()
    }

    fun setInstagramAccount(context: Context, username: String) {
        prefs(context).edit().putString(KEY_IG_ACCOUNT, username.trim()).apply()
    }

    fun getInstagramAccount(context: Context): String =
        prefs(context).getString(KEY_IG_ACCOUNT, "") ?: ""

    fun setUnlockCode(context: Context, code: String) {
        prefs(context).edit().putString(KEY_CODE, code).apply()
    }

    fun getUnlockCode(context: Context): String =
        prefs(context).getString(KEY_CODE, "") ?: ""

    fun setLocked(context: Context, locked: Boolean) {
        prefs(context).edit().putBoolean(KEY_LOCKED, locked).apply()
    }

    fun isLocked(context: Context): Boolean =
        prefs(context).getBoolean(KEY_LOCKED, false)
}
