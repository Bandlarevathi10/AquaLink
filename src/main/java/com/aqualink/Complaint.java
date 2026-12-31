package com.aqualink;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="portal_complaints")
public class Complaint {
@Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
public String title;
@Column(length=2000) public String description;
public String locality;
public Long citizenId;
public Long staffId;
public String staffName;
public String status="SUBMITTED";
public LocalDateTime createdAt=LocalDateTime.now();
@Version public Long version;
}
