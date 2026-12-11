package com.subsonicfestival.inventory.service;

import com.subsonicfestival.inventory.dto.*;
import com.subsonicfestival.inventory.entity.*;
import com.subsonicfestival.inventory.exception.ConflictException;
import com.subsonicfestival.inventory.exception.ForbiddenException;
import com.subsonicfestival.inventory.exception.InsufficientStockException;
import com.subsonicfestival.inventory.exception.ResourceNotFoundException;
import com.subsonicfestival.inventory.repository.PedidoRepository;
import com.subsonicfestival.inventory.repository.ProductoRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

/**
 * Implementación del servicio de pedido.
 */
@Service
public class PedidoServiceImpl implements PedidoService {

    private static final Logger log = LoggerFactory.getLogger(PedidoServiceImpl.class);

    private final PedidoRepository pedidoRepository;
    private final ProductoRepository productoRepository;
    private final InternoService internoService;
    private final FestivalPaseClient festivalPaseClient;

    /**
     * Crea una instancia de {@code PedidoServiceImpl} con los valores especificados.
     *
     * @param pedidoRepository Repositorio que consulta y persiste pedidos.
     * @param productoRepository Repositorio JPA utilizado para consultar y persistir productos.
     * @param internoService Servicio que realiza las comprobaciones internas de autorizaci?n.
     * @param festivalPaseClient Cliente HTTP del servicio de festivales para consultar y ajustar pases.
     */
    public PedidoServiceImpl(
            PedidoRepository pedidoRepository,
            ProductoRepository productoRepository,
            InternoService internoService,
            FestivalPaseClient festivalPaseClient) {
        this.pedidoRepository = pedidoRepository;
        this.productoRepository = productoRepository;
        this.internoService = internoService;
        this.festivalPaseClient = festivalPaseClient;
    }

    /**
     * Crea un pedido con las líneas y cantidades solicitadas.
     *
     * @param usuarioId identificador del usuario.
     * @param pedidoCreacionDTO Datos de las l?neas y cantidades que se solicitan para crear el pedido.
     *
     * @return resultado de la operación de pedido.
     *
     * @throws ForbiddenException si el usuario no tiene permisos para realizar la operación.
     * @throws InsufficientStockException si no hay stock suficiente para completar la operación.
     */
    @Override
    @Transactional
    public PedidoDTO crearPedido(String usuarioId, PedidoCreacionDTO pedidoCreacionDTO) {
        // 1. Validar rol de cliente
        ComprobacionRolDTO rol = internoService.verificarCliente(usuarioId);
        if (rol == null || !Boolean.TRUE.equals(rol.getEsCliente())) {
            throw new ForbiddenException("NO_ES_CLIENTE", "El usuario autenticado no tiene rol cliente");
        }

        // 2. Validar líneas y productos
        double importeTotal = 0.0;
        List<Producto> productosParaActualizar = new ArrayList<>();
        List<ReservaPase> reservasPases = new ArrayList<>();

        String pedidoId = "ped-" + UUID.randomUUID().toString().substring(0, 8);
        LocalDateTime ahora = LocalDateTime.now();

        Pedido pedido = Pedido.builder()
                .id(pedidoId)
                .usuarioId(usuarioId)
                .fechaCompra(ahora)
                .estado("COMPLETADO")
                .lineas(new ArrayList<>())
                .entradas(new ArrayList<>())
                .build();

        for (LineaPedidoCreacionDTO lineaDTO : pedidoCreacionDTO.getLineas()) {
            boolean paseDeFestival = lineaDTO.getEventoId() != null && lineaDTO.getPaseId() != null;
            Producto producto = null;
            String productoId;
            String nombreProducto;
            double precioUnitario;

            if (paseDeFestival) {
                FestivalPaseClient.Pase pase = festivalPaseClient.obtenerPaseDisponible(
                        lineaDTO.getEventoId(),
                        lineaDTO.getPaseId(),
                        lineaDTO.getCantidad());
                productoId = pase.id();
                nombreProducto = pase.nombre();
                precioUnitario = pase.precio();
                reservasPases.add(new ReservaPase(
                        lineaDTO.getEventoId(),
                        lineaDTO.getPaseId(),
                        lineaDTO.getCantidad()));
            } else {
                producto = productoRepository.findById(lineaDTO.getProductoId())
                        .orElseThrow(() -> new ResourceNotFoundException("PRODUCTO_NO_ENCONTRADO",
                                "Producto no encontrado: " + lineaDTO.getProductoId()));

                if (lineaDTO.getPaseId() != null
                        || lineaDTO.getEventoId() != null
                        || producto.getTipo() == TipoProducto.PASE) {
                    String eventoId = lineaDTO.getEventoId() != null ? lineaDTO.getEventoId() : "evento-general";
                    String paseId = lineaDTO.getPaseId() != null ? lineaDTO.getPaseId() : producto.getId();
                    internoService.verificarEventoPase(eventoId, paseId);
                }

                if (producto.getStockDisponible() < lineaDTO.getCantidad()) {
                    throw new InsufficientStockException(
                            "No hay stock suficiente para el producto: " + producto.getNombre());
                }

                producto.setStockDisponible(producto.getStockDisponible() - lineaDTO.getCantidad());
                productosParaActualizar.add(producto);
                productoId = producto.getId();
                nombreProducto = producto.getNombre();
                precioUnitario = producto.getPrecio();
            }

            double subtotal = precioUnitario * lineaDTO.getCantidad();
            importeTotal += subtotal;

            LineaPedido linea = LineaPedido.builder()
                    .pedido(pedido)
                    .productoId(productoId)
                    .nombreProducto(nombreProducto)
                    .cantidad(lineaDTO.getCantidad())
                    .precioUnitario(precioUnitario)
                    .subtotal(subtotal)
                    .eventoId(lineaDTO.getEventoId())
                    .paseId(lineaDTO.getPaseId())
                    .build();

            pedido.addLinea(linea);

            boolean generaEntrada = paseDeFestival
                    || producto.getTipo() == TipoProducto.ENTRADA
                    || producto.getTipo() == TipoProducto.PASE;
            if (generaEntrada) {
                for (int i = 0; i < lineaDTO.getCantidad(); i++) {
                    String entradaId = "ent-" + UUID.randomUUID().toString().substring(0, 8);
                    EntradaAdquirida entrada = EntradaAdquirida.builder()
                            .id(entradaId)
                            .pedido(pedido)
                            .usuarioId(usuarioId)
                            .productoId(productoId)
                            .eventoId(lineaDTO.getEventoId())
                            .paseId(lineaDTO.getPaseId())
                            .fechaCompra(ahora)
                            .estado("VALIDA")
                            .build();

                    pedido.addEntrada(entrada);
                }
            }
        }

        pedido.setImporteTotal(importeTotal);

        List<ReservaPase> reservasAplicadas = new ArrayList<>();
        try {
            for (ReservaPase reserva : reservasPases) {
                festivalPaseClient.ajustarStock(
                        reserva.eventoId(),
                        reserva.paseId(),
                        "decrementar",
                        reserva.cantidad());
                reservasAplicadas.add(reserva);
            }

            productoRepository.saveAll(productosParaActualizar);
            Pedido pedidoGuardado = pedidoRepository.save(pedido);
            pedidoRepository.flush();
            return mapToDTO(pedidoGuardado);
        } catch (RuntimeException exception) {
            restaurarStockPases(reservasAplicadas, exception);
            throw exception;
        }
    }

    /**
     * Restaura el stock de los pases asociado a la operación cancelada.
     *
     * @param reservasAplicadas Reservas de pases que deben revertirse si falla la creaci?n del pedido.
     * @param errorOriginal Fallo que inici? la operaci?n compensatoria y debe seguir propag?ndose.
     */
    private void restaurarStockPases(List<ReservaPase> reservasAplicadas, RuntimeException errorOriginal) {
        Collections.reverse(reservasAplicadas);
        for (ReservaPase reserva : reservasAplicadas) {
            try {
                festivalPaseClient.ajustarStock(
                        reserva.eventoId(),
                        reserva.paseId(),
                        "incrementar",
                        reserva.cantidad());
            } catch (RuntimeException errorRestauracion) {
                errorOriginal.addSuppressed(errorRestauracion);
                log.error(
                        "No se pudo restaurar el stock del pase {} del evento {} tras fallar el pedido",
                        reserva.paseId(),
                        reserva.eventoId(),
                        errorRestauracion);
            }
        }
    }

    /**
     * Datos de los pases reservados para un pedido.
     *
     * @param eventoId identificador del evento.
     * @param paseId identificador del pase.
     * @param cantidad cantidad.
     */
    private record ReservaPase(String eventoId, String paseId, int cantidad) {
    }

    /**
     * Lista los pedidos asociados al usuario indicado.
     *
     * @param usuarioId identificador del usuario.
     *
     * @return elementos que cumplen los criterios de consulta.
     */
    @Override
    @Transactional(readOnly = true)
    public List<PedidoDTO> listarPedidosUsuario(String usuarioId) {
        return pedidoRepository.findByUsuarioIdOrderByFechaCompraDesc(usuarioId)
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    /**
     * Obtiene el pedido asociado al identificador indicado.
     *
     * @param pedidoId identificador del pedido.
     * @param usuarioId identificador del usuario.
     *
     * @return resultado de la operación de reserva pase.
     *
     * @throws ForbiddenException si el usuario no tiene permisos para realizar la operación.
     */
    @Override
    @Transactional(readOnly = true)
    public PedidoDTO obtenerPedidoPorId(String pedidoId, String usuarioId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("PEDIDO_NO_ENCONTRADO", "Pedido no encontrado: " + pedidoId));

        if (!pedido.getUsuarioId().equals(usuarioId)) {
            throw new ForbiddenException("PEDIDO_NO_PERMANECE_A_USUARIO", "El pedido no pertenece al usuario autenticado");
        }

        return mapToDTO(pedido);
    }

    /**
     * Solicita la cancelación del pedido indicado por su propietario.
     *
     * @param pedidoId identificador del pedido.
     * @param usuarioId identificador del usuario.
     *
     * @return resultado de la operación de reserva pase.
     *
     * @throws ConflictException si la operación no es compatible con el estado actual del recurso.
     * @throws ForbiddenException si el usuario no tiene permisos para realizar la operación.
     */
    @Override
    @Transactional
    public PedidoDTO solicitarCancelacionPedido(String pedidoId, String usuarioId) {
        Pedido pedido = pedidoRepository.findById(pedidoId)
                .orElseThrow(() -> new ResourceNotFoundException("PEDIDO_NO_ENCONTRADO", "Pedido no encontrado: " + pedidoId));

        if (!pedido.getUsuarioId().equals(usuarioId)) {
            throw new ForbiddenException("PEDIDO_NO_PERMANECE_A_USUARIO", "El pedido no pertenece al usuario autenticado");
        }

        if ("CANCELACION_SOLICITADA".equalsIgnoreCase(pedido.getEstado()) || "CANCELADO".equalsIgnoreCase(pedido.getEstado())) {
            throw new ConflictException("CANCELACION_YA_SOLICITADA", "El pedido no puede volver a solicitar su cancelación");
        }

        pedido.setEstado("CANCELACION_SOLICITADA");

        if (pedido.getEntradas() != null) {
            for (EntradaAdquirida entrada : pedido.getEntradas()) {
                if (!"CANCELADA".equalsIgnoreCase(entrada.getEstado())) {
                    entrada.setEstado("CANCELACION_SOLICITADA");
                }
            }
        }

        Pedido guardado = pedidoRepository.save(pedido);
        return mapToDTO(guardado);
    }

    /**
     * Convierte la entidad recibida en su objeto de transferencia.
     *
     * @param p Entidad de producto o pedido que se transforma, seg?n el m?todo.
     *
     * @return resultado de la operación de reserva pase.
     */
    private PedidoDTO mapToDTO(Pedido p) {
        List<LineaPedidoDTO> lineas = p.getLineas().stream().map(l -> LineaPedidoDTO.builder()
                .productoId(l.getProductoId())
                .nombreProducto(l.getNombreProducto())
                .cantidad(l.getCantidad())
                .precioUnitario(l.getPrecioUnitario())
                .subtotal(l.getSubtotal())
                .eventoId(l.getEventoId())
                .paseId(l.getPaseId())
                .build()).collect(Collectors.toList());

        List<EntradaAdquiridaDTO> entradas = p.getEntradas().stream().map(e -> EntradaAdquiridaDTO.builder()
                .id(e.getId())
                .pedidoId(p.getId())
                .usuarioId(e.getUsuarioId())
                .productoId(e.getProductoId())
                .eventoId(e.getEventoId())
                .paseId(e.getPaseId())
                .fechaCompra(e.getFechaCompra())
                .estado(e.getEstado())
                .build()).collect(Collectors.toList());

        return PedidoDTO.builder()
                .id(p.getId())
                .usuarioId(p.getUsuarioId())
                .lineas(lineas)
                .fechaCompra(p.getFechaCompra())
                .importeTotal(p.getImporteTotal())
                .estado(p.getEstado())
                .entradas(entradas)
                .build();
    }
}
