package com.tayyipgunay.firststajproject.presentation.add

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddProductTopBar() {
    TopAppBar(title = { Text("Add Product") })
}

// ---------- Form ----------
@Composable
private fun AddProductForm(
    state: AddProductState,
    onIntent: (AddProductIntent) -> Unit
) {
    val pickImage = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        onIntent(AddProductIntent.ImagePicked(uri))
    }
    val pickAr = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        onIntent(AddProductIntent.ArFilePicked(uri))
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = state.name,
            onValueChange = { onIntent(AddProductIntent.NameChanged(it)) },
            label = { Text("Name*") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.details,
            onValueChange = { onIntent(AddProductIntent.DetailsChanged(it)) },
            label = { Text("Details") },
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.price,
            onValueChange = { onIntent(AddProductIntent.PriceChanged(it)) },
            label = { Text("Price*") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.modelType,
            onValueChange = { onIntent(AddProductIntent.ModelTypeChanged(it)) },
            label = { Text("Model Type*") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = state.categoryId,
            onValueChange = { onIntent(AddProductIntent.CategoryChanged(it)) },
            label = { Text("Category ID*") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Active")
            Switch(
                checked = state.isActive,
                onCheckedChange = { onIntent(AddProductIntent.IsActiveChanged(it)) }
            )
        }

       Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(onClick = { pickImage.launch("image/*") }) {
                Text(state.imageUri?.lastPathSegment ?: "Pick Image (optional)")
            }
            OutlinedButton(onClick = { pickAr.launch("*/*") }) {
                Text(state.arUri?.lastPathSegment ?: "Pick AR (.usdz/.glb) (optional)")
            }
        }
    }
}

// ---------- Screen ----------
@Composable
fun AddProductScreen(
    state: AddProductState,
    onIntent: (AddProductIntent) -> Unit,
    onSavedNavigateBack: () -> Unit
) {
    LaunchedEffect(state.saved) { if (state.saved) onSavedNavigateBack() }

    val scroll = rememberScrollState()

    Scaffold(topBar = { AddProductTopBar() }) { inner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(inner)
                .verticalScroll(scroll)   // 🔹 içerik taşarsa kaydır
                .imePadding()             // 🔹 klavye açılınca alttan yer aç
                .navigationBarsPadding()  // (opsiyonel) alt gesture/nav bar için
        ) {
            AddProductForm(state = state, onIntent = onIntent)
            Spacer(Modifier.height(8.dp))
            Button(
                onClick = { onIntent(AddProductIntent.Submit) },
                enabled = !state.isSaving,
                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
            ) { Text(if (state.isSaving) "Saving…" else "Save") }

            state.error?.let {
                Text(
                    it,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }
    }
}