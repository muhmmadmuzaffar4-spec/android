package com.example.projec

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projec.model.PortalWaliResponse
import com.example.projec.model.PortalWaliLoginResponse
import com.example.projec.route.RetrofitClient
import com.example.projec.route.RouteConfig
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class CekWaliActivity : AppCompatActivity() {

    private lateinit var etUsername: EditText
    private lateinit var etPassword: EditText
    private lateinit var btnLoginWali: Button
    private lateinit var progressBar: ProgressBar
    private lateinit var loadingOverlay: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_cek_wali)

        etUsername = findViewById(R.id.etUsername)
        etPassword = findViewById(R.id.etPassword)
        btnLoginWali = findViewById(R.id.btnLoginWali)
        progressBar = findViewById(R.id.progressBar)
        loadingOverlay = findViewById(R.id.loadingOverlay)

        val btnBack: android.widget.ImageView = findViewById(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        btnLoginWali.setOnClickListener {
            val username = etUsername.text.toString().trim()
            val password = etPassword.text.toString().trim()

            if (username.isEmpty()) {
                Toast.makeText(this, "Username wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (password.isEmpty()) {
                Toast.makeText(this, "Password wajib diisi", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            loginWaliSantri(username, password)
        }
    }

    private fun loginWaliSantri(username: String, password: String) {
        progressBar.visibility = View.VISIBLE
        loadingOverlay.visibility = View.VISIBLE
        btnLoginWali.isEnabled = false

        RouteConfig.create().loginWali(username, password).enqueue(object : Callback<PortalWaliLoginResponse> {
            override fun onResponse(call: Call<PortalWaliLoginResponse>, response: Response<PortalWaliLoginResponse>) {
                progressBar.visibility = View.GONE
                loadingOverlay.visibility = View.GONE
                btnLoginWali.isEnabled = true

                if (response.isSuccessful && response.body() != null) {
                    val loginResponse = response.body()!!
                    
                    if (loginResponse.response_code == 200 && loginResponse.nisn != null) {
                        Toast.makeText(this@CekWaliActivity, "Login berhasil, selamat datang ${loginResponse.nama ?: ""}", Toast.LENGTH_SHORT).show()
                        
                        // Pindah ke Dashboard Wali Activity dengan membawa data nisn
                        val intent = Intent(this@CekWaliActivity, DashboardWaliActivity::class.java)
                        intent.putExtra("EXTRA_NISN", loginResponse.nisn)
                        startActivity(intent)
                        finish() // Prevent going back to login screen
                    } else {
                        Toast.makeText(this@CekWaliActivity, loginResponse.message, Toast.LENGTH_LONG).show()
                    }
                } else {
                    Toast.makeText(this@CekWaliActivity, "Username atau Password salah", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onFailure(call: Call<PortalWaliLoginResponse>, t: Throwable) {
                progressBar.visibility = View.GONE
                loadingOverlay.visibility = View.GONE
                btnLoginWali.isEnabled = true
                Toast.makeText(this@CekWaliActivity, "Gagal koneksi server: ${t.message}", Toast.LENGTH_LONG).show()
            }
        })
    }
}
