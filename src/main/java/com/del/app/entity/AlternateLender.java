package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.AlternateLenderDTO;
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
public class AlternateLender extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(length = 255)
    String alternateName;
    String lenderCode;
    Boolean isDeleted = Boolean.FALSE;

    public AlternateLender(String alternateName, String lenderCode) {
        this.alternateName = alternateName;
        this.lenderCode = lenderCode;
    }

    public AlternateLenderDTO getAlternateLenderDTO() {
        return new AlternateLenderDTO(id, alternateName, isDeleted);
    }
}
