package com.restaurante.pedidos_api.controller;

import com.restaurante.pedidos_api.model.Plato;
import com.restaurante.pedidos_api.service.PlatoService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/platos")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PlatoController {
    
    private final PlatoService platoService;
    
    @GetMapping
    public ResponseEntity<List<Plato>> obtenerTodos() {
        return ResponseEntity.ok(platoService.obtenerTodos());
    }
    
    @GetMapping("/disponibles")
    public ResponseEntity<List<Plato>> obtenerDisponibles() {
        return ResponseEntity.ok(platoService.obtenerDisponibles());
    }
    
    @GetMapping("/categoria/{categoriaId}")
    public ResponseEntity<List<Plato>> obtenerPorCategoria(@PathVariable Long categoriaId) {
        return ResponseEntity.ok(platoService.obtenerPorCategoria(categoriaId));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<Plato> obtenerPorId(@PathVariable Long id) {
        return platoService.obtenerPorId(id)
            .map(ResponseEntity::ok)
            .orElse(ResponseEntity.notFound().build());
    }
    
    @PostMapping
    public ResponseEntity<Plato> crear(@RequestBody Plato plato) {
        return ResponseEntity.ok(platoService.guardar(plato));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<Plato> actualizar(@PathVariable Long id, @RequestBody Plato plato) {
        plato.setId(id);
        return ResponseEntity.ok(platoService.guardar(plato));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminar(@PathVariable Long id) {
        platoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}