package G50.pdp.server;

import G50.pdp.dto.LoginDTO;
import G50.pdp.entity.User;
import G50.pdp.security.JWTService;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService implements UserDetailsService {
    private final DataSource dataSource;
    private final PasswordEncoder passwordEncoder;
    private final JWTService jwtService;

    @Override
    public User loadUserByUsername(String username) {
        EntityManager entityManager = dataSource.getEntityManager();
        User user = entityManager.createQuery("from users where username=:username", User.class)
                .setParameter("username", username)
                .getSingleResult();
        return user;
    }

    public static void main(String[] args) {
        PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
        System.out.println(passwordEncoder.encode("123"));
    }

    public User currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication.getPrincipal() instanceof User) {
           return (User) authentication.getPrincipal();
        }
        throw new UsernameNotFoundException("User not found");
    }

    public String login(LoginDTO loginDTO) {
        User user = loadUserByUsername(loginDTO.getUsername());
        String encodedPassword = user.getPassword();

        boolean matches = passwordEncoder.matches(loginDTO.getPassword(), encodedPassword);

        if (!matches)
            throw new RuntimeException("Incorrect password");

        return jwtService.generateToken(user.getUsername());
    }
}
