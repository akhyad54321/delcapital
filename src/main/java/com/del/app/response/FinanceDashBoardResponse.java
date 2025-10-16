package com.del.app.response;

import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.FieldDefaults;

@Data
@NoArgsConstructor
@AllArgsConstructor
@FieldDefaults(level = AccessLevel.PRIVATE)
public class FinanceDashBoardResponse {

   Long pendingSuspenseEntries;
   Long resolvedThroughOperationTeam;
   Long resolvedThroughFinanceTeam;

   Long bankStatementAllRecordsUploaded;
   Long bankStatementSuccessfulRecords;
   Long bankStatementErrorRecords;
   Long bankStatementDuplicateRecords;
   Long bankStatementTemplateId;

   Long paymentGatewayAllRecordsUploaded;
   Long paymentGatewaySuccessfulRecords;
   Long paymentGatewayErrorRecords;
   Long paymentGatewayDuplicateRecords;
   Long paymentGatewayTemplateId;

   Long originalLenderAllRecordsUploaded;
   Long originalLenderSuccessfulRecords;
   Long originalLenderErrorRecords;
   Long originalLenderDuplicateRecords;
   Long originalLenderTemplateId;

}
