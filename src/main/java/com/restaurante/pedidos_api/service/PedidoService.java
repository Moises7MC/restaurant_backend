package com.restaurante.pedidos_api.service;

import com.restaurante.pedidos_api.model.*;
import com.restaurante.pedidos_api.repository.DetallePedidoRepository;
import com.restaurante.pedidos_api.repository.MesaRepository;
import com.restaurante.pedidos_api.repository.MeseroRepository;
import com.restaurante.pedidos_api.repository.PedidoRepository;
import com.restaurante.pedidos_api.repository.PlatoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PedidoService {
    
    private final PedidoRepository pedidoRepository;
    private final DetallePedidoRepository detallePedidoRepository;
    private final MesaRepository mesaRepository;
    private final MeseroRepository meseroRepository;
    private final PlatoRepository platoRepository;
    
    public List<Pedido> obtenerTodos() {
        return pedidoRepository.findAll();
    }
    
    public List<Pedido> obtenerPendientes() {
        return pedidoRepository.findByEstadoOrderByFechaPedidoAsc(Pedido.EstadoPedido.pendiente);
    }
    
    public List<Pedido> obtenerEnPreparacion() {
        return pedidoRepository.findByEstado(Pedido.EstadoPedido.en_preparacion);
    }
    
    public Optional<Pedido> obtenerPorId(Long id) {
        return pedidoRepository.findById(id);
    }
    
    @Transactional
    public Pedido crearPedido(Pedido pedido) {
        try {
            // Validar que la mesa exista
            Mesa mesa = mesaRepository.findById(pedido.getMesa().getId())
                    .orElseThrow(() -> new RuntimeException("Mesa no encontrada con ID: " + pedido.getMesa().getId()));

            // Validar que el mesero exista
            Mesero mesero = meseroRepository.findById(pedido.getMesero().getId())
                    .orElseThrow(() -> new RuntimeException("Mesero no encontrado con ID: " + pedido.getMesero().getId()));

            pedido.setMesa(mesa);
            pedido.setMesero(mesero);

            // Calcular el total
            BigDecimal total = BigDecimal.ZERO;
            for (DetallePedido detalle : pedido.getDetalles()) {
                // Obtener el plato
                Plato plato = platoRepository.findById(detalle.getPlato().getId())
                        .orElseThrow(() -> new RuntimeException("Plato no encontrado con ID: " + detalle.getPlato().getId()));

                // Configurar precios
                detalle.setPlato(plato);
                detalle.setPrecioUnitario(plato.getPrecio());
                detalle.setSubtotal(plato.getPrecio().multiply(BigDecimal.valueOf(detalle.getCantidad())));
                detalle.setPedido(pedido);

                total = total.add(detalle.getSubtotal());
            }

            pedido.setTotal(total);
            pedido.setFechaPedido(LocalDateTime.now());
            pedido.setEstado(Pedido.EstadoPedido.pendiente);

            // Cambiar estado de la mesa a ocupada
            mesa.setEstado(Mesa.EstadoMesa.ocupada);
            mesaRepository.save(mesa);

            return pedidoRepository.save(pedido);
        } catch (Exception e) {
            throw new RuntimeException("Error al crear pedido: " + e.getMessage(), e);
        }
    }

    @Transactional
    public Pedido cambiarEstado(Long id, Pedido.EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Pedido no encontrado con ID: " + id));

        pedido.setEstado(nuevoEstado);

        // Liberar la mesa cuando se entrega el pedido
        if (nuevoEstado == Pedido.EstadoPedido.entregado) {
            pedido.setFechaCompletado(LocalDateTime.now());

            Mesa mesa = pedido.getMesa();
            mesa.setEstado(Mesa.EstadoMesa.libre);
            mesaRepository.save(mesa);
        }

        return pedidoRepository.save(pedido);
    }
    
    @Transactional
    public void cancelarPedido(Long id) {
        Pedido pedido = pedidoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        
        pedido.setEstado(Pedido.EstadoPedido.cancelado);
        
        // Liberar la mesa
        Mesa mesa = pedido.getMesa();
        mesa.setEstado(Mesa.EstadoMesa.libre);
        mesaRepository.save(mesa);
        
        pedidoRepository.save(pedido);
    }
}