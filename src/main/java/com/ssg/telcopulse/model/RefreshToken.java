package com.ssg.telcopulse.model;

import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Transient;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;


@Getter 
@Setter 
@NoArgsConstructor 
@Entity 
@Table(name="Refresh_Token")
public class RefreshToken {

    @Id
    @GeneratedValue(strategy=GenerationType.SEQUENCE)
    Long id;

    @Column(name="refresh_token", nullable=false)
    String refreshToken;

    @Transient
    String rawToken;

    @Column(nullable = false)
    Instant expiryDate;

    @Column(nullable = false)
    boolean revoked = false;

    @ManyToOne(fetch = FetchType.LAZY)
    AppUser user;

    public RefreshToken(String refreshToken, AppUser user,Instant expiryDate) {
        this.expiryDate = expiryDate;
        this.refreshToken = refreshToken;
        this.user = user;
    }    

}
