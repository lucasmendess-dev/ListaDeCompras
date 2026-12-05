package dev.lucasmendes.listacompras.data

import java.util.UUID

data class ShoppingItem(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val quantity: Double = 1.0,
    /** Preço unitário. Pode ser nulo até o momento da compra. */
    val unitPrice: Double? = null,
    val checked: Boolean = false,
    /** Item incluído durante a compra (não estava no planejamento). */
    val addedWhileShopping: Boolean = false,
) {
    val subtotal: Double get() = (unitPrice ?: 0.0) * quantity
}

data class ShoppingList(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val createdAt: Long = System.currentTimeMillis(),
    val items: List<ShoppingItem> = emptyList(),
) {
    /** Soma do que já está no carrinho (itens marcados). */
    val cartTotal: Double get() = items.filter { it.checked }.sumOf { it.subtotal }

    /** Soma de todos os itens que têm preço informado. */
    val estimatedTotal: Double get() = items.sumOf { it.subtotal }

    val checkedCount: Int get() = items.count { it.checked }
}
