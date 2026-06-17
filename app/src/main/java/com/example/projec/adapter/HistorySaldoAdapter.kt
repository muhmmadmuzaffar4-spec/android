package com.example.projec.adapter

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projec.R
import com.example.projec.model.HistorySaldo
import java.text.NumberFormat
import java.util.*

class HistorySaldoAdapter(private val historyList: List<HistorySaldo>) :
    RecyclerView.Adapter<HistorySaldoAdapter.SaldoViewHolder>() {

    class SaldoViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val flIconContainer: FrameLayout = itemView.findViewById(R.id.flIconContainer)
        val ivTxIcon: ImageView = itemView.findViewById(R.id.ivTxIcon)
        val tvTxTitle: TextView = itemView.findViewById(R.id.tvTxTitle)
        val tvTxKeterangan: TextView = itemView.findViewById(R.id.tvTxKeterangan)
        val tvTxTanggal: TextView = itemView.findViewById(R.id.tvTxTanggal)
        val tvTxAmount: TextView = itemView.findViewById(R.id.tvTxAmount)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SaldoViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_history_saldo, parent, false)
        return SaldoViewHolder(view)
    }

    override fun onBindViewHolder(holder: SaldoViewHolder, position: Int) {
        val item = historyList[position]

        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0

        val formattedAmount = numberFormat.format(item.jumlah).replace("Rp", "Rp ")

        holder.tvTxTanggal.text = item.tanggal
        holder.tvTxKeterangan.text = item.keterangan ?: "-"

        if (item.jenis.lowercase(Locale.ROOT) == "topup") {
            holder.tvTxTitle.text = "Top Up Saldo"
            holder.tvTxAmount.text = "+ $formattedAmount"
            holder.tvTxAmount.setTextColor(Color.parseColor("#2E7D32")) // Dark Green

            // Green Icon Container
            holder.flIconContainer.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#E8F5E9"))
            holder.ivTxIcon.setImageResource(R.drawable.ic_add)
            holder.ivTxIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#2E7D32"))
        } else {
            holder.tvTxTitle.text = "Belanja Kantin"
            holder.tvTxAmount.text = "- $formattedAmount"
            holder.tvTxAmount.setTextColor(Color.parseColor("#C62828")) // Dark Red

            // Red Icon Container
            holder.flIconContainer.backgroundTintList = ColorStateList.valueOf(Color.parseColor("#FFEBEE"))
            holder.ivTxIcon.setImageResource(R.drawable.ic_remove)
            holder.ivTxIcon.imageTintList = ColorStateList.valueOf(Color.parseColor("#C62828"))
        }
    }

    override fun getItemCount(): Int {
        return historyList.size
    }
}
