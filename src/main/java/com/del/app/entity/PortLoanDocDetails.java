package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.PortLoanDocDetailsDTO;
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
@AllArgsConstructor
@NoArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class PortLoanDocDetails extends Auditable<String> {

    @Id
    @GeneratedValue(generator = "uuid2")
    @GenericGenerator(name = "uuid2", strategy = "uuid2")
    @Column(unique = true)
    String id;
    Long portfolioDetailsId;
    Long portJobDetailsId;
    String delLoanId;
    String lenderId;
    @Type(type = "json")
    @Column(columnDefinition = "TEXT")
    List<String> fileLinks;
    String portfolioName;

    public PortLoanDocDetailsDTO getPortLoanDocDetailsDTO(){
        return new PortLoanDocDetailsDTO(id,portfolioDetailsId,portJobDetailsId,delLoanId,
                lenderId,fileLinks,portfolioName);
    }
}
