package com.campusconnect.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "User")
public class UserEntity {

    @Id
    private String id;

    private String name;
    private String email;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    @Column(name = "role")
    private Role role;

    private Integer points;
    private String department;
    private String rollNumber;

    public enum Role {
        STUDENT, FACULTY, ADMIN
    }

    public String getId() { return id; }
    public String getName() { return name; }
    public String getEmail() { return email; }
    public Role getRole() { return role; }
    public Integer getPoints() { return points; }
    public void setPoints(Integer points) { this.points = points; }
    public String getDepartment() { return department; }
    public String getRollNumber() { return rollNumber; }
}
