package vn.edu.phamngocthach.scheduler.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import vn.edu.phamngocthach.scheduler.entity.AppUser;

import java.util.Optional;

public interface UserRepository extends JpaRepository<AppUser, Long> {
    Optional<AppUser> findByEmail(String email);
    boolean existsByEmail(String email);
}
