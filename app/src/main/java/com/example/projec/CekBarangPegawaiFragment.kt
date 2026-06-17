package com.example.projec

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.projec.adapter.CekBarangAdapter
import com.example.projec.databinding.FragmentCekBarangPegawaiBinding
import com.example.projec.model.BarangApproval
import com.example.projec.model.loginmodel
import com.example.projec.route.RetrofitClient
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CekBarangPegawaiFragment : Fragment() {

    private var _binding: FragmentCekBarangPegawaiBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: CekBarangAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCekBarangPegawaiBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        loadData()

        binding.swipeRefresh.setOnRefreshListener {
            loadData()
        }
    }

    private fun setupRecyclerView() {
        adapter = CekBarangAdapter(requireContext(), mutableListOf()) { item, status ->
            verifikasiBarang(item, status)
        }
        binding.rvCekBarang.layoutManager = LinearLayoutManager(requireContext())
        binding.rvCekBarang.adapter = adapter
    }

    private fun loadData() {
        binding.progressBar.visibility = View.VISIBLE
        binding.tvEmpty.visibility = View.GONE
        
        RetrofitClient.instance.getBarangMenungguCek()
            .enqueue(object : Callback<List<BarangApproval>> {
                override fun onResponse(
                    call: Call<List<BarangApproval>>,
                    response: Response<List<BarangApproval>>
                ) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false

                    if (response.isSuccessful) {
                        val items = response.body() ?: emptyList()
                        adapter.updateList(items)
                        
                        if (items.isEmpty()) {
                            binding.tvEmpty.visibility = View.VISIBLE
                        } else {
                            binding.tvEmpty.visibility = View.GONE
                        }
                    } else {
                        Toast.makeText(requireContext(), "Gagal memuat data", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<List<BarangApproval>>, t: Throwable) {
                    if (_binding == null) return
                    binding.progressBar.visibility = View.GONE
                    binding.swipeRefresh.isRefreshing = false
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }
    
    private fun verifikasiBarang(item: BarangApproval, status: String) {
        // Tampilkan loading dialog atau simple toast progress jika perlu
        // Di sini kita langsung panggil API
        
        RetrofitClient.instance.verifikasiBarang(item.id_barang, status)
            .enqueue(object : Callback<loginmodel> {
                override fun onResponse(call: Call<loginmodel>, response: Response<loginmodel>) {
                    if (_binding == null) return
                    
                    if (response.isSuccessful && response.body()?.response_code == 200) {
                        Toast.makeText(requireContext(), "Berhasil: $status", Toast.LENGTH_SHORT).show()
                        // Remove item from adapter
                        adapter.removeItem(item)
                        
                        if (adapter.itemCount == 0) {
                            binding.tvEmpty.visibility = View.VISIBLE
                        }
                        
                    } else {
                        Toast.makeText(requireContext(), "Gagal: ${response.message()}", Toast.LENGTH_SHORT).show()
                    }
                }

                override fun onFailure(call: Call<loginmodel>, t: Throwable) {
                    if (_binding == null) return
                    Toast.makeText(requireContext(), "Error: ${t.message}", Toast.LENGTH_SHORT).show()
                }
            })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
