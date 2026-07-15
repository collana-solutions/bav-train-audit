// SPDX-FileCopyrightText: 2025 Collana Solutions AG
// SPDX-License-Identifier: AGPL-3.0-or-later
//
package ch.collanasolutions.bavtrainaudit.data.email


import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File

class EmailHelper {

    /**
     * Send email with single attachment
     */
    fun sendEmailWithAttachment(
        context: Context,
        recipient: String,
        subject: String,
        body: String,
        attachmentFile: File
    ) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.provider",
            attachmentFile
        )

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822" // Use "message/rfc822" for email apps only
            putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        // Create chooser to show only email apps
        val chooser = Intent.createChooser(intent, "Send email via").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(chooser)
        }
    }

    /**
     * Send email with multiple attachments
     */
    fun sendEmailWithMultipleAttachments(
        context: Context,
        recipients: Array<String>,
        ccRecipients: Array<String>? = null,
        bccRecipients: Array<String>? = null,
        subject: String,
        //body: String,
        languageTemplate: EmailTemplates.Language,
        confirmation: Boolean,
        attachmentFiles: List<File>
    ) {
        val uris = ArrayList<Uri>()

        attachmentFiles.forEach { file ->
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.provider",
                file
            )
            uris.add(uri)
        }

        val body = EmailTemplates.getTemplate(
            language = languageTemplate,
            type = if (confirmation) EmailTemplates.TemplateType.WITH_CONFIRMATION else EmailTemplates.TemplateType.WITHOUT_CONFIRMATION
        )

        val intent = Intent(Intent.ACTION_SEND_MULTIPLE).apply {
            type = "message/rfc822"
            putExtra(Intent.EXTRA_EMAIL, recipients)
            ccRecipients?.let { putExtra(Intent.EXTRA_CC, it) }
            bccRecipients?.let { putExtra(Intent.EXTRA_BCC, it) }
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }

        val chooser = Intent.createChooser(intent, "Send email via").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }

        if (intent.resolveActivity(context.packageManager) != null) {
            context.startActivity(chooser)
        }
    }

    /**
     * Send email using a specific email app (Gmail example)
     */
    fun sendEmailViaGmail(
        context: Context,
        recipient: String,
        subject: String,
        body: String,
        attachmentFile: File? = null
    ) {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "message/rfc822"
            setPackage("com.google.android.gm") // Gmail package
            putExtra(Intent.EXTRA_EMAIL, arrayOf(recipient))
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)

            attachmentFile?.let {
                val uri = FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.provider",
                    it
                )
                putExtra(Intent.EXTRA_STREAM, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        }

        try {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        } catch (e: Exception) {
            // Gmail not installed, fall back to chooser
            intent.setPackage(null)
            val chooser = Intent.createChooser(intent, "Send email via").apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(chooser)
        }
    }
}

// Usage Example in Activity or Fragment:
/*

private val emailHelper = EmailHelper()

fun sendSampleEmail() {
    // Create a sample file (or use existing file)
    val file = File(filesDir, "sample_document.pdf")

    // Single attachment
    emailHelper.sendEmailWithAttachment(
        context = this,
        recipient = "example@email.com",
        subject = "Report Attachment",
        body = "Please find the attached report.",
        attachmentFile = file
    )
}

fun sendEmailWithMultipleFiles() {
    val files = listOf(
        File(filesDir, "document1.pdf"),
        File(filesDir, "image.jpg")
    )

    emailHelper.sendEmailWithMultipleAttachments(
        context = this,
        recipients = arrayOf("recipient1@email.com", "recipient2@email.com"),
        ccRecipients = arrayOf("cc@email.com"),
        subject = "Multiple Attachments",
        body = "Please find the attached files.",
        attachmentFiles = files
    )
}
*/
