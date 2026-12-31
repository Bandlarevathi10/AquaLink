package com.aqualink;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
@Entity @Table(name="portal_accounts")
public class Account {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
public String name;
@Column(unique=true,nullable=false) public String email;
@JsonIgnore public String passwordHash;
public String role;
}
