package com.del.app.repository;

import com.del.app.entity.Permission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PermissionRepository extends JpaRepository<Permission,Long> {

    @Query("SELECT p FROM Permission p join UserPermissions up on up.permissionId=p.id join User u on u.id=up.userId and u.id=:userId")
    List<Permission> findAllByUserId(Long userId);

    @Query("SELECT p.permission FROM Permission p WHERE p.id =:id")
    String findPermissionById(@Param("id") Long id);
}
