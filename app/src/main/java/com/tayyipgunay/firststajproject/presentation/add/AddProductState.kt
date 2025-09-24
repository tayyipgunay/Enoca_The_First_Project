package com.tayyipgunay.firststajproject.presentation.add

import android.net.Uri

data class AddProductState(
    val name: String = "",
    val details: String = "",
    val isActive: Boolean = true,
    val price: String = "",
    val categoryId: String = "",
    val modelType: String = "0",
    val imageUri: Uri? = null,
    val arUri: Uri? = null,
    val isSaving: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)