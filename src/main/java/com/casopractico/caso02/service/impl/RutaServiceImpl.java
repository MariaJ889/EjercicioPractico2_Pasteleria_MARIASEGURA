package com.casopractico.caso02.service.impl;

import com.casopractico.caso02.service.RutaService;

import com.casopractico.caso02.domain.Ruta;
import com.casopractico.caso02.repository.RutaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class RutaServiceImpl implements RutaService {

    private final RutaRepository rutaRepository;

    public RutaServiceImpl(RutaRepository rutaRepository) {
        this.rutaRepository = rutaRepository;
    }

    @Transactional(readOnly=true)
    @Override
    public List<Ruta> listarRutas() {
        return rutaRepository.findAllByOrderByRequiereRolAsc();
    }

}
