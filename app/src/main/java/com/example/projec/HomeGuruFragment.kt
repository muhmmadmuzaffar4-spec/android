package com.example.projec

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projec.adapter.TitipanBarangAdapter
import com.example.projec.databinding.FragmentHomeGuruBinding
import com.example.projec.helpar.sessionmanager
import com.example.projec.model.DashboardResponse
import com.example.projec.model.TampilTitipanBarang
import com.example.projec.route.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeGuruFragment : Fragment() {

    private var _binding: FragmentHomeGuruBinding? = null
    private val binding get() = _binding!!
    private lateinit var session: sessionmanager
    private lateinit var adapter: TitipanBarangAdapter
    
    // Banner handler
    private val handler = android.os.Handler(android.os.Looper.getMainLooper())
    private lateinit var runnable: Runnable
    
    // Store full list for filtering
    private var allItems: List<TampilTitipanBarang> = listOf()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeGuruBinding.inflate(inflater, container, false)
        session = sessionmanager.init(requireContext())
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUser()
        setupBanner()
        setupRecyclerView()
        setupActions()
        
        // Initial Fetch
        fetchData()

        binding.btnProfile.setOnClickListener {
            findNavController()
                .navigate(R.id.action_homeGuruFragment_to_profileFragment)
        }

    }

    private fun setupUser() {
        val namaUser = session.getNama() ?: "User"
        binding.tvWelcomeName.text = "Halo, $namaUser,Welcome Dashboard Penitipan"
        
        // Load Profile Image
        val photoUrl = session.loginSession?.photo
        if (!photoUrl.isNullOrEmpty()) {
             // Implementation for loading profile image if requested, 
             // but user didn't explicitly complain about image *content*, just *location*.
             // Assuming Glide is used elsewhere or default is fine.
             // Adding Glide for completeness since it was there before.
             com.bumptech.glide.Glide.with(requireContext())
                .load(photoUrl)
                .placeholder(R.drawable.ic_person)
                .error(R.drawable.ic_person)
                .into(binding.imgProfileHome)
        }
    }
    
    private fun setupBanner() {
        val images = listOf(
            R.drawable.design,
            R.drawable.palangdarelilmi,
            R.drawable.pondokdarelilmi,
            R.drawable.gerbangdarelilmi,
            R.drawable.sumatrabarat
        )

        val bannerAdapter = com.example.projec.adapter.BannerAdapter(images)
        binding.bannerViewPager.adapter = bannerAdapter

        // Start from a large middle position so it can scroll forward infinitely
        // Start from a middle position for virtual infinite scroll
        val initialPosition = 500 - (500 % images.size)
        binding.bannerViewPager.setCurrentItem(initialPosition, false)

        // Setup dot indicators
        val layoutIndicator = binding.layoutIndicatorGuru
        setupIndicators(layoutIndicator, images.size)
        setCurrentIndicator(layoutIndicator, 0)

        binding.bannerViewPager.registerOnPageChangeCallback(object : androidx.viewpager2.widget.ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val realPosition = position % images.size
                setCurrentIndicator(layoutIndicator, realPosition)
                handler.removeCallbacks(runnable)
                handler.postDelayed(runnable, 3000)
            }
        })

        // Auto Scroll — always moves forward
        runnable = Runnable {
            if (_binding != null) {
                binding.bannerViewPager.setCurrentItem(binding.bannerViewPager.currentItem + 1, true)
            }
        }
        handler.postDelayed(runnable, 3000)
    }

    private fun setupIndicators(layout: android.widget.LinearLayout, count: Int) {
        layout.removeAllViews()
        for (i in 0 until count) {
            val dot = android.widget.ImageView(requireContext())
            dot.setImageDrawable(ContextCompat.getDrawable(requireContext(), R.drawable.bg_indicator_inactive))
            val params = android.widget.LinearLayout.LayoutParams(
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT,
                android.widget.LinearLayout.LayoutParams.WRAP_CONTENT
            )
            params.setMargins(8, 0, 8, 0)
            layout.addView(dot, params)
        }
    }

    private fun setCurrentIndicator(layout: android.widget.LinearLayout, index: Int) {
        for (i in 0 until layout.childCount) {
            val dot = layout.getChildAt(i) as android.widget.ImageView
            dot.setImageDrawable(
                ContextCompat.getDrawable(
                    requireContext(),
                    if (i == index) R.drawable.bg_indicator_active else R.drawable.bg_indicator_inactive
                )
            )
        }
    }

    private fun setupRecyclerView() {
        adapter = TitipanBarangAdapter(listOf()) { item ->
             // Delete action or Detail action
             confirmDelete(item)
        }
        binding.rvTitipanBarang.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTitipanBarang.adapter = adapter
    }
    
    private fun setupActions() {
        binding.btnTitipBarang.setOnClickListener {
            findNavController().navigate(R.id.tambahTitipanBarangFragment)
        }
        
        // Filter Chips
        binding.chipSemua.setOnClickListener { applyFilter("semua"); updateChipUI(binding.chipSemua) }
        binding.chipMenunggu.setOnClickListener { applyFilter("menunggu"); updateChipUI(binding.chipMenunggu) }
        binding.chipDiterima.setOnClickListener { applyFilter("diterima"); updateChipUI(binding.chipDiterima) }
        binding.chipDitolak.setOnClickListener { applyFilter("ditolak"); updateChipUI(binding.chipDitolak) }

        // Riwayat Penjualan
        binding.btnRiwayat.setOnClickListener {
            findNavController().navigate(R.id.action_homeGuruFragment_to_riwayatPenjualanFragment)
        }

        // Lihat Semua → ke TampilTitipanBarangFragment
        binding.btnLihatSemua.setOnClickListener {
            findNavController().navigate(R.id.action_homeGuruFragment_to_tampilTitipanBarangFragment)
        }
    }
    
    private fun updateChipUI(selectedChip: TextView) {
        val chips = listOf(binding.chipSemua, binding.chipMenunggu, binding.chipDiterima, binding.chipDitolak)
        
        chips.forEach { chip ->
            if (chip == selectedChip) {
                // Active Style
                chip.setBackgroundResource(R.drawable.bg_button_login) // Assuming blue/primary
                chip.setTextColor(Color.WHITE)
            } else {
                // Inactive Style
                chip.setBackgroundResource(R.drawable.bg_input) // Assuming gray/outline
                chip.setTextColor(Color.parseColor("#666666"))
            }   
        }
    }

    private fun fetchData() {
        val idGuru = session.getUserId()
        if (idGuru == 0) return

        // 1. Fetch Stats (For Total Count)
        RetrofitClient.instance.getDashboardStats(idGuru).enqueue(object : Callback<DashboardResponse> {
            override fun onResponse(call: Call<DashboardResponse>, response: Response<DashboardResponse>) {
                if (_binding != null && response.isSuccessful && response.body() != null) {
                    val stats = response.body()!!
                    binding.tvTotalAktif.text = stats.total.toString()
                    binding.tvMenunggu.text = stats.menunggu.toString()
                    binding.tvDiterima.text = stats.diterima.toString()
                    binding.tvDitolak.text = stats.ditolak.toString()
                }
            }
            override fun onFailure(call: Call<DashboardResponse>, t: Throwable) { }
        })
        
        // 2. Fetch List (For Items & Revenue)
        RetrofitClient.instance.panggilTampilTitipanBarang(idGuru).enqueue(object : Callback<List<TampilTitipanBarang>> {
            override fun onResponse(call: Call<List<TampilTitipanBarang>>, response: Response<List<TampilTitipanBarang>>) {
                if (_binding != null) {
                    if (response.isSuccessful && response.body() != null) {
                        allItems = response.body()!!
                        
                        // Initial Show: Todos
                        adapter.submitList(allItems)
                        
                        // Calculate Revenue (Estimasi)
                        calculateRevenue(allItems)
                    }
                }
            }
            override fun onFailure(call: Call<List<TampilTitipanBarang>>, t: Throwable) {
                if (context != null) {
                    Toast.makeText(requireContext(), "Gagal memuat barang", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }
    
    private fun applyFilter(status: String) {
        if (_binding == null) return
        val filtered = when (status) {
            "semua" -> allItems
            "menunggu" -> allItems.filter { it.status_barang.lowercase().contains("menunggu") }
            "diterima" -> allItems.filter { it.status_barang.lowercase().contains("diterima") || it.status_barang.lowercase().contains("selesai") }
            "ditolak" -> allItems.filter { it.status_barang.lowercase().contains("ditolak") }
            else -> allItems
        }
        adapter.submitList(filtered)
    }
    
    private fun calculateRevenue(items: List<TampilTitipanBarang>) {
        val totalRevenue = items.filter { !it.status_barang.lowercase().contains("ditolak") }
            .sumOf { it.harga_jual.toLong() * it.stok_barang }
            
        binding.tvEstimasiRevenue.text = formatRupiah(totalRevenue)
    }

    private fun formatRupiah(number: Long): String {
        val s = number.toString().reversed().chunked(3).joinToString(".").reversed()
        return "Rp $s"
    }

    private fun confirmDelete(item: TampilTitipanBarang) {
        val builder = androidx.appcompat.app.AlertDialog.Builder(requireContext())
        builder.setTitle("Hapus Barang")
        builder.setMessage("Apakah Anda yakin ingin menghapus ${item.nama_barang}?")
        builder.setPositiveButton("Hapus") { _, _ ->
            deleteBarang(item.id_barang)
        }
        builder.setNegativeButton("Batal") { dialog, _ ->
            dialog.dismiss()
        }
        builder.show()
    }

    private fun deleteBarang(idBarang: Int) {
        RetrofitClient.instance.deleteBarang(idBarang).enqueue(object : Callback<com.example.projec.model.TitipanResponse> {
            override fun onResponse(
                call: Call<com.example.projec.model.TitipanResponse>,
                response: Response<com.example.projec.model.TitipanResponse>
            ) {
                if (context == null) return
                
                if (response.isSuccessful) {
                    Toast.makeText(requireContext(), "Barang berhasil dihapus", Toast.LENGTH_SHORT).show()
                    fetchData()
                } else {
                    Toast.makeText(requireContext(), "Gagal menghapus barang: ${response.message()}", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<com.example.projec.model.TitipanResponse>, t: Throwable) {
                if (context != null) {
                    Toast.makeText(requireContext(), "Terjadi kesalahan: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            }
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        handler.removeCallbacks(runnable)
        _binding = null
    }
}
