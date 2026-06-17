package com.example.projec

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projec.adapter.RiwayatPenjualanAdapter
import com.example.projec.databinding.FragmentRiwayatPenjualanBinding
import com.example.projec.helpar.sessionmanager
import com.example.projec.model.RiwayatPenjualan
import com.example.projec.route.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RiwayatPenjualanFragment : Fragment() {

    private var _binding: FragmentRiwayatPenjualanBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: RiwayatPenjualanAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRiwayatPenjualanBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Sembunyikan ActionBar (pakai topBar sendiri)
        (activity as? AppCompatActivity)?.supportActionBar?.hide()

        // Setup RecyclerView
        adapter = RiwayatPenjualanAdapter(listOf())
        binding.rvRiwayat.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRiwayat.adapter = adapter

        // Tombol Kembali
        binding.btnBack.setOnClickListener {
            findNavController().popBackStack()
        }

        // SwipeRefreshLayout
        binding.swipeRefresh.setColorSchemeResources(R.color.primary_blue)
        binding.swipeRefresh.setOnRefreshListener {
            loadRiwayat()
        }

        // Load data awal
        loadRiwayat()
    }

    private fun loadRiwayat() {
        binding.progressBar.visibility = View.VISIBLE
        binding.layoutEmpty.visibility = View.GONE

        val session = sessionmanager.init(requireContext())
        val idGuru = session.loginSession?.id_user ?: 0

        RetrofitClient.instance.getRiwayatPenjualan(idGuru)
            .enqueue(object : Callback<List<RiwayatPenjualan>> {
                override fun onResponse(
                    call: Call<List<RiwayatPenjualan>>,
                    response: Response<List<RiwayatPenjualan>>
                ) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false

                    if (response.isSuccessful) {
                        val items = response.body()

                        if (!items.isNullOrEmpty()) {
                            adapter.submitList(items)
                            binding.rvRiwayat.visibility = View.VISIBLE
                            binding.layoutEmpty.visibility = View.GONE
                        } else {
                            binding.rvRiwayat.visibility = View.GONE
                            binding.layoutEmpty.visibility = View.VISIBLE
                        }
                    } else {
                        Toast.makeText(
                            requireContext(),
                            "Gagal memuat riwayat penjualan",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }

                override fun onFailure(call: Call<List<RiwayatPenjualan>>, t: Throwable) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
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
