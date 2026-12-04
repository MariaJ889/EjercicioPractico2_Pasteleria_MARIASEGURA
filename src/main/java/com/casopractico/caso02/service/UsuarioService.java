package com.casopractico.caso02.service;

import com.casopractico.caso02.domain.Rol;
import com.casopractico.caso02.domain.Usuario;
import java.util.List;
import java.util.Optional;
import java.util.Set;

public interface UsuarioService {

    List<Usuario> listarUsuarios(boolean activo);

    Optional<Usuario> buscarUsuario(Integer idUsuario);

    Optional<Usuario> buscarPorUsername(String username);

    Optional<Usuario> buscarPorUsernameYClave(String username, String password);

    Optional<Usuario> buscarPorUsernameOCorreo(String username, String correo);

    Optional<Usuario> buscarPorTokenActivacion(String tokenActivacion);

    List<Rol> listarRoles();

    Set<Rol> buscarRolesPorId(List<Integer> idRoles);

    boolean existeUsernameOCorreo(String username, String correo);

    void guardarUsuario(Usuario usuario, boolean encriptaClave);

    void eliminarUsuario(Integer idUsuario);

    Usuario agregarRolAUsuario(String username, String nombreRol);
}
