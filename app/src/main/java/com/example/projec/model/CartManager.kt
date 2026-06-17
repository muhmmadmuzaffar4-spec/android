package com.example.projec.model

import com.example.projec.model.ProdukKantin

data class CartItem(
    val produk: ProdukKantin,
    var qty: Int
)

object CartManager {
    private val items = mutableListOf<CartItem>()

    fun getItems(): List<CartItem> {
        return items.toList()
    }

    fun addItem(produk: ProdukKantin, qty: Int = 1) {
        val existingItem = items.find { it.produk.id == produk.id }
        if (existingItem != null) {
            // Check stock limit
            val totalQty = existingItem.qty + qty
            existingItem.qty = if (totalQty > produk.stok) produk.stok else totalQty
        } else {
            items.add(CartItem(produk, if (qty > produk.stok) produk.stok else qty))
        }
    }

    fun removeItem(produkId: Int) {
        items.removeAll { it.produk.id == produkId }
    }

    fun updateQty(produkId: Int, qty: Int) {
        val item = items.find { it.produk.id == produkId }
        if (item != null) {
            if (qty > 0) {
                item.qty = if (qty > item.produk.stok) item.produk.stok else qty
            } else {
                removeItem(produkId)
            }
        }
    }

    fun clearCart() {
        items.clear()
    }

    fun getTotalPrice(): Int {
        return items.sumOf { it.produk.harga * it.qty }
    }

    fun getTotalItems(): Int {
        return items.sumOf { it.qty }
    }
}
