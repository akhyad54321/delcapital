package com.del.app.entity;

import com.del.app.audit.Auditable;
import com.del.app.dto.CustomizedSettlementDTO;
import com.del.app.utils.CommonUtils;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
@Entity
public class CustomizedSettlement extends Auditable<String> {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    Long id;
    Long loanSettlementId;

    BigDecimal firstAgreedAmount;
    Date firstPromisedDate;
    BigDecimal secondAgreedAmount;
    Date secondPromisedDate;
    BigDecimal thirdAgreedAmount;
    Date thirdPromisedDate;
    BigDecimal fourthAgreedAmount;
    Date fourthPromisedDate;
    BigDecimal fifthAgreedAmount;
    Date fifthPromisedDate;
    BigDecimal sixthAgreedAmount;
    Date sixthPromisedDate;

    public List<CustomizedSettlementDTO> getCustomizedSettlementDTO() {

        List<CustomizedSettlementDTO> customizedSettlementDTOList = new ArrayList<>();

        if (firstAgreedAmount != null && firstPromisedDate != null)
            customizedSettlementDTOList.add(new CustomizedSettlementDTO(firstAgreedAmount, CommonUtils.getLocalDate(firstPromisedDate)));
        if (secondAgreedAmount != null && secondPromisedDate != null)
            customizedSettlementDTOList.add(new CustomizedSettlementDTO(secondAgreedAmount, CommonUtils.getLocalDate(secondPromisedDate)));
        if (thirdAgreedAmount != null && thirdPromisedDate != null)
            customizedSettlementDTOList.add(new CustomizedSettlementDTO(thirdAgreedAmount, CommonUtils.getLocalDate(thirdPromisedDate)));
        if (fourthAgreedAmount != null && fourthPromisedDate != null)
            customizedSettlementDTOList.add(new CustomizedSettlementDTO(fourthAgreedAmount, CommonUtils.getLocalDate(fourthPromisedDate)));
        if (fifthAgreedAmount != null && fifthPromisedDate != null)
            customizedSettlementDTOList.add(new CustomizedSettlementDTO(fifthAgreedAmount, CommonUtils.getLocalDate(fifthPromisedDate)));
        if (sixthAgreedAmount != null && sixthPromisedDate != null)
            customizedSettlementDTOList.add(new CustomizedSettlementDTO(sixthAgreedAmount, CommonUtils.getLocalDate(sixthPromisedDate)));
        return customizedSettlementDTOList;
    }

}
