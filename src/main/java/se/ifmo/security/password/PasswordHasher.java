package se.ifmo.security.password;

import org.mindrot.jbcrypt.BCrypt;

public class PasswordHasher {
    private static int workload = 12;

    public static String hashPassword(String password){
        return BCrypt.hashpw(password, BCrypt.gensalt(workload));
    }
}
