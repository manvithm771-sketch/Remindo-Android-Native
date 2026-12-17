package com.remindo.app.platform.telecom.account

import android.app.Activity
import android.content.Intent
import android.telecom.PhoneAccount
import android.telecom.PhoneAccountHandle
import android.telecom.TelecomManager
import android.widget.Toast
import com.remindo.app.platform.telecom.gateway.ReminderTelecomGateway

/** Registers Remindo's managed calling account and opens Android calling-account settings. */
internal class TelecomAccountCoordinator(
    private val activity: Activity,
    private val telecom: TelecomManager,
    private val accountHandle: PhoneAccountHandle
) {
    fun registerAccount(openSettings: Boolean) {
        try {
            val account = PhoneAccount.builder(
                accountHandle,
                ReminderTelecomGateway.PHONE_ACCOUNT_LABEL
            )
                .setCapabilities(PhoneAccount.CAPABILITY_CALL_PROVIDER)
                .build()
            telecom.registerPhoneAccount(account)
            if (openSettings) openCallingAccountsSettings()
        } catch (error: Exception) {
            Toast.makeText(
                activity,
                "Calling account setup error: ${error.message}",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun openCallingAccountsSettings() {
        try {
            activity.startActivity(Intent(TelecomManager.ACTION_CHANGE_PHONE_ACCOUNTS))
        } catch (_: Exception) {
            Toast.makeText(
                activity,
                "Open Phone settings and find Calling Accounts.",
                Toast.LENGTH_LONG
            ).show()
        }
    }

    fun requestReminderCall(
        title: String,
        message: String,
        reminderId: String,
        occurrenceTimeMillis: Long
    ): Boolean = try {
        ReminderTelecomGateway.requestIncomingCall(
            context = activity,
            title = title,
            spokenMessage = message,
            reminderId = reminderId,
            occurrenceTimeMillis = occurrenceTimeMillis
        )
    } catch (error: Exception) {
        activity.runOnUiThread {
            Toast.makeText(
                activity,
                "Could not start reminder call: ${error.message}",
                Toast.LENGTH_LONG
            ).show()
        }
        false
    }
}
