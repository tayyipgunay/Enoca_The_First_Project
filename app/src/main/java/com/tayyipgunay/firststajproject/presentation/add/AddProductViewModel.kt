package com.tayyipgunay.firststajproject.presentation.add

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tayyipgunay.firststajproject.core.util.Resource
import com.tayyipgunay.firststajproject.domain.usecase.AddProductUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AddProductViewModel @Inject constructor(
    private val addProductUseCase: AddProductUseCase
) : ViewModel() {

    private val _state = MutableStateFlow(AddProductState())
    val state = _state.asStateFlow()

    // ---------- INTENT REDUCER ----------
    fun onIntent(intent: AddProductIntent) {
        println("🎯 AddProductViewModel.onIntent() çağrıldı: $intent")
        when (intent) {
            is AddProductIntent.NameChanged -> {
                println("📝 Name değiştiriliyor: '${intent.value}'")
                _state.update { it.copy(name = intent.value) }
            }
            is AddProductIntent.DetailsChanged -> {
                println("📝 Details değiştiriliyor: '${intent.value}'")
                _state.update { it.copy(details = intent.value) }
            }
            is AddProductIntent.IsActiveChanged -> {
                println("📝 IsActive değiştiriliyor: ${intent.value}")
                _state.update { it.copy(isActive = intent.value) }
            }
            is AddProductIntent.PriceChanged -> {
                println("📝 Price değiştiriliyor: '${intent.value}'")
                _state.update { it.copy(price = intent.value) }
            }
            is AddProductIntent.CategoryChanged -> {
                println("📝 Category değiştiriliyor: '${intent.categoryId}'")
                _state.update { it.copy(categoryId = intent.categoryId) }
            }
            is AddProductIntent.ModelTypeChanged -> {
                println("📝 ModelType değiştiriliyor: '${intent.value}'")
                _state.update { it.copy(modelType = intent.value) }
            }
           is AddProductIntent.ImagePicked -> {
                println("🖼️ Image seçildi: $intent.uri")
                _state.update { it.copy(imageUri = intent.uri) }
            }
            is AddProductIntent.ArFilePicked -> {
                println("📱 AR dosyası seçildi: $intent.uri")
                _state.update { it.copy(arUri = intent.uri) }
            }
            AddProductIntent.Submit -> {
                println("🚀 Submit intent alındı!")
                submit()
            }
            AddProductIntent.ResetSavedFlag -> {
                println("🔄 Saved flag sıfırlanıyor")
                _state.update { it.copy(saved = false) }
            }
        }
    }

    // ---------- SIDE EFFECT: SUBMIT ----------
    private fun submit() {
        println("🚀 AddProductViewModel.submit() BAŞLADI")
        val s = state.value
        println("📊 Mevcut state:")
        println("   - name: '${s.name}'")
        println("   - details: '${s.details}'")
        println("   - isActive: ${s.isActive}")
        println("   - price: '${s.price}'")
        println("   - categoryId: '${s.categoryId}'")
        println("   - modelType: '${s.modelType}'")
        println("   - imageUri: ${s.imageUri}")
        println("   - arUri: ${s.arUri}")

        // basit validasyon
        println("🔍 Validasyon yapılıyor...")
        val priceDouble = s.price.toDoubleOrNull()
        val modelTypeInt = s.modelType.toIntOrNull() ?: 0
        println("🔍 Price double: $priceDouble")
        println("🔍 ModelType int: $modelTypeInt")
        
        when {
            s.name.isBlank() -> {
                println("❌ Validasyon hatası: Name boş")
                return _state.update { it.copy(error = "Name is required") }
            }
            priceDouble == null -> {
                println("❌ Validasyon hatası: Price geçersiz")
                return _state.update { it.copy(error = "Price must be a number") }
            }
            s.categoryId.isBlank() -> {
                println("❌ Validasyon hatası: Category boş")
                return _state.update { it.copy(error = "Category is required") }
            }
        }
        println("✅ Validasyon başarılı!")

        viewModelScope.launch {
            println("🔄 Coroutine başlatıldı")
            _state.update { it.copy(isSaving = true, error = null) }
            println("📊 State güncellendi: isSaving = true")

            if (priceDouble != null) {
                println("🎯 UseCase çağrılıyor...")
                addProductUseCase.AddProductExecute(
                    name = s.name,
                    details = s.details.ifBlank { null },
                    isActive = s.isActive,
                      imagePath = s.imageUri?.toString(),   // Uri'yi string olarak gönder
                    arFilePath = s.arUri?.toString(),
                    price = priceDouble,
                    categoryId = s.categoryId,
                    modelType = modelTypeInt,

                ).collect { res ->
                    println("📨 UseCase'den yanıt alındı: $res")
                    when (res) {
                        is Resource.Loading -> {
                            println("⏳ Loading state")
                            _state.update { it.copy(isSaving = true) }
                        }

                        is Resource.Success -> {
                            println("✅ Success state - Product: ${res.data}")
                            _state.update { it.copy(isSaving = false, saved = true) }
                        }

                        is Resource.Error -> {
                            println("❌ Error state - Message: ${res.message}")
                            _state.update { it.copy(isSaving = false, error = res.message) }
                        }

                    }
                }
            } else {
                println("❌ priceDouble null, UseCase çağrılmıyor")
            }
        }
    }
}