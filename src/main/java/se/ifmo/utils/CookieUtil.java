package se.ifmo.utils;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.core.NewCookie;


@ApplicationScoped
public class CookieUtil {
    private static final String REFRESH_TOKEN_COOKIE_NAME = "refreshToken";
    private static final String REFRESH_PATH = "/";
    private static final int MAX_AGE = 7 * 24 * 60 * 60;

    private static final String ACCESS_TOKEN_COOKIE_NAME = "accessToken";
    private static final String ACCESS_PATH = "/";
    private static final int ACCESS_MAX_AGE = 24 * 60 * 60;

    public NewCookie createRefreshTokenCookie(String token) {
        return new NewCookie.Builder(REFRESH_TOKEN_COOKIE_NAME)
                .value(token)
                .path(REFRESH_PATH)
                .httpOnly(true)
                .secure(false)
                .maxAge(MAX_AGE)
                .build();
    }

    public NewCookie createLogoutCookie() {
        return new NewCookie.Builder(REFRESH_TOKEN_COOKIE_NAME)
                .value("")
                .path(REFRESH_PATH)
                .httpOnly(true)
                .secure(false)
                .maxAge(0)
                .build();
    }

    public NewCookie createAccessTokenCookie(String token) {
        return new NewCookie.Builder(ACCESS_TOKEN_COOKIE_NAME)
                .value(token)
                .path(ACCESS_PATH)
                .httpOnly(true)
                .secure(false)
                .maxAge(ACCESS_MAX_AGE)
                .build();
    }

    public NewCookie createAccessLogoutCookie() {
        return new NewCookie.Builder("accessToken")
                .value("")
                .path(ACCESS_PATH)
                .httpOnly(true)
                .secure(false)
                .maxAge(0)
                .build();
    }

}
