package com.tayyipgunay.firststajproject.presentation.products.list


sealed interface ProductListEvent {
    data class ShowMessage(val text: String) : ProductListEvent
}
