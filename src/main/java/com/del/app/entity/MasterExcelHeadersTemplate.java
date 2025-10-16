package com.del.app.entity;

import com.del.app.audit.Auditable;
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
public class MasterExcelHeadersTemplate extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long excelColumnNumber;
    Long templateId;
    @Column(name = "header_name")
    String headerName;
    String keyName;
    Boolean isMandatory;

    public MasterExcelHeadersTemplate(Long templateId, String headerName, Boolean isMandatory) {
        this.templateId = templateId;
        this.headerName = headerName;
        this.isMandatory = isMandatory;
    }


}

