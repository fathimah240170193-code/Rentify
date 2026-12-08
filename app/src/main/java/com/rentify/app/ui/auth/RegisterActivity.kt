package com.rentify.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.rentify.app.R
import com.rentify.app.databinding.ActivityRegisterBinding
import com.rentify.app.ui.main.MainActivity

class RegisterActivity : AppCompatActivity() {
    private lateinit var binding: ActivityRegisterBinding
    private val vm: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnRegister.setOnClickListener { submit() }
        binding.tvGoLogin.setOnClickListener { finish() }

        vm.state.observe(this) { s ->
            binding.progress.visibility = if (s is AuthState.Loading) View.VISIBLE else View.INVISIBLE
            binding.btnRegister.isEnabled = s !is AuthState.Loading
            binding.tvError.visibility = View.GONE
            when (s) {
                is AuthState.Success -> {
                    startActivity(Intent(this, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                }
                is AuthState.Error -> { binding.tvError.setText(s.message); binding.tvError.visibility = View.VISIBLE }
                else -> {}
            }
        }
    }

    private fun submit() {
        val name = binding.etName.text.toString().trim()
        val email = binding.etEmail.text.toString().trim()
        val pass = binding.etPassword.text.toString()
        val confirm = binding.etConfirm.text.toString()
        binding.tilName.error = if (name.isEmpty()) getString(R.string.err_name_empty) else null
        binding.tilEmail.error = when {
            email.isEmpty() -> getString(R.string.err_email_empty)
            !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> getString(R.string.err_email_invalid)
            else -> null
        }
        binding.tilPassword.error = if (pass.length < 6) getString(R.string.err_password_short) else null
        binding.tilConfirm.error = if (confirm != pass) getString(R.string.err_password_mismatch) else null
        val ok = listOf(binding.tilName, binding.tilEmail, binding.tilPassword, binding.tilConfirm).all { it.error == null }
        if (ok) vm.register(name, email, pass)
    }
}
