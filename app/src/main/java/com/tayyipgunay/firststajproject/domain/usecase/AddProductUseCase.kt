package com.tayyipgunay.firststajproject.domain.usecase

import com.tayyipgunay.firststajproject.core.util.Resource
import com.tayyipgunay.firststajproject.domain.model.Product
import com.tayyipgunay.firststajproject.domain.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.collect
import javax.inject.Inject

class AddProductUseCase @Inject constructor (val productRepository: ProductRepository){
    suspend fun AddProductExecute(
        name: String,
        details: String?,
        isActive: Boolean,
        imagePath: String?,     // null olabilir
        arFilePath: String?,    // null olabilir
        price: Double,
        categoryId: String,
        modelType: Int
    ): Flow<Resource<Product>> {
        return productRepository.addProduct(
            name = name,
            details = details,
            isActive = isActive,
            imagePath = imagePath,
            arFilePath = arFilePath,
            price = price,
            categoryId = categoryId,
            modelType = modelType
        )
    }
}