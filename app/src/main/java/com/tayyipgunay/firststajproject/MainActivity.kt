package com.tayyipgunay.firststajproject

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.tayyipgunay.firststajproject.domain.model.Category
import com.tayyipgunay.firststajproject.domain.model.Product
import com.tayyipgunay.firststajproject.presentation.add.AddProductScreen
import com.tayyipgunay.firststajproject.presentation.add.AddProductState
import com.tayyipgunay.firststajproject.presentation.add.AddProductViewModel
import com.tayyipgunay.firststajproject.presentation.products.list.ProductListScreen
import com.tayyipgunay.firststajproject.presentation.products.list.ProductListState
import com.tayyipgunay.firststajproject.presentation.products.list.ProductListViewModel
import com.tayyipgunay.firststajproject.presentation.products.list.ProductSort
import dagger.hilt.android.AndroidEntryPoint
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import com.tayyipgunay.firststajproject.presentation.add.AddProductIntent

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface {
                    AppNavHost()   // navigation yönlendirmeleri burada
                }
            }
        }
    }

    @Composable
    fun AppNavHost(
        navController: NavHostController = rememberNavController()
    ) {
        NavHost(
            navController = navController,
            startDestination = "products/add"   // veya Route.AddProduct.value
        ) {
            composable("products/add") {
                val vm: AddProductViewModel = hiltViewModel()
                val state by vm.state.collectAsState() // veya collectAsStateWithLifecycle()

                AddProductScreen(
                    state = state,
                    onIntent = vm::onIntent,
                    onSavedNavigateBack = {
                        // 1) Geri yığınında ekran varsa geri dön
                        val popped = navController.popBackStack()
                        if (!popped) {
                            // 2) Başka route’a gitmek istersen (liste yoksa gerekmez)
                            // navController.navigate("products/list") {
                            //     popUpTo("products/add") { inclusive = true }
                            // }

                            // 3) Sadece formu resetle (şu an için en güvenlisi)
                            vm.onIntent(AddProductIntent.ResetSavedFlag)
                        }
                    }
                )
            }

            // composable("products/list") { ... }  // sonra ekleyebilirsin
        }
    }

    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        val previewState = AddProductState(
            name = "Coffee Mug",
            details = "Big ceramic mug",
            isActive = true,
            price = "199.90",
            categoryId = "c1",
            modelType = "0",
            imageUri = null,
            arUri = null,
            isSaving = false,
            error = null,
            saved = false
        )

        AddProductScreen(
            state = previewState,
            onSavedNavigateBack = { },
            onIntent = { }
        )
    }
}
