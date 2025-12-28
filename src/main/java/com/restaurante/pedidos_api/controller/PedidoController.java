package com.restaurante.pedidos_api.controller;

import com.restaurante.pedidos_api.model.Pedido;
import com.restaurante.pedidos_api.service.PedidoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/pedidos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PedidoController {
    
    private final PedidoService pedidoService;
    
    @GetMapping
    public ResponseEntity<List<Pedido>> obtenerTodos() {
        return ResponseEntity.ok(pedidoService.obtenerTodos());
    }
    
    @GetMapping("/pendientes")
    public ResponseEntity<List<Pedido>> obtenerPendientes() {
        return ResponseEntity.ok(pedidoService.obtenerPendientes());
    }
    
    @GetMapping("/en-preparacion")
    public ResponseEntity<List<Pedido>> obtenerEnPreparacion() {
        return ResponseEntity.ok(pedidoService.obtenerEnPreparacion());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Pedido> obtenerPorId(@PathVariable Long id) {
        return pedidoService.obtenerPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<?> crear(@RequestBody Pedido pedido) {
        try {
            Pedido nuevoPedido = pedidoService.crearPedido(pedido);
            return ResponseEntity.ok(nuevoPedido);
        } catch (RuntimeException e) {
            // Esto mostrará el error real en la respuesta
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage(),
                    "detalles", e.getClass().getSimpleName()
            ));
        }
    }

    @PatchMapping("/{id}/estado")
    public ResponseEntity<?> cambiarEstado(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        try {
            String estadoStr = body.get("estado");

            if (estadoStr == null || estadoStr.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of(
                        "error", "El campo 'estado' es requerido"
                ));
            }

            Pedido.EstadoPedido nuevoEstado = Pedido.EstadoPedido.valueOf(estadoStr);
            Pedido pedidoActualizado = pedidoService.cambiarEstado(id, nuevoEstado);

            return ResponseEntity.ok(pedidoActualizado);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", "Estado inválido: " + body.get("estado"),
                    "estadosValidos", "PENDIENTE, EN_PREPARACION, LISTO, ENTREGADO, CANCELADO"
            ));
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(Map.of(
                    "error", e.getMessage()
            ));
        }
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> cancelar(@PathVariable Long id) {
        try {
            pedidoService.cancelarPedido(id);
            return ResponseEntity.noContent().build();
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
}