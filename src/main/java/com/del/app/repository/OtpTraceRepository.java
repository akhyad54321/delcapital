package com.del.app.repository;

import com.del.app.entity.OtpTrace;
import com.del.app.enums.NotificationType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface OtpTraceRepository extends JpaRepository<OtpTrace, Long> {
    OtpTrace findByUuidAndOtpAndIsValidated(String uuid, Long otp, Boolean isValidated);

    Optional<OtpTrace> findFirstByUserIdOrderByIdDesc(Long userId);

    Optional<OtpTrace> findFirstByUserIdAndTypeOrderByIdDesc(Long userId, NotificationType notificationType);

    List<OtpTrace> findByUserIdAndRoleIdAndTypeAndCreationDateGreaterThanEqualOrderByIdDesc(Long userId, Long roleId, NotificationType type, Timestamp timestamp);

    Optional<OtpTrace> findByUserIdAndRoleIdAndTypeAndCreationDateGreaterThanEqual(Long userId, Long roleId, NotificationType type, Timestamp lastMinute);

    Optional<OtpTrace> findByUuid(String uuid);

    Optional<OtpTrace> findUserIdByUuid(String emailUuid);

    OtpTrace findByUuidAndIsValidated(String uuid, Boolean isValidated);

}
