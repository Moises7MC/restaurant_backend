package com.restaurante.pedidos_api.repository;

import com.restaurante.pedidos_api.model.Pedido;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PedidoRepository extends JpaRepository<Pedido, Long> {
    List<Pedido> findByEstado(Pedido.EstadoPedido estado);
    List<Pedido> findByMesaId(Long mesaId);
    List<Pedido> findByMeseroId(Long meseroId);
    List<Pedido> findByEstadoOrderByFechaPedidoAsc(Pedido.EstadoPedido estado);
}