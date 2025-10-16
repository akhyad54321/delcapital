package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.AttachmentDTO;
import com.del.app.dto.CommentsDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.Cascade;

import javax.persistence.*;
import java.util.List;
import java.util.stream.Collectors;

import static org.hibernate.annotations.CascadeType.ALL;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class Comments extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    @Column(length = 1000)
    String comment;
    @OneToMany
    @Cascade(ALL)
    List<LoanAttachment> loanAttachments;
    @OneToMany
    @Cascade(ALL)
    List<Attachment> attachments;

    public Comments(String comment) {
        this.comment = comment;
    }
    public Comments(String comment, List<LoanAttachment> loanAttachments) {
        this.comment = comment;
        this.loanAttachments = loanAttachments;
    }
    public Comments(List<Attachment> attachments,String comment) {
        this.comment = comment;
        this.attachments = attachments;
    }
    public CommentsDTO getLoanCommentsDTO(){
        return new CommentsDTO(id,comment, loanAttachments.stream().map(attachment -> new AttachmentDTO(attachment.getId(),attachment.getFilename(),Boolean.TRUE)).collect(Collectors.toList()));
    }
    public CommentsDTO getCommentsDTO(){
        return new CommentsDTO(id,comment, attachments.stream().map(attachment -> new AttachmentDTO(attachment.getId(),attachment.getFilename(),Boolean.FALSE)).collect(Collectors.toList()));
    }
}
