package com.del.app.repository;

import com.del.app.entity.User;
import com.del.app.enums.UserStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User,Long> ,JpaSpecificationExecutor<User> {

    @Query("SELECT u FROM User u join UserRoles ur on ur.userId=u.id join Role r on r.id=ur.roleId AND u.email=:email AND r.role=:role " +
            "AND u.isActive=1")
    Optional<User> findByEmailAndRole(String email, String role);
    Optional<User> findByEmail(String email);

    List<User> findByIdIn(List<Long> id);
    List<User> findByFirstnameAndLastname(String firstname, String lastname);
    @Query("SELECT username from User where id = :id")
    String findUsernameById(@Param("id") Long id);
    @Query("SELECT u FROM User u join UserRoles ur on ur.userId=u.id join Role r on r.id=ur.roleId AND r.role=:role AND u.isActive=1")
    List<User> findAllByRole(String role);

    Optional<User> findByMobileNumber(Long number);
    Optional<User> findByUsername(String username);
    @Query("SELECT id from User u where u.username = :username")
    Long findIdByUsername(@Param("username") String username);
    @Query("SELECT u FROM User u join UserRoles ur on u.id=ur.userId where u.status='UNASSIGNED'  And u.isActive= :isActive AND ur.roleId= :roleId")
    List<User> findUnassignedUsersByRole(@Param("roleId") Long roleId,@Param("isActive") Boolean isActive);
    @Query("SELECT status from User u where u.id = :userId")
    UserStatus findUserStatusById(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("UPDATE User u SET u.location = :location, u.mobileNumber =:mobileNumber WHERE u.id = :userId")
    void updateMobileNumberAndLocation(@Param("userId") Long userId,@Param("mobileNumber") String mobileNumber, @Param("location") String location);
    User findDistinctByFirstname(String firstName);

    @Query("SELECT u.isActive FROM User u WHERE u.id = :userId")
    Boolean existByIsActiveById(@Param("userId") Long userId);
    @Query("SELECT COUNT(u) FROM User u WHERE u.isActive = :isActive")
    Long findCountByIsActive(Boolean isActive);
    @Query("SELECT COUNT(u) FROM User u WHERE u.status = :userStatus")
    Long findCountByUserStatus(UserStatus userStatus);

    @Query("SELECT u.username from User u join UserRoles ur ON u.id = ur.userId where ur.id =:id")
    String findUsernameByUserId(@Param("id") Long id);
    Boolean existsByEmail(String email);
}