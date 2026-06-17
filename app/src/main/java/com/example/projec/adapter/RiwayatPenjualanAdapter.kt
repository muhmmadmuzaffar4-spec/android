package com.example.projec.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projec.R
import com.example.projec.model.RiwayatPenjualan
import com.example.projec.route.ApiConfig
import java.text.SimpleDateFormat
import java.util.Locale

class RiwayatPenjualanAdapter(
    private var items: List<RiwayatPenjualan>
) : RecyclerView.Adapter<RiwayatPenjualanAdapter.VH>() {

    class VH(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val imgBarang: ImageView = itemView.findViewById(R.id.imgBarang)
        val tvTanggal: TextView = itemView.findViewById(R.id.tvTanggal)
        val tvNamaBarang: TextView = itemView.findViewById(R.id.tvNamaBarang)
        val tvJumlahTitip: TextView = itemView.findViewById(R.id.tvJumlahTitip)
        val tvTerjual: TextView = itemView.findViewById(R.id.tvTerjual)
        val tvTotalPenjualan: TextView = itemView.findViewById(R.id.tvTotalPenjualan)
        val tvPotongan: TextView = itemView.findViewById(R.id.tvPotongan)
        val tvPenghasilanBersih: TextView = itemView.findViewById(R.id.tvPenghasilanBersih)
        val tvStatusBadge: TextView = itemView.findViewById(R.id.tvStatusBadge)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_riwayat_penjualan, parent, false)
        return VH(v)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: VH, position: Int) {
        val item = items[position]
        val context = holder.itemView.context

        // Tanggal
        holder.tvTanggal.text = formatTanggal(item.tanggal_transaksi)

        // Nama Barang
        holder.tvNamaBarang.text = item.nama_barang

        // Jumlah Titip (badge abu)
        holder.tvJumlahTitip.text = "${item.jumlah_titip} Unit"
        holder.tvJumlahTitip.backgroundTintList =
            ColorStateList.valueOf(Color.parseColor("#ECEFF1"))

        // Terjual (badge hijau/cyan)
        holder.tvTerjual.text = "${item.jumlah_terjual} Unit"
        holder.tvTerjual.backgroundTintList =
            ColorStateList.valueOf(Color.parseColor("#E0F7FA"))

        // Total Penjualan = jumlah_terjual × harga_jual
        val totalPenjualan = item.jumlah_terjual.toLong() * item.harga_jual.toLong()
        holder.tvTotalPenjualan.text = formatRupiah(totalPenjualan)

        // Potongan (merah)
        holder.tvPotongan.text = "- ${formatRupiah(item.potongan_kantin.toLong())}"

        // Penghasilan Bersih (hijau)
        holder.tvPenghasilanBersih.text = formatRupiah(item.total_tagihan.toLong())

        // Status Badge — logika sesuai web
        val status = item.status_barang.lowercase()
        val statusLabel: String
        val bgColor: String
        val textColor: Int

        when {
            status == "diterima" -> {
                statusLabel = "Dijual"
                bgColor = "#E8F5E9"
                textColor = ContextCompat.getColor(context, R.color.success_green)
            }
            status in listOf("dihapus_guru", "interaksi_selesai", "diarsipkan") -> {
                statusLabel = "✔ Interaksi Selesai"
                bgColor = "#E0F7FA"
                textColor = Color.parseColor("#00838F")
            }
            status == "sudah_diambil" -> {
                statusLabel = "Diambil"
                bgColor = "#FFF3E0"
                textColor = ContextCompat.getColor(context, R.color.warning_orange)
            }
            else -> {
                statusLabel = status.replaceFirstChar { it.uppercase() }
                bgColor = "#F5F5F5"
                textColor = Color.GRAY
            }
        }

        holder.tvStatusBadge.text = statusLabel
        holder.tvStatusBadge.backgroundTintList = ColorStateList.valueOf(Color.parseColor(bgColor))
        holder.tvStatusBadge.setTextColor(textColor)

        // Gambar
        val imageUrl = ApiConfig.barangImageUrl(item.gambar_barang)
        Glide.with(context)
            .load(imageUrl)
            .placeholder(R.drawable.ic_launcher_background)
            .error(R.drawable.ic_launcher_background)
            .centerCrop()
            .into(holder.imgBarang)
    }

    fun submitList(newItems: List<RiwayatPenjualan>) {
        items = newItems
        notifyDataSetChanged()
    }

    private fun formatRupiah(n: Long): String {
        val s = n.toString().reversed().chunked(3).joinToString(".").reversed()
        return "Rp $s"
    }

    private fun formatTanggal(raw: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale("id", "ID"))
            val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
            val date = inputFormat.parse(raw)
            if (date != null) outputFormat.format(date) else raw
        } catch (e: Exception) {
            // Coba parse format lain (dengan waktu)
            try {
                val inputFormat = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale("id", "ID"))
                val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
                val date = inputFormat.parse(raw)
                if (date != null) outputFormat.format(date) else raw
            } catch (e2: Exception) {
                raw
            }
        }
    }
}
