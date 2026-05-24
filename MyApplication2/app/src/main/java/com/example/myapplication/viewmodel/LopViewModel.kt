package com.example.myapplication.viewmodel

import android.content.Context
import android.widget.Toast
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.model.User
import com.example.myapplication.repository.LopRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class LopViewModel(private val repository: LopRepository) : ViewModel() {
    private val _users = MutableLiveData<List<User>>(emptyList())
    val users: LiveData<List<User>> get() = _users

    private val _error = MutableLiveData<String>()
    val error: LiveData<String> get() = _error

    init {
        fetchUsers()
    }

    fun fetchUsers() {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val lstUser = repository.fetchUsers()
                withContext(Dispatchers.Main) {
                    _users.value = lstUser
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Lỗi khi lấy danh sách: ${e.message}"
                }
            }
        }
    }

    fun addUser(context: Context, user: User) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.addUser(user)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        fetchUsers()
                        Toast.makeText(context, response.body()?.message ?: "Thành công", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Lỗi HTTP: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Lỗi khi thêm: ${e.message}"
                }
            }
        }
    }

    fun updateUser(context: Context, id: Int, user: User) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.updateUser(id, user)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        fetchUsers()
                        Toast.makeText(context, response.body()?.message ?: "Thành công", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Lỗi HTTP: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Lỗi khi cập nhật: ${e.message}"
                }
            }
        }
    }

    fun deleteUser(context: Context, id: Int) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val response = repository.deleteUser(id)
                withContext(Dispatchers.Main) {
                    if (response.isSuccessful) {
                        fetchUsers()
                        Toast.makeText(context, response.body()?.message ?: "Thành công", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Lỗi HTTP: ${response.code()}", Toast.LENGTH_SHORT).show()
                    }
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _error.value = "Lỗi khi xóa: ${e.message}"
                }
            }
        }
    }
}
