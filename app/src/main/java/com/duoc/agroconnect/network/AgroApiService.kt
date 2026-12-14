package com.duoc.agroconnect.network

import com.duoc.agroconnect.model.Alerta
import com.duoc.agroconnect.model.Dron
import com.duoc.agroconnect.model.EstadoDron
import com.duoc.agroconnect.model.EstadoPedido
import com.duoc.agroconnect.model.Mision
import com.duoc.agroconnect.model.Pedido
import com.duoc.agroconnect.model.Usuario
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path

// 1. Usuario
data class RegistroRequest(
    val email: String,
    val nombre: String
)

data class UsuarioDto(
    val id: Int? = null,
    val email: String,
    val nombre: String
) {
    fun toDomain() = Usuario(email = email, nombre = nombre)
}

// 2. Dron y EstadoDron
data class DronDto(
    val id: Int,
    val nombre: String,
    val latitud: Double,
    val longitud: Double,
    val bateria: Int,
    val estado: String
) {
    fun toDomain() = Dron(
        id = id.toString(),
        nombre = nombre,
        latitud = latitud,
        longitud = longitud,
        bateria = bateria,
        estado = when (estado.uppercase()) {
            "CARGANDO" -> EstadoDron.CARGANDO
            else -> EstadoDron.EN_VUELO
        }
    )
}

data class DronUpdateRequest(
    val latitud: Double,
    val longitud: Double,
    val bateria: Int,
    val estado: String
)

// 3. Mision
data class MisionDto(
    val id: Int? = null,
    val tipo: String,
    val descripcion: String,
    val fecha: String,
    val hectareas: Double
) {
    fun toDomain() = Mision(
        id = id ?: 0,
        tipo = tipo,
        descripcion = descripcion,
        fecha = fecha,
        hectareas = hectareas
    )
}

// 4. Pedido y EstadoPedido
data class PedidoDto(
    val id: Int? = null,
    val producto: String,
    val cantidad: Int,
    val notas: String,
    val estado: String = EstadoPedido.PENDIENTE.name,
    val usuario_email: String? = null,
    val fechaPedido: Long? = null,
    val fechaEntrega: Long? = null,
    val created_at: Long? = null
) {
    fun toDomain() = Pedido(
        id = id ?: 0,
        producto = producto,
        cantidad = cantidad,
        notas = notas,
        estado = when (estado.uppercase()) {
            "EN_CAMINO" -> EstadoPedido.EN_CAMINO
            "ENTREGADO" -> EstadoPedido.ENTREGADO
            else -> EstadoPedido.PENDIENTE
        },
        fechaPedido = fechaPedido ?: created_at ?: System.currentTimeMillis(),
        fechaEntrega = fechaEntrega
    )
}

data class PedidoEstadoRequest(
    val estado: String,
    val fechaEntrega: Long?
)

// 5. Alerta
data class AlertaDto(
    val id: Int? = null,
    val titulo: String,
    val detalle: String
) {
    fun toDomain() = Alerta(titulo = titulo, detalle = detalle)
}

interface AgroApiService {

    // --- USERS (2 endpoints) ---
    @GET("https://x8ki-letl-twmt.n7.xano.io/api:_8ikzZmU/usuario")
    suspend fun obtenerUsuarios(): List<UsuarioDto>

    @POST("https://x8ki-letl-twmt.n7.xano.io/api:_8ikzZmU/usuario")
    suspend fun registrar(@Body request: RegistroRequest): UsuarioDto

    // --- DRON (2 endpoints) ---
    @GET("https://x8ki-letl-twmt.n7.xano.io/api:ryzRh8NT/dron")
    suspend fun obtenerDrones(): List<DronDto>

    @PATCH("https://x8ki-letl-twmt.n7.xano.io/api:ryzRh8NT/dron/{id}")
    suspend fun actualizarDron(@Path("id") id: Int, @Body request: DronUpdateRequest): DronDto

    // --- MISION (2 endpoints) ---
    @GET("https://x8ki-letl-twmt.n7.xano.io/api:0vgJjHq8/mision")
    suspend fun obtenerMisiones(): List<MisionDto>

    @POST("https://x8ki-letl-twmt.n7.xano.io/api:0vgJjHq8/mision")
    suspend fun crearMision(@Body mision: MisionDto): MisionDto

    // --- PEDIDO (3 endpoints) ---
    @GET("https://x8ki-letl-twmt.n7.xano.io/api:S2vShsTR/pedido")
    suspend fun obtenerPedidos(): List<PedidoDto>

    @POST("https://x8ki-letl-twmt.n7.xano.io/api:S2vShsTR/pedido")
    suspend fun crearPedido(@Body pedido: PedidoDto): PedidoDto

    @PATCH("https://x8ki-letl-twmt.n7.xano.io/api:S2vShsTR/pedido/{id}")
    suspend fun actualizarEstadoPedido(
        @Path("id") id: Int,
        @Body request: PedidoEstadoRequest
    ): PedidoDto

    // --- ALERTA (2 endpoints) ---
    @GET("https://x8ki-letl-twmt.n7.xano.io/api:E4uDyUDU/alerta")
    suspend fun obtenerAlertas(): List<AlertaDto>

    @POST("https://x8ki-letl-twmt.n7.xano.io/api:E4uDyUDU/alerta")
    suspend fun crearAlerta(@Body alerta: AlertaDto): AlertaDto
}