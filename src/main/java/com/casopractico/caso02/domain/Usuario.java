package com.casopractico.caso02.domain;

import jakarta.persistence.*;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;

@Data
@Entity
@Table(name = "usuario")
public class Usuario implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id_usuario")
    private Integer idUsuario;
    @NotBlank
    @Column(unique = true, length = 30)
    private String username;
    @Column(length = 100)
    private String password;
    @Column(length = 40)
    @NotBlank
    private String nombre;
    @Column(length = 60)
    @NotBlank
    private String apellidos;
    @Column(unique = true, length = 75)
    @NotBlank
    @Email
    private String correo;
    private boolean activo;
    @Column(name = "token_activacion", length = 64)
    private String tokenActivacion;

    // Relación Many-to-Many con la entidad Rol
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol")
    )
    private Set<Rol> roles = new HashSet<>();
}
