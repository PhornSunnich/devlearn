package nichy.devlearn.security;

import lombok.RequiredArgsConstructor;
import nichy.devlearn.repository.UserRepository; // កែតាម repository ពិតរបស់អ្នក
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    @Override
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        var appUser = userRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("User not found: " + email));

        String rawRole = appUser.getRole().trim().toUpperCase();
        String roleWithPrefix = rawRole.startsWith("ROLE_") ? rawRole : "ROLE_" + rawRole;

        return new User(
                appUser.getEmail(),
                appUser.getPassword(),
                appUser.isEnabled(),
                true,
                true,
                true,
                List.of(new SimpleGrantedAuthority(roleWithPrefix))
        );
    }
}