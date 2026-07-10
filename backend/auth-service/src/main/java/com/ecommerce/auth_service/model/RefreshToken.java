package com.ecommerce.auth_service.model;


import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;


@Entity
@Table(name="refresh_tokens")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RefreshToken {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name="user_id")
    private User user;

    @Column(nullable=false, unique=true)
    private String token;

    @Column(name="expires_at")
    private LocalDateTime expiresAt;

    @Column(nullable=false)
    private boolean revoked;

    @Column(name="created_at")
    private LocalDateTime createdAt;


}