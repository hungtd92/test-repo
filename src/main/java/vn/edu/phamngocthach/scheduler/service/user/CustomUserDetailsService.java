package vn.edu.phamngocthach.scheduler.service.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.*;
import org.springframework.stereotype.Service;
import vn.edu.phamngocthach.scheduler.entity.AppUser;
import vn.edu.phamngocthach.scheduler.repository.UserRepository;

@Service
@RequiredArgsConstructor
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    // used by framework when authenticating by username (not used in Jwt flow)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        AppUser u = userRepository.findByEmail(username).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return toUserDetails(u);
    }

    // helper for JwtAuthFilter (load by id)
    public UserDetails loadUserById(Long userId) {
        AppUser u = userRepository.findById(userId).orElseThrow(() -> new UsernameNotFoundException("User not found"));
        return toUserDetails(u);
    }

    private UserDetails toUserDetails(AppUser u) {
        return User.withUsername(u.getEmail())
                .password(u.getPasswordHash())
                .authorities(u.getRole().name())
                .accountExpired(false)
                .accountLocked(u.getLockedUntil()!=null && u.getLockedUntil().isAfter(java.time.Instant.now()))
                .credentialsExpired(false)
                .disabled(!u.isActive())
                .build();
    }
}

