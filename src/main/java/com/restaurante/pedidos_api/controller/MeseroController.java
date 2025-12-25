package com.restaurante.pedidos_api.controller;

import com.restaurante.pedidos_api.model.Mesero;
import com.restaurante.pedidos_api.service.MeseroService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meseros")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class MeseroController {
    
    private final MeseroService meseroService;
    
    @GetMapping
    public ResponseEntity<List<Mesero>> obtenerTodos() {
        return ResponseEntity.ok(meseroService.obtenerTodos());
    }
    
    @GetMapping("/activos")
    public ResponseEntity<List<Mesero>> obtenerActivos() {
        return ResponseEntity.ok(meseroService.obtenerActivos());
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Mesero> obtenerPorId(@PathVariable Long id) {
        return meseroService.obtenerPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Mesero> crear(@RequestBody Mesero mesero) {
        return ResponseEntity.ok(meseroService.guardar(mesero));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Mesero> actualizar(@PathVariable Long id, @RequestBody Mesero mesero) {
        mesero.setId(id);
        return ResponseEntity.ok(meseroService.guardar(mesero));
    }
}