package com.duoc.agroconnect.repository

import com.duoc.agroconnect.AppContainer
import com.duoc.agroconnect.model.EstadoPedido
import com.duoc.agroconnect.model.Pedido
import com.duoc.agroconnect.network.PedidoDto
import com.duoc.agroconnect.network.PedidoEstadoRequest
import com.duoc.agroconnect.network.RetrofitClient
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PedidoRepository {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    init {
        sincronizarDesdeApi()
    }

    fun limpiar() {
        _pedidos.value = emptyList()
    }

    fun sincronizarDesdeApi() {
        val emailActual = AppContainer.authRepository.usuarioActual?.email
            ?.trim()
            ?.lowercase()
            .orEmpty()

        // Limpiamos inmediatamente para no mostrar pedidos de la cuenta anterior
        _pedidos.value = emptyList()

        if (emailActual.isEmpty()) return

        scope.launch {
            try {
                val remotos = RetrofitClient.api.obtenerPedidos()
                _pedidos.value = remotos
                    .filter { it.usuario_email?.trim()?.lowercase() == emailActual }
                    .map { it.toDomain() }
                    .reversed()
            } catch (_: Exception) {
            }
        }
    }

    fun agregar(producto: String, cantidad: Int, notas: String) {
        val emailActual = AppContainer.authRepository.usuarioActual?.email
            ?.trim()
            ?.lowercase()
            .orEmpty()

        scope.launch {
            try {
                val nuevoDto = PedidoDto(
                    producto = producto,
                    cantidad = cantidad,
                    notas = notas,
                    estado = EstadoPedido.PENDIENTE.name,
                    usuario_email = emailActual
                )
                val creado = RetrofitClient.api.crearPedido(nuevoDto)
                _pedidos.value = listOf(creado.toDomain()) + _pedidos.value
            } catch (_: Exception) {
            }
        }
    }

    fun marcarEntregado(id: Int) {
        scope.launch {
            try {
                RetrofitClient.api.actualizarEstadoPedido(
                    id = id,
                    request = PedidoEstadoRequest(
                        estado = EstadoPedido.ENTREGADO.name,
                        fechaEntrega = System.currentTimeMillis()
                    )
                )
                sincronizarDesdeApi()
            } catch (_: Exception) {
            }
        }
    }
}