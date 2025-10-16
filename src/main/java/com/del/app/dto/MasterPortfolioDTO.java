package com.del.app.dto;

import com.del.app.utils.CommonUtils;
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
public class MasterPortfolioDTO {
    Long id;
    String portfolioName;
    String lenderCode; //AA
    String intermediaryCode; //BB
    String portfolioNumber; //CC
    Date cutOffDate;
    Date executionDate;
    Boolean isActive;
    String createdBy;
    Date creationDate;
    String lastModifiedBy;
    Date lastModifiedDate;
    List<AlternateLenderDTO> alternateLenderDTOList;
    String portIntermediaryNo;

    public MasterPortfolioDTO(Long id, String portfolioName, String lenderCode, String intermediaryCode, String portfolioNumber, Date cutOffDate, Date executionDate,
                              Boolean isActive, String createdBy, Date creationDate, String lastModifiedBy, Date lastModifiedDate, String portIntermediaryNo) {
        this.id = id;
        this.portfolioName = portfolioName;
        this.lenderCode = lenderCode;
        this.intermediaryCode = intermediaryCode;
        this.portfolioNumber = portfolioNumber;
        this.cutOffDate = cutOffDate;
        this.executionDate = executionDate;
        this.isActive = isActive;
        this.createdBy = createdBy;
        this.creationDate = creationDate;
        this.lastModifiedBy = lastModifiedBy;
        this.lastModifiedDate = lastModifiedDate;
        this.alternateLenderDTOList = CommonUtils.getAlternateLenderDTO(lenderCode);
        this.portIntermediaryNo = portIntermediaryNo;
    }
}
