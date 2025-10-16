package com.del.app.repository;

import com.del.app.entity.AccessToken;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccessTokenRepository extends JpaRepository<AccessToken,Long> {
    @Query("SELECT at FROM AccessToken at where at.token = :token And at.isValid = :isValid")
    Optional<AccessToken> findByTokenAndIsValid(@Param("token") String token, @Param("isValid") Boolean isValid);

    List<AccessToken> findByUserIdAndIsValidTrue(Long userId);
}