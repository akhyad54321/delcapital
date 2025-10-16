package com.del.app.repository;

import com.del.app.entity.UserProfileRequest;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserProfileRequestRepository extends JpaRepository<UserProfileRequest,Long> {
    Optional<UserProfileRequest> findByUserId(Long userId);
    Optional<UserProfileRequest> findByDelRequestNumber(String delRequestNumber);

    @Query("SELECT upr.userId FROM UserProfileRequest upr WHERE upr.delRequestNumber =:delRequestNumber")
    Long findUserIdByDelRequestNumber(@Param("delRequestNumber") String delRequestNumber);
}
