package se.ifmo.security.jwt;

import jakarta.ws.rs.core.SecurityContext;
import lombok.Data;

import java.security.Principal;

@Data
public class JwtSecurityContext implements SecurityContext {

    private final String username;
    private final boolean secure;

    @Override
    public Principal getUserPrincipal() {
        return () -> username;
    }

    @Override
    public boolean isUserInRole(String s) {
        return false;
    }

    @Override
    public boolean isSecure() {
        return secure;
    }

    @Override
    public String getAuthenticationScheme() {
        return "Bearer";
    }
}