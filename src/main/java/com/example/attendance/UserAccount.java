package com.example.attendance;

import jakarta.persistence.*;

@Entity
@Table(name = "user_accounts")
public class UserAccount {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable=false, unique=true, length=80)
    private String username;
    @Column(nullable=false, length=200)
    private String passwordHash;
    @Column(nullable=false, length=20)
    private String role;
    @Column(nullable=false)
    private boolean enabled = true;
    public UserAccount() {}
    public UserAccount(String username, String passwordHash, String role) {
        this.username=username; this.passwordHash=passwordHash; this.role=role; this.enabled=true;
    }
    public Long getId(){return id;}
    public String getUsername(){return username;}
    public void setUsername(String v){username=v;}
    public String getPasswordHash(){return passwordHash;}
    public void setPasswordHash(String v){passwordHash=v;}
    public String getRole(){return role;}
    public void setRole(String v){role=v;}
    public boolean isEnabled(){return enabled;}
    public void setEnabled(boolean v){enabled=v;}
}
