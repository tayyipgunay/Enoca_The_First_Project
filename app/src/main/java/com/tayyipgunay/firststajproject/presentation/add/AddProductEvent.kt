package com.tayyipgunay.firststajproject.presentation.add


sealed interface AddProductEvent {
    data class ShowMessage(val text: String) : AddProductEvent
}
