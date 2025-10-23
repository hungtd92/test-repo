package vn.edu.phamngocthach.scheduler.controller.auth;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import vn.edu.phamngocthach.scheduler.dto.LoginRequest;
import vn.edu.phamngocthach.scheduler.dto.LoginResponse;
import vn.edu.phamngocthach.scheduler.dto.RefreshResponse;
import vn.edu.phamngocthach.scheduler.dto.RegisterRequest;
import vn.edu.phamngocthach.scheduler.entity.AppUser;
import vn.edu.phamngocthach.scheduler.service.auth.AuthService;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    private static final String REFRESH_COOKIE_NAME = "rt";
    private static final String REFRESH_PATH = "/api/auth";

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest req) {
        // Basic validation (email/password non-null) can be added
        AppUser created = authService.register(req);
        // Do not return passwordHash
        return ResponseEntity.ok(Map.of(
                "id", created.getId(),
                "email", created.getEmail(),
                "fullName", created.getFullName(),
                "role", created.getRole()
        ));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@RequestBody LoginRequest request,
                                               HttpServletRequest httpRequest,
                                               HttpServletResponse httpResponse) {
        var result = authService.login(request.email(), request.password(),
                httpRequest.getHeader("User-Agent"), httpRequest.getRemoteAddr());

        // set refresh cookie (HttpOnly)
        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, result.rawRefresh())
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path(REFRESH_PATH)
                .maxAge(14 * 24 * 60 * 60) // 14 days
                .build();

        httpResponse.setHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        var resp = new LoginResponse(result.accessToken(), result.userId(), result.role());
        return ResponseEntity.ok(resp);
    }

    @PostMapping("/refresh")
    public ResponseEntity<RefreshResponse> refresh(@CookieValue(name = REFRESH_COOKIE_NAME, required = false) String rt,
                                                   HttpServletRequest request,
                                                   HttpServletResponse response) {
        var result = authService.refresh(rt, request.getHeader("User-Agent"), request.getRemoteAddr());

        ResponseCookie cookie = ResponseCookie.from(REFRESH_COOKIE_NAME, result.rawRefresh())
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path(REFRESH_PATH)
                .maxAge(14 * 24 * 60 * 60)
                .build();
        response.setHeader(HttpHeaders.SET_COOKIE, cookie.toString());

        return ResponseEntity.ok(new RefreshResponse(result.accessToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(@CookieValue(name = REFRESH_COOKIE_NAME, required = false) String rt,
                                    HttpServletResponse response) {
        if (rt != null) authService.logout(rt);

        ResponseCookie clear = ResponseCookie.from(REFRESH_COOKIE_NAME, "")
                .path(REFRESH_PATH)
                .maxAge(0)
                .build();
        response.setHeader(HttpHeaders.SET_COOKIE, clear.toString());
        return ResponseEntity.ok().body("{\"ok\":true}");
    }
}
