package com.tayyipgunay.firststajproject.presentation.add


import android.net.Uri

sealed interface AddProductIntent {
    data class NameChanged(val value: String) : AddProductIntent
    data class DetailsChanged(val value: String) : AddProductIntent
    data class IsActiveChanged(val value: Boolean) : AddProductIntent
    data class PriceChanged(val value: String) : AddProductIntent
    data class CategoryChanged(val categoryId: String) : AddProductIntent
    data class ModelTypeChanged(val value: String) : AddProductIntent
    data class ImagePicked(val uri: Uri?) : AddProductIntent
    data class ArFilePicked(val uri: Uri?) : AddProductIntent
    data object Submit : AddProductIntent
    data object ResetSavedFlag : AddProductIntent
}
