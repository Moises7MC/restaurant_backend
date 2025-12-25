package com.restaurante.pedidos_api.service;

import com.restaurante.pedidos_api.model.Mesa;
import com.restaurante.pedidos_api.repository.MesaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class MesaService {
    
    private final MesaRepository mesaRepository;
    
    public List<Mesa> obtenerTodas() {
        return mesaRepository.findAll();
    }
    
    public List<Mesa> obtenerPorEstado(Mesa.EstadoMesa estado) {
        return mesaRepository.findByEstado(estado);
    }
    
    public Optional<Mesa> obtenerPorId(Long id) {
        return mesaRepository.findById(id);
    }
    
    public Optional<Mesa> obtenerPorNumero(Integer numero) {
        return mesaRepository.findByNumero(numero);
    }
    
    public Mesa guardar(Mesa mesa) {
        return mesaRepository.save(mesa);
    }
    
    public Mesa cambiarEstado(Long id, Mesa.EstadoMesa nuevoEstado) {
        Mesa mesa = mesaRepository.findById(id)
            .orElseThrow(() -> new RuntimeException("Mesa no encontrada"));
        mesa.setEstado(nuevoEstado);
        return mesaRepository.save(mesa);
    }
}