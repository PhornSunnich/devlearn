package nichy.devlearn;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

public class HashGen {

    public static void main(String[] args) {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        String rawPassword = "Student@1234";
        String hash = encoder.encode(rawPassword);

        System.out.println("Raw password : " + rawPassword);
        System.out.println("BCrypt hash  : " + hash);
    }
}