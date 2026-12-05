package dev.lucasmendes.listacompras

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import dev.lucasmendes.listacompras.data.ShoppingItem
import dev.lucasmendes.listacompras.data.ShoppingList
import dev.lucasmendes.listacompras.data.ShoppingRepository
import java.util.UUID

class ShoppingViewModel(app: Application) : AndroidViewModel(app) {

    private val repo = ShoppingRepository(app)

    var lists by mutableStateOf(repo.load())
        private set

    private fun commit(newLists: List<ShoppingList>) {
        lists = newLists
        repo.save(newLists)
    }

    private fun updateList(listId: String, transform: (ShoppingList) -> ShoppingList) {
        commit(lists.map { if (it.id == listId) transform(it) else it })
    }

    // ---- Listas ----

    fun createList(name: String): String {
        val list = ShoppingList(name = name.trim().ifEmpty { "Nova lista" })
        commit(listOf(list) + lists)
        return list.id
    }

    fun renameList(listId: String, name: String) =
        updateList(listId) { it.copy(name = name.trim().ifEmpty { it.name }) }

    fun deleteList(listId: String) = commit(lists.filterNot { it.id == listId })

    /** Cria uma cópia da lista com todos os itens desmarcados (útil para compras recorrentes). */
    fun duplicateList(listId: String) {
        val source = lists.find { it.id == listId } ?: return
        val copy = ShoppingList(
            name = "${source.name} (cópia)",
            items = source.items.map {
                it.copy(id = UUID.randomUUID().toString(), checked = false, addedWhileShopping = false)
            },
        )
        commit(listOf(copy) + lists)
    }

    // ---- Itens ----

    fun addItem(listId: String, name: String, quantity: Double, unitPrice: Double?, checked: Boolean) {
        updateList(listId) { list ->
            val shopping = list.checkedCount > 0 || checked
            list.copy(
                items = list.items + ShoppingItem(
                    name = name.trim(),
                    quantity = quantity,
                    unitPrice = unitPrice,
                    checked = checked,
                    addedWhileShopping = shopping,
                ),
            )
        }
    }

    fun updateItem(listId: String, item: ShoppingItem) = updateList(listId) { list ->
        list.copy(items = list.items.map { if (it.id == item.id) item else it })
    }

    fun deleteItem(listId: String, itemId: String) = updateList(listId) { list ->
        list.copy(items = list.items.filterNot { it.id == itemId })
    }

    fun setChecked(listId: String, itemId: String, checked: Boolean) = updateList(listId) { list ->
        list.copy(items = list.items.map { if (it.id == itemId) it.copy(checked = checked) else it })
    }

    fun uncheckAll(listId: String) = updateList(listId) { list ->
        list.copy(items = list.items.map { it.copy(checked = false) })
    }
}
