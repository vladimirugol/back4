package se.ifmo.validation;

import se.ifmo.dto.UserRequest;

import java.util.ArrayList;
import java.util.List;

public class UserValidation {
    public static List<String> validate(UserRequest user) {
        List<String> errors = new ArrayList<>();
        if (user.getUsername() == null || user.getUsername().trim().isEmpty()) {
            errors.add("Username cannot be empty");
        }
        if (user.getPassword() == null || user.getPassword().length() < 3) {
            errors.add("Password must be at least 3 characters long");
        }
        return errors;
    }
}
