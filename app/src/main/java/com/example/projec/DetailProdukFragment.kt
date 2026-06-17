package com.example.projec

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import com.bumptech.glide.Glide
import com.example.projec.databinding.FragmentDetailProdukBinding
import com.example.projec.model.ProdukKantin
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.projec.model.CartManager
import android.os.Build
import java.text.NumberFormat
import java.util.Locale

class DetailProdukFragment : Fragment() {

    private var _binding: FragmentDetailProdukBinding? = null
    private val binding get() = _binding!!
    private var produk: ProdukKantin? = null
    private var qty = 1
    private var totalBayar = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailProdukBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnBack.setOnClickListener {
            findNavController().navigateUp()
        }

        produk = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            arguments?.getParcelable(ARG_PRODUK, ProdukKantin::class.java)
        } else {
            @Suppress("DEPRECATION")
            arguments?.getParcelable(ARG_PRODUK)
        }
        if (produk == null) {
            Toast.makeText(requireContext(), "Data produk tidak ditemukan", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
            return
        }

        setupUI()

        binding.btnPlus.setOnClickListener { changeQty(1) }
        binding.btnMinus.setOnClickListener { changeQty(-1) }
        
        binding.btnAddToCart.setOnClickListener {
            if (produk!!.stok < qty) {
                Toast.makeText(requireContext(), "Stok tidak mencukupi!", Toast.LENGTH_SHORT).show()
            } else {
                addToCartAndReturn()
            }
        }
    }

    private fun setupUI() {
        produk?.let { p ->
            binding.tvNamaProduk.text = p.nama
            binding.tvStok.text = "Stok Tersedia: ${p.stok}"
            
            if (p.penitip != null) {
                binding.tvPenitip.text = "Penitip: ${p.penitip}"
                binding.tvPenitip.visibility = View.VISIBLE
            } else {
                binding.tvPenitip.visibility = View.GONE
            }

            Glide.with(this)
                .load(p.gambar_url)
                .placeholder(R.drawable.ic_launcher_background)
                .into(binding.imgProduk)

            val localeID = Locale("in", "ID")
            val numberFormat = NumberFormat.getCurrencyInstance(localeID)
            binding.tvHargaProduk.text = numberFormat.format(p.harga.toDouble())

            updateTotal()
            
            if (p.stok <= 0) {
                binding.btnAddToCart.isEnabled = false
                binding.btnAddToCart.text = "STOK HABIS"
                binding.btnPlus.isEnabled = false
            }
        }
    }

    private fun changeQty(delta: Int) {
        val newQty = qty + delta
        if (newQty in 1..produk!!.stok) {
            qty = newQty
            binding.tvQty.text = qty.toString()
            updateTotal()
        }
    }

    private fun updateTotal() {
        produk?.let { p ->
            totalBayar = p.harga * qty
            val localeID = Locale("in", "ID")
            val numberFormat = NumberFormat.getCurrencyInstance(localeID)
            binding.tvTotalBayar.text = numberFormat.format(totalBayar.toDouble())
        }
    }

    private fun addToCartAndReturn() {
        produk?.let { p ->
            CartManager.addItem(p, qty)
            Toast.makeText(requireContext(), "${p.nama} ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
            findNavController().navigateUp()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val ARG_PRODUK = "extra_produk"

        fun newInstance(produk: ProdukKantin): DetailProdukFragment {
            val fragment = DetailProdukFragment()
            val args = Bundle()
            args.putParcelable(ARG_PRODUK, produk)
            fragment.arguments = args
            return fragment
        }
    }
}
