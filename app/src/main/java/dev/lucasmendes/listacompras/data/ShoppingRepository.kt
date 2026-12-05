package dev.lucasmendes.listacompras.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Persistência local simples em JSON (SharedPreferences). */
class ShoppingRepository(context: Context) {

    private val prefs = context.getSharedPreferences("lista_compras", Context.MODE_PRIVATE)

    fun load(): List<ShoppingList> {
        val raw = prefs.getString(KEY, null) ?: return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { listFromJson(arr.getJSONObject(it)) }
        } catch (e: Exception) {
            emptyList()
        }
    }

    fun save(lists: List<ShoppingList>) {
        val arr = JSONArray()
        lists.forEach { arr.put(listToJson(it)) }
        prefs.edit().putString(KEY, arr.toString()).apply()
    }

    private fun listToJson(list: ShoppingList) = JSONObject().apply {
        put("id", list.id)
        put("name", list.name)
        put("createdAt", list.createdAt)
        put("items", JSONArray().apply { list.items.forEach { put(itemToJson(it)) } })
    }

    private fun itemToJson(item: ShoppingItem) = JSONObject().apply {
        put("id", item.id)
        put("name", item.name)
        put("quantity", item.quantity)
        if (item.unitPrice != null) put("unitPrice", item.unitPrice)
        put("checked", item.checked)
        put("addedWhileShopping", item.addedWhileShopping)
    }

    private fun listFromJson(o: JSONObject): ShoppingList {
        val itemsArr = o.optJSONArray("items") ?: JSONArray()
        return ShoppingList(
            id = o.getString("id"),
            name = o.getString("name"),
            createdAt = o.optLong("createdAt", System.currentTimeMillis()),
            items = (0 until itemsArr.length()).map { itemFromJson(itemsArr.getJSONObject(it)) },
        )
    }

    private fun itemFromJson(o: JSONObject) = ShoppingItem(
        id = o.getString("id"),
        name = o.getString("name"),
        quantity = o.optDouble("quantity", 1.0),
        unitPrice = if (o.has("unitPrice") && !o.isNull("unitPrice")) o.getDouble("unitPrice") else null,
        checked = o.optBoolean("checked", false),
        addedWhileShopping = o.optBoolean("addedWhileShopping", false),
    )

    private companion object {
        const val KEY = "lists_v1"
    }
}
