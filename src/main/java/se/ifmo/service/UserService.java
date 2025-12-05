package se.ifmo.service;

import jakarta.ejb.Stateless;
import jakarta.inject.Inject;
import se.ifmo.entity.UserEntity;
import se.ifmo.repository.UserRepository;
import se.ifmo.security.password.PasswordHasher;

@Stateless
public class UserService {
    @Inject
    UserRepository userRepository;

    public boolean register(String username, String password) {
        UserEntity existing = userRepository.findByUserName(username);
        if (existing != null) {
            return false;
        }
        UserEntity newUser = UserEntity.builder().username(username).hashPassword(PasswordHasher.hashPassword(password)).build();
        userRepository.save(newUser);
        return true;
    }
}