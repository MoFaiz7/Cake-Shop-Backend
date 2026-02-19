package com.cakeshop.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Entity
@Table(name = "token_deny_list")
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TokenDenyList {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String jti; // The unique identifier of the JWT

    @Column(nullable = false)
    private Instant expiryDate; // The original expiry date of the token
}
