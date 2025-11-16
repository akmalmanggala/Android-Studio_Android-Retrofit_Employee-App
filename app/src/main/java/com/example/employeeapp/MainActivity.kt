package com.example.employeeapp

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Adapter
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.employeeapp.databinding.ActivityMainBinding
import com.example.employeeapp.databinding.DialogCreateEditEmployeeBinding
import com.example.employeeapp.model.CreateEmployeeRequest
import com.example.employeeapp.model.Employee
import com.example.employeeapp.model.EmployeeDetailResponse
import com.example.employeeapp.model.EmployeeResponse
import com.example.employeeapp.network.ApiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import retrofit2.Response
import retrofit2.Call
import retrofit2.Callback

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    private val client = ApiClient.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMainBinding.inflate(layoutInflater)

        setContentView(binding.root)

        with(binding){
            btnCreate.setOnClickListener {
                showCreateDialog()
            }
        }

        loadEmployee()
    }

    fun loadEmployee(){
        val response = client.getAllEmployees()

        response.enqueue(object : Callback<EmployeeResponse>{
            override fun onResponse(
                call: Call<EmployeeResponse?>,
                response: Response<EmployeeResponse>
            ){
                if (!response.isSuccessful){
                    Toast.makeText(
                        this@MainActivity,
                        "HTTP ${response.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }

                val body = response.body()
                val employees = body?.data.orEmpty()

                if (employees.isEmpty()){
                    Toast.makeText(
                        this@MainActivity,
                        "Data kosong",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }
                val employeeAdapter = EmployeeAdapter(
                    employees = employees,
                    onItemClick = { employee ->
                        val intent = Intent(this@MainActivity, DetailEmployeeActivity::class.java)
                        // Ambil ID dari objek 'employee' yang diklik
                        intent.putExtra("EXTRA_ID", employee.id)
                        startActivity(intent)
                    },
                    onEditClick = { employee ->
                        // Logika saat tombol edit diklik
                        // Contoh: Buka DetailActivity untuk mengedit
                        showEditEmployeeDialog(employee)
                    },
                    onDeleteClick = { employee ->
                        // Logika saat tombol delete diklik
                        // Contoh: Tampilkan dialog konfirmasi hapus
                        showDeleteConfirmationDialog(employee)
                    }
                )
                binding.rvEmployee.apply {
                    adapter = employeeAdapter
                    layoutManager = LinearLayoutManager(this@MainActivity)
                }
            }

            override fun onFailure(
                p0: Call<EmployeeResponse?>,
                p1: Throwable
            ) {
                Toast.makeText(
                    this@MainActivity,
                    "Koneksi Error",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }

    private fun showCreateDialog() {
        val dialogBinding = DialogCreateEditEmployeeBinding.inflate(layoutInflater)

        var builder = AlertDialog.Builder(this)
        builder.setTitle("Create Employee")
        builder.setView(dialogBinding.root)
        builder.setPositiveButton("Create") { dialog, _ ->
            val name = dialogBinding.etName.text.toString().trim()
            val salary = dialogBinding.etSalary.text.toString().toIntOrNull()
            val age = dialogBinding.etAge.text.toString().toIntOrNull()

            if (name.isEmpty() || salary == null || age == null) {
                Toast.makeText(
                    this@MainActivity,
                    "Isi semua data",
                    Toast.LENGTH_SHORT
                ).show()

                return@setPositiveButton
            }

            createEmployee(name, salary!!, age!!) {
                dialog.dismiss()
            }
        }

        builder.setNegativeButton("Cancel", null)

        builder.show()
    }

    private fun showEditEmployeeDialog(employee: Employee) {
        val dialogBinding = DialogCreateEditEmployeeBinding.inflate(layoutInflater)

        // Pre-fill the fields with the contact's data
        dialogBinding.etName.setText(employee.employeeName)
        dialogBinding.etSalary.setText(employee.employeeSalary.toString())
        dialogBinding.etAge.setText(employee.age.toString())

        // Show the dialog

        AlertDialog.Builder(this)
            .setTitle("Edit Employee")
            .setView(dialogBinding.root)
            .setPositiveButton("Simpan") { dialog, _ ->
                val name = dialogBinding.etName.text.toString().trim()
                val salary = dialogBinding.etSalary.text.toString().toIntOrNull()
                val age = dialogBinding.etAge.text.toString().toIntOrNull()

                if (name.isEmpty() || salary == null || age == null) {
                    Toast.makeText(
                        this@MainActivity,
                        "Semua field harus diisi",
                        Toast.LENGTH_SHORT
                    ).show()
                    return@setPositiveButton
                }
                updateEmployee(employee.id, name, salary, age) {
                    dialog.dismiss()
                }
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun showDeleteConfirmationDialog(employee: Employee) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Kontak")
            .setMessage("Yakin ingin menghapus ${employee.employeeName}?")
            .setPositiveButton("Hapus") { dialog, _ ->
                deleteEmployee(employee.id)
                dialog.dismiss()
            }
            .setNegativeButton("Batal") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    private fun deleteEmployee(id: Int) {
        client.deleteEmployee(id).enqueue(object : Callback<Unit> {
            override fun onResponse(call: Call<Unit>, response: Response<Unit>) {
                if (!response.isSuccessful) {
                    // API dummy ini terkadang mengembalikan error 500 meski berhasil menghapus
                    // Kita anggap berhasil jika kodenya 200 (OK) atau 204 (No Content)
                    if (response.code() != 200 && response.code() != 204) {
                        Toast.makeText(
                            this@MainActivity,
                            "Hapus gagal: HTTP ${response.code()}",
                            Toast.LENGTH_SHORT
                        ).show()
                        return
                    }
                }

                Toast.makeText(
                    this@MainActivity,
                    "Karyawan berhasil dihapus",
                    Toast.LENGTH_SHORT
                ).show()

                // Muat ulang daftar untuk menampilkan perubahan
                loadEmployee()
            }

            override fun onFailure(call: Call<Unit>, t: Throwable) {
                Toast.makeText(
                    this@MainActivity,
                    "Hapus gagal: ${t.message}",
                    Toast.LENGTH_SHORT
                ).show()
            }
        })
    }


    private fun updateEmployee(id: Int, name: String, salary: Int, age: Int, onSuccess: () -> Unit) {
        val body = CreateEmployeeRequest(name, salary, age)
        client.updateEmployee(id, body).enqueue(object : Callback<EmployeeDetailResponse> {
            override fun onResponse(call: Call<EmployeeDetailResponse>, response: Response<EmployeeDetailResponse>) {
                if (!response.isSuccessful) {
                    Toast.makeText(this@MainActivity, "Update gagal: HTTP ${response.code()}", Toast.LENGTH_SHORT).show()
                    return
                }
                Toast.makeText(this@MainActivity, "Data karyawan berhasil diperbarui", Toast.LENGTH_SHORT).show()
                onSuccess()
                loadEmployee() // Muat ulang daftar untuk menampilkan data baru
            }

            override fun onFailure(call: Call<EmployeeDetailResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Update gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun createEmployee(name: String, salary: Int, age: Int, onSuccess: () -> Unit) {
        val body = CreateEmployeeRequest(name, salary, age)
        client.createEmployee(body).enqueue(object : Callback<EmployeeDetailResponse> {
            override fun onResponse(c: Call<EmployeeDetailResponse>, r: Response<EmployeeDetailResponse>) {
                if (!r.isSuccessful) {
                    Toast.makeText(
                        this@MainActivity,
                        "Create gagal: HTTP ${r.code()}",
                        Toast.LENGTH_SHORT
                    ).show()
                    return
                }
                val emp = r.body()?.data ?: return
                onSuccess()
                loadEmployee() // refresh list
            }
            override fun onFailure(c: Call<EmployeeDetailResponse>, t: Throwable) {
                Toast.makeText(this@MainActivity, "Gagal: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}