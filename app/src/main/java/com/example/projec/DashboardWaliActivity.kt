package com.example.projec

import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.projec.adapter.HistoryJajananAdapter
import com.example.projec.adapter.HistorySaldoAdapter
import com.example.projec.model.HistoryJajanan
import com.example.projec.model.HistorySaldo
import com.example.projec.model.PortalWaliResponse
import com.example.projec.route.ApiConfig
import com.example.projec.route.RouteConfig
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardWaliActivity : AppCompatActivity() {

    private enum class HistoryFilter {
        ALL,
        TODAY,
        WEEK,
        MONTH
    }

    private lateinit var tvNamaSantriWali: TextView
    private lateinit var tvNisnWali: TextView
    private lateinit var tvSaldoWali: TextView
    private lateinit var ivFotoSantri: ImageView
    private lateinit var tvWaliNama: TextView
    private lateinit var tvWaliHp: TextView
    private lateinit var btnBack: ImageView
    private lateinit var btnFilterSemua: TextView
    private lateinit var btnFilterHariIni: TextView
    private lateinit var btnFilterMingguIni: TextView
    private lateinit var btnFilterBulanIni: TextView
    private lateinit var tabJajanan: TextView
    private lateinit var tabSaldo: TextView
    private lateinit var tvListHeader: TextView
    private lateinit var tvEmptyState: TextView

    private lateinit var rvHistoryJajanan: RecyclerView
    private lateinit var jajananAdapter: HistoryJajananAdapter
    private lateinit var saldoAdapter: HistorySaldoAdapter

    private var listJajanan: List<HistoryJajanan> = emptyList()
    private var listSaldo: List<HistorySaldo> = emptyList()
    private var isJajananTabActive: Boolean = true
    private var activeHistoryFilter: HistoryFilter = HistoryFilter.ALL

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard_wali)

        tvNamaSantriWali = findViewById(R.id.tvNamaSantriWali)
        tvNisnWali = findViewById(R.id.tvNisnWali)
        tvSaldoWali = findViewById(R.id.tvSaldoWali)
        ivFotoSantri = findViewById(R.id.ivFotoSantri)
        tvWaliNama = findViewById(R.id.tvWaliNama)
        tvWaliHp = findViewById(R.id.tvWaliHp)
        btnBack = findViewById(R.id.btnBack)
        btnFilterSemua = findViewById(R.id.btnFilterSemua)
        btnFilterHariIni = findViewById(R.id.btnFilterHariIni)
        btnFilterMingguIni = findViewById(R.id.btnFilterMingguIni)
        btnFilterBulanIni = findViewById(R.id.btnFilterBulanIni)
        tabJajanan = findViewById(R.id.tabJajanan)
        tabSaldo = findViewById(R.id.tabSaldo)
        tvListHeader = findViewById(R.id.tvListHeader)
        tvEmptyState = findViewById(R.id.tvEmptyState)
        rvHistoryJajanan = findViewById(R.id.rvHistoryJajanan)

        rvHistoryJajanan.layoutManager = LinearLayoutManager(this)
        jajananAdapter = HistoryJajananAdapter(emptyList())
        saldoAdapter = HistorySaldoAdapter(emptyList())
        rvHistoryJajanan.adapter = jajananAdapter

        btnBack.setOnClickListener { finish() }
        btnFilterSemua.setOnClickListener { applyHistoryFilter(HistoryFilter.ALL) }
        btnFilterHariIni.setOnClickListener { applyHistoryFilter(HistoryFilter.TODAY) }
        btnFilterMingguIni.setOnClickListener { applyHistoryFilter(HistoryFilter.WEEK) }
        btnFilterBulanIni.setOnClickListener { applyHistoryFilter(HistoryFilter.MONTH) }

        tabJajanan.setOnClickListener {
            if (!isJajananTabActive) {
                switchTab(true)
            }
        }

        tabSaldo.setOnClickListener {
            if (isJajananTabActive) {
                switchTab(false)
            }
        }

        val nisn = intent.getStringExtra("EXTRA_NISN")
        if (nisn != null) {
            loadDashboardData(nisn)
        } else {
            Toast.makeText(this, "NISN tidak valid", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadDashboardData(nisn: String) {
        RouteConfig.create().getDashboardWali(nisn).enqueue(object : Callback<PortalWaliResponse> {
            override fun onResponse(call: Call<PortalWaliResponse>, response: Response<PortalWaliResponse>) {
                if (response.isSuccessful && response.body() != null) {
                    val portalResponse = response.body()!!

                    if (portalResponse.response_code == 200) {
                        val santri = portalResponse.santri
                        listJajanan = portalResponse.history_jajanan ?: emptyList()
                        listSaldo = portalResponse.history_saldo ?: emptyList()

                        if (santri != null) {
                            tvNamaSantriWali.text = santri.nama_lengkap
                            tvNisnWali.text = "NISN: ${santri.nisn} | Kelas: ${santri.kelas}"
                            tvWaliNama.text = santri.wali_santri
                            tvWaliHp.text = santri.no_hp_wali

                            val localeID = Locale("in", "ID")
                            val numberFormat = NumberFormat.getCurrencyInstance(localeID)
                            numberFormat.maximumFractionDigits = 0
                            tvSaldoWali.text = numberFormat.format(santri.sisa_saldo).replace("Rp", "Rp ")

                            Glide.with(this@DashboardWaliActivity)
                                .load(resolveSantriPhotoUrl(santri))
                                .placeholder(R.drawable.ic_person)
                                .fallback(R.drawable.ic_person)
                                .error(R.drawable.ic_person)
                                .centerCrop()
                                .into(ivFotoSantri)
                        }

                        jajananAdapter = HistoryJajananAdapter(listJajanan)
                        saldoAdapter = HistorySaldoAdapter(listSaldo)
                        rvHistoryJajanan.adapter = jajananAdapter
                        applyHistoryFilter(activeHistoryFilter, scrollToTop = true)
                    } else {
                        Toast.makeText(this@DashboardWaliActivity, portalResponse.message, Toast.LENGTH_SHORT).show()
                    }
                }
            }

            override fun onFailure(call: Call<PortalWaliResponse>, t: Throwable) {
                Toast.makeText(this@DashboardWaliActivity, "Gagal memuat data", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun applyHistoryFilter(filter: HistoryFilter, scrollToTop: Boolean = false) {
        activeHistoryFilter = filter
        updateFilterButtons()

        val filtered = filterJajanan(listJajanan, filter)
        if (isJajananTabActive) {
            tvListHeader.text = when (filter) {
                HistoryFilter.ALL -> "Portofolio Jajanan Terakhir"
                HistoryFilter.TODAY -> "Portofolio Jajanan Hari Ini"
                HistoryFilter.WEEK -> "Portofolio Jajanan Minggu Ini"
                HistoryFilter.MONTH -> "Portofolio Jajanan Bulan Ini"
            }
            jajananAdapter = HistoryJajananAdapter(filtered)
            rvHistoryJajanan.adapter = jajananAdapter
            updateJajananVisibility(filtered.size, filter)
            if (scrollToTop) {
                rvHistoryJajanan.post { rvHistoryJajanan.scrollToPosition(0) }
            }
        }
    }

    private fun filterJajanan(data: List<HistoryJajanan>, filter: HistoryFilter): List<HistoryJajanan> {
        return when (filter) {
            HistoryFilter.ALL -> data
            HistoryFilter.TODAY -> data.filter { isToday(it.tanggal) }
            HistoryFilter.WEEK -> data.filter { isThisWeek(it.tanggal) }
            HistoryFilter.MONTH -> data.filter { isThisMonth(it.tanggal) }
        }
    }

    private fun updateJajananVisibility(itemCount: Int, filter: HistoryFilter) {
        if (itemCount == 0) {
            tvEmptyState.visibility = View.VISIBLE
            tvEmptyState.text = when (filter) {
                HistoryFilter.ALL -> "Tidak ada data riwayat."
                HistoryFilter.TODAY -> "Belum ada jajanan hari ini."
                HistoryFilter.WEEK -> "Belum ada jajanan minggu ini."
                HistoryFilter.MONTH -> "Belum ada jajanan bulan ini."
            }
            rvHistoryJajanan.visibility = View.GONE
        } else {
            tvEmptyState.visibility = View.GONE
            rvHistoryJajanan.visibility = View.VISIBLE
        }
    }

    private fun updateFilterButtons() {
        val activeBackground = ContextCompat.getDrawable(this, R.drawable.bg_tab_active)
        val inactiveBackground = ContextCompat.getDrawable(this, R.drawable.bg_tab_inactive)

        val activeColor = Color.WHITE
        val inactiveColor = Color.parseColor("#718096")

        btnFilterSemua.background = if (activeHistoryFilter == HistoryFilter.ALL) activeBackground else inactiveBackground
        btnFilterSemua.setTextColor(if (activeHistoryFilter == HistoryFilter.ALL) activeColor else inactiveColor)

        btnFilterHariIni.background = if (activeHistoryFilter == HistoryFilter.TODAY) activeBackground else inactiveBackground
        btnFilterHariIni.setTextColor(if (activeHistoryFilter == HistoryFilter.TODAY) activeColor else inactiveColor)

        btnFilterMingguIni.background = if (activeHistoryFilter == HistoryFilter.WEEK) activeBackground else inactiveBackground
        btnFilterMingguIni.setTextColor(if (activeHistoryFilter == HistoryFilter.WEEK) activeColor else inactiveColor)

        btnFilterBulanIni.background = if (activeHistoryFilter == HistoryFilter.MONTH) activeBackground else inactiveBackground
        btnFilterBulanIni.setTextColor(if (activeHistoryFilter == HistoryFilter.MONTH) activeColor else inactiveColor)
    }

    private fun isToday(rawTanggal: String): Boolean {
        return try {
            val inputFormat = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.ENGLISH)
            val tanggal = inputFormat.parse(rawTanggal) ?: return false
            val itemCal = Calendar.getInstance().apply { time = tanggal }
            val todayCal = Calendar.getInstance()
            itemCal.get(Calendar.YEAR) == todayCal.get(Calendar.YEAR) &&
                itemCal.get(Calendar.DAY_OF_YEAR) == todayCal.get(Calendar.DAY_OF_YEAR)
        } catch (_: Exception) {
            false
        }
    }

    private fun isThisWeek(rawTanggal: String): Boolean {
        return try {
            val inputFormat = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.ENGLISH)
            val tanggal = inputFormat.parse(rawTanggal) ?: return false
            val itemCal = Calendar.getInstance().apply { time = tanggal }
            val startOfWeek = Calendar.getInstance().apply {
                set(Calendar.DAY_OF_WEEK, firstDayOfWeek)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            !itemCal.before(startOfWeek)
        } catch (_: Exception) {
            false
        }
    }

    private fun isThisMonth(rawTanggal: String): Boolean {
        return try {
            val inputFormat = SimpleDateFormat("dd MMM yyyy HH:mm:ss", Locale.ENGLISH)
            val tanggal = inputFormat.parse(rawTanggal) ?: return false
            val itemCal = Calendar.getInstance().apply { time = tanggal }
            val currentCal = Calendar.getInstance()
            itemCal.get(Calendar.YEAR) == currentCal.get(Calendar.YEAR) &&
                itemCal.get(Calendar.MONTH) == currentCal.get(Calendar.MONTH)
        } catch (_: Exception) {
            false
        }
    }

    private fun resolveSantriPhotoUrl(santri: com.example.projec.model.SantriProfile): String? {
        val rawUrl = santri.foto_url?.trim().orEmpty()
        if (rawUrl.isNotEmpty()) {
            return rawUrl
        }

        val rawFile = santri.foto_santri?.trim().orEmpty()
        if (rawFile.isEmpty()) {
            return null
        }

        return when {
            rawFile.startsWith("http://", ignoreCase = true) || rawFile.startsWith("https://", ignoreCase = true) -> rawFile
            rawFile.startsWith("uploads/") || rawFile.startsWith("storage/") -> "${ApiConfig.publicBaseUrl}${rawFile.trimStart('/')}"
            else -> "${ApiConfig.publicBaseUrl}uploads/santri/$rawFile"
        }
    }

    private fun switchTab(showJajanan: Boolean) {
        isJajananTabActive = showJajanan

        if (showJajanan) {
            tabJajanan.background = ContextCompat.getDrawable(this, R.drawable.bg_tab_active)
            tabJajanan.setTextColor(Color.WHITE)

            tabSaldo.background = ContextCompat.getDrawable(this, R.drawable.bg_tab_inactive)
            tabSaldo.setTextColor(Color.parseColor("#718096"))

            applyHistoryFilter(activeHistoryFilter)
        } else {
            tabSaldo.background = ContextCompat.getDrawable(this, R.drawable.bg_tab_active)
            tabSaldo.setTextColor(Color.WHITE)

            tabJajanan.background = ContextCompat.getDrawable(this, R.drawable.bg_tab_inactive)
            tabJajanan.setTextColor(Color.parseColor("#718096"))

            tvListHeader.text = "Riwayat Saldo & Top Up"
            rvHistoryJajanan.adapter = saldoAdapter

            if (listSaldo.isEmpty()) {
                tvEmptyState.visibility = View.VISIBLE
                tvEmptyState.text = "Tidak ada data riwayat."
                rvHistoryJajanan.visibility = View.GONE
            } else {
                tvEmptyState.visibility = View.GONE
                rvHistoryJajanan.visibility = View.VISIBLE
            }
        }
    }
}
