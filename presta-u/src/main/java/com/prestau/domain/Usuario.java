package com.prestau.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.io.Serializable;
import java.util.HashSet;
import java.util.Set;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter
@Setter
@NoArgsConstructor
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

    @Column(length = 512)
    private String password;
    
    @NotBlank
    @Column(length = 60)
    private String nombre;
    
    @NotBlank
    @Column(length = 30)
    private String apellidos;
    
    @NotBlank
    @Column(unique = true, nullable = false, length = 20)
    private String identificacion;

    @Email
    @Column(unique = true, length = 75)
    private String correo;

    @Column(length = 25)
    private String telefono;
    
    @Column(name = "ruta_imagen", length = 1024)
    private String rutaImagen;

    @Column(nullable = false, length = 5)
    private String idioma;

    private Boolean activo;
    
    @Column(nullable = false)
    private boolean protegido = false;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "usuario_rol",
            joinColumns = @JoinColumn(name = "id_usuario"),
            inverseJoinColumns = @JoinColumn(name = "id_rol"))
    private Set<Rol> roles = new HashSet<>();
}
