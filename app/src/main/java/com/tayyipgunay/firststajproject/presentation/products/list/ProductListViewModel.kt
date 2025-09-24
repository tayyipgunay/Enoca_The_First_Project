package com.tayyipgunay.firststajproject.presentation.products.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tayyipgunay.firststajproject.core.util.Resource
import com.tayyipgunay.firststajproject.domain.repository.ProductRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProductListViewModel @Inject constructor(
    private val productRepository: ProductRepository
) : ViewModel() {

    private val _state = MutableStateFlow(ProductListState())
    val state = _state.asStateFlow()

    init {
        loadProducts()
    }

    fun onIntent(intent: ProductListIntent) {
        when (intent) {
            is ProductListIntent.Load -> loadProducts()
            is ProductListIntent.Retry -> loadProducts()
            is ProductListIntent.ChangePage -> changePage(intent.page)
            is ProductListIntent.ChangeSize -> changeSize(intent.size)
            is ProductListIntent.ChangeSort -> changeSort(intent.sort)
            is ProductListIntent.ChangeSortRaw -> changeSortRaw(intent.sort)
        }
    }

    private fun loadProducts() {
        val currentState = _state.value
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, error = null) }
            
            productRepository.getProducts(
                page = currentState.page,
                size = currentState.size,
                sort = currentState.sort
            ).collect { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        _state.update { it.copy(isLoading = true) }
                    }
                    is Resource.Success -> {
                        _state.update { 
                            it.copy(
                                isLoading = false,
                                items = resource.data ?: emptyList(),
                                error = null
                            ) 
                        }
                    }
                    is Resource.Error -> {
                        _state.update { 
                            it.copy(
                                isLoading = false,
                                error = resource.message
                            ) 
                        }
                    }
                }
            }
        }
    }

    private fun changePage(page: Int) {
        _state.update { it.copy(page = page) }
        loadProducts()
    }

    private fun changeSize(size: Int) {
        _state.update { it.copy(size = size) }
        loadProducts()
    }

    private fun changeSort(sort: ProductSort) {
        _state.update { 
            it.copy(
                selectedSort = sort,
                sort = sort.query
            ) 
        }
        loadProducts()
    }

    private fun changeSortRaw(sort: List<String>) {
        _state.update { it.copy(sort = sort) }
        loadProducts()
    }
}