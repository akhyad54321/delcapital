package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.UserProfileRequestDTO;
import com.del.app.enums.ApprovalStatus;
import com.del.app.response.UserProfileRequestResponse;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.io.Serializable;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class UserProfileRequest extends Auditable<String> implements Serializable {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    Long mobileNumber;
    String location;
    String delRequestNumber;
    String reason;
}