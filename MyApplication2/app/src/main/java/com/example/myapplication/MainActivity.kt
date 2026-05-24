package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.widget.EditText
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapplication.databinding.ActivityMainBinding
import com.example.myapplication.databinding.DialogAddLopBinding
import com.example.myapplication.model.User
import com.example.myapplication.repository.LopRepository
import com.example.myapplication.ui.adapter.UserAdapter
import com.example.myapplication.viewmodel.LopViewModel
import com.example.myapplication.viewmodel.LopViewModelFactory

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: UserAdapter

    private val viewModel: LopViewModel by viewModels {
        LopViewModelFactory(LopRepository())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupRecyclerView()
        observeViewModel()

        binding.fabAdd.setOnClickListener {
            showAddDialog()
        }
    }

    private fun setupRecyclerView() {
        adapter = UserAdapter(
            users = mutableListOf(),
            editOnClick = { user, pos ->
                showUpdateDialog(user)
            },
            deleteOnClick = { user, pos ->
                showDeleteConfirmDialog(user)
            }
        )
        binding.rvLops.layoutManager = LinearLayoutManager(this)
        binding.rvLops.adapter = adapter
    }

    private fun observeViewModel() {
        viewModel.users.observe(this) { users ->
            adapter.updateUsers(users)
        }

        viewModel.error.observe(this) { error ->
            Toast.makeText(this, error, Toast.LENGTH_LONG).show()
        }
    }

    private fun showAddDialog() {
        val dialogBinding = DialogAddLopBinding.inflate(layoutInflater)
        
        AlertDialog.Builder(this)
            .setTitle("Thêm User mới")
            .setView(dialogBinding.root)
            .setPositiveButton("Lưu") { _, _ ->
                val name = dialogBinding.etName.text.toString()
                val email = dialogBinding.etEmail.text.toString()
                
                if (name.isNotBlank() && email.isNotBlank()) {
                    val user = User(name = name, email = email)
                    viewModel.addUser(this, user)
                } else {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showUpdateDialog(user: User) {
        val dialogBinding = DialogAddLopBinding.inflate(layoutInflater)
        dialogBinding.etName.setText(user.name)
        dialogBinding.etEmail.setText(user.email)

        AlertDialog.Builder(this)
            .setTitle("Cập nhật User")
            .setView(dialogBinding.root)
            .setPositiveButton("Lưu") { _, _ ->
                val name = dialogBinding.etName.text.toString()
                val email = dialogBinding.etEmail.text.toString()
                
                if (name.isNotBlank() && email.isNotBlank()) {
                    val updatedUser = user.copy(name = name, email = email)
                    user.id?.let { viewModel.updateUser(this, it, updatedUser) }
                } else {
                    Toast.makeText(this, "Vui lòng nhập đầy đủ thông tin", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }

    private fun showDeleteConfirmDialog(user: User) {
        AlertDialog.Builder(this)
            .setTitle("Xác nhận xóa")
            .setMessage("Bạn có chắc muốn xóa '${user.name}' không?")
            .setPositiveButton("Xóa") { _, _ ->
                user.id?.let { viewModel.deleteUser(this, it) }
            }
            .setNegativeButton("Hủy", null)
            .show()
    }
}
