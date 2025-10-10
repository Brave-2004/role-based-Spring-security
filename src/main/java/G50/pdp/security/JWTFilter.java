package G50.pdp.security;

import G50.pdp.entity.User;
import G50.pdp.server.AuthService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Base64;
import java.util.Objects;

@Component
public class JWTFilter extends OncePerRequestFilter {
    private final JWTService jwtService;
    private final AuthService authService;
    private  final PasswordEncoder passwordEncoder;

    public JWTFilter(JWTService jwtService, @Lazy AuthService authService, @Lazy PasswordEncoder passwordEncoder) {
        this.jwtService = jwtService;
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {

        String authorization = request.getHeader("Authorization");
        //check bearer auth
        checkBearerAuth(request);

        //check basic auth
        checkBasicAuth(request);


        //check param token
        checkParamToken(request);
        filterChain.doFilter(request, response);
    }

    private void checkParamToken(HttpServletRequest request) {
        String auth = request.getHeader("auth");
        if (Objects.isNull(auth))
            return;

        boolean bearerAuth = auth.startsWith("Bearer ");
        if (bearerAuth) {
            checkBearerAuth(request);
        }
        boolean basicAuth = auth.startsWith("Basic ");
        if (basicAuth) {
            checkBasicAuth(request);
        }
    }

    private void checkBasicAuth(HttpServletRequest request) {
        String authorizationHeader = request.getHeader("Authorization");

        String prefix = "Basic ";
        if (Objects.isNull(authorizationHeader) || !authorizationHeader.startsWith(prefix))
            return;

        String token = authorizationHeader.substring(prefix.length());
        String encoded = new String(Base64.getDecoder().decode(token));
        String[] split = encoded.split(":");
        if (split.length != 2)
            return;
        String username = split[0];
        String password = split[1];


        User user = authService.loadUserByUsername(username);

        String encryptedPassword = user.getPassword();

        boolean matches = passwordEncoder.matches(password, encryptedPassword);
        if (!matches)
            return;



        SecurityContext securityContext = SecurityContextHolder.getContext();
        securityContext.setAuthentication(new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities()));

    }




    private void checkBearerAuth(HttpServletRequest request) {
        String header = request.getHeader("Authorization");


        if (Objects.isNull(header) || !header.startsWith("Bearer "))
            return;


        String token = header.substring(7);
        try {
            String username = jwtService.parseToken(token);
            UserDetails userDetails = authService.loadUserByUsername(username);
            SecurityContext context = SecurityContextHolder.getContext();
            context.setAuthentication(
                    new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities())
            );

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
