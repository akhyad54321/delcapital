package com.del.app.enums;

public enum RoleType {

    SuperAdmin(101), /** Everthing Accessable */

    /** Manage Upload Portfolio & Assigning the same to Ops Users */
    AgentData(102), /** Portfolio Upload & Upload Status Page */
    TeamLeadData(103), /** Same as AgentData + TaskRequest Page to Reject the Request */
    AdminData(104), /** Portfolio Upload Approval, Manage Portfolio & Mapping to Ops Users */

    /** Customer Loan Queries - NOC, Settlement, Direct Transfer(DT), Anything related to Loan Info, Manage Portfolio (Only which they are Assigned) */
    AgentOps(105), /** Create Req for Above Queries, DT – Share UTRNO, Amount, TransactionID, Payment Screenshot, etc. */
    TeamLeadOps(106), /** Same as AgentOps + TaskRequest Page to Reject the Request */
    AdminOps(107), /** Approve, Suspense Entries Reconciliation */

    AgentFinance(108), /** Payment Gateway, Original Lender File Upload, Manage Portfolio (All) */
    TeamLeadFinance(109), /** Same as AgentFinance + TaskRequest Page to Reject the Request */
    AdminFinance(110), /** Upload Bank Statement & Do Reconciliation & Mark Suspense Entries */

    AdminTech(111); /** Manage User & Mapping to Team & Reassigning / Removing Any Users except SuperAdmin */

    private int value;

    RoleType(int value) {
        this.value = value;
    }

    public int value() {
        return value;
    }
}
