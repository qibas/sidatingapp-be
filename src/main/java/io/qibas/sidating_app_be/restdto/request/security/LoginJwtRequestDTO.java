package io.qibas.sidating_app_be.restdto.request.security;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LoginJwtRequestDTO {
    private String username;
    private String password;
}