package com.kjm.authgate.auth.repository;

import com.kjm.authgate.auth.entity.CloudUser;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AuthCloudUserRepository extends JpaRepository<CloudUser, String> {
    boolean existsByUserId(String userId);
    Optional<CloudUser> findByUserId(String userId);
}
