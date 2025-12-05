package se.ifmo.security.jwt;

import jakarta.inject.Inject;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.core.Cookie;
import jakarta.ws.rs.core.HttpHeaders;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.Provider;
import lombok.RequiredArgsConstructor;

import java.io.IOException;

@RequiredArgsConstructor
@Provider
public class JwtAuthFilter implements ContainerRequestFilter {
    @Inject
    private JwtService jwtService;

    @Override
    public void filter(ContainerRequestContext crx) throws IOException {
        String jwt = null;
        final String authHeader = crx.getHeaderString(HttpHeaders.AUTHORIZATION);
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            jwt = authHeader.substring(7);
        }

        if (jwt == null) {
            jwt = crx.getUriInfo().getQueryParameters().getFirst("accessToken");
        }

        if (jwt == null) {
            Cookie cookie = crx.getCookies().get("accessToken");
            if (cookie != null) jwt = cookie.getValue();
        }

        if (jwt == null) {
            return;
        }

        try {
            final String username = jwtService.extractUsername(jwt);
            if (username != null && !jwtService.isTokenExpired(jwt)) {
                boolean isSecure = crx.getSecurityContext().isSecure();
                JwtSecurityContext securityContext = new JwtSecurityContext(username, isSecure);
                crx.setSecurityContext(securityContext);
            }

        } catch (Exception e) {
            crx.abortWith(Response.status(Response.Status.UNAUTHORIZED).build());
        }
    }
}
