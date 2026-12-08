package com.rentify.app.ui.auth

import androidx.annotation.StringRes
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FirebaseFirestore
import com.rentify.app.R

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(@StringRes val message: Int) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val _state = MutableLiveData<AuthState>(AuthState.Idle)
    val state: LiveData<AuthState> = _state

    fun login(email: String, password: String) {
        _state.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { _state.value = AuthState.Success }
            .addOnFailureListener { _state.value = AuthState.Error(mapError(it)) }
    }

    fun register(name: String, email: String, password: String) {
        _state.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user!!
                user.updateProfile(userProfileChangeRequest { displayName = name })
                    .continueWithTask {
                        db.collection("users").document(user.uid)
                            .set(mapOf("name" to name, "email" to email, "createdAt" to System.currentTimeMillis()))
                    }
                    .addOnCompleteListener { _state.value = AuthState.Success }
            }
            .addOnFailureListener { _state.value = AuthState.Error(mapError(it)) }
    }

    fun consume() { _state.value = AuthState.Idle }

    @StringRes
    private fun mapError(e: Exception): Int = when (e) {
        is FirebaseAuthWeakPasswordException -> R.string.err_weak_password
        is FirebaseAuthUserCollisionException -> R.string.err_email_in_use
        is FirebaseAuthInvalidUserException,
        is FirebaseAuthInvalidCredentialsException -> R.string.err_login_failed
        is FirebaseNetworkException -> R.string.err_network
        else -> R.string.err_generic
    }
}
