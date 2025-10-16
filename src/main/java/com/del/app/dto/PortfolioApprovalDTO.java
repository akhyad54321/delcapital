package com.del.app.dto;

import com.del.app.enums.ApprovalStatus;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import javax.persistence.EnumType;
import javax.persistence.Enumerated;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PortfolioApprovalDTO {
    Long id;
    Long portfolioDetailsId;
    @Enumerated(EnumType.STRING)
    ApprovalStatus status;
}
