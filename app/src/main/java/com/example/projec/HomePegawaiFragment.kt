package com.example.projec

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import androidx.viewpager2.widget.ViewPager2
import com.example.projec.adapter.BannerAdapter
import com.example.projec.adapter.ProdukAdapter
import com.example.projec.adapter.RekapKategoriAdapter
import com.example.projec.adapter.SetoranAdapter
import com.example.projec.databinding.FragmentHomePegawaiBinding
import com.example.projec.helpar.sessionmanager
import com.example.projec.model.*
import com.example.projec.route.RouteConfig
import com.example.projec.route.AladhanApi
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

class HomePegawaiFragment : Fragment() {

    private var _binding: FragmentHomePegawaiBinding? = null
    private val binding get() = _binding!!
    private lateinit var session: sessionmanager
    private lateinit var adapter: ProdukAdapter
    private lateinit var setoranAdapter: SetoranAdapter
    private lateinit var rekapAdapter: RekapKategoriAdapter
    
    private lateinit var bannerAdapter: BannerAdapter
    private val sliderHandler = Handler(Looper.getMainLooper())
    private val sliderRunnable = Runnable {
        if (_binding != null) {
            val viewPager = binding.root.findViewById<ViewPager2>(R.id.viewPagerBanner)
            if (viewPager.currentItem == bannerAdapter.itemCount - 1) {
                viewPager.currentItem = 0
            } else {
                viewPager.currentItem = viewPager.currentItem + 1
            }
        }
    }

    private var currentTimings: PrayerTimings? = null
    private val prayerHandler = Handler(Looper.getMainLooper())
    private val prayerRunnable = object : Runnable {
        override fun run() {
            updatePrayerWidget()
            prayerHandler.postDelayed(this, 60000)
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomePegawaiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        session = sessionmanager.init(requireContext())
        val nama = session.loginSession?.nama ?: "Pegawai"
        binding.tvWelcomeName.text = getString(R.string.welcome_name_format, nama)

        setupRecyclerView()
        setupActions()
        setupScrollCoordination()
        
        // Initial Fetch
        setupCategoryButtons()
        setupBanner()
        setupSearch()
        setupQuickActions()

        binding.swipeRefresh.setOnRefreshListener {
            loadData()
        }
        binding.btnRetry.setOnClickListener { loadData() }

        // Listen for successful translation from DetailProdukFragment
        findNavController().currentBackStackEntry?.savedStateHandle?.getLiveData<Boolean>("TRANSACTION_SUCCESS")?.observe(viewLifecycleOwner) { success ->
            if (success) {
                loadData() // Refresh list
                findNavController().currentBackStackEntry?.savedStateHandle?.remove<Boolean>("TRANSACTION_SUCCESS")
            }
        }
        
        // Setup Cart FAB Click
        binding.fabCart.setOnClickListener {
            findNavController().navigate(R.id.action_homePegawaiFragment_to_cartFragment)
        }
    }

    private fun setupActions() {
        setupSetoranRecyclerView()
        loadData()
    }

    private fun setupRecyclerView() {
        adapter = ProdukAdapter(requireContext(), arrayListOf(), 
            onAddToCart = { produk ->
                // Direct Add to Cart from Home
                CartManager.addItem(produk)
                updateCartBadge()
                Toast.makeText(requireContext(), "${produk.nama} ditambahkan ke keranjang", Toast.LENGTH_SHORT).show()
            },
            onItemClick = { produk ->
                // Open DetailProdukFragment via Navigation Component
                val args = Bundle()
                args.putParcelable("extra_produk", produk)
                findNavController().navigate(
                    R.id.action_homePegawaiFragment_to_detailProdukFragment, 
                    args
                )
            }
        )
        binding.rvProduk.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.rvProduk.adapter = adapter
    }

    private fun loadData() {
        showLoadingState()
        binding.progressBar.visibility = View.VISIBLE
        
        val route = RouteConfig.create()
        val tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())

        // 1. Load Produk List
        route.getProdukKantin().enqueue(object : Callback<ProdukKantinResponse> {
            override fun onResponse(call: Call<ProdukKantinResponse>, response: Response<ProdukKantinResponse>) {
                if (_binding == null) return
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
                if (response.isSuccessful && response.body()?.response_code == 200) {
                    val list = response.body()?.data ?: emptyList()
                    adapter.updateData(list)
                    if (list.isEmpty()) {
                        showEmptyState()
                    } else {
                        hideState()
                    }
                } else {
                    showErrorState()
                }
            }

            override fun onFailure(call: Call<ProdukKantinResponse>, t: Throwable) {
                if (_binding == null) return
                binding.progressBar.visibility = View.GONE
                binding.swipeRefresh.isRefreshing = false
                showErrorState()
                Toast.makeText(
                    requireContext(),
                    getString(R.string.error_general_format, t.message ?: "-"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        // 2. Load Dashboard Stats (Summary & Rekap Kategori)
        route.getEmployeeDashboardStats(tanggal).enqueue(object : Callback<EmployeeDashboardResponse> {
            override fun onResponse(call: Call<EmployeeDashboardResponse>, response: Response<EmployeeDashboardResponse>) {
                if (_binding == null) return
                if (response.isSuccessful && response.body()?.response_code == 200) {
                    val data = response.body()?.data
                    val summary = data?.summary
                    val rekap = data?.rekap_kategori ?: emptyList()

                    // Update Summary Cards
                    summary?.let {
                        val localeID = Locale("in", "ID")
                        val numberFormat = NumberFormat.getCurrencyInstance(localeID)
                        numberFormat.maximumFractionDigits = 0
                        binding.tvTotalSalesToday.text = numberFormat.format(it.total_pendapatan)
                        binding.tvTotalItemsToday.text = "${it.total_item_terjual} pcs"
                    }

                    // Update Rekap Kategori
                    rekapAdapter = RekapKategoriAdapter(rekap)
                    binding.rvRekapKategori.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
                    binding.rvRekapKategori.adapter = rekapAdapter
                }
            }
            override fun onFailure(call: Call<EmployeeDashboardResponse>, t: Throwable) {
                if (_binding == null) return
                Toast.makeText(
                    requireContext(),
                    getString(R.string.error_load_summary_format, t.message ?: "-"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        })

        // 3. Load Setoran List
        loadSetoranData()
        
        // 4. Load Prayer Times
        loadPrayerTimes()
    }

    private fun setupSetoranRecyclerView() {
        setoranAdapter = SetoranAdapter(emptyList()) { item ->
            konfirmasiSetoran(item.id_setoran)
        }
        binding.rvSetoran.layoutManager = androidx.recyclerview.widget.LinearLayoutManager(requireContext())
        binding.rvSetoran.adapter = setoranAdapter
    }

    private fun loadSetoranData() {
        val tanggal = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        RouteConfig.create().getEmployeeListSetoran(tanggal).enqueue(object : Callback<SetoranResponse> {
            override fun onResponse(call: Call<SetoranResponse>, response: Response<SetoranResponse>) {
                if (_binding == null) return
                if (response.isSuccessful && response.body()?.response_code == 200) {
                    val list = response.body()?.data ?: emptyList()
                    setoranAdapter.updateData(list)
                }
            }
            override fun onFailure(call: Call<SetoranResponse>, t: Throwable) {
                if (_binding == null) return
                Toast.makeText(
                    requireContext(),
                    getString(R.string.error_load_setoran_format, t.message ?: "-"),
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun loadPrayerTimes() {
        AladhanApi.create().getTimingsByCity(city = "Payakumbuh", country = "Indonesia")
            .enqueue(object : Callback<PrayerTimeResponse> {
                override fun onResponse(
                    call: Call<PrayerTimeResponse>,
                    response: Response<PrayerTimeResponse>
                ) {
                    if (_binding == null) return
                    if (response.isSuccessful && response.body()?.code == 200) {
                        val timings = response.body()?.data?.timings
                        timings?.let {
                            currentTimings = it
                            binding.root.findViewById<android.widget.TextView>(R.id.tv_subuh)?.text = it.Fajr
                            binding.root.findViewById<android.widget.TextView>(R.id.tv_dzuhur)?.text = it.Dhuhr
                            binding.root.findViewById<android.widget.TextView>(R.id.tv_ashar)?.text = it.Asr
                            binding.root.findViewById<android.widget.TextView>(R.id.tv_maghrib)?.text = it.Maghrib
                            binding.root.findViewById<android.widget.TextView>(R.id.tv_isya)?.text = it.Isha

                            prayerHandler.removeCallbacks(prayerRunnable)
                            prayerHandler.post(prayerRunnable)
                        }
                    }
                }

                override fun onFailure(call: Call<PrayerTimeResponse>, t: Throwable) {
                    // Do nothing
                }
            })
    }

    private fun updatePrayerWidget() {
        val timings = currentTimings ?: return
        if (_binding == null) return

        val now = Calendar.getInstance()
        val currentMinutes = now.get(Calendar.HOUR_OF_DAY) * 60 + now.get(Calendar.MINUTE)

        val prayerNames = listOf("Fajr", "Dhuhr", "Asr", "Maghrib", "Isha")
        val displayNames = mapOf(
            "Fajr" to "Subuh",
            "Dhuhr" to "Dzuhur",
            "Asr" to "Ashar",
            "Maghrib" to "Maghrib",
            "Isha" to "Isya"
        )

        val times = prayerNames.map { name ->
            val timeStr = when (name) {
                "Fajr" -> timings.Fajr
                "Dhuhr" -> timings.Dhuhr
                "Asr" -> timings.Asr
                "Maghrib" -> timings.Maghrib
                "Isha" -> timings.Isha
                else -> "00:00"
            }
            val parts = timeStr.split(":").map { it.toIntOrNull() ?: 0 }
            name to (parts[0] * 60 + parts[1])
        }

        var next = times.find { it.second > currentMinutes }
        var prev = times.filter { it.second <= currentMinutes }.lastOrNull()

        var nextIsTomorrow = false
        var prevIsYesterday = false

        if (next == null) {
            next = times[0]
            nextIsTomorrow = true
        }
        if (prev == null) {
            prev = times.last()
            prevIsYesterday = true
        }

        fun formatDiff(diffInMinutes: Int): String {
            val totalMin = Math.abs(diffInMinutes)
            val h = totalMin / 60
            val m = totalMin % 60
            var res = ""
            if (h > 0) res += "$h jam "
            if (m > 0 || h == 0) res += "$m menit"
            return res.trim()
        }

        val nextDiff = if (nextIsTomorrow) (next.second + 24 * 60 - currentMinutes) else (next.second - currentMinutes)
        val prevDiff = if (prevIsYesterday) (currentMinutes + 24 * 60 - prev.second) else (currentMinutes - prev.second)

        binding.root.findViewById<android.widget.TextView>(R.id.tv_next_prayer)?.text = "${formatDiff(nextDiff)} lagi ${displayNames[next.first]}"
        binding.root.findViewById<android.widget.TextView>(R.id.tv_prev_prayer)?.text = "${displayNames[prev.first]} lewat ${formatDiff(prevDiff)}"
    }

    private fun konfirmasiSetoran(id: Int) {
        RouteConfig.create().konfirmasiSetoranPegawai(id).enqueue(object : Callback<loginmodel> {
            override fun onResponse(call: Call<loginmodel>, response: Response<loginmodel>) {
                if (response.isSuccessful && response.body()?.response_code == 200) {
                    Toast.makeText(requireContext(), "Berhasil konfirmasi setoran", Toast.LENGTH_SHORT).show()
                    loadSetoranData() // Refresh list
                } else {
                    Toast.makeText(requireContext(), response.body()?.message ?: "Gagal konfirmasi", Toast.LENGTH_SHORT).show()
                }
            }
            override fun onFailure(call: Call<loginmodel>, t: Throwable) {
                Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
    
    private fun setupCategoryButtons() {
        binding.chipAll.setOnClickListener { adapter.filterByCategory("Semua") }
        binding.chipMakanan.setOnClickListener { adapter.filterByCategory("makanan") }
        binding.chipMinuman.setOnClickListener { adapter.filterByCategory("minuman") }
        binding.chipSnack.setOnClickListener { adapter.filterByCategory("snack") }
        binding.chipTitipan.setOnClickListener { adapter.filterByCategory("titipan") }
    }

    private fun setupSearch() {
        binding.root.findViewById<EditText>(R.id.etSearch).addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                adapter.filter(s.toString())
            }
            override fun afterTextChanged(s: Editable?) {}
        })
    }

    private fun setupQuickActions() {
        binding.root.findViewById<View>(R.id.btn_quick_scan).setOnClickListener {
            findNavController().navigate(R.id.action_homePegawaiFragment_to_cekKartuSantriFragment)
        }

        binding.root.findViewById<View>(R.id.btn_quick_history).setOnClickListener {
            findNavController().navigate(R.id.action_homePegawaiFragment_to_riwayatPenjualanFragment)
        }

        binding.root.findViewById<View>(R.id.btn_quick_profile).setOnClickListener {
            findNavController().navigate(R.id.action_homePegawaiFragment_to_profileFragment)
        }
    }



    private fun setupBanner() {
        val viewPager = binding.root.findViewById<ViewPager2>(R.id.viewPagerBanner)
        val layoutIndicator = binding.root.findViewById<LinearLayout>(R.id.layout_indicator)
        
        val images = listOf(
            R.drawable.delmi,
            R.drawable.palangdarelilmi,
            R.drawable.gerbangdarelilmi,
            R.drawable.pondokdarelilmi
        )
        
        bannerAdapter = BannerAdapter(images)
        viewPager.adapter = bannerAdapter
        
        // Start from a middle position so users can also swipe back if they want
        // But auto-scroll will keep moving forward
        // Start from a middle position for virtual infinite scroll
        val initialPosition = 500 - (500 % images.size)
        viewPager.setCurrentItem(initialPosition, false)
        
        setupIndicators(layoutIndicator, images.size)
        setCurrentIndicator(layoutIndicator, 0)
        
        viewPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                val realPosition = position % images.size
                setCurrentIndicator(layoutIndicator, realPosition)
                sliderHandler.removeCallbacks(sliderRunnable)
                sliderHandler.postDelayed(sliderRunnable, 3000)
            }
        })
    }

    private fun setupIndicators(layoutIndicator: LinearLayout, count: Int) {
        val indicators = arrayOfNulls<ImageView>(count)
        val layoutParams = LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT
        )
        layoutParams.setMargins(8, 0, 8, 0)
        
        for (i in indicators.indices) {
            indicators[i] = ImageView(requireContext())
            indicators[i]?.setImageDrawable(
                ContextCompat.getDrawable(requireContext(), R.drawable.bg_indicator_inactive)
            )
            indicators[i]?.layoutParams = layoutParams
            layoutIndicator.addView(indicators[i])
        }
    }

    private fun setCurrentIndicator(layoutIndicator: LinearLayout, index: Int) {
        val childCount = layoutIndicator.childCount
        for (i in 0 until childCount) {
            val imageView = layoutIndicator.getChildAt(i) as ImageView
            if (i == index) {
                imageView.setImageDrawable(
                    ContextCompat.getDrawable(requireContext(), R.drawable.bg_indicator_active)
                )
            } else {
                imageView.setImageDrawable(
                    ContextCompat.getDrawable(requireContext(), R.drawable.bg_indicator_inactive)
                )
            }
        }
    }

    override fun onPause() {
        super.onPause()
        sliderHandler.removeCallbacks(sliderRunnable)
        prayerHandler.removeCallbacks(prayerRunnable)
    }

    override fun onResume() {
        super.onResume()
        if (::bannerAdapter.isInitialized) {
            sliderHandler.postDelayed(sliderRunnable, 3000)
        }
        if (currentTimings != null) {
            prayerHandler.post(prayerRunnable)
        }
        updateCartBadge()
    }

    private fun updateCartBadge() {
        val totalItems = CartManager.getTotalItems()
        if (totalItems > 0) {
            binding.tvCartBadge.visibility = View.VISIBLE
            binding.tvCartBadge.text = totalItems.toString()
        } else {
            binding.tvCartBadge.visibility = View.GONE
        }
    }

    private fun setupScrollCoordination() {
        binding.appBarLayout.addOnOffsetChangedListener { _, verticalOffset ->
            // Enable SwipeRefresh only when the AppBar is fully expanded (offset is 0)
            binding.swipeRefresh.isEnabled = (verticalOffset == 0)
        }
    }

    private fun showLoadingState() {
        binding.stateContainer.visibility = View.VISIBLE
        binding.ivStateIcon.setImageResource(android.R.drawable.ic_popup_sync)
        binding.tvStateTitle.text = getString(R.string.state_loading_title)
        binding.tvStateMessage.text = getString(R.string.state_loading_message)
        binding.btnRetry.visibility = View.GONE
    }

    private fun showEmptyState() {
        binding.stateContainer.visibility = View.VISIBLE
        binding.ivStateIcon.setImageResource(android.R.drawable.ic_menu_info_details)
        binding.tvStateTitle.text = getString(R.string.state_empty_title)
        binding.tvStateMessage.text = getString(R.string.state_empty_message)
        binding.btnRetry.visibility = View.VISIBLE
    }

    private fun showErrorState() {
        binding.stateContainer.visibility = View.VISIBLE
        binding.ivStateIcon.setImageResource(android.R.drawable.ic_delete)
        binding.tvStateTitle.text = getString(R.string.state_error_title)
        binding.tvStateMessage.text = getString(R.string.state_error_message)
        binding.btnRetry.visibility = View.VISIBLE
    }

    private fun hideState() {
        binding.stateContainer.visibility = View.GONE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
