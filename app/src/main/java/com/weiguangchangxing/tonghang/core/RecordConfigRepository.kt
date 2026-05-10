package com.weiguangchangxing.tonghang.core

import android.content.Context
import android.util.Log
import org.json.JSONObject
import java.io.File

private const val RECORD_CONFIG_FILE_NAME = "备案号.config.json"
private const val RECORD_CONFIG_DIR = "runtime-config"
private const val RECORD_CONFIG_ASSET_PATH = "$RECORD_CONFIG_DIR/$RECORD_CONFIG_FILE_NAME"
private const val RECORD_CONFIG_TAG = "TongHangRecordConfig"

data class RecordConfig(
    val recordNumber: String?,
    val source: String
) {
    val isValid: Boolean
        get() = !recordNumber.isNullOrBlank()

    val displayRecordNumber: String
        get() = recordNumber?.takeIf { it.isNotBlank() } ?: "未备案"
}

object RecordConfigParser {
    fun parse(json: String, source: String): RecordConfig {
        val recordNumber = runCatching {
            JSONObject(json).optString("recordNumber").trim()
        }.getOrDefault("")
        return RecordConfig(
            recordNumber = recordNumber.takeIf { it.isNotBlank() },
            source = source
        )
    }
}

class RecordConfigRepository(private val context: Context) {
    fun load(): RecordConfig {
        bootstrapBundledConfigIfNeeded()

        val externalOverride = File(
            context.getExternalFilesDir(null),
            "$RECORD_CONFIG_DIR/$RECORD_CONFIG_FILE_NAME"
        )
        if (externalOverride.exists()) {
            return RecordConfigParser.parse(externalOverride.readText(Charsets.UTF_8), "external")
        }

        val internalConfig = File(context.filesDir, "$RECORD_CONFIG_DIR/$RECORD_CONFIG_FILE_NAME")
        if (internalConfig.exists()) {
            return RecordConfigParser.parse(internalConfig.readText(Charsets.UTF_8), "internal")
        }

        return loadFromBundledAsset()
    }

    private fun bootstrapBundledConfigIfNeeded() {
        val targetDir = File(context.filesDir, RECORD_CONFIG_DIR)
        if (!targetDir.exists()) {
            targetDir.mkdirs()
        }

        val targetFile = File(targetDir, RECORD_CONFIG_FILE_NAME)
        if (targetFile.exists()) return

        runCatching {
            context.assets.open(RECORD_CONFIG_ASSET_PATH).use { input ->
                targetFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
        }.onFailure {
            Log.w(RECORD_CONFIG_TAG, "Bundled record config bootstrap skipped", it)
        }
    }

    private fun loadFromBundledAsset(): RecordConfig {
        return runCatching {
            context.assets.open(RECORD_CONFIG_ASSET_PATH).bufferedReader(Charsets.UTF_8).use { reader ->
                RecordConfigParser.parse(reader.readText(), "asset")
            }
        }.getOrElse {
            Log.w(RECORD_CONFIG_TAG, "Bundled record config missing", it)
            RecordConfig(recordNumber = null, source = "missing")
        }
    }
}
