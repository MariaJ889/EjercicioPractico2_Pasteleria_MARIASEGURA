package com.casopractico.caso02.service.impl;

import com.casopractico.caso02.service.UsuarioService;

import com.casopractico.caso02.domain.Rol;
import com.casopractico.caso02.domain.Usuario;
import com.casopractico.caso02.repository.RolRepository;
import com.casopractico.caso02.repository.UsuarioRepository;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UsuarioServiceImpl implements UsuarioService {

    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final PasswordEncoder passwordEncoder;


    public UsuarioServiceImpl(UsuarioRepository usuarioRepository,
                          RolRepository rolRepository,
                          PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.passwordEncoder = passwordEncoder;
    }


    @Transactional(readOnly = true)
    @Override
    public List<Usuario> listarUsuarios(boolean activo) {
        if (activo) {
            return usuarioRepository.findByActivoTrue();
        }
        return usuarioRepository.findAll();
    }


    @Transactional(readOnly = true)
    @Override
    public Optional<Usuario> buscarUsuario(Integer idUsuario) {
        return usuarioRepository.findById(idUsuario);
    }


    @Transactional(readOnly = true)
    @Override
    public Optional<Usuario> buscarPorUsername(String username) {
        return usuarioRepository.findByUsername(username);
    }


    @Transactional(readOnly = true)
    @Override
    public Optional<Usuario> buscarPorUsernameYClave(String username,
                                                            String password) {
        return usuarioRepository.findByUsernameAndPassword(username, password);
    }


    @Transactional(readOnly = true)
    @Override
    public Optional<Usuario> buscarPorUsernameOCorreo(String username,
                                                          String correo) {
        return usuarioRepository.findByUsernameOrCorreo(username, correo);
    }


    @Transactional(readOnly = true)
    @Override
    public Optional<Usuario> buscarPorTokenActivacion(String tokenActivacion) {
        return usuarioRepository.findByTokenActivacion(tokenActivacion);
    }

    //Get todos los roles (para asignarlos en el formulario)
    @Transactional(readOnly = true)
    @Override
    public List<Rol> listarRoles() {
        return rolRepository.findAll();
    }


    @Transactional(readOnly = true)
    @Override
    public Set<Rol> buscarRolesPorId(List<Integer> idRoles) {
        if (idRoles == null) {
            return new HashSet<>();
        }
        return new HashSet<>(rolRepository.findAllById(idRoles));
    }


    @Transactional(readOnly = true)
    @Override
    public boolean existeUsernameOCorreo(String username,
                                                   String correo) {
        return usuarioRepository.existsByUsernameOrCorreo(username, correo);
    }


    @Transactional
    @Override
    public void guardarUsuario(Usuario usuario, boolean encriptaClave) {

        final Integer idActual = usuario.getIdUsuario();
        Optional<Usuario> usuarioConCorreo = usuarioRepository.findByUsernameOrCorreo(null, usuario.getCorreo());
        if (usuarioConCorreo.isPresent()) {
            Usuario encontrado = usuarioConCorreo.get();

            if (idActual == null || !encontrado.getIdUsuario().equals(idActual)) {
                throw new DataIntegrityViolationException("El correo ya está en uso por otro usuario.");
            }
        }
        var esNuevo = false;
        if (usuario.getIdUsuario() == null) {
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                throw new IllegalArgumentException("La contraseña es obligatoria para nuevos usuarios.");
            }
            usuario.setPassword(encriptaClave?passwordEncoder.encode(usuario.getPassword()):usuario.getPassword());
            esNuevo = true;
        } else {
            if (usuario.getPassword() == null || usuario.getPassword().isBlank()) {
                Usuario usuarioExistente = usuarioRepository.findById(usuario.getIdUsuario())
                        .orElseThrow(() -> new IllegalArgumentException("Usuario a modificar no encontrado."));

                usuario.setPassword(usuarioExistente.getPassword());
            } else {
                usuario.setPassword(encriptaClave?passwordEncoder.encode(usuario.getPassword()):usuario.getPassword());
            }
        }
        usuario = usuarioRepository.save(usuario);
        if (esNuevo) {
            agregarRolAUsuario(usuario.getUsername(), "CLIENTE");
        }
    }


    @Transactional
    @Override
    public void eliminarUsuario(Integer idUsuario) {
        if (!usuarioRepository.existsById(idUsuario)) {

            throw new IllegalArgumentException(
                    "El usuario con ID " + idUsuario + " no existe.");
        }
        try {
            usuarioRepository.deleteById(idUsuario);
        } catch (DataIntegrityViolationException e) {

            throw new IllegalStateException(
                    "No se puede eliminar el usuario. Tiene datos asociados.", e);
        }
    }

    @Transactional
    @Override
    public Usuario agregarRolAUsuario(String username, String nombreRol) {
        Optional<Usuario> usuarioEncontrado = usuarioRepository.findByUsername(username);
        if (usuarioEncontrado.isEmpty()) {
            throw new RuntimeException("Usuario no encontrado: " + username);
        }
        Usuario usuario = usuarioEncontrado.get();
        Optional<Rol> rolEncontrado = rolRepository.findByRol(nombreRol);
        if (rolEncontrado.isEmpty()) {
            throw new RuntimeException("Rol no encontrado.");
        }
        Rol rol = rolEncontrado.get();
        usuario.getRoles().add(rol);
        return usuarioRepository.save(usuario);
    }
}
