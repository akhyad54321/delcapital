package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.enums.NotificationType;
import com.del.app.enums.OTPStatusType;
import com.del.app.response.SMSGatewayResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Type;

import javax.persistence.*;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class OtpTrace extends Auditable<String> {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    Long roleId;
    Long otp;
    @Enumerated(EnumType.STRING)
    NotificationType type;
    String uuid = UUID.randomUUID().toString();
    Boolean isValidated = Boolean.FALSE;

    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    SMSGatewayResponse SMSResponse;

    @Enumerated(EnumType.STRING)
    OTPStatusType otpStatusType;
    Integer otpAttempts;
    LocalDateTime blockedUntil;


    public OtpTrace(Long userId, Long otp, Long roleId, NotificationType type) {
        this.userId = userId;
        this.otp = otp;
        this.type = type;
        this.roleId = roleId;
    }

    public OtpTrace(Long userId, Long otp, Long roleId, NotificationType type, SMSGatewayResponse SMSResponse) {
        this.userId = userId;
        this.otp = otp;
        this.type = type;
        this.roleId = roleId;
        this.SMSResponse = SMSResponse;
    }

}
