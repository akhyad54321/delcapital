package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.MasterDTO;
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
public class MasterExcelTemplate extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    String templateName;
    String fileName;
    public MasterDTO getMasterDTO(){
        return new MasterDTO(id,templateName);
    }
}
