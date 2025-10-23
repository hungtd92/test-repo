package vn.edu.phamngocthach.scheduler.service.auth;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import vn.edu.phamngocthach.scheduler.dto.RegisterRequest;
import vn.edu.phamngocthach.scheduler.entity.AppUser;
import vn.edu.phamngocthach.scheduler.entity.AuditLog;
import vn.edu.phamngocthach.scheduler.entity.RefreshToken;
import vn.edu.phamngocthach.scheduler.repository.AuditLogRepository;
import vn.edu.phamngocthach.scheduler.repository.RefreshTokenRepository;
import vn.edu.phamngocthach.scheduler.repository.UserRepository;
import vn.edu.phamngocthach.scheduler.util.JwtUtil;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Base64;
import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final AuditLogRepository auditLogRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    private final SecureRandom secureRandom = new SecureRandom();
    private static final int REFRESH_BYTES = 48; // 48 bytes -> 64+ chars base64url

    // Login => verify, create access token + create refresh token (store hash), return access + rawRT for cookie
    @Transactional
    public LoginResult login(String email, String password, String userAgent, String ip) {
        AppUser user = userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Invalid credentials"));

        // lockout check
        if (user.getLockedUntil() != null && user.getLockedUntil().isAfter(Instant.now())) {
            throw new RuntimeException("Account temporarily locked");
        }

        if (!passwordEncoder.matches(password, user.getPasswordHash())) {
            // increment failed logins
            int failed = (user.getFailedLogins() == null) ? 1 : user.getFailedLogins() + 1;
            user.setFailedLogins(failed);
            if (failed >= 5) {
                user.setLockedUntil(Instant.now().plus(15, ChronoUnit.MINUTES));
            }
            userRepository.save(user);
            throw new RuntimeException("Invalid credentials");
        }

        // reset failed
        user.setFailedLogins(0);
        user.setLockedUntil(null);
        userRepository.save(user);

        // generate access token
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), List.of(user.getRole().name()));

        // generate raw refresh token (random) and store hash in DB
        String rawRefresh = generateRawToken();
        String hashed = passwordEncoder.encode(rawRefresh);
        RefreshToken rt = new RefreshToken();
        rt.setUser(user);
        rt.setTokenHash(hashed);
        rt.setUserAgent(userAgent);
        rt.setIp(ip);
        rt.setCreatedAt(Instant.now());
        rt.setExpiresAt(Instant.now().plus(14, ChronoUnit.DAYS));
        refreshTokenRepository.save(rt);

        // audit
        auditAction(user.getId(), "LOGIN", "AppUser", user.getId(), "{\"ip\":\"" + ip + "\"}");

        return new LoginResult(accessToken, rawRefresh, user.getId(), user.getRole().name());
    }

    // Refresh => verify rawRT by comparing with hashed tokens (active), rotate
    @Transactional
    public RefreshResult refresh(String rawRefresh, String userAgent, String ip) {
        if (rawRefresh == null || rawRefresh.isBlank()) throw new RuntimeException("Missing refresh token");

        Instant now = Instant.now();
        List<RefreshToken> active = refreshTokenRepository.findAllActive(now);

        Optional<RefreshToken> match = active.stream()
                .filter(rt -> passwordEncoder.matches(rawRefresh, rt.getTokenHash()))
                .findFirst();

        if (match.isEmpty()) throw new RuntimeException("Invalid refresh token");

        RefreshToken old = match.get();
        // revoke old
        old.setRevokedAt(Instant.now());
        refreshTokenRepository.save(old);

        AppUser user = old.getUser();

        // create new RT record
        String newRaw = generateRawToken();
        String newHash = passwordEncoder.encode(newRaw);
        RefreshToken newRt = new RefreshToken();
        newRt.setUser(user);
        newRt.setTokenHash(newHash);
        newRt.setUserAgent(userAgent);
        newRt.setIp(ip);
        newRt.setCreatedAt(Instant.now());
        newRt.setExpiresAt(Instant.now().plus(14, ChronoUnit.DAYS));
        refreshTokenRepository.save(newRt);

        // create new access
        String accessToken = jwtUtil.generateAccessToken(user.getId(), user.getEmail(), List.of(user.getRole().name()));

        auditAction(user.getId(), "REFRESH", "RefreshToken", newRt.getId(), null);

        return new RefreshResult(accessToken, newRaw);
    }

    // Logout => revoke any matching token(s) (search active tokens and match raw)
    @Transactional
    public void logout(String rawRefresh) {
        if (rawRefresh == null || rawRefresh.isBlank()) return;
        Instant now = Instant.now();
        List<RefreshToken> active = refreshTokenRepository.findAllActive(now);
        for (RefreshToken rt : active) {
            if (passwordEncoder.matches(rawRefresh, rt.getTokenHash())) {
                rt.setRevokedAt(Instant.now());
                refreshTokenRepository.save(rt);
                auditAction(rt.getUser().getId(), "LOGOUT", "RefreshToken", rt.getId(), null);
            }
        }
    }

    private String generateRawToken() {
        byte[] b = new byte[REFRESH_BYTES];
        secureRandom.nextBytes(b);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(b);
    }

    private void auditAction(Long userId, String action, String entity, Long entityId, String payload) {
        try {
            // lightweight audit insertion - if you have AuditLog entity & repo
            var log = new AuditLog();
            log.setUserId(userId);
            log.setAction(action);
            log.setEntity(entity);
            log.setEntityId(entityId);
            log.setPayload(payload);
            log.setTs(Instant.now());
            auditLogRepository.save(log);
        } catch (Exception ex) {
            // do not block main flow if audit fails; log it
            ex.printStackTrace();
        }
    }

    // Return types for internal use
    public static record LoginResult(String accessToken, String rawRefresh, Long userId, String role) {}
    public static record RefreshResult(String accessToken, String rawRefresh) {}

    @Transactional
    public AppUser register(RegisterRequest req) {
        String email = req.getEmail().trim().toLowerCase();
        if (userRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already in use");
        }

        AppUser user = new AppUser();
        user.setEmail(email);
        user.setPasswordHash(passwordEncoder.encode(req.getPassword()));
        user.setFullName(req.getFullName());
        // map role string to enum; assume AppUser.Role exists
        if (req.getRole() != null && !req.getRole().isBlank()) {
            try {
                user.setRole(AppUser.Role.valueOf(req.getRole().trim()));
            } catch (IllegalArgumentException e) {
                throw new IllegalArgumentException("Invalid role");
            }
        } else {
            user.setRole(AppUser.Role.ROLE_INSTRUCTOR); // default if you want
        }
        user.setActive(true);
        user.setFailedLogins(0);
        user.setLockedUntil(null);

        AppUser saved = userRepository.save(user);
        // optionally write audit log here
        return saved;
    }
}

