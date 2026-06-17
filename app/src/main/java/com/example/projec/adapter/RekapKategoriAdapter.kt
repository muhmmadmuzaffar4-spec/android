package com.example.projec.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.projec.R
import com.example.projec.model.RekapKategori
import java.text.NumberFormat
import java.util.*

class RekapKategoriAdapter(private val items: List<RekapKategori>) :
    RecyclerView.Adapter<RekapKategoriAdapter.ViewHolder>() {

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvName: TextView = view.findViewById(R.id.tvCategoryName)
        val tvQty: TextView = view.findViewById(R.id.tvCategoryQty)
        val tvTotal: TextView = view.findViewById(R.id.tvCategoryTotal)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_rekap_kategori, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.tvName.text = item.kategori
        holder.tvQty.text = "${item.qty} pcs"
        
        val localeID = Locale("in", "ID")
        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
        numberFormat.maximumFractionDigits = 0
        holder.tvTotal.text = numberFormat.format(item.pendapatan)
    }

    override fun getItemCount() = items.size
}
