package dev.lucasmendes.listacompras.ui

import java.text.NumberFormat
import java.util.Locale

private val brLocale: Locale = Locale.forLanguageTag("pt-BR")
private val currency: NumberFormat = NumberFormat.getCurrencyInstance(brLocale)
private val decimal: NumberFormat = NumberFormat.getNumberInstance(brLocale).apply {
    maximumFractionDigits = 3
}

fun formatMoney(value: Double): String = currency.format(value)

fun formatQty(value: Double): String = decimal.format(value)

/** Para preencher campos de texto: 12.5 -> "12,50". */
fun moneyToInput(value: Double?): String =
    value?.let { String.format(brLocale, "%.2f", it) } ?: ""

fun qtyToInput(value: Double): String = formatQty(value).replace(".", "")

/** Aceita "12,50", "12.50", "R$ 1.234,56". */
fun parseNumber(text: String): Double? {
    var s = text.trim().replace("R$", "").replace(" ", "").replace(" ", "")
    if (s.isEmpty()) return null
    if (s.contains(',')) {
        s = s.replace(".", "").replace(',', '.')
    }
    return s.toDoubleOrNull()
}
