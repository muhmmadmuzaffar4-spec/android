package com.example.projec

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.projec.databinding.ActivityMainBinding
import com.example.projec.model.loginmodel
import com.example.projec.route.RetrofitClient
import com.example.projec.helpar.sessionmanager
import org.json.JSONObject
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private val sessionManager by lazy { sessionmanager.init(applicationContext) }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener {
            doLogin()
        }

        binding.btnPortalWali.setOnClickListener {
            val intent = Intent(this, CekWaliActivity::class.java)
            startActivity(intent)
        }

        // Auto login jika sudah ada sesi
        if (sessionManager.isLoggin) {
            directToHome()
        }
    }

    private fun doLogin() {
        val username = binding.edLoginUsername.text.toString().trim()
        val password = binding.edLoginPassword.text.toString().trim()

        if (username.isEmpty()) {
            binding.edLoginUsername.error = "Username wajib diisi"
            return
        }

        if (password.isEmpty()) {
            binding.edLoginPassword.error = "Password wajib diisi"
            return
        }

        RetrofitClient.instance.login(username, password)
            .enqueue(object : Callback<loginmodel> {

                override fun onResponse(
                    call: Call<loginmodel>,
                    response: Response<loginmodel>
                ) {
                    // ===== SUCCESS =====
                    if (response.isSuccessful && response.body() != null) {
                        val body = response.body()!!

                        if (body.response_code == 200) {

                            // Validasi Role (Guru atau Pegawai diperbolehkan)
                            if (body.role != "Guru" && body.role != "Pegawai") {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Role ${body.role} tidak diizinkan di aplikasi ini",
                                    Toast.LENGTH_LONG
                                ).show()
                                return
                            }

                            // Simpan sesi
                            sessionManager.loginSession = body

                            Toast.makeText(
                                this@MainActivity,
                                "Login berhasil sebagai ${body.role}",
                                Toast.LENGTH_SHORT
                            ).show()

                            val intent = Intent(this@MainActivity, MenuActivity::class.java)
                            intent.putExtra("FRAGMENT_TARGET", "home_guru")
                            startActivity(intent)
                            finish()

                        } else {
                            Toast.makeText(
                                this@MainActivity,
                                body.message,
                                Toast.LENGTH_LONG
                            ).show()
                        }
                    }
                    // ===== ERROR (403, 401, dll) =====
                    else {
                        val errorBody = response.errorBody()?.string()
                        val statusCode = response.code()
                        Log.e("LOGIN_ERROR", "Status: $statusCode, Body: $errorBody")

                        if (errorBody != null) {
                            try {
                                val json = JSONObject(errorBody)
                                val message = json.optString("message", "Login gagal ($statusCode)")

                                Toast.makeText(
                                    this@MainActivity,
                                    message,
                                    Toast.LENGTH_LONG
                                ).show()
                            } catch (e: Exception) {
                                Toast.makeText(
                                    this@MainActivity,
                                    "Login gagal ($statusCode): $errorBody",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        } else {
                            Toast.makeText(
                                this@MainActivity,
                                "Login gagal ($statusCode)",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                override fun onFailure(call: Call<loginmodel>, t: Throwable) {
                    Log.e("LOGIN_FAILURE", t.message ?: "Unknown error")
                    Toast.makeText(
                        this@MainActivity,
                        "Koneksi gagal: ${t.message}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            })
    }

    private fun directToHome() {
        val role = sessionManager.loginSession?.role ?: return

        // HP ini khusus Guru
        if (role != "Guru" && role != "Pegawai") {
            sessionManager.logout()
            return
        }

        val intent = Intent(this, MenuActivity::class.java)
        intent.putExtra("FRAGMENT_TARGET", "home_guru")
        startActivity(intent)
        finish()
    }
}
