package se.ifmo.resources;

import jakarta.ejb.EJB;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import se.ifmo.dto.UserRequest;
import se.ifmo.dto.UserResponse;
import se.ifmo.entity.UserEntity;
import se.ifmo.repository.UserRepository;
import se.ifmo.service.AuthService;
import se.ifmo.service.UserService;
import se.ifmo.utils.CookieUtil;
import se.ifmo.validation.UserValidation;

import java.util.List;

@Path("/")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
@ApplicationScoped
public class AuthResource {
    @Inject
    UserService userService;

    @Inject
    AuthService authService;

    @Inject
    UserRepository userRepository;

    @Inject
    CookieUtil cookieUtil;

    @POST
    @Path("/register")
    public Response register(UserRequest user) {
        List<String> errors = UserValidation.validate(user);
        if (!errors.isEmpty()) {
            return Response.status(Response.Status.BAD_REQUEST).entity(errors).build();
        }

        boolean success = userService.register(user.getUsername(), user.getPassword());
        if (!success) {
            return Response.status(Response.Status.BAD_REQUEST).build();
        }
        return Response.ok().build();
    }

    @POST
    @Path("/login")
    public Response login(UserRequest user) {
        try {
            UserResponse response = authService.authenticate(user);
            NewCookie refreshCookie = cookieUtil.createRefreshTokenCookie(response.getRefreshToken());
            NewCookie accessCookie = cookieUtil.createAccessTokenCookie(response.getAccessToken());

            response.setAccessToken(null);
            response.setRefreshToken(null);

            return Response.ok(response)
                    .cookie(refreshCookie)
                    .cookie(accessCookie)
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.BAD_REQUEST)
                    .entity(e.getMessage()).build();
        }
    }

    @POST
    @Path("/refresh")
    public Response refreshToken(@CookieParam("refreshToken") String refreshToken) {
        try {
            UserResponse response = authService.refreshToken(refreshToken);

            NewCookie refreshCookie = cookieUtil.createRefreshTokenCookie(response.getRefreshToken());
            NewCookie accessCookie = cookieUtil.createAccessTokenCookie(response.getAccessToken());

            response.setAccessToken(null);
            response.setRefreshToken(null);


            return Response.ok(response).cookie(refreshCookie).cookie(accessCookie).build();
        } catch (Exception e) {
            return Response.status(Response.Status.FORBIDDEN)
                    .cookie(cookieUtil.createLogoutCookie())
                    .entity(e.getMessage()).build();
        }
    }

    @POST
    @Path("/logout")
    public Response logout(@Context SecurityContext securityContext) {
        try {
            NewCookie refreshLogoutCookie = cookieUtil.createLogoutCookie();
            NewCookie accessLogoutCookie  = cookieUtil.createAccessLogoutCookie();
            if (securityContext != null && securityContext.getUserPrincipal() != null) {
                String username = securityContext.getUserPrincipal().getName();
                UserEntity user = userRepository.findByUserName(username);
                if (user != null) {
                    authService.revokeAllUserTokens(user);
                }
            }
            return Response.ok(Response.Status.OK)
                    .cookie(refreshLogoutCookie)
                    .cookie(accessLogoutCookie)
                    .build();
        } catch (Exception e) {
            return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                    .entity(e.getMessage()).build();
        }
    }
}
