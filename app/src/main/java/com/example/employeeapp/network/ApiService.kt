package com.example.employeeapp.network

import com.example.employeeapp.model.CreateEmployeeRequest
import com.example.employeeapp.model.Employee
import com.example.employeeapp.model.EmployeeDetailResponse
import com.example.employeeapp.model.EmployeeResponse
import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {
    @GET("employees")
    fun getAllEmployees(): Call<EmployeeResponse>

    @GET("employees/{id}")
    fun getEmployeeDetail(
        @Path("id") id: Int
    ): Call<EmployeeDetailResponse>

    @POST("employees")
    fun createEmployee(
        @Body body: CreateEmployeeRequest
    ): Call<EmployeeDetailResponse>

    @PUT("employees/{id}")
    fun updateEmployee(
        @Path("id") id: Int,
        @Body body: CreateEmployeeRequest
    ): Call<EmployeeDetailResponse>

    @DELETE("employees/{id}")
    fun deleteEmployee(
        @Path("id") id: Int
    ): Call<Unit>

}