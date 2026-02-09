package com.skripsi.stocksaham.ui.auth

import android.app.Activity
import android.os.SystemClock
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.FirebaseException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.skripsi.stocksaham.data.firebase.FirestoreUserRepository
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

class AuthViewModel(
    private val auth: FirebaseAuth,
    private val userRepository: FirestoreUserRepository
) : ViewModel() {

    enum class PhoneFlow { LOGIN, REGISTER, FORGOT }

    private val _loading = MutableLiveData(false)
    val loading: LiveData<Boolean> = _loading

    private val _error = MutableLiveData<String?>()
    val error: LiveData<String?> = _error

    private val _authSuccess = MutableLiveData(false)
    val authSuccess: LiveData<Boolean> = _authSuccess

    private val _verificationId = MutableLiveData<String?>()
    val verificationId: LiveData<String?> = _verificationId

    private val _needNewPassword = MutableLiveData(false)
    val needNewPassword: LiveData<Boolean> = _needNewPassword

    private var resendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var pendingPhone: String? = null

    private var lastErrorMessage: String? = null
    private var lastErrorTimeMs: Long = 0
    private val errorThrottleMs = 4000L

    private fun setErrorIfNotThrottled(message: String?) {
        if (message == null) {
            _error.postValue(null)
            lastErrorMessage = null
            return
        }
        val now = SystemClock.elapsedRealtime()
        if (message == lastErrorMessage && (now - lastErrorTimeMs) < errorThrottleMs) return
        lastErrorMessage = message
        lastErrorTimeMs = now
        _error.postValue(message)
    }

    fun loginWithEmail(email: String, password: String) {
        _loading.value = true
        _error.value = null
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user
                viewModelScope.launch {
                    if (user != null) {
                        userRepository.upsertUser(
                            uid = user.uid,
                            email = user.email,
                            phone = user.phoneNumber,
                            displayName = user.displayName
                        )
                    }
                    _authSuccess.value = true
                    _loading.value = false
                }
            }
            .addOnFailureListener { e ->
                setErrorIfNotThrottled(e.message)
                _loading.value = false
            }
    }

    fun registerWithEmail(email: String, password: String) {
        _loading.value = true
        _error.value = null
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val user = result.user
                viewModelScope.launch {
                    if (user != null) {
                        userRepository.upsertUser(
                            uid = user.uid,
                            email = user.email,
                            phone = user.phoneNumber,
                            displayName = user.displayName
                        )
                    }
                    _authSuccess.value = true
                    _loading.value = false
                }
            }
            .addOnFailureListener { e ->
                setErrorIfNotThrottled(e.message)
                _loading.value = false
            }
    }

    fun sendPasswordResetEmail(email: String) {
        _loading.value = true
        _error.value = null
        auth.sendPasswordResetEmail(email)
            .addOnSuccessListener {
                _loading.value = false
            }
            .addOnFailureListener { e ->
                setErrorIfNotThrottled(e.message)
                _loading.value = false
            }
    }

    fun startPhoneVerification(activity: Activity, phone: String, isResend: Boolean = false) {
        _loading.value = true
        _error.value = null
        pendingPhone = phone

        val optionsBuilder = PhoneAuthOptions.newBuilder(auth)
            .setPhoneNumber(phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
                override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                    // Auto-retrieval
                    _loading.postValue(false)
                }

                override fun onVerificationFailed(e: FirebaseException) {
                    setErrorIfNotThrottled(e.message)
                    _loading.postValue(false)
                }

                override fun onCodeSent(
                    verificationId: String,
                    token: PhoneAuthProvider.ForceResendingToken
                ) {
                    resendToken = token
                    _verificationId.postValue(verificationId)
                    _loading.postValue(false)
                }
            })

        if (isResend && resendToken != null) {
            optionsBuilder.setForceResendingToken(resendToken!!)
        }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    fun verifyPhoneCode(code: String, flow: PhoneFlow) {
        val vid = _verificationId.value
        if (vid.isNullOrBlank()) {
            setErrorIfNotThrottled("Verification ID tidak tersedia")
            return
        }
        _loading.value = true
        _error.value = null
        val credential = PhoneAuthProvider.getCredential(vid, code)

        val currentUser = auth.currentUser
        val task = if (currentUser != null && flow == PhoneFlow.REGISTER) {
            currentUser.linkWithCredential(credential)
        } else {
            auth.signInWithCredential(credential)
        }

        task.addOnSuccessListener { result ->
            val user = result.user
            viewModelScope.launch {
                if (user != null) {
                    userRepository.upsertUser(
                        uid = user.uid,
                        email = user.email,
                        phone = user.phoneNumber ?: pendingPhone,
                        displayName = user.displayName
                    )
                }
                _loading.value = false
                if (flow == PhoneFlow.FORGOT) {
                    _needNewPassword.value = true
                } else {
                    _authSuccess.value = true
                }
            }
        }.addOnFailureListener { e ->
            setErrorIfNotThrottled(e.message)
            _loading.value = false
        }
    }

    fun updatePassword(newPassword: String) {
        val user = auth.currentUser ?: run {
            setErrorIfNotThrottled("User belum login")
            return
        }
        _loading.value = true
        user.updatePassword(newPassword)
            .addOnSuccessListener {
                _loading.value = false
                _authSuccess.value = true
            }
            .addOnFailureListener { e ->
                setErrorIfNotThrottled(e.message)
                _loading.value = false
            }
    }

    fun clearAuthSuccess() {
        _authSuccess.value = false
    }

    fun clearNeedNewPassword() {
        _needNewPassword.value = false
    }

    fun signInWithGoogle(idToken: String) {
        _loading.value = true
        _error.value = null
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnSuccessListener { result ->
                val user = result.user
                viewModelScope.launch {
                    if (user != null) {
                        userRepository.upsertUser(
                            uid = user.uid,
                            email = user.email,
                            phone = user.phoneNumber,
                            displayName = user.displayName
                        )
                    }
                    _authSuccess.value = true
                    _loading.value = false
                }
            }
            .addOnFailureListener { e ->
                setErrorIfNotThrottled(e.message)
                _loading.value = false
            }
    }
}

