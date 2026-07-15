// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Manager for handling SharedPreferences in the app
 */
class PreferencesManager(context: Context) {
    
    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )
    
    companion object {
        private const val PREFS_NAME = "bav_train_audit_prefs"
        private const val KEY_EMAIL_BCC = "email_bcc"
        private const val KEY_EMAIL_BCC_HIDDEN = "email_bcc_hidden"
    }
    
    /**
     * Save email BCC address
     */
    fun saveEmailBCC(email: String) {
        prefs.edit().putString(KEY_EMAIL_BCC, email).apply()
    }
    
    /**
     * Get email BCC address
     */
    fun getEmailBCC(): String {
        return prefs.getString(KEY_EMAIL_BCC, "") ?: ""
    }
    
    /**
     * Save email BCC hidden flag
     */
    fun setEmailBCCHidden(hidden: Boolean) {
        prefs.edit().putBoolean(KEY_EMAIL_BCC_HIDDEN, hidden).apply()
    }
    
    /**
     * Check if email BCC field is hidden
     */
    fun isEmailBCCHidden(): Boolean {
        return prefs.getBoolean(KEY_EMAIL_BCC_HIDDEN, false)
    }
}
