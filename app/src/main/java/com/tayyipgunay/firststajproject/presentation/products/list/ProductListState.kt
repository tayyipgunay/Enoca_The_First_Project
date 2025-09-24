package com.tayyipgunay.firststajproject.presentation.products.list

import com.tayyipgunay.firststajproject.domain.model.Product




data class ProductListState(
    val isLoading: Boolean = false,
    val items: List<Product> = emptyList(),
    val error: String? = null,
    val page: Int = 0,
    val size: Int = 20,
    val sort: List<String> = ProductSort.NAME_ASC.query,
    val selectedSort: ProductSort = ProductSort.NAME_ASC
)
