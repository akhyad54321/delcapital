package com.del.app.entity;

import com.del.app.dto.AttachmentDTO;
import com.del.app.dto.LoanAttachmentDTO;
import com.del.app.dto.AttachmentDTO;
import com.del.app.enums.LoanAttachmentType;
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
public class LoanAttachment {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    @Column(columnDefinition = "TEXT")
    String filePath;
    String filename;
    Long portLoanDetailsId;
    @Enumerated(EnumType.STRING)
    LoanAttachmentType loanAttachmentType;
    public LoanAttachment(String filePath, String fileName, Long portLoanDetailsId, LoanAttachmentType loanAttachmentType) {
        this.filePath = filePath;
        this.filename = fileName;
        this.portLoanDetailsId = portLoanDetailsId;
        this.loanAttachmentType = loanAttachmentType;
    }

    public AttachmentDTO getAttachmentDTO() {
        return new AttachmentDTO(id, filename, Boolean.TRUE);
    }

}
