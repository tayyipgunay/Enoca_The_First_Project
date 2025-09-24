package com.tayyipgunay.firststajproject.presentation.products.list

import androidx.compose.foundation.MutatePriority
import androidx.compose.material3.Button
import androidx.compose.runtime.Composable

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.tayyipgunay.firststajproject.domain.model.Product
import com.tayyipgunay.firststajproject.presentation.ui.components.PillChip
import com.tayyipgunay.firststajproject.presentation.ui.components.StatusBadge
import com.tayyipgunay.firststajproject.presentation.ui.state.EmptyStateCard
import com.tayyipgunay.firststajproject.presentation.ui.state.ErrorStateCard
import com.tayyipgunay.firststajproject.presentation.ui.state.LoadingStateCard
import androidx.compose.runtime.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ProductListTopBar(
    selectedSort: ProductSort,
    onSelectSort: (ProductSort) -> Unit,
    onSelectComboSort: (List<String>) -> Unit,
    onAddClick: () -> Unit
) {
    TopAppBar(
        title = { Text("Products") },
        actions = {
            SortMenu(
                selected = selectedSort,
                onSelect = onSelectSort,
                onSelectCombo = onSelectComboSort
            )
            Button(onClick = onAddClick, modifier = Modifier.padding(end = 8.dp)) {
                Text("+ Add")
            }
        }
    )
}

@Composable
private fun SortMenu(
    selected: ProductSort,
    onSelect: (ProductSort) -> Unit,
    onSelectCombo: (List<String>) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        TextButton(onClick = { expanded = true }) { Text(selected.label) }

        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            // 6 temel seçenek
            val basics = listOf(
                ProductSort.NAME_ASC, ProductSort.NAME_DESC,
                ProductSort.PRICE_ASC, ProductSort.PRICE_DESC,
                ProductSort.ACTIVE_FIRST, ProductSort.PASSIVE_FIRST
            )
            basics.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt.label) },
                    trailingIcon = { if (opt == selected) Icon(Icons.Default.Check, null) },
                    onClick = { expanded = false; onSelect(opt) }
                )
            }

            Divider()

            // Hibrit presetler
            DropdownMenuItem(
                text = { Text(ProductSort.ACTIVE_AND_CHEAP.label) },
                onClick = { expanded = false; onSelectCombo(ProductSort.ACTIVE_AND_CHEAP.query) }
            )
            DropdownMenuItem(
                text = { Text(ProductSort.ACTIVE_AND_EXPENSIVE.label) },
                onClick = { expanded = false; onSelectCombo(ProductSort.ACTIVE_AND_EXPENSIVE.query) }
            )
        }
    }
}

// =====================================================
// ==================  LIST ITEM CARD  =================
// =====================================================

@Composable
fun ProductListItem(product: Product, modifier: Modifier = Modifier) {
    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = product.image,
                contentDescription = product.name,
                modifier = Modifier.size(56.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    product.name,
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(String.format("%.2f", product.price), style = MaterialTheme.typography.bodyMedium)
            }
            StatusBadge(product.isActive)
        }
    }
}

// =====================================================
// ===================  MAIN SCREEN  ===================
// =====================================================

@Composable
fun ProductListScreen(
    state: ProductListState,
    onIntent: (ProductListIntent) -> Unit,
    onAddClick: () -> Unit
) {
    Scaffold(
        topBar = {
            ProductListTopBar(
                selectedSort = state.selectedSort,
                onSelectSort = { sort -> onIntent(ProductListIntent.ChangeSort(sort)) },
                onSelectComboSort = { combo -> onIntent(ProductListIntent.ChangeSortRaw(combo)) },
                onAddClick = onAddClick
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            // Chip kontrolleri (Page / Size)
            Row(
                modifier = Modifier
                    .padding(12.dp)
                    .fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PillChip(
                    label = "Page ${state.page + 1}",
                    onClick = { onIntent(ProductListIntent.ChangePage(state.page + 1)) }
                )
                PillChip(
                    label = "Size ${state.size}",
                    onClick = {
                        val options = listOf(10, 20, 50)
                        val idx = options.indexOf(state.size).let { if (it == -1) 0 else it }
                        onIntent(ProductListIntent.ChangeSize(options[(idx + 1) % options.size]))
                    }
                )
            }

            when {
                state.isLoading -> LoadingStateCard()
                state.error != null -> ErrorStateCard(
                    message = state.error,
                    onRetry = { onIntent(ProductListIntent.Retry) }
                )
                state.items.isEmpty() -> EmptyStateCard()
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    items(state.items) { product -> ProductListItem(product) }
                    item { Spacer(Modifier.height(64.dp)) }
                }
            }
        }
    }
}