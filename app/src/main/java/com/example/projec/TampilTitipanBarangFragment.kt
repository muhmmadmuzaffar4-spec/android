package com.example.projec

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projec.adapter.TitipanBarangAdapter
import com.example.projec.databinding.FragmentTampilTitipanBarangBinding
import com.example.projec.helpar.sessionmanager
import com.example.projec.model.TampilTitipanBarang
import com.example.projec.model.TitipanResponse
import com.example.projec.route.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class TampilTitipanBarangFragment : Fragment() {

    private var _binding: FragmentTampilTitipanBarangBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: TitipanBarangAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTampilTitipanBarangBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Sembunyikan ActionBar (pakai topBar sendiri)
        (activity as? AppCompatActivity)?.supportActionBar?.hide()

        // Setup RecyclerView
        adapter = TitipanBarangAdapter(listOf()) { item ->
            showDeleteConfirmation(item)
        }
        binding.rvTampilBarang.layoutManager = LinearLayoutManager(requireContext())
        binding.rvTampilBarang.adapter = adapter

        // Tombol Kembali
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // FAB Titip Barang → ke TambahTitipanBarangFragment
        binding.fabTitipBarang.setOnClickListener {
            findNavController().navigate(
                R.id.action_tampilTitipanBarangFragment_to_tambahTitipanBarangFragment
            )
        }

        // SwipeRefreshLayout
        binding.swipeRefresh.setColorSchemeResources(R.color.primary_blue)
        binding.swipeRefresh.setOnRefreshListener {
            getTitipan()
        }

        // Load data awal
        getTitipan()
    }

    override fun onResume() {
        super.onResume()
        // Refresh data saat kembali dari TambahTitipanBarangFragment
        if (_binding != null) {
            getTitipan()
        }
    }

    private fun getTitipan() {
        binding.progressBar.visibility = View.VISIBLE
        binding.layoutEmpty.visibility = View.GONE

        val session = sessionmanager.init(requireContext())
        val idGuru = session.loginSession?.id_user ?: 0

        RetrofitClient.instance.panggilTampilTitipanBarang(idGuru)
            .enqueue(object : Callback<List<TampilTitipanBarang>> {
                override fun onResponse(
                    call: Call<List<TampilTitipanBarang>>,
                    response: Response<List<TampilTitipanBarang>>
                ) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false

                    if (response.isSuccessful) {
                        val items = response.body()

                        if (!items.isNullOrEmpty()) {
                            adapter.submitList(items)
                            binding.rvTampilBarang.visibility = View.VISIBLE
                            binding.layoutEmpty.visibility = View.GONE
                        } else {
                            binding.rvTampilBarang.visibility = View.GONE
                            binding.layoutEmpty.visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(requireContext(), "Gagal memuat data", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<List<TampilTitipanBarang>>, t: Throwable) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    /**
     * Logika hapus SAMA PERSIS dengan web:
     * - Kalau status "diterima" → peringatan khusus (status jadi Interaksi Selesai)
     * - Kalau status lain → pesan hapus biasa
     */
    private fun showDeleteConfirmation(item: TampilTitipanBarang) {
        val status = item.status_barang.lowercase()

        val title: String
        val message: String

        if (status == "diterima") {
            title = "Yakin Dihapus?"
            message = "Barang \"${item.nama_barang}\" sudah aktif dijual. " +
                    "Menghapus akan mengubah status menjadi \"Interaksi Selesai\". Lanjutkan?"
        } else {
            title = "Hapus Barang?"
            message = "Apakah Anda yakin ingin menghapus \"${item.nama_barang}\"?"
        }

        AlertDialog.Builder(requireContext())
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Ya, Hapus") { _, _ ->
                deleteBarang(item.id_barang)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun deleteBarang(idBarang: Int) {
        binding.progressBar.visibility = View.VISIBLE

        RetrofitClient.instance.deleteBarang(idBarang)
            .enqueue(object : Callback<TitipanResponse> {

                override fun onResponse(
                    call: Call<TitipanResponse>,
                    response: Response<TitipanResponse>
                ) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE

                    if (response.isSuccessful && response.body()?.response_code == 200) {
                        Toast.makeText(
                            requireContext(),
                            response.body()?.message ?: "Barang berhasil dihapus",
                            Toast.LENGTH_SHORT
                        ).show()
                        getTitipan() // refresh list
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Gagal menghapus barang",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<TitipanResponse>, t: Throwable) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    Toast.makeText(
                        requireContext(),
                        "Error: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
