package dev.rustite

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import java.io.BufferedReader
import java.io.InputStreamReader

/**
 * Android-only Rustite descriptor inspector/launcher shell.
 *
 * This deliberately does not execute source code. A descriptor can only refer
 * to an Android package/runtime artifact in a future runtime implementation.
 */
class MainActivity : ComponentActivity() {
    private lateinit var status: TextView

    private val documentPicker =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            uri?.let(::readDescriptor)
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(28, 28, 28, 28)
        }
        root.addView(TextView(this).apply {
            text = "Rustite"
            textSize = 32f
        })
        status = TextView(this).apply {
            text = "Choose a .rustite.html launch descriptor.\n\nRustite apps are Android packages, not ordinary web pages."
            textSize = 17f
            setPadding(0, 24, 0, 24)
        }
        root.addView(status)
        root.addView(Button(this).apply {
            text = "Open Rustite descriptor"
            minHeight = 56
            setOnClickListener {
                documentPicker.launch(arrayOf("text/*", "application/octet-stream", "*/*"))
            }
        })
        setContentView(root)

        if (intent?.action == Intent.ACTION_VIEW) {
            intent.data?.let(::readDescriptor)
        }
    }

    private fun readDescriptor(uri: Uri) {
        val displayName = queryDisplayName(uri) ?: uri.lastPathSegment.orEmpty()
        if (!displayName.endsWith(".rustite.html", ignoreCase = true)) {
            status.text = "Unsupported file. Select a file ending in .rustite.html."
            return
        }

        try {
            val content = contentResolver.openInputStream(uri)?.use { input ->
                BufferedReader(InputStreamReader(input, Charsets.UTF_8)).use { reader ->
                    val result = StringBuilder()
                    val buffer = CharArray(2048)
                    var total = 0
                    while (true) {
                        val count = reader.read(buffer)
                        if (count < 0) break
                        total += count
                        if (total > MAX_DESCRIPTOR_BYTES) {
                            throw IllegalArgumentException("Descriptor exceeds 64 KiB.")
                        }
                        result.append(buffer, 0, count)
                    }
                    result.toString()
                }
            } ?: throw IllegalArgumentException("The selected document could not be opened.")

            val descriptor = parseDescriptor(content)
            val appName = descriptor["name"] ?: displayName.removeSuffix(".rustite.html")
            val language = descriptor["language"] ?: "unspecified"
            val entry = descriptor["entry"] ?: "(not declared)"
            val packageName = descriptor["package"]

            status.text = buildString {
                appendLine(appName)
                appendLine()
                appendLine("Language: $language")
                appendLine("Entry: $entry")
                if (packageName != null) appendLine("Android package: $packageName")
                appendLine()
                if (packageName == null) {
                    append("Valid descriptor. Add a package field naming the installed Android app to launch.")
                } else {
                    append("Looking for the installed Android app...")
                }
            }

            // A descriptor launches only an installed Android application package.
            // It never compiles or executes source code supplied by the descriptor.
            if (packageName != null) {
                val launchIntent = packageManager.getLaunchIntentForPackage(packageName)
                if (launchIntent == null) {
                    status.append("\n\nPackage not found or not launchable. Install the app first.")
                } else {
                    launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(launchIntent)
                }
            }
        } catch (error: Exception) {
            status.text = "Invalid Rustite descriptor\n\n${error.message ?: "Could not read the file."}"
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return try {
            contentResolver.query(uri, arrayOf(android.provider.OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        cursor.getString(cursor.getColumnIndexOrThrow(android.provider.OpenableColumns.DISPLAY_NAME))
                    } else null
                }
        } catch (_: Exception) {
            null
        }
    }

    private fun parseDescriptor(text: String): Map<String, String> {
        val fields = linkedMapOf<String, String>()
        text.lineSequence().forEachIndexed { index, raw ->
            val line = raw.trim()
            if (line.isEmpty() || line.startsWith("#")) return@forEachIndexed
            val separator = line.indexOf('=')
            if (separator <= 0) {
                throw IllegalArgumentException("Line ${index + 1}: expected key = value.")
            }
            val key = line.substring(0, separator).trim().lowercase()
            val value = line.substring(separator + 1).trim().removeSurrounding("\"")
            if (key !in ALLOWED_KEYS) {
                throw IllegalArgumentException("Line ${index + 1}: unknown field '$key'.")
            }
            if (value.isBlank()) {
                throw IllegalArgumentException("Line ${index + 1}: '$key' cannot be empty.")
            }
            if (fields.put(key, value) != null) {
                throw IllegalArgumentException("Line ${index + 1}: duplicate field '$key'.")
            }
        }

        val language = fields["language"]?.lowercase()
        if (language != null && language !in SUPPORTED_LANGUAGES) {
            throw IllegalArgumentException("language must be java, cpp, rust, or python.")
        }
        fields["entry"]?.let { entry ->
            if (entry.startsWith("/") || entry.split('/').any { it == ".." } || '\\' in entry) {
                throw IllegalArgumentException("entry must be a relative path inside the app package.")
            }
        }
        fields["package"]?.let { packageName ->
            if (!PACKAGE_NAME.matches(packageName)) {
                throw IllegalArgumentException("package must be a valid Android application ID.")
            }
        }
        return fields
    }

    companion object {
        private const val MAX_DESCRIPTOR_BYTES = 64 * 1024
        private val ALLOWED_KEYS = setOf("name", "language", "entry", "package", "version")
        private val SUPPORTED_LANGUAGES = setOf("java", "cpp", "rust", "python")
        private val PACKAGE_NAME = Regex("^[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+$")
    }
}
