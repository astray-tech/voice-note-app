package com.anoweb.voice2notes.domain.utils

import android.content.Intent
import android.net.Uri


/**
 * Author: Mahmood Ahmad
 */


object FilePickerHelper {
    fun createAudioFilePickerIntent(): Intent {
        return Intent(Intent.ACTION_GET_CONTENT).apply {
            type = "audio/*"
            putExtra(Intent.EXTRA_ALLOW_MULTIPLE, true)
            addCategory(Intent.CATEGORY_OPENABLE)
        }
    }

    fun handlePickerResult(
        data: Intent?,
        onFilesSelected: (List<Uri>) -> Unit
    ) {
        val uris = mutableListOf<Uri>()

        data?.let { intent ->
            if (intent.clipData != null) {
                // Multiple files selected
                val clipData = intent.clipData!!
                for (i in 0 until clipData.itemCount) {
                    clipData.getItemAt(i).uri?.let { uri ->
                        uris.add(uri)
                    }
                }
            } else if (intent.data != null) {
                // Single file selected
                uris.add(intent.data!!)
            }
        }

        if (uris.isNotEmpty()) {
            onFilesSelected(uris)
        }
    }
}