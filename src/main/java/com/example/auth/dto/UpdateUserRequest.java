package com.example.auth.dto;

import com.example.auth.enums.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {

    @Size(max = 100)
    private String firstName;

    @Size(max = 100)
    private String lastName;

    @Size(min = 3, max = 64)
    private String username;

    @Email
    private String email;

    @Size(min = 8, max = 128)
    private String password;

    private Role role;
}
