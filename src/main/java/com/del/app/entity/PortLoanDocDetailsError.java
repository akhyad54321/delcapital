package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PortLoanDocDetailsErrorDTO;
import com.del.app.enums.UploadErrorType;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;
import org.hibernate.annotations.Type;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanDocDetailsError extends Auditable<String> {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2",strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long portfolioDetailsId;
    Long portJobDetailsId;
    @Column(columnDefinition = "TEXT")
    String delLoanId;
    @Column(columnDefinition = "TEXT")
    String lenderId;
    @Column(columnDefinition = "TEXT")
    String fileLink;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<ErrorReasons> errorReasons;
    String portfolioName;
    UploadErrorType uploadErrorType;

    public PortLoanDocDetailsErrorDTO getPortLoanDocDetailsErrorDTO(){
        return new PortLoanDocDetailsErrorDTO(id,portfolioDetailsId,portJobDetailsId,delLoanId,
                lenderId,fileLink,errorReasons,portfolioName,uploadErrorType);
    }
}
