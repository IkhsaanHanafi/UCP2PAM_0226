package com.example.ucp2pam.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2pam.data.ServiceLocator
import com.example.ucp2pam.data.remote.Katalog
import com.example.ucp2pam.data.repository.AuthRepository
import com.example.ucp2pam.data.repository.KatalogRepository
import com.example.ucp2pam.data.repository.Resource
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

object VMFactory {
    val Factory = viewModelFactory {
        initializer { AuthViewModel(ServiceLocator.authRepo) }
        initializer { RegisterViewModel(ServiceLocator.authRepo) }
        initializer { KatalogViewModel(ServiceLocator.katalogRepo, ServiceLocator.authRepo) }
        initializer { FormViewModel(ServiceLocator.katalogRepo) }
    }
}

// ===================== LOGIN =====================
data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val loading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }

    fun login(onSuccess: () -> Unit) {
        val s = _state.value
        if (s.email.isBlank() || s.password.isBlank()) {
            _state.update { it.copy(error = "Email dan password wajib diisi.") }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.login(s.email, s.password)) {
                is Resource.Success -> {
                    _state.update { it.copy(loading = false) }
                    onSuccess()
                }
                is Resource.Error -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }
}

// ===================== LIST + SEARCH + DELETE =====================
data class KatalogUiState(
    val items: List<Katalog> = emptyList(),
    val query: String = "",
    val loading: Boolean = false,
    val error: String? = null,
    val message: String? = null,
    val unauthorized: Boolean = false
) {
    val filtered: List<Katalog>
        get() = if (query.isBlank()) items else items.filter {
            (it.nama ?: "").contains(query, true) || (it.jenis ?: "").contains(query, true)
        }
}

class KatalogViewModel(
    private val repo: KatalogRepository,
    private val auth: AuthRepository
) : ViewModel() {
    private val _state = MutableStateFlow(KatalogUiState())
    val state: StateFlow<KatalogUiState> = _state.asStateFlow()

    fun onQuery(q: String) = _state.update { it.copy(query = q) }
    fun messageShown() = _state.update { it.copy(message = null) }

    fun load() {
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.getAll()) {
                is Resource.Success -> _state.update { it.copy(loading = false, items = r.data) }
                is Resource.Error -> _state.update {
                    it.copy(loading = false, error = r.message, unauthorized = r.code == 401 || r.code == 403)
                }
            }
        }
    }

    fun delete(item: Katalog) {
        val id = item.id ?: return
        viewModelScope.launch {
            when (val r = repo.delete(id)) {
                is Resource.Success -> {
                    _state.update { it.copy(message = "Data berhasil dihapus.") }
                    load()
                }
                is Resource.Error -> _state.update {
                    it.copy(message = r.message, unauthorized = r.code == 401 || r.code == 403)
                }
            }
        }
    }

    fun logout() {
        viewModelScope.launch { auth.logout() }
    }
}

// ===================== FORM (TAMBAH / EDIT) =====================
data class FormUiState(
    val nama: String = "",
    val jenis: String = "",
    val harga: String = "",
    val tanggalLahir: String = "",
    val status: String = "tersedia",
    val loading: Boolean = false,
    val error: String? = null,
    val saved: Boolean = false
)

class FormViewModel(private val repo: KatalogRepository) : ViewModel() {
    private val _state = MutableStateFlow(FormUiState())
    val state: StateFlow<FormUiState> = _state.asStateFlow()
    private var id: String? = null

    fun onNama(v: String) = _state.update { it.copy(nama = v, error = null) }
    fun onJenis(v: String) = _state.update { it.copy(jenis = v, error = null) }
    fun onHarga(v: String) = _state.update { it.copy(harga = v.filter { c -> c.isDigit() || c == '.' }, error = null) }
    fun onTanggalLahir(v: String) = _state.update {
        it.copy(tanggalLahir = v.filter { c -> c.isDigit() || c == '-' }.take(10), error = null)
    }
    fun onStatus(v: String) = _state.update { it.copy(status = v, error = null) }

    /** Dipanggil sekali saat layar edit dibuka. */
    fun load(editId: String?) {
        if (editId == null || id == editId) return
        id = editId
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.getById(editId)) {
                is Resource.Success -> {
                    val k = r.data
                    _state.update {
                        it.copy(
                            loading = false,
                            nama = k.nama ?: "",
                            jenis = k.jenis ?: "",
                            harga = k.harga?.let { h -> if (h % 1.0 == 0.0) h.toLong().toString() else h.toString() } ?: "",
                            tanggalLahir = k.tanggalLahir?.take(10) ?: "",
                            status = k.status ?: "tersedia"
                        )
                    }
                }
                is Resource.Error -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }

    fun save() {
        val s = _state.value
        if (s.nama.isBlank() || s.jenis.isBlank()) {
            _state.update { it.copy(error = "Nama dan jenis wajib diisi.") }
            return
        }
        val harga = s.harga.toDoubleOrNull()
        if (harga == null) {
            _state.update { it.copy(error = "Harga harus berupa angka.") }
            return
        }
        if (s.tanggalLahir.isNotBlank() && !Regex("""\d{4}-\d{2}-\d{2}""").matches(s.tanggalLahir)) {
            _state.update { it.copy(error = "Format tanggal lahir harus YYYY-MM-DD.") }
            return
        }
        val item = Katalog(
            nama = s.nama.trim(), jenis = s.jenis.trim(), harga = harga,
            tanggalLahir = s.tanggalLahir.ifBlank { null }, status = s.status
        )
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            val r = id?.let { repo.update(it, item) } ?: repo.create(item)
            when (r) {
                is Resource.Success -> _state.update { it.copy(loading = false, saved = true) }
                is Resource.Error -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }
}

// ===================== REGISTER =====================
data class RegisterUiState(
    val username: String = "",
    val email: String = "",
    val password: String = "",
    val confirmPassword: String = "",
    val loading: Boolean = false,
    val error: String? = null
)

class RegisterViewModel(private val repo: AuthRepository) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onUsername(v: String) = _state.update { it.copy(username = v, error = null) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, error = null) }
    fun onPassword(v: String) = _state.update { it.copy(password = v, error = null) }
    fun onConfirmPassword(v: String) = _state.update { it.copy(confirmPassword = v, error = null) }

    fun register(onSuccess: () -> Unit) {
        val s = _state.value
        if (s.username.isBlank() || s.email.isBlank() || s.password.isBlank() || s.confirmPassword.isBlank()) {
            _state.update { it.copy(error = "Semua field wajib diisi.") }
            return
        }
        if (s.password != s.confirmPassword) {
            _state.update { it.copy(error = "Password dan konfirmasi password tidak sama.") }
            return
        }
        _state.update { it.copy(loading = true, error = null) }
        viewModelScope.launch {
            when (val r = repo.register(s.username, s.email, s.password)) {
                is Resource.Success -> {
                    _state.update { it.copy(loading = false) }
                    onSuccess()
                }
                is Resource.Error -> _state.update { it.copy(loading = false, error = r.message) }
            }
        }
    }
}