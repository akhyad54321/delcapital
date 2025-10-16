package com.del.app.repository;

import com.del.app.entity.UserRoles;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
public interface UserRolesRepository extends JpaRepository<UserRoles,Long> {
    Boolean existsByUserIdAndRoleIdIn(Long userId, List<Long> roleId);
    List<UserRoles> findByRoleIdIn(List<Long> roleId);
    UserRoles findByUserIdAndRoleId(Long userId, Long roleId);

    @Query("SELECT r from UserRoles r  where r.roleId = :roleId")
    List<UserRoles> findAllByRoleId(Long roleId);

    @Query("SELECT r.userId from UserRoles r  where r.roleId in :roleId")
    Set<Long> findUserIdByRoleIdIn(Set<Long> roleId);
    @Query("SELECT r from UserRoles r where r.parentUserId = :parentUserId")
    List<UserRoles> findAllByParentUserId(@Param("parentUserId") Long parentUserId);

    @Query("SELECT ur.userId FROM UserRoles ur WHERE ur.parentUserId = :parentUserId")
    List<Long> findAllChildUserIdByParentUserId(@Param("parentUserId") Long parentUserId);

    @Query("SELECT ur.userId FROM UserRoles ur WHERE ur.parentUserId IN(SELECT ur.userId FROM UserRoles ur WHERE ur.parentUserId = :parentUserId)")
    List<Long> findAllDescendantChildUserIdByParentUserId(@Param("parentUserId") Long parentUserId);

    @Query("SELECT ur.roleId FROM UserRoles ur WHERE ur.userId = :userId")
    Long findRoleIdByUserId(@Param("userId") Long userId);

    Optional<UserRoles> findByUserId(Long userId);
    @Query("SELECT ur.parentUserId FROM UserRoles ur WHERE ur.id = :id")
    Long findParentUserIdById(@Param("id") Long id);

    @Query("SELECT count(ur1)>0 FROM UserRoles ur1 WHERE ur1.parentUserId IN(SELECT ur2.userId FROM UserRoles ur2 WHERE ur2.parentUserId = :parentUserId) and ur1.userId = :userId")
    Boolean checkAgentUserExistsUnderAdminUser(@Param("parentUserId") Long parentUserId, @Param("userId") Long userId);

    @Query("SELECT count(ur)>0 FROM UserRoles ur WHERE ur.parentUserId = :parentUserId and ur.userId = :userId")
    Boolean checkTeamLeadUserExistsUnderAdminUser(@Param("parentUserId") Long parentUserId, @Param("userId") Long userId);

    @Query("SELECT ur.parentUserId FROM UserRoles ur WHERE ur.userId = :userId")
    Long findParentUserIdByUserId(Long userId);

    @Query("SELECT r FROM UserRoles r  WHERE r.roleId = :roleId")
    List<UserRoles> findAllUserIdByRoleId(Long roleId);

    @Query("SELECT ur.userId FROM UserRoles ur  WHERE ur.roleId = :roleId")
    List<Long> findUserIdByRoleId(Long roleId);

    @Query("SELECT ur FROM UserRoles ur WHERE ur.userId = ( SELECT ur.parentUserId FROM UserRoles ur WHERE ur.userId = :userId)")
    UserRoles getParentUserId(@Param("userId") Long userId);

    @Query("SELECT COUNT(ur) FROM UserRoles ur JOIN User u ON u.id = ur.userId WHERE ur.roleId = :roleId AND u.isActive = :isActive")
    Long findCountByRoleIdAndIsActive(@Param("roleId") Long roleId, @Param("isActive") Boolean isActive);
    @Query("SELECT ur.id FROM UserRoles ur WHERE ur.userId =:userId")
    Long findIdByUserId(@Param("userId") Long userId);
}
