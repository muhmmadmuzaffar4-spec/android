package com.example.projec

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projec.adapter.HistoryBarangPegawaiAdapter
import com.example.projec.databinding.FragmentHistoryPegawaiBinding
import com.example.projec.model.HistoryBarangPegawai
import com.example.projec.route.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HistoryBarangPegawaiFragment : Fragment() {

    private var _binding: FragmentHistoryPegawaiBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: HistoryBarangPegawaiAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryPegawaiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadHistory()

        binding.swipeRefresh.setOnRefreshListener {
            loadHistory()
        }

        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }
    }

    private fun setupRecyclerView() {
        adapter = HistoryBarangPegawaiAdapter(requireContext())
        binding.rvHistory.layoutManager = LinearLayoutManager(requireContext())
        binding.rvHistory.adapter = adapter
    }

    private fun loadHistory() {
        binding.progressBar.visibility = View.VISIBLE
        binding.layoutEmpty.visibility = View.GONE

        // API call untuk pegawai tidak butuh parameter ID, karena ambil semua barang 'diterima'
        // Namun jika butuh filter by pegawai login, logic di backend harus diubah.
        // Berdasarkan request user "sama dengan web", di web pegawai melihat history barang diterima (global/all).
        
        RetrofitClient.instance.getHistoryBarangPegawai()
            .enqueue(object : Callback<List<HistoryBarangPegawai>> {
                override fun onResponse(
                    call: Call<List<HistoryBarangPegawai>>,
                    response: Response<List<HistoryBarangPegawai>>
                ) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false

                    if (response.isSuccessful) {
                        val items = response.body()
                        if (!items.isNullOrEmpty()) {
                            adapter.submitList(items)
                            binding.rvHistory.visibility = View.VISIBLE
                            binding.layoutEmpty.visibility = View.GONE
                        } else {
                            binding.rvHistory.visibility = View.GONE
                            binding.layoutEmpty.visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(requireContext(), "Gagal memuat history", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<List<HistoryBarangPegawai>>, t: Throwable) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
