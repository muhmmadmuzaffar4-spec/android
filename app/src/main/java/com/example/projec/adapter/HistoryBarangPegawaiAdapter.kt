package com.example.projec.adapter

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projec.R
import com.example.projec.databinding.ItemHistoryPegawaiBinding
import com.example.projec.model.HistoryBarangPegawai
import com.example.projec.route.ApiConfig
import java.text.SimpleDateFormat
import java.util.Locale

class HistoryBarangPegawaiAdapter(private val context: Context) :
    ListAdapter<HistoryBarangPegawai, HistoryBarangPegawaiAdapter.ViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemHistoryPegawaiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = getItem(position)
        holder.bind(item)
    }

    inner class ViewHolder(private val binding: ItemHistoryPegawaiBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: HistoryBarangPegawai) {
            val url = ApiConfig.barangImageUrl(item.gambar_barang)
            
            Glide.with(context)
                .load(url)
                .placeholder(R.drawable.ic_launcher_background)
                .error(R.drawable.ic_launcher_background)
                .into(binding.imgBarang)

            binding.tvNamaBarang.text = item.nama_barang ?: "Tanpa Nama"
            binding.tvNamaGuru.text = item.nama_guru ?: "-"
            binding.tvStok.text = "${item.stok_barang ?: 0} Pcs"
            binding.tvHarga.text = formatRupiah((item.harga_jual ?: 0).toLong())
            
            // Format tanggal
            binding.tvTanggal.text = formatTanggal(item.updated_at ?: "")
            
            // Status (Selalu Diterima untuk history ini)
            // Bisa diberi warna hijau/biru
            binding.chipStatus.text = "Diterima"
            binding.chipStatus.setBackgroundResource(R.drawable.bg_status_item_diterima) 
            // Note: bg_status_item_diterima perlu dipastikan ada atau pakai logic code
            binding.chipStatus.setTextColor(Color.WHITE)
        }
    }

    private fun formatRupiah(n: Long): String {
        val s = n.toString().reversed().chunked(3).joinToString(".").reversed()
        return "Rp $s"
    }

    private fun formatTanggal(raw: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale("id", "ID"))
            val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
            val date = inputFormat.parse(raw)
            if (date != null) outputFormat.format(date) else raw
        } catch (e: Exception) {
            try {
                // Fallback format
                val input2 = SimpleDateFormat("yyyy-MM-dd", Locale("id", "ID"))
                val date2 = input2.parse(raw)
                if (date2 != null) SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(date2) else raw
            } catch (e2: Exception) {
                raw
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<HistoryBarangPegawai>() {
        override fun areItemsTheSame(oldItem: HistoryBarangPegawai, newItem: HistoryBarangPegawai): Boolean {
            return oldItem.id_barang == newItem.id_barang
        }

        override fun areContentsTheSame(oldItem: HistoryBarangPegawai, newItem: HistoryBarangPegawai): Boolean {
            return oldItem == newItem
        }
    }
}
