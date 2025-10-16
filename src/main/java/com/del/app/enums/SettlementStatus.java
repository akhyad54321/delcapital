package com.del.app.enums;

public enum SettlementStatus {
    OPEN,  /** if task request is Approved and closed */
    PENDING, /** by default at time of request creation */
    CLOSED, /** when dpd become 0 means all installment get paid */
    REJECTED /** if task request get rejected */
}
