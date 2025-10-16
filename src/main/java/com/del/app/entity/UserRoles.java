package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.UserRolesDTO;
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
public class UserRoles extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long userId;
    Long roleId;
    Long parentUserId;

    public UserRoles(Long userId, Long roleId, Long parentUserId) {
        this.userId = userId;
        this.roleId = roleId;
        this.parentUserId = parentUserId;
    }

    public UserRolesDTO getUserRolesDTO() {
        return new UserRolesDTO(id, userId, roleId, parentUserId);
    }
}
