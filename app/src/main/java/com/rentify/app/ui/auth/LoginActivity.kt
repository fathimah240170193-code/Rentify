package com.rentify.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.rentify.app.R
import com.rentify.app.databinding.ActivityLoginBinding
import com.rentify.app.ui.main.MainActivity

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private val vm: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Sesi tersimpan: langsung masuk jika sudah login
        if (FirebaseAuth.getInstance().currentUser != null) { openMain(); return }
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnLogin.setOnClickListener { submit() }
        binding.tvGoRegister.setOnClickListener { startActivity(Intent(this, RegisterActivity::class.java)) }

        vm.state.observe(this) { s ->
            binding.progress.visibility = if (s is AuthState.Loading) View.VISIBLE else View.INVISIBLE
            binding.btnLogin.isEnabled = s !is AuthState.Loading
            binding.tvError.visibility = View.GONE
            when (s) {
                is AuthState.Success -> openMain()
                is AuthState.Error -> { binding.tvError.setText(s.message); binding.tvError.visibility = View.VISIBLE }
                else -> {}
            }
        }
    }

    private fun submit() {
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString()
        binding.tilEmail.error = when {
            email.isEmpty() -> getString(R.string.err_email_empty)
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> getString(R.string.err_email_invalid)
            else -> null
        }
        binding.tilPassword.error = if (pass.length < 6) getString(R.string.err_password_short) else null
        if (binding.tilEmail.error == null && binding.tilPassword.error == null) vm.login(email, pass)
    }

    private fun openMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}
