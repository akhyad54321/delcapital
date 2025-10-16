package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.AttachmentDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class Attachment extends Auditable<String> {
    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    @Column(columnDefinition = "TEXT")
    String filePath;
    String filename;


    public Attachment(String filePath, String filename) {
        this.filePath = filePath;
        this.filename = filename;
    }
    public AttachmentDTO getDocumentDTO(String id, String filename){
       return new AttachmentDTO(id,filename,Boolean.FALSE);
    }
}
