package com.kjm.authgate.frm.repository;

import com.kjm.authgate.frm.entity.CloudUser;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CloudUserRepository extends JpaRepository<CloudUser, String> {
    boolean existsByUserId(String userId);
}
