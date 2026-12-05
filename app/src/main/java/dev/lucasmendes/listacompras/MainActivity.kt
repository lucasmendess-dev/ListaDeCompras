package dev.lucasmendes.listacompras

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.compose.viewModel
import dev.lucasmendes.listacompras.ui.AppTheme
import dev.lucasmendes.listacompras.ui.ListDetailScreen
import dev.lucasmendes.listacompras.ui.ListsScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AppTheme {
                val vm: ShoppingViewModel = viewModel()
                var openListId by rememberSaveable { mutableStateOf<String?>(null) }
                val current = openListId?.let { id -> vm.lists.find { it.id == id } }

                if (current != null) {
                    BackHandler { openListId = null }
                    ListDetailScreen(
                        list = current,
                        onBack = { openListId = null },
                        onAddItem = { vm.addItem(current.id, it.name, it.quantity, it.unitPrice, it.inCart) },
                        onUpdateItem = { vm.updateItem(current.id, it) },
                        onDeleteItem = { vm.deleteItem(current.id, it) },
                        onSetChecked = { itemId, checked -> vm.setChecked(current.id, itemId, checked) },
                        onUncheckAll = { vm.uncheckAll(current.id) },
                        onRename = { vm.renameList(current.id, it) },
                        onDeleteList = {
                            openListId = null
                            vm.deleteList(current.id)
                        },
                    )
                } else {
                    ListsScreen(
                        lists = vm.lists,
                        onOpen = { openListId = it },
                        onCreate = { openListId = vm.createList(it) },
                        onRename = vm::renameList,
                        onDuplicate = vm::duplicateList,
                        onDelete = vm::deleteList,
                    )
                }
            }
        }
    }
}
