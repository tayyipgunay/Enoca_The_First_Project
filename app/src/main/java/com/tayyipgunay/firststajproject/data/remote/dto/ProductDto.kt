package com.tayyipgunay.firststajproject.data.remote.dto

import com.squareup.moshi.JsonClass
import com.tayyipgunay.firststajproject.domain.model.Product

@JsonClass(generateAdapter = true)
data class ProductDto(
    val id: String,
    val name: String,
    val details: String?,
    val isActive: Boolean,
    val image: String?,
    val arFilePath: String?,
    val price: Double,
    val modelType: Int,
    val category: CategoryDto?
)
fun ProductDto.toDomain(): Product =
    Product(
        id = id,
        name = name,
        details = details,
        isActive = isActive,
        image = image,
        arFilePath = arFilePath,
        price = price,
        modelType = modelType,
        category = category?.toDomain()
    )
