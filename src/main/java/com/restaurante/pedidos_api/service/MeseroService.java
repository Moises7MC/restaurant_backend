package com.restaurante.pedidos_api.service;

import com.restaurante.pedidos_api.model.Mesero;
import com.restaurante.pedidos_api.repository.MeseroRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MeseroService {
    
    private final MeseroRepository meseroRepository;
    
    public List<Mesero> obtenerTodos() {
        return meseroRepository.findAll();
    }
    
    public List<Mesero> obtenerActivos() {
        return meseroRepository.findByActivoTrue();
    }
    
    public Optional<Mesero> obtenerPorId(Long id) {
        return meseroRepository.findById(id);
    }
    
    public Mesero guardar(Mesero mesero) {
        return meseroRepository.save(mesero);
    }
}