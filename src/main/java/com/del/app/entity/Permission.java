package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.MasterDTO;
import com.del.app.dto.PermissionDTO;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;


import javax.persistence.*;


@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class Permission extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String permission;
    @Column(columnDefinition = "TEXT")
    String routerLinkUrl;
    String iconUrl;
    Long sequenceNumber;
    public PermissionDTO getPermissionDTO() {
        return new PermissionDTO(id, permission,routerLinkUrl,iconUrl, sequenceNumber);
    }

    public MasterDTO getMasterDTO(){
        return new MasterDTO(id,permission);
    }
}
