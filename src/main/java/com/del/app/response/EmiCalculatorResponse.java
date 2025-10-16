package com.del.app.response;

import com.del.app.enums.ModeOfPayment;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

import java.math.BigDecimal;
import java.util.List;

@AllArgsConstructor
@NoArgsConstructor
@Data
@FieldDefaults(level = AccessLevel.PRIVATE)
public class EmiCalculatorResponse {

  LumpsumCalculatorResponse lumpsumCalculatorResponse;
  List<CustomizedCalculatorResponse> customizedCalculatorResponseList;
  List<InstallmentCalculatorResponse> installmentCalculatorResponseList;
  BigDecimal totalPrincipalAmount;
  BigDecimal totalInterestedCollected;
  ModeOfPayment modeOfPayment;

  public EmiCalculatorResponse(LumpsumCalculatorResponse lumpsumCalculatorResponse) {
    this.lumpsumCalculatorResponse = lumpsumCalculatorResponse;
  }

  public EmiCalculatorResponse(BigDecimal totalPrincipalAmount, BigDecimal totalInterestedCollected) {
    this.totalPrincipalAmount = totalPrincipalAmount;
    this.totalInterestedCollected = totalInterestedCollected;
  }

  public EmiCalculatorResponse(LumpsumCalculatorResponse lumpsumCalculatorResponse,ModeOfPayment modeOfPayment) {
    this.lumpsumCalculatorResponse = lumpsumCalculatorResponse;
    this.modeOfPayment = modeOfPayment;
  }
}
