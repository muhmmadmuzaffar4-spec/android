package com.example.projec.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projec.R
import com.example.projec.model.HistoryJajanan
import com.example.projec.route.ApiConfig
import java.text.NumberFormat
import java.util.Locale

class HistoryJajananAdapter(private val historyList: List<HistoryJajanan>) :
    RecyclerView.Adapter<HistoryJajananAdapter.HistoryViewHolder>() {

    class HistoryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivItemGambar: ImageView = itemView.findViewById(R.id.ivItemGambar)
        val tvItemNama: TextView = itemView.findViewById(R.id.tvItemNama)
        val tvItemKategori: TextView = itemView.findViewById(R.id.tvItemKategori)
        val tvItemTanggal: TextView = itemView.findViewById(R.id.tvItemTanggal)
        val tvItemTotal: TextView = itemView.findViewById(R.id.tvItemTotal)
        val tvItemQty: TextView = itemView.findViewById(R.id.tvItemQty)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HistoryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_jajanan, parent, false)
        return HistoryViewHolder(view)
    }

    override fun onBindViewHolder(holder: HistoryViewHolder, position: Int) {
        val item = historyList[position]

        holder.tvItemNama.text = item.nama_barang
        holder.tvItemKategori.text = item.kategori.replaceFirstChar { it.uppercase() }
        holder.tvItemTanggal.text = item.tanggal
        holder.tvItemQty.text = "Qty: ${item.qty}"

        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        holder.tvItemTotal.text = "- " + numberFormat.format(item.total).replace("Rp", "Rp ")

        val imageUrl = resolveImageUrl(item)
        Glide.with(holder.itemView.context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .centerCrop()
            .into(holder.ivItemGambar)
    }

    override fun getItemCount(): Int {
        return historyList.size
    }

    private fun resolveImageUrl(item: HistoryJajanan): String? {
        val rawImage = when {
            !item.gambar_url.isNullOrBlank() -> item.gambar_url
            !item.gambar.isNullOrBlank() -> item.gambar
            else -> null
        }?.trim().orEmpty()

        if (rawImage.isEmpty()) {
            return null
        }

        if (rawImage.startsWith("http://", ignoreCase = true) || rawImage.startsWith("https://", ignoreCase = true)) {
            return rawImage
        }

        return when {
            rawImage.startsWith("storage/") || rawImage.startsWith("uploads/") -> "${ApiConfig.publicBaseUrl}${rawImage.trimStart('/')}"
            rawImage.contains("/") -> "${ApiConfig.publicBaseUrl}${rawImage.trimStart('/')}"
            else -> "${ApiConfig.publicBaseUrl}uploads/makanan/$rawImage"
        }
    }
}
