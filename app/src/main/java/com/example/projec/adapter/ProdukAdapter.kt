package com.example.projec.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projec.R
import com.example.projec.model.ProdukKantin
import java.text.NumberFormat
import java.util.*

class ProdukAdapter(
    private val context: Context,
    private var listProduk: List<ProdukKantin>,
    private val onAddToCart: (ProdukKantin) -> Unit,
    private val onItemClick: (ProdukKantin) -> Unit
) : RecyclerView.Adapter<ProdukAdapter.ViewHolder>() {

    private var filteredList = listProduk

    private fun resolveImageUrl(produk: ProdukKantin): String? {
        return when {
            !produk.gambar_url.isNullOrBlank() -> produk.gambar_url
            !produk.gambar.isNullOrBlank() -> produk.gambar
            else -> null
        }
    }

    class ViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgProduk: ImageView = itemView.findViewById(R.id.img_produk)
        val tvNama: TextView = itemView.findViewById(R.id.tv_nama_produk)
        val tvHarga: TextView = itemView.findViewById(R.id.tv_harga_produk)
        val tvPenitip: TextView = itemView.findViewById(R.id.tv_penitip)
        val tvStok: TextView = itemView.findViewById(R.id.tv_stok)
        val btnAdd: Button = itemView.findViewById(R.id.btn_add_cart)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        // Kita gunakan layout item_penjualan_pegawai yang ada atau buat baru?
        // Sebaiknya buat baru yg lebih cocok untuk grid (gambar besar)
        // Tapi untuk efisiensi, kita bisa pakai layout sederhana dulu.
        // Mari kita buat layout item_produk_kantin.xml nanti.
        // Untuk sekarang saya asumsikan layoutnya bernama item_produk_kantin
        val view = LayoutInflater.from(context).inflate(R.layout.item_produk_kantin, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val produk = filteredList[position]

        holder.tvNama.text = produk.nama
        
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        holder.tvHarga.text = numberFormat.format(produk.harga.toDouble())
        
        if (produk.penitip != null) {
            holder.tvPenitip.text = "Penitip: ${produk.penitip}"
            holder.tvPenitip.visibility = View.VISIBLE
        } else {
            holder.tvPenitip.visibility = View.GONE
        }
        
        holder.tvStok.text = "Stok: ${produk.stok}"

        if (produk.stok <= 0) {
            holder.btnAdd.isEnabled = false
            holder.btnAdd.text = "✕"
            holder.itemView.alpha = 0.5f
        } else {
            holder.btnAdd.isEnabled = true
            holder.btnAdd.text = "+"
            holder.itemView.alpha = 1.0f
        }

        Glide.with(context)
            .load(resolveImageUrl(produk))
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .override(300, 300) // Force resize to reduce memory
            .into(holder.imgProduk)

        holder.btnAdd.setOnClickListener {
            onAddToCart(produk)
        }

        holder.itemView.setOnClickListener {
            onItemClick(produk)
        }
    }

    override fun getItemCount(): Int {
        return filteredList.size
    }

    fun filter(query: String) {
        filteredList = if (query.isEmpty()) {
            listProduk
        } else {
            listProduk.filter {
                it.nama.contains(query, ignoreCase = true) || it.kategori.contains(query, ignoreCase = true)
            }
        }
        notifyDataSetChanged()
    }
    
    fun filterByCategory(category: String) {
        filteredList = if (category == "Semua") {
            listProduk
        } else {
             listProduk.filter { it.kategori.equals(category, ignoreCase = true) }
        }
        notifyDataSetChanged()
    }
    
    fun updateData(newList: List<ProdukKantin>) {
        listProduk = newList
        filteredList = newList
        notifyDataSetChanged()
    }
}
