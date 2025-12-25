package com.restaurante.pedidos_api.service;

import com.restaurante.pedidos_api.model.DetallePedido;
import com.restaurante.pedidos_api.model.Mesa;
import com.restaurante.pedidos_api.model.Pedido;
import com.restaurante.pedidos_api.model.Plato;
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
        return pedidoRepository.findByEstadoOrderByFechaPedidoAsc(Pedido.EstadoPedido.PENDIENTE);
    }
    
    public List<Pedido> obtenerEnPreparacion() {
        return pedidoRepository.findByEstado(Pedido.EstadoPedido.EN_PREPARACION);
    }
    
    public Optional<Pedido> obtenerPorId(Long id) {
        return pedidoRepository.findById(id);
    }
    
    @Transactional
    public Pedido crearPedido(Pedido pedido) {
        // Validar que la mesa exista
        mesaRepository.findById(pedido.getMesa().getId())
            .orElseThrow(() -> new RuntimeException("Mesa no encontrada"));
        
        // Validar que el mesero exista
        meseroRepository.findById(pedido.getMesero().getId())
            .orElseThrow(() -> new RuntimeException("Mesero no encontrado"));
        
        // Calcular el total
        BigDecimal total = BigDecimal.ZERO;
        for (DetallePedido detalle : pedido.getDetalles()) {
            // Obtener el plato
            Plato plato = platoRepository.findById(detalle.getPlato().getId())
                .orElseThrow(() -> new RuntimeException("Plato no encontrado"));
            
            // Configurar precios
            detalle.setPrecioUnitario(plato.getPrecio());
            detalle.setSubtotal(plato.getPrecio().multiply(BigDecimal.valueOf(detalle.getCantidad())));
            detalle.setPedido(pedido);
            
            total = total.add(detalle.getSubtotal());
        }
        
        pedido.setTotal(total);
        pedido.setFechaPedido(LocalDateTime.now());
        
        // Cambiar estado de la mesa a ocupada
        Mesa mesa = pedido.getMesa();
        mesa.setEstado(Mesa.EstadoMesa.ocupada);
        mesaRepository.save(mesa);
        
        return pedidoRepository.save(pedido);
    }
    
    @Transactional
    public Pedido cambiarEstado(Long id, Pedido.EstadoPedido nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Pedido no encontrado"));
        
        pedido.setEstado(nuevoEstado);
        
        if (nuevoEstado == Pedido.EstadoPedido.ENTREGADO) {
            pedido.setFechaCompletado(LocalDateTime.now());
            
            // Liberar la mesa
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
        
        pedido.setEstado(Pedido.EstadoPedido.CANCELADO);
        
        // Liberar la mesa
        Mesa mesa = pedido.getMesa();
        mesa.setEstado(Mesa.EstadoMesa.libre);
        mesaRepository.save(mesa);
        
        pedidoRepository.save(pedido);
    }
}