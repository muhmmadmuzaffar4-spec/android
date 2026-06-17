package com.example.projec.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projec.R
import com.example.projec.model.SetoranItem
import com.google.android.material.button.MaterialButton
import java.text.NumberFormat
import java.util.*

class SetoranAdapter(
    private var items: List<SetoranItem>,
    private val onChecklistClick: (SetoranItem) -> Unit
) : RecyclerView.Adapter<SetoranAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvAmount: TextView = view.findViewById(R.id.tvAmount)
        val tvStatus: TextView = view.findViewById(R.id.tvStatus)
        val tvBendahara: TextView = view.findViewById(R.id.tvBendahara)
        val btnChecklist: MaterialButton = view.findViewById(R.id.btnChecklist)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_setoran_pegawai, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        holder.tvAmount.text = numberFormat.format(item.total_pendapatan)
        
        holder.tvStatus.text = "Status: ${item.status.uppercase()}"
        holder.tvBendahara.text = "Bendahara: ${item.nama_bendahara ?: "-"}"

        if (item.waktu_terima_pegawai != null) {
            holder.btnChecklist.text = "SAYA TERIMA"
            holder.btnChecklist.isEnabled = false
            holder.btnChecklist.setTextColor(Color.GRAY)
            holder.btnChecklist.setIconResource(R.drawable.ic_history)
        } else {
            holder.btnChecklist.text = "Ceklis Saya"
            holder.btnChecklist.isEnabled = true
            holder.btnChecklist.setOnClickListener { onChecklistClick(item) }
        }
    }

    override fun getItemCount() = items.size

    fun updateData(newItems: List<SetoranItem>) {
        items = newItems
        notifyDataSetChanged()
    }
}
