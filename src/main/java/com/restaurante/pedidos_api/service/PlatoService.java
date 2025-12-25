package com.restaurante.pedidos_api.service;

import com.restaurante.pedidos_api.model.Plato;
import com.restaurante.pedidos_api.repository.PlatoRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class PlatoService {
    
    private final PlatoRepository platoRepository;
    
    public List<Plato> obtenerTodos() {
        return platoRepository.findAll();
    }
    
    public List<Plato> obtenerDisponibles() {
        return platoRepository.findByDisponibleTrue();
    }
    
    public List<Plato> obtenerPorCategoria(Long categoriaId) {
        return platoRepository.findByDisponibleTrueAndCategoriaId(categoriaId);
    }
    
    public Optional<Plato> obtenerPorId(Long id) {
        return platoRepository.findById(id);
    }
    
    public Plato guardar(Plato plato) {
        return platoRepository.save(plato);
    }
    
    public void eliminar(Long id) {
        platoRepository.deleteById(id);
    }
}