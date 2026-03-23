package com.rsb.driver.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.ToString;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
@ToString
public class LoggedInUser {

    private String id;
    private String email;
    private String firstName;
    private String lastName;
    private String role;
    private boolean active;
    private Instant createdAt;

}
