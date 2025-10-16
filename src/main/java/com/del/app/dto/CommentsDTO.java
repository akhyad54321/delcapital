package com.del.app.dto;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class CommentsDTO {
    Long id;
    String comment;
    List<AttachmentDTO> attachmentDTOList;
    String createdBy;
    Date creationDate;

    public CommentsDTO(Long id, String comment) {
        this.id = id;
        this.comment = comment;
    }

    public CommentsDTO(Long id, String comment, List<AttachmentDTO> attachmentDTOList) {
        this.id = id;
        this.comment = comment;
        this.attachmentDTOList = attachmentDTOList;
    }

    public CommentsDTO(Long id, String comment, String createdBy, Date creationDate) {
        this.id = id;
        this.comment = comment;
        this.createdBy = createdBy;
        this.creationDate = creationDate;
    }
}
