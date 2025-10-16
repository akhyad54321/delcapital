package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.MasterDTO;
import com.del.app.dto.RoleDTO;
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
public class Role extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String role;

    public RoleDTO getRoleDTO() {
        return new RoleDTO(id, role);
    }

    public MasterDTO getMasterDTO(){
        return new MasterDTO(id,role);
    }
}