package com.example.projec

import com.example.projec.R
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.content.Intent
import android.widget.Toast
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.example.projec.databinding.ActivityMenuBinding
import com.example.projec.helpar.sessionmanager

class MenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuBinding
    private val session by lazy { sessionmanager.init(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Ambil NavHostFragment
        val navHostFragment = supportFragmentManager.findFragmentById(R.id.container) as NavHostFragment
        val navController = navHostFragment.navController
        
        // Setup Bottom Navigation
        binding.bottomNavigationView.setupWithNavController(navController)

        // Cek sesi
        val role = session.loginSession?.role
        if (role == null) {
            startActivity(Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            })
            finish()
            return
        }

        // Arahkan fragment sesuai role
        if (role == "Pegawai") {
            // Setup graph untuk pegawai
            val navGraph = navController.navInflater.inflate(R.navigation.navigation)
            navGraph.setStartDestination(R.id.homePegawaiFragment)
            navController.graph = navGraph
            
            // Setup menu untuk pegawai
            binding.bottomNavigationView.menu.clear()
            binding.bottomNavigationView.inflateMenu(R.menu.menu_bottom_nav_pegawai)
        } else {
            // Default Guru / Admin (jika admin pakai home guru)
            // Nav graph default sudah homeGuruFragment
            // Menu default sudah menu_bottom_nav
        }
        
        // Setup Bottom Navigation ulang setelah ganti graph/menu
        binding.bottomNavigationView.setupWithNavController(navController)

        // Redirect jika activity masih belum pas (optional logic keep or remove based on flow)
        when {
            role == "Guru" -> {
                // Already default
            }
            role == "Pegawai" -> {
               // Sudah dihandle di atas
            }
            role == "Admin" -> {
                 // Admin mungkin pakai dashboard sendiri nanti, tapi sementara aman
            }
            else -> {
                Toast.makeText(this, "Akses ditolak", Toast.LENGTH_SHORT).show()
                session.logout()
                finish()
            }
        }
    }
}
