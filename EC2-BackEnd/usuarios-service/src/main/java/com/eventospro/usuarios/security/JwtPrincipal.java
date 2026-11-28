package com.eventospro.usuarios.security;

import java.io.Serializable;
import java.security.Principal;

public record JwtPrincipal(String email, String userId) implements Principal, Serializable {

    @Override
    public String getName() {
        return email;
    }
}
