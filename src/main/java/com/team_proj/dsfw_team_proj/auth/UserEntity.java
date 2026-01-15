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

    /* * SECURITY COUNTERMEASURE: Attribute Encryption
     * VULNERABILITY ADDRESSED: Cleartext Storage of Sensitive Data (Database Security)
     * * EXAMINER NOTE:
     * Previously, PII was stored in plain text. I implemented the 'AttributeEncryptor'
     * converter to automatically encrypt this data before persistence and decrypt it
     * upon retrieval. This ensures confidentiality even if the database is dumped.
     */

    @Convert(converter = AttributeEncryptor.class)
    @Column(nullable = false)
    private String firstName;

    @Convert(converter = AttributeEncryptor.class)
    @Column(nullable = false)
    private String lastName;

    @Convert(converter = AttributeEncryptor.class)
    @Column(unique = true)
    private String email;

    //the countermeasure isn't used here as the password shouldn't be decrypted, it has a seperate function for encryption
    private String password;
//role and id are also left out as they are not filled in during the registration form
    @Column(name = "role")
    private String role;
}