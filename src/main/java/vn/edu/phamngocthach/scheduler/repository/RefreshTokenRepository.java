package vn.edu.phamngocthach.scheduler.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import vn.edu.phamngocthach.scheduler.entity.AppUser;
import vn.edu.phamngocthach.scheduler.entity.RefreshToken;

import java.time.Instant;
import java.util.List;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, Long> {
    List<RefreshToken> findByUserAndRevokedAtIsNullAndExpiresAtAfter(AppUser user, Instant now);

    @Query("select r from RefreshToken r where r.revokedAt is null and r.expiresAt > :now")
    List<RefreshToken> findAllActive(Instant now);

    @Query("select r from RefreshToken r where r.user.id = :userId and r.revokedAt is null and r.expiresAt > :now")
    List<RefreshToken> findActiveByUser(Long userId, Instant now);
}
