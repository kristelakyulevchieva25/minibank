package com.minibank.minibank.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


import java.math.BigDecimal;

// Not @Value: @Value makes fields final and removes setters/no-args constructor, which JPA needs.
@Entity
@Table(name = "accounts", indexes = @Index(name = "idx_accounts_user", columnList = "user_id"))
@Getter
@Setter
@NoArgsConstructor
public class Account {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name =  "account_number", nullable = false, unique = true )
    private String accountNumber;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal balance;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AccountStatus status;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User owner;

    @Column(name = "is_frozen", nullable = false, columnDefinition = "boolean default false")
    private boolean frozen = false;

    @Enumerated(EnumType.STRING)
    @Column(name = "frozen_by")
    private Role frozenBy;

    @Column(name = "is_permanent_freeze", nullable = false, columnDefinition = "boolean default false")
    private boolean permanentFreeze = false;
}
