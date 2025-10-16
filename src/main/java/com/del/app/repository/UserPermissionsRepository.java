package com.del.app.repository;

import com.del.app.entity.UserPermissions;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Repository
public interface UserPermissionsRepository extends JpaRepository<UserPermissions, Long> {
    boolean existsByUserIdAndPermissionId(Long userId, Long permissionId);
    List<UserPermissions> findAllByUserId(Long userId);
    @Modifying
    @Transactional
    void deleteByUserId(Long userId);
}
