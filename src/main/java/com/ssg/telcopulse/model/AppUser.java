package com.ssg.telcopulse.model;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToOne;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Column;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
@Table(name="User_Details")
public class AppUser extends Auditable {

    @Id
    @GeneratedValue(strategy=GenerationType.SEQUENCE)
    private Long id;

    @Column(name="user_name", nullable=false,unique=true)
    private String userName;

    @Column(nullable=false)
    private String password;
     
    @Column(nullable=false)
    @Enumerated(EnumType.STRING)
    private UserRole role;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="subscriber_id", unique=true)
    private Subscriber subscriber;

    @Column(name="phone_verified" , nullable=false)
    private boolean phoneVerified = false;

    //For Admin
    public AppUser(String userName, String password) {
        this.userName = userName;
        this.password = password;
        this.subscriber = null;
        this.role = UserRole.ADMIN;
    }

    //For User
    public AppUser(String userName, String password, Subscriber subscriber) {
        this.userName = userName;
        this.password = password;
        this.role = UserRole.USER;
        this.subscriber = subscriber;
    }

    

}
