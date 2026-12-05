package dev.lucasmendes.listacompras.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import dev.lucasmendes.listacompras.data.ShoppingItem
import dev.lucasmendes.listacompras.data.ShoppingList

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ListDetailScreen(
    list: ShoppingList,
    onBack: () -> Unit,
    onAddItem: (ItemInput) -> Unit,
    onUpdateItem: (ShoppingItem) -> Unit,
    onDeleteItem: (String) -> Unit,
    onSetChecked: (String, Boolean) -> Unit,
    onUncheckAll: () -> Unit,
    onRename: (String) -> Unit,
    onDeleteList: () -> Unit,
) {
    var menu by remember { mutableStateOf(false) }
    var adding by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<ShoppingItem?>(null) }
    var pricing by remember { mutableStateOf<ShoppingItem?>(null) }
    var renaming by remember { mutableStateOf(false) }
    var confirmDelete by remember { mutableStateOf(false) }

    val pending = list.items.filter { !it.checked }
    val inCart = list.items.filter { it.checked }
    val shopping = inCart.isNotEmpty()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(list.name, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
                    }
                },
                actions = {
                    Box {
                        IconButton(onClick = { menu = true }) {
                            Icon(Icons.Filled.MoreVert, contentDescription = "Opções")
                        }
                        DropdownMenu(expanded = menu, onDismissRequest = { menu = false }) {
                            DropdownMenuItem(
                                text = { Text("Renomear lista") },
                                onClick = { menu = false; renaming = true },
                            )
                            DropdownMenuItem(
                                text = { Text("Desmarcar todos") },
                                enabled = shopping,
                                onClick = { menu = false; onUncheckAll() },
                            )
                            DropdownMenuItem(
                                text = { Text("Excluir lista") },
                                onClick = { menu = false; confirmDelete = true },
                            )
                        }
                    }
                },
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { adding = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Adicionar item") },
            )
        },
        bottomBar = { TotalBar(list) },
    ) { padding ->
        if (list.items.isEmpty()) {
            Box(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(32.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    "Lista vazia.\nAdicione os itens que você precisa comprar.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(bottom = 88.dp),
            ) {
                if (pending.isNotEmpty()) {
                    item(key = "h-pending") { SectionHeader("A comprar (${pending.size})") }
                    items(pending, key = { it.id }) { item ->
                        ItemRow(
                            item = item,
                            onClick = { editing = item },
                            onCheckedChange = { checked ->
                                if (checked && item.unitPrice == null) {
                                    pricing = item
                                } else {
                                    onSetChecked(item.id, checked)
                                }
                            },
                        )
                    }
                }
                if (inCart.isNotEmpty()) {
                    item(key = "h-cart") { SectionHeader("No carrinho (${inCart.size})") }
                    items(inCart, key = { it.id }) { item ->
                        ItemRow(
                            item = item,
                            onClick = { editing = item },
                            onCheckedChange = { onSetChecked(item.id, it) },
                        )
                    }
                }
            }
        }
    }

    if (adding) {
        ItemDialog(
            title = if (shopping) "Adicionar durante a compra" else "Novo item",
            confirmLabel = "Adicionar",
            initialInCart = shopping,
            onDismiss = { adding = false },
            onConfirm = {
                adding = false
                onAddItem(it)
            },
        )
    }

    editing?.let { item ->
        ItemDialog(
            title = "Editar item",
            confirmLabel = "Salvar",
            initialName = item.name,
            initialQuantity = item.quantity,
            initialPrice = item.unitPrice,
            initialInCart = item.checked,
            onDismiss = { editing = null },
            onConfirm = {
                editing = null
                onUpdateItem(
                    item.copy(
                        name = it.name,
                        quantity = it.quantity,
                        unitPrice = it.unitPrice,
                        checked = it.inCart,
                    ),
                )
            },
            onDelete = {
                editing = null
                onDeleteItem(item.id)
            },
        )
    }

    // Ao marcar um item sem preço, pergunta quanto custou.
    pricing?.let { item ->
        ItemDialog(
            title = "Quanto custou?",
            confirmLabel = "No carrinho",
            initialName = item.name,
            initialQuantity = item.quantity,
            initialPrice = null,
            focusPrice = true,
            showCartOption = false,
            onDismiss = { pricing = null },
            onConfirm = {
                pricing = null
                onUpdateItem(
                    item.copy(
                        name = it.name,
                        quantity = it.quantity,
                        unitPrice = it.unitPrice,
                        checked = true,
                    ),
                )
            },
        )
    }

    if (renaming) {
        NameDialog(
            title = "Renomear lista",
            initial = list.name,
            confirmLabel = "Salvar",
            onDismiss = { renaming = false },
            onConfirm = {
                renaming = false
                onRename(it)
            },
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text("Excluir lista?") },
            text = { Text("A lista \"${list.name}\" e todos os seus itens serão apagados.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmDelete = false
                    onDeleteList()
                }) { Text("Excluir") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun SectionHeader(text: String) {
    Text(
        text,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp),
    )
}

@Composable
private fun ItemRow(
    item: ShoppingItem,
    onClick: () -> Unit,
    onCheckedChange: (Boolean) -> Unit,
) {
    Column {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onClick)
                .padding(start = 4.dp, end = 16.dp, top = 4.dp, bottom = 4.dp),
        ) {
            Checkbox(checked = item.checked, onCheckedChange = onCheckedChange)
            Column(Modifier.weight(1f)) {
                Text(
                    item.name,
                    style = MaterialTheme.typography.bodyLarge,
                    textDecoration = if (item.checked) TextDecoration.LineThrough else null,
                    color = if (item.checked) MaterialTheme.colorScheme.onSurfaceVariant
                    else MaterialTheme.colorScheme.onSurface,
                )
                val detail = buildString {
                    append(formatQty(item.quantity))
                    append(" × ")
                    append(item.unitPrice?.let { formatMoney(it) } ?: "sem preço")
                    if (item.addedWhileShopping) append("  •  extra")
                }
                Text(
                    detail,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Spacer(Modifier.width(8.dp))
            if (item.unitPrice != null) {
                Text(
                    formatMoney(item.subtotal),
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = if (item.checked) FontWeight.SemiBold else FontWeight.Normal,
                )
            }
        }
        HorizontalDivider(Modifier.padding(start = 56.dp))
    }
}

@Composable
private fun TotalBar(list: ShoppingList) {
    val total = list.items.size
    val missingPrice = list.items.count { !it.checked && it.unitPrice == null }
    val remaining = list.estimatedTotal - list.cartTotal

    Surface(tonalElevation = 3.dp, shadowElevation = 8.dp) {
        Column(
            Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 12.dp),
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Column(Modifier.weight(1f)) {
                    Text(
                        "Total no carrinho",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Text(
                        formatMoney(list.cartTotal),
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                Text(
                    "${list.checkedCount}/$total itens",
                    style = MaterialTheme.typography.titleMedium,
                )
            }
            if (remaining > 0 || missingPrice > 0) {
                Spacer(Modifier.height(2.dp))
                val parts = buildList {
                    if (remaining > 0) add("Falta (estimado): ${formatMoney(remaining)}")
                    if (missingPrice > 0) add("$missingPrice sem preço")
                }
                Text(
                    parts.joinToString("  •  "),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

