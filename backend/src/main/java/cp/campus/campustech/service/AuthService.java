package cp.campus.campustech.service;

import cp.campus.campustech.dto.LoginRequest;
import cp.campus.campustech.dto.LoginResponse;
import cp.campus.campustech.model.User;
import cp.campus.campustech.repository.UserRepository;
import cp.campus.campustech.security.JwtService;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {
    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;
    private final JwtService jwtService;

    public AuthService(AuthenticationManager authenticationManager, UserRepository userRepository,
                       JwtService jwtService) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
        this.jwtService = jwtService;
    }

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        String email = UserService.normalizeEmail(request.email());
        // Throws BadCredentialsException (401) when the email or the password is wrong.
        authenticationManager.authenticate(UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));

        User user = userRepository.findByEmail(email)
                .orElseThrow(() -> new BadCredentialsException("Bad credentials"));
        return new LoginResponse(jwtService.generateToken(user), "Bearer", user.getEmail(), user.getName(), user.getRole());
    }
}
