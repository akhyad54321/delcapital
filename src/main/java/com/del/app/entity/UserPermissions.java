package com.del.app.entity;

import com.del.app.audit.Auditable;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.GenerationType;
import javax.persistence.Id;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class UserPermissions extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    Long permissionId;
    Boolean editAccess = Boolean.FALSE;

    public UserPermissions(Long userId, Long permissionId, Boolean editAccess) {
        this.userId = userId;
        this.permissionId = permissionId;
        this.editAccess = editAccess;
    }
}
