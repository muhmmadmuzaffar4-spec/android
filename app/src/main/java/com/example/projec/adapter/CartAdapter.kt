package com.example.projec.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projec.R
import com.example.projec.databinding.ItemCartBinding
import com.example.projec.model.CartItem
import java.text.NumberFormat
import java.util.Locale

class CartAdapter(
    private val dataList: MutableList<CartItem>,
    val onQtyChangeListener: (CartItem) -> Unit,
    val onDeleteListener: (CartItem) -> Unit
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    private fun resolveImageUrl(item: CartItem): String? {
        return when {
            !item.produk.gambar_url.isNullOrBlank() -> item.produk.gambar_url
            !item.produk.gambar.isNullOrBlank() -> item.produk.gambar
            else -> null
        }
    }

    inner class CartViewHolder(val binding: ItemCartBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(item: CartItem) {
            binding.tvNama.text = item.produk.nama
            binding.tvKategori.text = item.produk.kategori
            
            val localeID = Locale("in", "ID")
            val numberFormat = NumberFormat.getCurrencyInstance(localeID)
            numberFormat.maximumFractionDigits = 0
            binding.tvHarga.text = numberFormat.format(item.produk.harga.toDouble())
            
            binding.tvQty.text = item.qty.toString()
            binding.tvStok.text = "Stok: ${item.produk.stok}"
            
            val subtotal = item.produk.harga * item.qty
            binding.tvSubtotal.text = numberFormat.format(subtotal.toDouble())

            Glide.with(itemView.context)
                .load(resolveImageUrl(item))
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .centerCrop()
                .into(binding.ivProduk)

            binding.btnPlus.setOnClickListener {
                if (item.qty < item.produk.stok) {
                    item.qty++
                    binding.tvQty.text = item.qty.toString()
                    val newSubtotal = item.produk.harga * item.qty
                    binding.tvSubtotal.text = numberFormat.format(newSubtotal.toDouble())
                    onQtyChangeListener(item)
                } else {
                    Toast.makeText(itemView.context, "Stok tidak mencukupi", Toast.LENGTH_SHORT).show()
                }
            }

            binding.btnMinus.setOnClickListener {
                if (item.qty > 1) {
                    item.qty--
                    binding.tvQty.text = item.qty.toString()
                    val newSubtotal = item.produk.harga * item.qty
                    binding.tvSubtotal.text = numberFormat.format(newSubtotal.toDouble())
                    onQtyChangeListener(item)
                }
            }

            binding.btnDelete.setOnClickListener {
                onDeleteListener(item)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = ItemCartBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun getItemCount(): Int = dataList.size

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(dataList[position])
    }

    fun updateData(newData: List<CartItem>) {
        dataList.clear()
        dataList.addAll(newData)
        notifyDataSetChanged()
    }
}
