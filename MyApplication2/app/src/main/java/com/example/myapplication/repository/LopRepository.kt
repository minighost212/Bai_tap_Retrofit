package com.example.myapplication.repository

import com.example.myapplication.model.User
import com.example.myapplication.model.MessageResponse
import com.example.myapplication.rest.RetrofitClient
import retrofit2.Response

class LopRepository {
    suspend fun fetchUsers(): List<User> {
        val response = RetrofitClient.apiService.getUsers()
        return if (response.isSuccessful) response.body() ?: emptyList() else emptyList()
    }

    suspend fun addUser(user: User): Response<MessageResponse> {
        return RetrofitClient.apiService.addUser(user)
    }

    suspend fun updateUser(id: Int, user: User): Response<MessageResponse> {
        return RetrofitClient.apiService.updateUser(id, user)
    }

    suspend fun deleteUser(id: Int): Response<MessageResponse> {
        return RetrofitClient.apiService.deleteUser(id)
    }
}
