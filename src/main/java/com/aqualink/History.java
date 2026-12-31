package com.aqualink;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="portal_history")
public class History {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
public Long complaintId;
public String message;
public LocalDateTime createdAt=LocalDateTime.now();
}
