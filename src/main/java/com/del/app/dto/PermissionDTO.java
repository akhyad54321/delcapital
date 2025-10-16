package com.del.app.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.Lob;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PermissionDTO {
    Long id;
    String permission;
    Boolean editAccess;
    @Lob
    String routerLinkUrl;
    String iconUrl;
    Long sequenceNumber;

    public PermissionDTO(Long id, String permission,String routerLinkUrl,String iconUrl, Long sequenceNumber) {
        this.id = id;
        this.permission = permission;
        this.routerLinkUrl = routerLinkUrl;
        this.iconUrl = iconUrl;
        this.sequenceNumber = sequenceNumber;
    }
}
