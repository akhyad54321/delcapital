package com.del.app.repository;

import com.del.app.entity.RolePermission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RolePermissionRepository extends JpaRepository<RolePermission, Long> {
    List<RolePermission> findByRoleId(Long roleId);
    @Query("SELECT rp.editAccess FROM RolePermission rp WHERE rp.permissionId = :permissionId AND rp.roleId = :roleId")
    Boolean findEditAccessByPermissionIdAndRoleId(Long permissionId,Long roleId);
}
