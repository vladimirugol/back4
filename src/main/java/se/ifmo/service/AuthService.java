package se.ifmo.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import org.mindrot.jbcrypt.BCrypt;
import se.ifmo.dto.UserRequest;
import se.ifmo.dto.UserResponse;
import se.ifmo.entity.RefreshTokenEntity;
import se.ifmo.entity.UserEntity;
import se.ifmo.repository.TokenRepository;
import se.ifmo.repository.UserRepository;
import se.ifmo.security.exception.AuthException;
import se.ifmo.security.jwt.JwtService;

@Stateless
public class AuthService {

    @Inject
    private UserRepository userRepository;

    @Inject
    private TokenRepository tokenRepository;

    @Inject
    private JwtService jwtService;


    public UserResponse authenticate(UserRequest request) throws AuthException {
        if (request == null || request.username == null || request.password == null) {
            throw new AuthException("Credentials cannot be empty");
        }

        UserEntity user = userRepository.findByUserName(request.username);

        if (user == null || !BCrypt.checkpw(request.password, user.getHashPassword())) {
            throw new AuthException("Invalid credentials");
        }

        String accessToken = jwtService.generateAccessToken(user);
        String refreshToken = jwtService.generateRefreshToken(user);

        revokeAllUserTokens(user);
        saveRefreshToken(user, refreshToken);

        return UserResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }

    public UserResponse refreshToken(String requestRefreshToken) throws AuthException {
        if (requestRefreshToken == null) {
            throw new AuthException("Refresh token is required");
        }
        RefreshTokenEntity storedToken = tokenRepository.findByToken(requestRefreshToken)
                .orElseThrow(() -> new AuthException("Token not found in database"));

        if (storedToken.isRevoked() || storedToken.isExpired()) {
            throw new AuthException("Token is expired or revoked");
        }
        UserEntity user = storedToken.getUser();
        if (user == null) {
            throw new AuthException("User not found");
        }
        storedToken.setRevoked(true);
        storedToken.setExpired(true);
        tokenRepository.save(storedToken);
        String newAccessToken = jwtService.generateAccessToken(user);
        String newRefreshToken = jwtService.generateRefreshToken(user);
        saveRefreshToken(user, newRefreshToken);
        return UserResponse.builder()
                .accessToken(newAccessToken)
                .refreshToken(newRefreshToken)
                .build();
    }

    public void revokeAllUserTokens(UserEntity user) {
        try {
            var validUserTokens = tokenRepository.findAllValidTokenByUser(user.getUid());
            if (!validUserTokens.isEmpty()) {
                validUserTokens.forEach(t -> {
                    t.setExpired(true);
                    t.setRevoked(true);
                });
                tokenRepository.saveAll(validUserTokens);
            }
        } catch (Exception e) {
            System.err.println("Failed to revoke tokens: " + e.getMessage());
        }
    }

    private void saveRefreshToken(UserEntity user, String token) {
        RefreshTokenEntity tokenEntity = RefreshTokenEntity.builder()
                .user(user)
                .token(token)
                .expired(false)
                .revoked(false)
                .build();
        tokenRepository.save(tokenEntity);
    }
}