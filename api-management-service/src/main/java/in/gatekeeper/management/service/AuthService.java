package in.gatekeeper.management.service;

import in.gatekeeper.management.dto.login.LoginRequest;
import in.gatekeeper.management.dto.login.LoginResponse;
import in.gatekeeper.management.entity.ManagementUser;
import in.gatekeeper.management.enums.OrganizationStatus;
import in.gatekeeper.management.exception.AuthenticationFailedException;
import in.gatekeeper.management.exception.AuthorizationFailedException;
import in.gatekeeper.management.repository.AuthRepository;
import in.gatekeeper.management.security.JwtService;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AuthRepository authRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Value("${security.jwt.expiration-seconds}")
    private long expirationSeconds;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest request) {
        ManagementUser user = authRepository.findByUsername(request.getUsername()).orElseThrow(
                () -> new AuthenticationFailedException("Invalid username/password"));
        if (!user.isEnabled() || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new AuthenticationFailedException("Invalid username/password");
        }

        if (user.getOrganization() != null && user.getOrganization().getStatus() != OrganizationStatus.ACTIVE) {
            throw new AuthorizationFailedException("The organization is not active");
        }
        String token = jwtService.generateToken(user);
        return new LoginResponse(token, "Bearer", expirationSeconds, user.getRole().getName(), user.getOrganization().getId());
    }
}
