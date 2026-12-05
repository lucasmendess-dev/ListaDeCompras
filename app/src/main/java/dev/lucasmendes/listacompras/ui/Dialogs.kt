package dev.lucasmendes.listacompras.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp

@Composable
fun NameDialog(
    title: String,
    initial: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit,
) {
    var name by remember { mutableStateOf(initial) }
    val focus = remember { FocusRequester() }
    LaunchedEffect(Unit) { focus.requestFocus() }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Nome") },
                placeholder = { Text("Ex.: Mercado do mês") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier
                    .fillMaxWidth()
                    .focusRequester(focus),
            )
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(name) }, enabled = name.isNotBlank()) { Text(confirmLabel) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancelar") } },
    )
}

/** Resultado do diálogo de item. */
data class ItemInput(val name: String, val quantity: Double, val unitPrice: Double?, val inCart: Boolean)

/**
 * Diálogo para adicionar/editar um item.
 *
 * @param focusPrice quando true, o foco começa no campo de preço (usado ao marcar um item sem preço).
 * @param showCartOption mostra a opção "Já está no carrinho".
 * @param onDelete quando não nulo, mostra o botão "Excluir".
 */
@Composable
fun ItemDialog(
    title: String,
    confirmLabel: String,
    initialName: String = "",
    initialQuantity: Double = 1.0,
    initialPrice: Double? = null,
    initialInCart: Boolean = false,
    focusPrice: Boolean = false,
    showCartOption: Boolean = true,
    onDismiss: () -> Unit,
    onConfirm: (ItemInput) -> Unit,
    onDelete: (() -> Unit)? = null,
) {
    var name by remember { mutableStateOf(initialName) }
    var qty by remember { mutableStateOf(qtyToInput(initialQuantity)) }
    var price by remember { mutableStateOf(moneyToInput(initialPrice)) }
    var inCart by remember { mutableStateOf(initialInCart) }

    val nameFocus = remember { FocusRequester() }
    val priceFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { if (focusPrice) priceFocus.requestFocus() else nameFocus.requestFocus() }

    val qtyValue = parseNumber(qty)
    val priceValue = parseNumber(price)
    val qtyError = qty.isNotBlank() && (qtyValue == null || qtyValue <= 0)
    val priceError = price.isNotBlank() && (priceValue == null || priceValue < 0)
    val valid = name.isNotBlank() && !qtyError && !priceError

    val subtotal = (priceValue ?: 0.0) * (qtyValue ?: 1.0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Item") },
                    placeholder = { Text("Ex.: Arroz 5kg") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(nameFocus),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = qty,
                        onValueChange = { qty = it },
                        label = { Text("Qtd.") },
                        singleLine = true,
                        isError = qtyError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.weight(0.8f),
                    )
                    OutlinedTextField(
                        value = price,
                        onValueChange = { price = it },
                        label = { Text("Preço un. (R$)") },
                        placeholder = { Text("0,00") },
                        singleLine = true,
                        isError = priceError,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .weight(1.2f)
                            .focusRequester(priceFocus),
                    )
                }
                if (priceValue != null && priceValue > 0) {
                    Text(
                        "Subtotal: ${formatMoney(subtotal)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
                if (showCartOption) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { inCart = !inCart },
                    ) {
                        Checkbox(checked = inCart, onCheckedChange = { inCart = it })
                        Text("Já está no carrinho")
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                enabled = valid,
                onClick = {
                    onConfirm(
                        ItemInput(
                            name = name.trim(),
                            quantity = qtyValue ?: 1.0,
                            unitPrice = priceValue,
                            inCart = inCart,
                        ),
                    )
                },
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            Row {
                if (onDelete != null) {
                    TextButton(onClick = onDelete) {
                        Text("Excluir", color = MaterialTheme.colorScheme.error)
                    }
                }
                TextButton(onClick = onDismiss) { Text("Cancelar") }
            }
        },
    )
}
