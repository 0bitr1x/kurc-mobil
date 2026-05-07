package ru.kbk.autoservice.data.remote

import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

interface AutoServiceApi {
    @GET("orders")
    suspend fun getOrders(): List<OrderDto>

    @GET("employees")
    suspend fun getEmployees(): List<EmployeeDto>

    @GET("parts")
    suspend fun getParts(): List<PartDto>

    @GET("dashboard")
    suspend fun getDashboard(): DashboardDto

    @POST("orders")
    suspend fun createOrder(@Body request: CreateOrderRequest): OrderDto

    @PATCH("orders/{id}")
    suspend fun updateOrderStatus(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): OrderDto
}
