package com.del.app.dto;

import com.del.app.audit.Auditable;
import com.del.app.dto.AttachmentDTO;
import com.del.app.dto.PaymentHistoryDTO;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;
import org.hibernate.annotations.GenericGenerator;

import javax.persistence.Column;
import javax.persistence.Entity;
import javax.persistence.GeneratedValue;
import javax.persistence.Id;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class PaymentAccountStatementLoanDTO {
    String id;
    String delLoanId;
    BigDecimal amount;
    String paymentAccountStatementManualId;
}
