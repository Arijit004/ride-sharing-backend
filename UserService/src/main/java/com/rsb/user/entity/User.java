package com.rsb.user.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.*;

import java.time.Instant;

//user entity to store it inside db....
//note : we'll not store password in application db, it'll be stored inside keycloak realm only...
//“Authentication is fully handled by Keycloak.
//Our User Service acts as an OAuth2 Resource Server and uses Keycloak Admin APIs
//only for lifecycle management such as provisioning, disabling users, and role
//assignment via service accounts.”
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "users")
public class User {
    @Id
    private String id; // SAME as Keycloak userId (UUID)

    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private boolean active = true;

    private Instant createdAt;


}
