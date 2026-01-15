package com.team_proj.dsfw_team_proj.auth;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;

@Entity
@Table(name = "user_details")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Convert(converter = AttributeEncryptor.class)
    @Column(nullable = false)
    private String firstName;

    @Convert(converter = AttributeEncryptor.class)
    @Column(nullable = false)
    private String lastName;

    @Convert(converter = AttributeEncryptor.class)
    @Column(unique = true)
    private String email;

    private String password;

    @Column(name = "role")
    private String role;
}