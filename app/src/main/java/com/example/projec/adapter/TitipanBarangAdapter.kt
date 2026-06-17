package com.example.projec.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projec.R
import com.example.projec.model.TampilTitipanBarang
import com.example.projec.route.ApiConfig

class TitipanBarangAdapter(
    private var items: List<TampilTitipanBarang>,
    private val onDelete: (TampilTitipanBarang) -> Unit
) : RecyclerView.Adapter<TitipanBarangAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBarang: ImageView = itemView.findViewById(R.id.imgBarang)
        val tvNama: TextView = itemView.findViewById(R.id.tvNamaBarang)
        val tvKomposisi: TextView = itemView.findViewById(R.id.tvKomposisi)
        val tvHarga: TextView = itemView.findViewById(R.id.tvHarga)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
        val tvKategori: TextView = itemView.findViewById(R.id.tvKategori)
        val tvStokStatus: TextView = itemView.findViewById(R.id.tvStokStatus)
        val btnDelete: ImageButton = itemView.findViewById(R.id.btnDelete)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_titipan_barang, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        // Nama
        holder.tvNama.text = item.nama_barang

        // Komposisi
        if (!item.komposisi_barang.isNullOrBlank()) {
            holder.tvKomposisi.text = item.komposisi_barang
            holder.tvKomposisi.visibility = View.VISIBLE
        } else {
            holder.tvKomposisi.visibility = View.GONE
        }

        // Harga
        holder.tvHarga.text = formatRupiah(item.harga_jual)

        // Stok
        holder.tvStokStatus.text = "Stok: ${item.stok_barang}"

        // Kategori Badge
        if (!item.kategori_barang.isNullOrBlank()) {
            holder.tvKategori.text = item.kategori_barang
            holder.tvKategori.visibility = View.VISIBLE
            holder.tvKategori.backgroundTintList =
                ColorStateList.valueOf(Color.parseColor("#E1F5FE"))
        } else {
            holder.tvKategori.visibility = View.GONE
        }

        // === STATUS BADGE (sesuai logika web) ===
        val status = item.status_barang.lowercase()
        val statusLabel: String
        val bgColor: String
        val textColor: Int

        when {
            status == "menunggu_cek" -> {
                statusLabel = "Menunggu Cek"
                bgColor = "#FFF3E0"
                textColor = ContextCompat.getColor(context, R.color.warning_orange)
            }
            status == "diterima" -> {
                statusLabel = "Diterima"
                bgColor = "#E8F5E9"
                textColor = ContextCompat.getColor(context, R.color.success_green)
            }
            status == "ditolak" -> {
                statusLabel = "Ditolak"
                bgColor = "#FFEBEE"
                textColor = ContextCompat.getColor(context, R.color.merah)
            }
            status == "interaksi_selesai" || status == "diarsipkan" -> {
                statusLabel = "Selesai"
                bgColor = "#E3F2FD"
                textColor = ContextCompat.getColor(context, R.color.primary_blue)
            }
            status == "sudah_diambil" -> {
                statusLabel = "Sudah Diambil"
                bgColor = "#E8F5E9"
                textColor = ContextCompat.getColor(context, R.color.primary_blue)
            }
            else -> {
                statusLabel = "Draft"
                bgColor = "#F5F5F5"
                textColor = Color.GRAY
            }
        }

        holder.tvStatusBadge.text = statusLabel
        holder.tvStatusBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor(bgColor))
        holder.tvStatusBadge.setTextColor(textColor)

        // === GAMBAR ===
        val imageUrl = ApiConfig.barangImageUrl(item.gambar_barang)
        Glide.with(context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .override(200, 200) // Lower resolution for list items
            .centerCrop()
            .into(holder.imgBarang)

        // === HAPUS ===
        holder.btnDelete.setOnClickListener {
            onDelete(items[holder.adapterPosition])
        }
    }

    fun submitList(newItems: List<TampilTitipanBarang>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun formatRupiah(n: Int): String {
        val s = n.toString().reversed().chunked(3).joinToString(".").reversed()
        return "Rp $s"
    }
}
