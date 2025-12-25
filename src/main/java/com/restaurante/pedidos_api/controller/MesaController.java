package com.restaurante.pedidos_api.controller;

import com.restaurante.pedidos_api.model.Mesa;
import com.restaurante.pedidos_api.service.MesaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mesas")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MesaController {
    
    private final MesaService mesaService;
    
    @GetMapping
    public ResponseEntity<List<Mesa>> obtenerTodas() {
        return ResponseEntity.ok(mesaService.obtenerTodas());
    }
    
    @GetMapping("/estado/{estado}")
    public ResponseEntity<List<Mesa>> obtenerPorEstado(@PathVariable Mesa.EstadoMesa estado) {
        return ResponseEntity.ok(mesaService.obtenerPorEstado(estado));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Mesa> obtenerPorId(@PathVariable Long id) {
        return mesaService.obtenerPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @GetMapping("/numero/{numero}")
    public ResponseEntity<Mesa> obtenerPorNumero(@PathVariable Integer numero) {
        return mesaService.obtenerPorNumero(numero)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Mesa> crear(@RequestBody Mesa mesa) {
        return ResponseEntity.ok(mesaService.guardar(mesa));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Mesa> actualizar(@PathVariable Long id, @RequestBody Mesa mesa) {
        mesa.setId(id);
        return ResponseEntity.ok(mesaService.guardar(mesa));
    }
    
    @PatchMapping("/{id}/estado")
    public ResponseEntity<Mesa> cambiarEstado(
            @PathVariable Long id, 
            @RequestBody Mesa.EstadoMesa nuevoEstado) {
        return ResponseEntity.ok(mesaService.cambiarEstado(id, nuevoEstado));
    }
}