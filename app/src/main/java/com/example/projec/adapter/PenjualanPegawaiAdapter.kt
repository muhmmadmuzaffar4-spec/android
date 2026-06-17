package com.example.projec.adapter

import android.content.Context
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.projec.databinding.ItemPenjualanPegawaiBinding
import com.example.projec.model.PenjualanPegawai
import java.text.NumberFormat
import java.util.Locale

class PenjualanPegawaiAdapter(
    private val context: Context,
    private var items: MutableList<PenjualanPegawai>,
    private val onSimpanClick: (PenjualanPegawai, Int) -> Unit
) : RecyclerView.Adapter<PenjualanPegawaiAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemPenjualanPegawaiBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemPenjualanPegawaiBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        
        holder.binding.tvTanggal.text = item.tanggal_transaksi ?: "-"
        holder.binding.tvNamaBarang.text = item.nama_barang ?: "Tanpa Nama"
        holder.binding.tvHarga.text = formatRupiah(item.harga_jual ?: 0)
        
        holder.binding.tvTitip.text = item.jumlah_titip.toString()
        holder.binding.tvSisa.text = item.sisa_barang.toString()
        
        // Form Input
        // Hapus listener dulu supaya tidak trigger saat setText
        holder.binding.etTerjual.setOnFocusChangeListener(null) 
        if (!holder.binding.etTerjual.hasFocus()) {
            holder.binding.etTerjual.setText(item.jumlah_terjual.toString())
        }

        holder.binding.tvPotongan.text = formatRupiah(item.potongan_kantin ?: 0)
        holder.binding.tvTotal.text = formatRupiah(item.total_tagihan ?: 0)
        
        // Button Simpan
        holder.binding.btnSimpan.setOnClickListener {
            val terjualStr = holder.binding.etTerjual.text.toString()
            val terjual = terjualStr.toIntOrNull() ?: 0
            val titip = item.jumlah_titip ?: 0
            
            if (terjual > titip) {
                Toast.makeText(context, "Terjual tidak boleh > Titip ($titip)", Toast.LENGTH_SHORT).show()
            } else {
                onSimpanClick(item, terjual)
            }
        }
    }

    override fun getItemCount(): Int = items.size

    fun updateList(newItems: List<PenjualanPegawai>) {
        items.clear()
        items.addAll(newItems)
        notifyDataSetChanged()
    }
    
    private fun formatRupiah(number: Int): String {
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        return numberFormat.format(number).replace("Rp", "Rp ")
    }
}
