package com.leenhouse.backend1.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "users")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    @Column(unique = true)
    private String email;

    private String password;

    @Builder.Default
    private int points = 0;

    @Enumerated(EnumType.STRING)
    private Role role;

    // ====== THÊM 2 FIELD NÀY ======
    @Column(name = "otp_code")
    private String otpCode;

    @Column(name = "otp_expiry")
    private LocalDateTime otpExpiry;
    // =============================

    public enum Role {
        ROLE_ADMIN,
        ROLE_CLIENT
    }
}
