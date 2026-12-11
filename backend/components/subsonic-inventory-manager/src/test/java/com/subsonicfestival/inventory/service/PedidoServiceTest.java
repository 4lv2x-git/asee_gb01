package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.*;
import com.subsonicfestival.inventory.entity.*;
import com.subsonicfestival.inventory.exception.ConflictException;
import com.subsonicfestival.inventory.exception.ForbiddenException;
import com.subsonicfestival.inventory.exception.InsufficientStockException;
import com.subsonicfestival.inventory.exception.ResourceNotFoundException;
import com.subsonicfestival.inventory.repository.PedidoRepository;
import com.subsonicfestival.inventory.repository.ProductoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Pruebas unitarias de creación y administración de pedidos.
 */
@ExtendWith(MockitoExtension.class)
class PedidoServiceTest {

    @Mock
    private PedidoRepository pedidoRepository;

    @Mock
    private ProductoRepository productoRepository;

    @Mock
    private InternoService internoService;

    @Mock
    private FestivalPaseClient festivalPaseClient;

    @InjectMocks
    private PedidoServiceImpl pedidoService;

    private Producto producto;

    /**
     * Prepara un producto de prueba que puede incluirse en un pedido.
     */
    @BeforeEach
    void setUp() {
        producto = Producto.builder()
                .id("prod-001")
                .nombre("Entrada General")
                .precio(40.0)
                .tipo(TipoProducto.ENTRADA)
                .stockDisponible(10)
                .build();
    }

    /**
     * Comprueba el comportamiento esperado para crear pedido exitoso.
     */
    @Test
    void testCrearPedidoExitoso() {
        when(internoService.verificarCliente("usr-001"))
                .thenReturn(new ComprobacionRolDTO("usr-001", true));
        when(productoRepository.findById("prod-001"))
                .thenReturn(Optional.of(producto));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(i -> i.getArgument(0));

        PedidoCreacionDTO creacionDTO = PedidoCreacionDTO.builder()
                .lineas(List.of(LineaPedidoCreacionDTO.builder()
                        .productoId("prod-001")
                        .cantidad(2)
                        .build()))
                .build();

        PedidoDTO pedidoCreado = pedidoService.crearPedido("usr-001", creacionDTO);

        assertNotNull(pedidoCreado);
        assertEquals("usr-001", pedidoCreado.getUsuarioId());
        assertEquals(80.0, pedidoCreado.getImporteTotal());
        assertEquals(1, pedidoCreado.getLineas().size());
        assertEquals(2, pedidoCreado.getEntradas().size()); // 2 entradas generadas
        assertEquals(8, producto.getStockDisponible()); // Stock decrementado
    }

    /**
     * Comprueba el comportamiento esperado para crear pedido con pase de festival actualiza stock y registra entrada.
     */
    @Test
    void testCrearPedidoConPaseDeFestivalActualizaStockYRegistraEntrada() {
        when(internoService.verificarCliente("usr-001"))
                .thenReturn(new ComprobacionRolDTO("usr-001", true));
        when(festivalPaseClient.obtenerPaseDisponible("1", "2", 2))
                .thenReturn(new FestivalPaseClient.Pase("2", "1", "Pase VIP", 149.0));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(i -> i.getArgument(0));

        PedidoCreacionDTO creacionDTO = PedidoCreacionDTO.builder()
                .lineas(List.of(LineaPedidoCreacionDTO.builder()
                        .productoId("2")
                        .cantidad(2)
                        .eventoId("1")
                        .paseId("2")
                        .build()))
                .build();

        PedidoDTO pedidoCreado = pedidoService.crearPedido("usr-001", creacionDTO);

        assertEquals(298.0, pedidoCreado.getImporteTotal());
        assertEquals("Pase VIP", pedidoCreado.getLineas().get(0).getNombreProducto());
        assertEquals("2", pedidoCreado.getLineas().get(0).getPaseId());
        assertEquals(2, pedidoCreado.getEntradas().size());
        verify(festivalPaseClient).ajustarStock("1", "2", "decrementar", 2);
        verify(productoRepository, never()).findById("2");
    }

    /**
     * Comprueba el comportamiento esperado para crear pedido mixto con producto y pase de festival.
     */
    @Test
    void testCrearPedidoMixtoConProductoYPaseDeFestival() {
        Producto merchandising = Producto.builder()
                .id("merch-001")
                .nombre("Camiseta")
                .precio(40.0)
                .tipo(TipoProducto.MERCHANDISING)
                .stockDisponible(10)
                .build();
        when(internoService.verificarCliente("usr-001"))
                .thenReturn(new ComprobacionRolDTO("usr-001", true));
        when(productoRepository.findById("merch-001"))
                .thenReturn(Optional.of(merchandising));
        when(festivalPaseClient.obtenerPaseDisponible("1", "2", 1))
                .thenReturn(new FestivalPaseClient.Pase("2", "1", "Pase VIP", 149.0));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenAnswer(i -> i.getArgument(0));

        PedidoCreacionDTO creacionDTO = PedidoCreacionDTO.builder()
                .lineas(List.of(
                        LineaPedidoCreacionDTO.builder()
                                .productoId("merch-001")
                                .cantidad(1)
                                .build(),
                        LineaPedidoCreacionDTO.builder()
                                .productoId("2")
                                .cantidad(1)
                                .eventoId("1")
                                .paseId("2")
                                .build()))
                .build();

        PedidoDTO pedidoCreado = pedidoService.crearPedido("usr-001", creacionDTO);

        assertEquals(189.0, pedidoCreado.getImporteTotal());
        assertEquals(2, pedidoCreado.getLineas().size());
        assertEquals(1, pedidoCreado.getEntradas().size());
        assertEquals(9, merchandising.getStockDisponible());
        verify(festivalPaseClient).ajustarStock("1", "2", "decrementar", 1);
    }

    /**
     * Comprueba el comportamiento esperado para revierte stock del pase si no se puede guardar el pedido.
     */
    @Test
    void testRevierteStockDelPaseSiNoSePuedeGuardarElPedido() {
        when(internoService.verificarCliente("usr-001"))
                .thenReturn(new ComprobacionRolDTO("usr-001", true));
        when(festivalPaseClient.obtenerPaseDisponible("1", "2", 1))
                .thenReturn(new FestivalPaseClient.Pase("2", "1", "Pase VIP", 149.0));
        when(pedidoRepository.save(any(Pedido.class)))
                .thenThrow(new IllegalStateException("No se pudo guardar el pedido"));

        PedidoCreacionDTO creacionDTO = PedidoCreacionDTO.builder()
                .lineas(List.of(LineaPedidoCreacionDTO.builder()
                        .productoId("2")
                        .cantidad(1)
                        .eventoId("1")
                        .paseId("2")
                        .build()))
                .build();

        assertThrows(IllegalStateException.class, () -> pedidoService.crearPedido("usr-001", creacionDTO));

        verify(festivalPaseClient).ajustarStock("1", "2", "decrementar", 1);
        verify(festivalPaseClient).ajustarStock("1", "2", "incrementar", 1);
    }

    /**
     * Comprueba el comportamiento esperado para crear pedido sin rol cliente.
     */
    @Test
    void testCrearPedidoSinRolCliente() {
        when(internoService.verificarCliente("usr-admin"))
                .thenReturn(new ComprobacionRolDTO("usr-admin", false));

        PedidoCreacionDTO creacionDTO = PedidoCreacionDTO.builder()
                .lineas(List.of(LineaPedidoCreacionDTO.builder()
                        .productoId("prod-001")
                        .cantidad(1)
                        .build()))
                .build();

        assertThrows(ForbiddenException.class, () ->
                pedidoService.crearPedido("usr-admin", creacionDTO));
    }

    /**
     * Comprueba el comportamiento esperado para crear pedido stock insuficiente.
     */
    @Test
    void testCrearPedidoStockInsuficiente() {
        when(internoService.verificarCliente("usr-001"))
                .thenReturn(new ComprobacionRolDTO("usr-001", true));
        when(productoRepository.findById("prod-001"))
                .thenReturn(Optional.of(producto));

        PedidoCreacionDTO creacionDTO = PedidoCreacionDTO.builder()
                .lineas(List.of(LineaPedidoCreacionDTO.builder()
                        .productoId("prod-001")
                        .cantidad(20) // mayor que el stock de 10
                        .build()))
                .build();

        assertThrows(InsufficientStockException.class, () ->
                pedidoService.crearPedido("usr-001", creacionDTO));
    }

    /**
     * Comprueba el comportamiento esperado para solicitar cancelacion pedido exitoso.
     */
    @Test
    void testSolicitarCancelacionPedidoExitoso() {
        EntradaAdquirida entrada = EntradaAdquirida.builder()
                .id("ent-001")
                .usuarioId("usr-001")
                .productoId("prod-001")
                .estado("VALIDA")
                .build();

        Pedido pedido = Pedido.builder()
                .id("ped-001")
                .usuarioId("usr-001")
                .fechaCompra(LocalDateTime.now())
                .importeTotal(40.0)
                .estado("COMPLETADO")
                .lineas(new ArrayList<>())
                .entradas(new ArrayList<>(List.of(entrada)))
                .build();
        entrada.setPedido(pedido);

        when(pedidoRepository.findById("ped-001")).thenReturn(Optional.of(pedido));
        when(pedidoRepository.save(any(Pedido.class))).thenAnswer(i -> i.getArgument(0));

        PedidoDTO resultado = pedidoService.solicitarCancelacionPedido("ped-001", "usr-001");

        assertNotNull(resultado);
        assertEquals("CANCELACION_SOLICITADA", resultado.getEstado());
        assertEquals(1, resultado.getEntradas().size());
        assertEquals("CANCELACION_SOLICITADA", resultado.getEntradas().get(0).getEstado());
        verify(pedidoRepository).save(pedido);
    }

    /**
     * Comprueba el comportamiento esperado para solicitar cancelacion pedido no pertenece a usuario.
     */
    @Test
    void testSolicitarCancelacionPedidoNoPerteneceAUsuario() {
        Pedido pedido = Pedido.builder()
                .id("ped-001")
                .usuarioId("usr-otro")
                .estado("COMPLETADO")
                .build();

        when(pedidoRepository.findById("ped-001")).thenReturn(Optional.of(pedido));

        assertThrows(ForbiddenException.class, () ->
                pedidoService.solicitarCancelacionPedido("ped-001", "usr-001"));
        verify(pedidoRepository, never()).save(any());
    }

    /**
     * Comprueba el comportamiento esperado para solicitar cancelacion pedido ya cancelado.
     */
    @Test
    void testSolicitarCancelacionPedidoYaCancelado() {
        Pedido pedido = Pedido.builder()
                .id("ped-001")
                .usuarioId("usr-001")
                .estado("CANCELACION_SOLICITADA")
                .build();

        when(pedidoRepository.findById("ped-001")).thenReturn(Optional.of(pedido));

        assertThrows(ConflictException.class, () ->
                pedidoService.solicitarCancelacionPedido("ped-001", "usr-001"));
        verify(pedidoRepository, never()).save(any());
    }
}
