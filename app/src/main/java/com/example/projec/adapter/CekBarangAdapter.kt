package com.example.projec.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projec.R
import com.example.projec.databinding.ItemCekBarangBinding
import com.example.projec.model.BarangApproval
import com.example.projec.route.ApiConfig
import java.text.SimpleDateFormat
import java.util.Locale

class CekBarangAdapter(
    private val context: Context,
    private var items: MutableList<BarangApproval>,
    private val onActionClick: (BarangApproval, String) -> Unit // status: diterima / ditolak
) : RecyclerView.Adapter<CekBarangAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemCekBarangBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemCekBarangBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        
        // Setup Image URL (gunakan path yang benar)
        val url = ApiConfig.barangImageUrl(item.gambar_barang)
        
        Glide.with(context)
            .load(url)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .centerCrop()
            .into(holder.binding.imgBarang)

        holder.binding.tvNamaBarang.text = item.nama_barang ?: "Tanpa Nama"
        holder.binding.tvPengirim.text = "Pengirim: ${item.nama_guru ?: "-"}"
        holder.binding.tvKomposisi.text = "Komposisi: ${item.komposisi_barang ?: "-"}"
        holder.binding.tvKategori.text = item.kategori_barang ?: "-"
        holder.binding.tvTanggal.text = formatTanggal(item.created_at ?: "")

        // Tombol Actions
        holder.binding.btnTerima.setOnClickListener {
            onActionClick(item, "diterima")
        }

        holder.binding.btnTolak.setOnClickListener {
            onActionClick(item, "ditolak")
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<BarangApproval>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
    
    fun removeItem(item: BarangApproval) {
        val index = items.indexOf(item)
        if (index != -1) {
            items.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    private fun formatTanggal(raw: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale("id", "ID"))
            val outputFormat = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("id", "ID"))
            val date = inputFormat.parse(raw)
            if (date != null) outputFormat.format(date) else raw
        } catch (e: Exception) {
            raw
        }
    }
}
