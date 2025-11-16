package com.example.employeeapp // Sesuaikan dengan nama package Anda

import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.AdapterView
import androidx.recyclerview.widget.RecyclerView
import com.example.employeeapp.databinding.ItemEmployeeBinding
import com.example.employeeapp.model.Employee

class EmployeeAdapter(
    private val onItemClick: (Employee) -> Unit,
    private val employees: List<Employee>,
    private val onEditClick: (Employee) -> Unit,
    private val onDeleteClick: (Employee) -> Unit
) : RecyclerView.Adapter<EmployeeAdapter.EmployeeViewHolder>() {

    // ViewHolder: Merepresentasikan satu item dalam RecyclerView
    inner class EmployeeViewHolder(private val binding: ItemEmployeeBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(employee: Employee) {
            binding.txtName.text = employee.employeeName
            binding.txtSalary.text = "Gaji: ${employee.employeeSalary}"

            itemView.setOnClickListener {
                onItemClick(employee)
            }

            // Menangani klik pada tombol edit
            binding.btnEdit.setOnClickListener {
                onEditClick(employee)
            }

            // Menangani klik pada tombol delete
            binding.btnDelete.setOnClickListener {
                onDeleteClick(employee)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EmployeeViewHolder {
        val binding = ItemEmployeeBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return EmployeeViewHolder(binding)
    }

    override fun onBindViewHolder(holder: EmployeeViewHolder, position: Int) {
        holder.bind(employees[position])
    }

    override fun getItemCount(): Int {
        return employees.size
    }
}
