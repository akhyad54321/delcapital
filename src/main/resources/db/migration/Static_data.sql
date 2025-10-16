

INSERT INTO public.role VALUES (101, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'SuperAdmin') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (102, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'AgentData') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (103, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'TeamLeadData') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (104, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'AdminData') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (105, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'AgentOps') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (106, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'TeamLeadOps') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (107, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'AdminOps') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (108, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'AgentFinance') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (109, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'TeamLeadFinance') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (110, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'AdminFinance') ON CONFLICT DO NOTHING;
INSERT INTO public.role VALUES (111, NULL, '2023-04-12 14:39:02', NULL, '2023-04-12 14:39:02', 'AdminTech') ON CONFLICT DO NOTHING;


ALTER SEQUENCE role_id_seq RESTART WITH 112;




INSERT INTO public.permission VALUES (201, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'manage-portolio.png
', 'Manage Portfolio', '/home/portfolio-management', 11) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (202, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'request-queue.png', 'Request & Queue', '/home/request-queue', 9) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (203, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'manage-user.png', 'Manage Users', '/home/user-management', 10) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (204, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'suspense-entries.png', 'Manage Payment', '/home/suspense', 7) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (205, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'upload-status.png', 'Upload Portfolio', '/home/portfolio-details', 2) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (206, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'upload-status.png', 'Upload Portfolio Status', '/home/portfolio-upload-status', 3) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (207, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'upload-status.png', 'Upload Payment', '/home/payment-upload', 4) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (208, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'upload-status.png', 'Upload Payment Status', '/home/payment-upload-status', 5) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (209, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'reports.png', 'Payment Reconciliation', '/home/daily-reconciliation-report', 8) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (210, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'dashboard.png', 'Dashboard', '/home/dashboard', 1) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (211, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'activity-tracker.png', 'Activity Tracker', '/home/activity-tracker', 12) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (212, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'direct-transfer.png', 'Direct Transfer', '/home/direct-transfer', 6) ON CONFLICT DO NOTHING;
INSERT INTO public.permission VALUES (214, NULL, '2023-04-26 16:52:39.643', NULL, '2023-04-26 16:52:39.643', 'task-manager.png', 'Task Manager', '/home/task-manager', 6) ON CONFLICT DO NOTHING;


ALTER SEQUENCE permission_id_seq RESTART WITH 215;



INSERT INTO public.master_excel_template (id, created_by, creation_date, last_modified_by, last_modified_date, file_name, template_name) VALUES (301, '1040', '2023-05-03 18:32:25', '1040', '2023-05-03 18:32:25', 'PortfolioTemplate.xlsx', 'Portfolio');
INSERT INTO public.master_excel_template (id, created_by, creation_date, last_modified_by, last_modified_date, file_name, template_name) VALUES (302, '1040', '2023-05-03 18:32:25', '1040', '2023-05-03 18:32:25', 'PaymentAccountStatementTemplate.xlsx', 'Account Statement (Daily)');
INSERT INTO public.master_excel_template (id, created_by, creation_date, last_modified_by, last_modified_date, file_name, template_name) VALUES (303, '1040', '2023-05-03 18:32:25', '1040', '2023-05-03 18:32:25', 'PaymentGatewayTemplate.xlsx', 'Payment Gateway');
INSERT INTO public.master_excel_template (id, created_by, creation_date, last_modified_by, last_modified_date, file_name, template_name) VALUES (304, '1040', '2023-05-03 18:32:25', '1040', '2023-05-03 18:32:25', 'OriginalLenderSettlementTemplate.xlsx', 'Original Lender Settlement');
INSERT INTO public.master_excel_template (id, created_by, creation_date, last_modified_by, last_modified_date, file_name, template_name) VALUES (305, '1040', '2023-05-03 18:32:25', '1040', '2023-05-03 18:32:25', 'DirectTransferTemplate.xlsx', 'Direct Transfer');
INSERT INTO public.master_excel_template (id,created_by, creation_date, last_modified_by, last_modified_date, file_name, template_name) VALUES (306,'1040', '2023-05-03 18:32:25', '1040', '2023-05-03 18:32:25', 'PortLoanDocDetails.xlsx', 'Port Loan Doc Details');

ALTER SEQUENCE master_excel_template_id_seq RESTART WITH 307;




INSERT INTO public.master_excel_headers_template VALUES (1, NULL, '2023-05-23 18:06:53', NULL, '2023-05-23 18:06:53', 0, 'DEL ID (Last 4 Digits)', true, 'delId', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (2, NULL, '2023-05-23 18:13:42', NULL, '2023-05-23 18:13:42', 1, 'Lender ID', true, 'lenderId', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (3, NULL, '2023-05-23 18:13:42', NULL, '2023-05-23 18:13:42', 4, 'Gender', true, 'gender', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (12, NULL, '2023-05-23 18:24:31', NULL, '2023-05-23 18:24:31', 11, 'Address as per KYC document', false, 'addressKycDocument', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (65, NULL, '2023-05-23 18:48:50', NULL, '2023-05-23 18:49:20', 0, 'Date', true, 'date', 302) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (66, NULL, '2023-05-23 18:52:02', NULL, '2023-05-23 18:52:02', 1, 'Narration', true, 'narration', 302) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (67, NULL, '2023-05-23 18:52:02', NULL, '2023-05-23 18:52:02', 2, 'Chq./Ref.No.', true, 'chequeOrReferenceNumber', 302) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (68, NULL, '2023-05-23 18:52:02', NULL, '2023-05-23 18:52:02', 3, 'Value Dt', true, 'valueDate', 302) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (69, NULL, '2023-05-23 18:52:02', NULL, '2023-05-23 18:52:02', 4, 'Deposit Amt.', true, 'depositAmount', 302) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (71, NULL, '2023-05-23 19:20:08', NULL, '2023-05-23 19:20:08', 0, 'PlatformBillID', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (72, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 1, 'BillerBillID', true, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (73, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 2, 'BillerID', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (74, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 3, 'BillerMCC', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (75, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 4, 'PlatformBillStatus', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (76, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 5, 'AmountTotal', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (77, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 6, 'CampaignID', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (78, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 7, 'TransactionNote', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (79, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 8, 'AmountPaid', true, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (80, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 9, 'PaymentInstrument', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (81, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 10, 'PaymentDate', true, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (82, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 11, 'PaymentReferenceID', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (83, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 12, 'PaymentReceipt', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (84, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 13, 'PaymentNetwork', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (85, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 14, 'PayerVpa', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (86, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 15, 'BpcTotal', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (87, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 16, 'BpcPercentage', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (88, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 17, 'BpcFlat', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (89, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 18, 'GstTotal', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (90, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 19, 'GstPercentage', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (91, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 20, 'GstFlat', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (92, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 21, 'SettlementDate', true, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (93, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 22, 'SettlementUtr', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (62, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 83, 'Electricity Bill', false, 'electricityBill', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (4, NULL, '2023-05-23 18:13:42', NULL, '2023-05-23 18:13:42', 28, 'Date of loan disbursal', true, 'dateOfLoanDisbursal', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (5, NULL, '2023-05-23 18:13:42', NULL, '2023-05-23 18:13:42', 30, 'Initial Loan Amount', true, 'initialLoanAmount', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (22, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 61, 'DPD', false, 'dpd', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (94, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 23, 'PrimaryAccountNumber', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (95, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 24, 'PrimaryAccountIfsc', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (96, NULL, '2023-05-23 19:36:18', NULL, '2023-05-23 19:36:18', 25, 'PrimaryAccountName', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (97, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 26, 'PrimaryAccountSettlementAmount', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (98, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 27, 'TotalSettlementAmount', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (99, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 28, 'Split', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (100, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 29, 'SettlementSplit-1-Date', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (101, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 30, 'SettlementSplit-1-UTR', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (102, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 31, 'SettlementSplit-1-Name', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (103, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 32, 'SettlementSplit-1-ID', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (104, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 33, 'SettlementSplit-1-IFSC', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (105, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 34, 'SettlementSplit-1-Amount', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (106, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 35, 'SettlementSplit-2-Date', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (107, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 36, 'SettlementSplit-2-UTR', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (108, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 37, 'SettlementSplit-2-Name', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (109, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 38, 'SettlementSplit-2-ID', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (110, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 39, 'SettlementSplit-2-IFSC', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (111, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 40, 'SettlementSplit-2-Amount', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (112, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 41, 'SettlementSplit-3-Date', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (113, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 42, 'SettlementSplit-3-UTR', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (114, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 43, 'SettlementSplit-3-Name', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (115, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 44, 'SettlementSplit-3-ID', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (116, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 45, 'SettlementSplit-3-IFSC', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (117, NULL, '2023-05-23 19:46:07', NULL, '2023-05-23 19:46:07', 46, 'SettlementSplit-3-Amount', false, NULL, 303) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (118, '1040', '2023-05-23 19:55:13', '1040', '2023-05-23 19:55:13', 0, 'Lender ID', true, 'lenderId', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (119, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 1, 'Customer Name', false, 'customerName', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (120, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 2, 'Debit Date', true, 'debitDate', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (121, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 3, 'Total Emi', true, 'totalEmi', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (122, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 4, 'Principal Paid', false, 'principalPaid', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (123, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 5, 'Interest Paid', false, 'interestPaid', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (124, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 6, 'ProcessingFee', false, 'processingFee', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (125, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 7, 'InsuranceFee', false, 'insuranceFee', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (126, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 8, 'LateFee', false, 'lateFee', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (127, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 9, 'Repayment Tag', false, 'repaymentTag', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (128, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 10, 'Payment Mode', false, 'paymentMode', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (129, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 11, 'Customer UTR', false, 'customerUtr', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (130, '1040', '2023-05-23 20:00:27', '1040', '2023-05-23 20:00:27', 12, 'Lender Settlement Date', true, 'lenderSettlementDate', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (131, NULL, '2023-05-23 20:05:06', NULL, '2023-05-23 20:05:06', 0, 'Date', true, NULL, 305) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (132, NULL, '2023-05-23 20:05:06', NULL, '2023-05-23 20:05:06', 1, 'Narration', true, NULL, 305) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (133, NULL, '2023-05-23 20:05:06', NULL, '2023-05-23 20:05:06', 2, 'Chq./Ref.No', true, NULL, 305) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (134, NULL, '2023-05-23 20:05:06', NULL, '2023-05-23 20:05:06', 3, 'Value Dt', true, NULL, 305) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (135, NULL, '2023-05-23 20:05:06', NULL, '2023-05-23 20:05:06', 4, 'Deposit Amt.', true, NULL, 305) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (136, NULL, '2023-05-23 20:05:06', NULL, '2023-05-23 20:05:06', 5, 'Original Lender', false, NULL, 305) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (137, NULL, '2023-05-23 20:05:06', NULL, '2023-05-23 20:05:06', 6, 'Lender ID', false, NULL, 305) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (147, '1040', '2023-06-26 17:51:07', '1040', '2023-06-26 17:51:07', 13, 'Lender Settlement UTR', false, 'lenderSettlementUtr', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (148, '1040', '2023-06-26 17:51:07', '1040', '2023-06-26 17:51:07', 14, 'Lender Loan Id', false, 'lenderLoanId', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (149, '1040', '2023-06-26 17:51:07', '1040', '2023-06-26 17:51:07', 15, 'Lender Name', false, 'lenderName', 304) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (56, NULL, '2023-08-30 18:45:46', NULL, '2023-08-30 18:45:46', 3, 'Date Of Birth', false, 'dateOfBirth', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (138, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 65, 'Noc Sent Date', false, 'nocSentDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (181, '1040', '2023-06-26 17:51:07', '1040', '2023-06-26 17:51:07', 0, 'DEL Loan ID', true, 'delLoanId', 306) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (182, '1040', '2023-06-26 17:51:07', '1040', '2023-06-26 17:51:07', 1, 'Lender ID', true, 'lenderId', 306) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (183, '1040', '2023-06-26 17:51:07', '1040', '2023-06-26 17:51:07', 2, 'File Link', true, 'fileLink', 306) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (63, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 84, 'Rent Agreement', false, 'rentAgreement', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (64, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 85, 'Insurance Receipt', false, 'insuranceReceipt', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (6, NULL, '2023-05-23 18:13:42', NULL, '2023-05-23 18:13:42', 54, 'Principal Outstanding', true, 'principalOutstanding', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (7, NULL, '2023-05-23 18:13:42', NULL, '2023-05-23 18:13:42', 55, 'Amount Outstanding as on Date', true, 'amountOutstandingOnDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (8, NULL, '2023-05-23 18:13:42', NULL, '2023-05-23 18:13:42', 56, 'Date of last Payment', true, 'dateOfLastPayment', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (9, NULL, '2023-05-23 18:24:31', NULL, '2023-05-23 18:24:31', 12, 'Zip Code', true, 'zipcode', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (10, NULL, '2023-05-23 18:24:31', NULL, '2023-05-23 18:24:31', 27, 'Loan sanction Date', false, 'loanSanctionDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (11, NULL, '2023-05-23 18:24:31', NULL, '2023-05-23 18:24:31', 2, 'Borrower''s Name', false, 'borrowersName', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (13, NULL, '2023-05-23 18:24:31', NULL, '2023-05-23 18:24:31', 5, 'Email ID', false, 'emailId', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (14, NULL, '2023-05-23 18:24:31', NULL, '2023-05-23 18:24:31', 7, 'Phone number recorded at the time of disbursal', false, 'phoneNumberAtTimeOfDisbursal', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (15, NULL, '2023-05-23 18:24:31', NULL, '2023-05-23 18:24:31', 31, 'Loan Tenure', false, 'loanTenure', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (16, NULL, '2023-05-23 18:24:31', NULL, '2023-05-23 18:24:31', 32, 'Loan Interest', false, 'loanInterest', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (17, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 33, 'Bank/account details to which loan was given', false, 'bankAccountDetailsOfLoan', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (18, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 29, 'Amount Disbursed to the loan account', false, 'amountDisbursedToLoanAccount', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (19, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 57, 'UTR number for the payment', false, 'utrNumberForPayment', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (20, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 58, 'Interest value', false, 'interestValue', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (21, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 59, 'Penal interest value (Late Payment Charges)', false, 'penalInterestValue', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (23, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 72, 'No of payments done till portfolio purchase', false, 'noOfPayments', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (24, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 43, 'Amount received by original lender at the time of portfolio purchase', false, 'amount', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (25, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 73, 'Mode of Payment', false, 'modeOfPayment', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (26, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 74, 'NEFT/UPI details', false, 'neftOrUpiDetails', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (27, NULL, '2023-05-23 18:30:20', NULL, '2023-05-23 18:30:20', 13, 'Current Postal Address', false, 'currentPostalAddress', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (46, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 8, 'Current Phone Number', false, 'currentPhoneNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (47, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 71, 'Number of Emi Paid', false, 'numberOfEmiPaid', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (48, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 34, 'Loan Document', false, 'loanDocument', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (49, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 78, 'Mail through which loan document was sent to borrower', false, 'loanDocumentMail', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (50, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 79, 'Bureau reporting by original Lender', false, 'bureauReportingByOriginalLender', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (51, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 45, 'Purpose of loan', false, 'purposeOfLoan', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (52, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 48, 'Family Income', false, 'familyIncome', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (53, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 49, 'Restructured', false, 'restructured', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (54, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 50, 'If restructred the original loan details', false, 'ifRestructuredOriginalLoanDetails', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (55, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 52, 'Any Legal Action', false, 'anyLegalAction', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (57, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 17, 'Aadhaar Number', false, 'aadhaarNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (58, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 16, 'Pan Card Number', false, 'panCardNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (59, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 18, 'Driving Licence Number', false, 'drivingLicenceNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (60, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 22, 'Passport Number', false, 'passportNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (61, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 21, 'Voter''s ID Number', false, 'votersIdNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (143, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 62, 'Amount Recovered By Del', false, 'amountCollected', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (144, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 63, 'Account Status', false, 'loanStatus', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (139, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 51, 'Borrower KYC Number', false, 'borrowerKycNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (140, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 68, 'Bank Account Number', false, 'bankAccountNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (141, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 69, 'Bank IFSC', false, 'bankIfsc', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (142, NULL, '2023-05-23 18:45:46', NULL, '2023-05-23 18:45:46', 70, 'Branch Address', false, 'branchAddress', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (145, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 6, 'Email ID 2', false, 'emailId2', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (150, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 9, 'Office Phone Number', false, 'officePhoneNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (151, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 10, 'Other number', false, 'otherNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (152, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 14, 'Zip Code 2', false, 'zipcode2', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (153, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 15, 'KYC docs', false, 'kycDocs', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (154, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 19, 'Driving Licence Issue date', false, 'drivingLicenseIssueDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (155, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 20, 'Driving License Expiry date', false, 'drivingLicenseExpiryDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (156, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 23, 'Passport Issue date', false, 'passportIssueDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (157, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 24, 'Passport expiry date', false, 'passportExpiryDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (158, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 25, 'Ration card number', false, 'rationCardNumber', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (159, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 26, 'other OVD', false, 'otherOvd', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (160, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 35, 'loan purchased intimation to borrower', false, 'loanPurchasedIntimationToBorrower', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (161, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 36, 'Principal Outstanding on takeover date', false, 'principalOutstandingOnTakeoverDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (162, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 37, 'Total Outstanding on takeover date', false, 'totalOutstandingOnTakeoverDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (163, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 38, 'Date of last Payment on takeover date', false, 'dateOfLastPaymentOnTakeoverDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (164, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 39, 'Interest amount on takeover date', false, 'interestAmountOnTakeoverDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (165, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 40, 'Penal interest amount on takeover date', false, 'penalInterestAmountOnTakeoverDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (166, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 41, 'EMI amount', false, 'emiAmount', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (167, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 42, 'Payment frequency', false, 'paymentFrequency', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (168, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 44, 'DPD on takeover date', false, 'dpdOnTakeoverDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (169, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 46, 'Occupation type of borrower', false, 'occupationTypeOfBorrower', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (170, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 47, 'Income freq', false, 'incomeFreq', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (171, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 53, 'Ownership indicator', false, 'ownershipIndicator', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (172, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 60, 'No of payments done', false, 'noOfPaymentsDone', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (173, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 64, 'Account Closed/settled date', false, 'accountClosedSettledDate', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (174, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 66, 'Bureau score', false, 'bureauScore', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (175, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 67, 'Internal Score', false, 'internalScore', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (176, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 75, 'Date of each Payment', false, 'dateOfEachPayment', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (177, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 76, 'Amount of each Payment', false, 'amountOfEachPayment', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (178, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 77, 'Statement of Account', false, 'statementOfAccount', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (179, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 80, 'Process Note on how loan is given, KYC and bank details are verified', false, 'processNote', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (180, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 81, 'Loan taken from which merchant', false, 'loanTaken', 301) ON CONFLICT DO NOTHING;
INSERT INTO public.master_excel_headers_template VALUES (184, NULL, '2023-09-05 18:45:46', NULL, '2023-09-05 18:45:46', 82, 'Excess payment', false, 'excessPayment', 301) ON CONFLICT DO NOTHING;

ALTER SEQUENCE master_excel_headers_template_id_seq RESTART WITH 185;




INSERT INTO public.notification_template VALUES ('0e8020df-2d38-46ab-a2f3-0133a727e5c6', '1001', '2023-04-12 15:37:09', '1001', '2023-04-12 15:37:09', '<br>Hey $Name$ </b>,<br> Below is the attach NOC pdf with delLoanId $delLoanId$,<br><br> Regards,<br>DelCapital', 'NOC', 'Sending NOC', 'EMAIL') ON CONFLICT DO NOTHING;
INSERT INTO public.notification_template VALUES ('0e8020df-2d38-46ab-a2f3-0133a727e5c8', '1001', '2023-07-03 15:16:02', '1001', '2023-07-03 15:16:02', '<br>Hey $Name$ </b>,<br> Below is the attach Settlement Offer pdf with delLoanId $delLoanId$,<br><br> Regards,<br>DelCapital', 'SETTLEMENT OFFER', 'Sending Settlement Offer', 'EMAIL') ON CONFLICT DO NOTHING;
INSERT INTO public.notification_template VALUES ('0e8020df-2d38-46ab-a2f3-0133a727e5c9', '1001', '2023-06-14 18:46:37', '1001', '2023-06-14 18:46:37', 'For your ID $EMAIL$, please use the code $OTP$ to login on https://www.del-capital.com. Please do not share this code with anyone for security reason.- Del Capital', 'OTP', 'Sending SMS', 'SMS') ON CONFLICT DO NOTHING;
INSERT INTO public.notification_template VALUES ('0e8020df-2d38-46ab-a2f3-0133a727e5d1', '1001', '2023-07-04 19:23:26', '1001', '2023-07-04 19:23:26', '<!DOCTYPE html><html lang="en" xmlns:th="http://www.thymeleaf.org"><head><title>SETTLEMENT OFFER</title><meta charset="UTF-8"></head><body style="padding: 20px;"><img src="/home/neosoft/delcapital/backend/delcapital-java/src/main/resources/images/Logo.png" alt="Del capital logo" width="200" height="50" style="float:right;"><br><br><br><br><div style="clear:both;"><p>Dear Madam/Sir,</p><p>Sub: Settlement of Loan ID: <span th:text="${Del_Unique_Loan_Id}"></span> availed from <span th:text="${Original_Lender_Name}"></span> ("<span th:text="${Lender_Code}"></span>")</p><p>We are writing to you on behalf of your lender in relation with the amounts overdue in respect of the Loan availed through<span th:text="${Original_Lender_Name}"></span> pursuant to the loan agreement dated <span th:text="${Loan_Sanction_Date}"></span> ("Original Loan Terms"). As on <span th:text="${Today_Date}"></span>,the total amount outstanding under the Loan is Rs.<span th:text="${Outstanding_Amount}"></span>.The said loan has been assigned to us, DEL CAPITAL PVT LTD. NBFC as regulated by the Reserve Bank of India. </p><p>Further to the discussion we had with you, in light of your inability to pay the amounts overdue in respect of the Loan owing to the financial difficulty being faced by you,as an exception, we/your lender agree to accept an amount of <span th:text="${Settlement_Amount_Agreed}"></span> against the Outstanding Amount as one time settlement offer,Title to the terms set out in this letter.</p><p>The Settlement Amount will be payable in installments on or before the relevant installment date set out below.</p><table style="border: 1px solid black; border-collapse: collapse;"><thead><tr><th style="border: 1px solid black; text-align: left; border-collapse: collapse;">S.no</th><th style="border: 1px solid black; text-align: left; border-collapse: collapse;">Settlement Installment Amount (in INR.)</th><th style="border: 1px solid black; text-align: left; border-collapse: collapse;">Installment Date</th></tr></thead><tbody><tr th:each="settlementDetails:${allSettlementDetails}"><td style="border: 1px solid black; text-align: left; border-collapse: collapse;" th:text="${settlementDetails.sNo}"></td><td style="border: 1px solid black; text-align: left; border-collapse: collapse;" th:text="${settlementDetails.installmentAmount}"></td> <td style="border: 1px solid black; text-align: left; border-collapse: collapse;" th:text="${settlementDetails.installmentDate}"></td></tr></tbody></table><p>The above-mentioned offer is subjected to realization of each settlement installment amount on or before the relevant installment date.If we do not receive the settlement installment amounts on time, the above-mentioned offer shall become null and void immediately.Any previous payments made towards the settlement offer shall be deemed to be made towards the Outstanding Amounts and shall be adjusted inaccordance with the Original Loan Terms. You will also then be liable to make all payments due under the Original Loan Terms from the date ofacceptance of this settlement offer, including accrued interest and penal charges.</p><p>Please note that this settlement proposal is being made to you without prejudice to any rights, claims or remedies available to us/our lenderunder the Original Loan Terms.</p><p>Information relating to your credit history is shared with Credit Information Companies (CICs) in accordance with regulatory mandates.In cases where a loan is closed by paying an amount that is lesser than the amount outstanding under that loan, the CIC will make a notingaccordingly. This would reflect in your credit record and may impact availability of future credit for you.</p><p>Please respond to this email as a token of your acceptance and confirmation of the terms set out here. This proposal is valid for acceptanceuntil <span th:text="${Settlement_First_Payment_Date}"></span> .</p><p>Thanking You</p><p>Del Capital Pvt Ltd</p></div></body></html>', 'SETTLEMENT OFFER TEMPLATE', 'Sending Settlement Offer Template', 'EMAIL') ON CONFLICT DO NOTHING;
INSERT INTO public.notification_template VALUES ('0e8020df-2d38-46ab-a2f3-0133a727e5d2', '1001', '2023-07-04 19:23:26', '1001', '2023-07-04 19:23:26', '<!DOCTYPE html><html lang="en" xmlns:th="http://www.thymeleaf.org"><head><meta charset="ISO-8859-1"><title>NOC</title><meta charset="UTF-8"></head><body style="padding: 20px;"><img src="src/main/resources/images/Logo.png" alt="Del capital logo" width="200" height="50" style="float:right;"><br><br><br><br><div style="clear:both;"><p>Date: <span th:text="${Today_Date}"></span></p><p>To: <span th:text="${Defaulter_Name}"></span></p><p>Contact No: <span th:text="${Defaulter_Phone}"></span></p><p>Sub: NO DUES CERTIFICATE Against the Loan: <span th:text="${Loan_Number}"></span></p><p>(Ref: <span th:text="${Del_Unique_Loan_Id}"></span>)</p><p>Regarding your Loan of <span th:text="${Loan_Amount}"></span> from <span th:text="${Creditor}"></span>, Loan Account Number: <span th:text="${Loan_Number}"></span>, we certify that we are in receipt of all principal, interest, and other due payments and have settled/closed your loan account.</p><p>Kindly note that the Lender has no other outstanding demand or any other further claim against the Loan Account, and hereby grants No Objection Certificate with respect to the same.</p><p>In case of any clarifications, feel free to email us at <a href="support@moneytor.in">support@moneytor.in</a></p><p>Thank you</p><p>Del Capital Private Limited</p><p style="color: red; text-align: center;">This is system generated automatic letter. It doesn''t require a signature</p><p style="text-align :center">Del Capital Pvt Ltd.</p><p style="text-align :center">CIN-U65929MH2020PTC339023</p><p style="text-align :center">306, Majestic Centre, 144 JSS Road, Girgaon, Mumbai, Maharashtra 400004 INDIA</p></div></body></html>', 'NOC TEMPLATE', 'Sending Noc Tempate', 'EMAIL') ON CONFLICT DO NOTHING;



INSERT INTO public.intermediary VALUES ('57d6c0d8-dc8e-4bcd-a25f-74ed02d236ba', '1003', '2023-08-18 12:51:05.813', '1003', '2023-08-18 12:51:05.813', '00', 'DEL') ON CONFLICT DO NOTHING;





INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 201, 101);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 204, 101);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 203, 101);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 202, 101);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 202, 102);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 201, 102);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 206, 102);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 205, 102);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 206, 103);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 205, 103);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 202, 103);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 201, 103);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 204, 104);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 202, 104);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 201, 104);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 202, 105);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 201, 105);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 202, 106);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 201, 106);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 204, 107);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 202, 107);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 201, 107);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 208, 108);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 207, 108);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 204, 108);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 201, 108);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 208, 109);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 207, 109);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 204, 109);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 201, 109);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 208, 110);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 207, 110);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 204, 110);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 201, 110);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 203, 111);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 202, 111);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 101);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 102);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 103);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 104);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 105);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 106);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 107);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 108);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 109);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 110);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 210, 111);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 101);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 102);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 103);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 104);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 105);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 106);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 107);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 108);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 109);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 110);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, false, 211, 111);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 101);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 102);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 103);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 104);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 105);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 106);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 107);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 108);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 109);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 110);
INSERT INTO public.role_permission (created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, role_id) VALUES (null, null, null, null, true, 214, 111);

-- user


INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1001, '1001', '2023-04-12 15:08:40', '1001', '2023-07-27 12:24:24.78', 'superadmin.one@yopmail.com', 'Akshay', 'Male', true, 'Vir', 'mumbai', 9833878278, '$2a$10$KxyauKS2.wbX8VnJT.HmQOlWikTs5ZfQAF6uZJ1tO25Qle9dk3iHi', 'UNASSIGNED', 'akshay.vir');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1002, '1001', '2023-08-31 19:03:56.412', '1001', '2023-08-31 19:03:56.412', 'admindata.one@yopmail.com', 'AdminData', 'Male', true, 'Data', 'mumbai', 9461556029, '$2a$10$CWb78dKvIo3iYdxKpzOD/.Q1cRbQf.ZEI4JutUx.UrUgcCJb41Pqm', 'UNASSIGNED', 'AdminData.Data');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1003, '1001', '2023-08-31 19:04:49.074', '1001', '2023-08-31 19:04:49.074', 'teamleaddata.one@yopmail.com', 'TeamLeadData', 'Male', true, 'Data', 'mumbai', 9461556029, '$2a$10$zlncTqKJax6SJBZL3Rqiu.sp/xGlvvqv0FNLMGWl7GTKM5qego7Vq', 'ASSIGNED', 'TeamLeadData.Data');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1004, '1001', '2023-09-01 11:41:23.716', '1001', '2023-09-01 11:41:23.716', 'admintech.one@yopmail.com', 'Admintech', 'Male', true, 'Tech', 'Mumbai', 9461556029, '$2a$10$5NyUKc0zqLwFt3OvkaW/Ye2IAJ3t44Y.OP6MupC1ig8OPKIcCL/BO', 'UNASSIGNED', 'Admintech.Tech');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1005, '1001', '2023-09-01 11:44:01.268', '1001', '2023-09-01 11:44:01.268', 'agentdata.one@yopmail.com', 'Agentdata', 'Male', true, 'Data', 'Mumbai', 9461556029, '$2a$10$nZtM5NAwCFndXLdKVvLhcOiYv8iDgdQNr0oXx8ZopE7wdhdPSsZGG', 'ASSIGNED', 'Agentdata.Data');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1006, '1001', '2023-09-01 11:46:03.35', '1001', '2023-09-01 11:46:03.35', 'adminops.one@yopmail.com', 'Adminops', 'Male', true, 'Ops', 'Mumbai', 9461556029, '$2a$10$U513AJ2l4edSUqhQ03GxpO.5w2Y8OO0WU58MXuSqNzXCfKP5u4wmm', 'UNASSIGNED', 'Adminops.Ops');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1007, '1001', '2023-09-01 11:48:47.633', '1001', '2023-09-01 11:48:47.633', 'teamleadops.one@yopmail.com', 'Teamleadops', 'Male', true, 'ops', 'Mumbai', 9461556029, '$2a$10$8Jw0UAkkq5iXKyNk7iyNleavDfMkr.XBh4fq4lqsAXzmAbyfEhkkq', 'ASSIGNED', 'Teamleadops.ops');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1008, '1001', '2023-09-01 11:50:29.509', '1001', '2023-09-01 11:50:29.509', 'agentops.one@yopmail.com', 'Agentops', 'Male', true, 'Ops', 'Mumbai', 9461556029, '$2a$10$t6ZGGW1mcK2g11oIDqvBSO5KZHfsB0jVCQCJgJlzgw3BTQdfepYti', 'ASSIGNED', 'Agentops.Ops');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1009, '1001', '2023-09-01 11:52:58.544', '1001', '2023-09-01 11:52:58.544', 'adminfinance.one@yopmail.com', 'Adminfinance', 'Male', true, 'finance', 'Mumbai', 9461556029, '$2a$10$bh6AQGUZm7jubyjd7D7PKOA1aoU7GKBCCMi.9sr8z3xgrq0Z97fqG', 'UNASSIGNED', 'Adminfinance.finance');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1010, '1001', '2023-09-01 11:54:58.283', '1001', '2023-09-01 11:54:58.283', 'teamleadfinance.one@yopmail.com', 'Teamleadfinance', 'Male', true, 'Finance', 'Mumbai', 9461556029, '$2a$10$sGyFoaUZur8mRNbFC/xfbelFHO92mufbDNpYw3NxzKtjs91aiO9Za', 'ASSIGNED', 'Teamleadfinance.Finance');
INSERT INTO public."user" (id, created_by, creation_date, last_modified_by, last_modified_date, email, firstname, gender, is_active, lastname, location, mobile_number, password, status, username) VALUES (1011, '1001', '2023-09-01 11:56:35.878', '1001', '2023-09-01 11:56:35.878', 'agentfinance.one@yopmail.com', 'Agentfinance', 'Male', true, 'Finance', 'Mumbai', 9461556029, '$2a$10$Z6qHJd3fc5pS5esMNU2jgeckh0M80QKnfBn41yTBOmphJoF7Wv5kC', 'ASSIGNED', 'Agentfinance.Finance');

ALTER SEQUENCE user_id_seq RESTART WITH 1012;

-- user roles


INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (1, NULL, '2023-04-12 15:13:21', NULL, '2023-04-12 15:13:21', NULL, 101, 1001);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (2, '1001', '2023-08-31 19:03:56.457', '1001', '2023-08-31 19:03:56.457', NULL, 104, 1002);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (3, '1001', '2023-08-31 19:04:49.109', '1001', '2023-08-31 19:04:49.109', 1002, 103, 1003);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (4, '1001', '2023-09-01 11:41:23.76', '1001', '2023-09-01 11:41:23.76', NULL, 111, 1004);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (5, '1001', '2023-09-01 11:44:01.308', '1001', '2023-09-01 11:44:01.308', 1003, 102, 1005);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (6, '1001', '2023-09-01 11:46:03.378', '1001', '2023-09-01 11:46:03.378', NULL, 107, 1006);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (7, '1001', '2023-09-01 11:48:47.657', '1001', '2023-09-01 11:48:47.657', 1006, 106, 1007);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (8, '1001', '2023-09-01 11:50:29.532', '1001', '2023-09-01 11:50:29.532', 1007, 105, 1008);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (9, '1001', '2023-09-01 11:52:58.571', '1001', '2023-09-01 11:52:58.571', NULL, 110, 1009);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (10, '1001', '2023-09-01 11:54:58.316', '1001', '2023-09-01 11:54:58.316', 1009, 109, 1010);
INSERT INTO public.user_roles (id, created_by, creation_date, last_modified_by, last_modified_date, parent_user_id, role_id, user_id) VALUES (11, '1001', '2023-09-01 11:56:35.908', '1001', '2023-09-01 11:56:35.908', 1010, 108, 1011);


ALTER SEQUENCE user_roles_id_seq RESTART WITH 12;


-- user permission


INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (1, NULL, '2023-04-12 15:28:14', NULL, '2023-04-12 15:28:14', true, 201, 1001);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (2, NULL, '2023-04-12 15:28:14', NULL, '2023-04-12 15:28:14', true, 202, 1001);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (3, NULL, '2023-04-12 15:28:14', NULL, '2023-04-12 15:28:14', true, 203, 1001);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (4, NULL, '2023-04-12 15:28:14', NULL, '2023-04-12 15:28:14', true, 210, 1001);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (5, NULL, '2023-04-12 15:28:14', NULL, '2023-04-12 15:28:14', true, 211, 1001);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (6, '1001', '2023-08-31 19:03:56.427', '1001', '2023-08-31 19:03:56.427', false, 204, 1002);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (7, '1001', '2023-08-31 19:03:56.433', '1001', '2023-08-31 19:03:56.433', true, 202, 1002);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (8, '1001', '2023-08-31 19:03:56.438', '1001', '2023-08-31 19:03:56.438', true, 201, 1002);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (9, '1001', '2023-08-31 19:03:56.442', '1001', '2023-08-31 19:03:56.442', false, 210, 1002);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (10, '1001', '2023-08-31 19:03:56.447', '1001', '2023-08-31 19:03:56.447', false, 211, 1002);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (11, '1001', '2023-08-31 19:04:49.08', '1001', '2023-08-31 19:04:49.08', true, 206, 1003);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (12, '1001', '2023-08-31 19:04:49.084', '1001', '2023-08-31 19:04:49.084', true, 205, 1003);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (13, '1001', '2023-08-31 19:04:49.089', '1001', '2023-08-31 19:04:49.089', true, 202, 1003);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (14, '1001', '2023-08-31 19:04:49.093', '1001', '2023-08-31 19:04:49.093', false, 201, 1003);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (15, '1001', '2023-08-31 19:04:49.097', '1001', '2023-08-31 19:04:49.097', false, 210, 1003);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (16, '1001', '2023-08-31 19:04:49.102', '1001', '2023-08-31 19:04:49.102', false, 211, 1003);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (17, '1001', '2023-09-01 11:41:23.731', '1001', '2023-09-01 11:41:23.731', true, 203, 1004);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (18, '1001', '2023-09-01 11:41:23.738', '1001', '2023-09-01 11:41:23.738', true, 202, 1004);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (19, '1001', '2023-09-01 11:41:23.744', '1001', '2023-09-01 11:41:23.744', false, 210, 1004);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (20, '1001', '2023-09-01 11:41:23.749', '1001', '2023-09-01 11:41:23.749', false, 211, 1004);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (21, '1001', '2023-09-01 11:44:01.275', '1001', '2023-09-01 11:44:01.275', false, 202, 1005);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (22, '1001', '2023-09-01 11:44:01.28', '1001', '2023-09-01 11:44:01.28', false, 201, 1005);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (23, '1001', '2023-09-01 11:44:01.285', '1001', '2023-09-01 11:44:01.285', true, 206, 1005);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (24, '1001', '2023-09-01 11:44:01.29', '1001', '2023-09-01 11:44:01.29', true, 205, 1005);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (25, '1001', '2023-09-01 11:44:01.295', '1001', '2023-09-01 11:44:01.295', false, 210, 1005);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (26, '1001', '2023-09-01 11:44:01.301', '1001', '2023-09-01 11:44:01.301', false, 211, 1005);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (27, '1001', '2023-09-01 11:46:03.355', '1001', '2023-09-01 11:46:03.355', false, 204, 1006);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (28, '1001', '2023-09-01 11:46:03.36', '1001', '2023-09-01 11:46:03.36', true, 202, 1006);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (29, '1001', '2023-09-01 11:46:03.365', '1001', '2023-09-01 11:46:03.365', true, 201, 1006);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (30, '1001', '2023-09-01 11:46:03.369', '1001', '2023-09-01 11:46:03.369', false, 210, 1006);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (31, '1001', '2023-09-01 11:46:03.374', '1001', '2023-09-01 11:46:03.374', false, 211, 1006);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (32, '1001', '2023-09-01 11:48:47.638', '1001', '2023-09-01 11:48:47.638', true, 202, 1007);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (33, '1001', '2023-09-01 11:48:47.643', '1001', '2023-09-01 11:48:47.643', true, 201, 1007);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (34, '1001', '2023-09-01 11:48:47.646', '1001', '2023-09-01 11:48:47.646', false, 210, 1007);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (35, '1001', '2023-09-01 11:48:47.652', '1001', '2023-09-01 11:48:47.652', false, 211, 1007);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (36, '1001', '2023-09-01 11:50:29.515', '1001', '2023-09-01 11:50:29.515', true, 202, 1008);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (37, '1001', '2023-09-01 11:50:29.519', '1001', '2023-09-01 11:50:29.519', true, 201, 1008);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (38, '1001', '2023-09-01 11:50:29.523', '1001', '2023-09-01 11:50:29.523', false, 210, 1008);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (39, '1001', '2023-09-01 11:50:29.527', '1001', '2023-09-01 11:50:29.527', false, 211, 1008);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (40, '1001', '2023-09-01 11:52:58.549', '1001', '2023-09-01 11:52:58.549', true, 208, 1009);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (41, '1001', '2023-09-01 11:52:58.553', '1001', '2023-09-01 11:52:58.553', true, 207, 1009);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (42, '1001', '2023-09-01 11:52:58.557', '1001', '2023-09-01 11:52:58.557', true, 204, 1009);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (43, '1001', '2023-09-01 11:52:58.56', '1001', '2023-09-01 11:52:58.56', false, 201, 1009);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (44, '1001', '2023-09-01 11:52:58.565', '1001', '2023-09-01 11:52:58.565', false, 210, 1009);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (45, '1001', '2023-09-01 11:52:58.568', '1001', '2023-09-01 11:52:58.568', false, 211, 1009);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (46, '1001', '2023-09-01 11:54:58.288', '1001', '2023-09-01 11:54:58.288', true, 208, 1010);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (47, '1001', '2023-09-01 11:54:58.292', '1001', '2023-09-01 11:54:58.292', true, 207, 1010);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (48, '1001', '2023-09-01 11:54:58.297', '1001', '2023-09-01 11:54:58.297', false, 204, 1010);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (49, '1001', '2023-09-01 11:54:58.3', '1001', '2023-09-01 11:54:58.3', false, 201, 1010);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (50, '1001', '2023-09-01 11:54:58.304', '1001', '2023-09-01 11:54:58.304', false, 210, 1010);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (51, '1001', '2023-09-01 11:54:58.31', '1001', '2023-09-01 11:54:58.31', false, 211, 1010);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (52, '1001', '2023-09-01 11:56:35.882', '1001', '2023-09-01 11:56:35.882', true, 208, 1011);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (53, '1001', '2023-09-01 11:56:35.886', '1001', '2023-09-01 11:56:35.886', true, 207, 1011);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (54, '1001', '2023-09-01 11:56:35.891', '1001', '2023-09-01 11:56:35.891', false, 204, 1011);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (55, '1001', '2023-09-01 11:56:35.896', '1001', '2023-09-01 11:56:35.896', false, 201, 1011);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (56, '1001', '2023-09-01 11:56:35.9', '1001', '2023-09-01 11:56:35.9', false, 210, 1011);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (57, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', false, 211, 1011);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (58, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1001);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (59, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1002);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (60, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1003);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (61, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1004);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (62, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1005);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (63, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1006);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (64, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1007);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (65, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1008);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (66, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1009);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (67, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1010);
INSERT INTO public.user_permissions (id, created_by, creation_date, last_modified_by, last_modified_date, edit_access, permission_id, user_id) VALUES (68, '1001', '2023-09-01 11:56:35.903', '1001', '2023-09-01 11:56:35.903', true, 214, 1011);


ALTER SEQUENCE user_permissions_id_seq RESTART WITH 69;

-- View: public.port_success_loans_view

-- DROP VIEW public.port_success_loans_view;

CREATE OR REPLACE VIEW public.port_success_loans_view
 AS
 SELECT pldt.created_by,
     pldt.creation_date,
     pldt.last_modified_by,
     pldt.last_modified_date,
     pldt.id,
     pldt.user_id,
     pldt.portfolio_details_id,
     pldt.del_loan_id,
     pldt.lender_code,
     pldt.intermediary_code,
     pldt.portfolio_number,
     pldt.restructured,
     pldt.e_seq_no,
     pldt.assigned_status,
     pldt.loan_status,
     pldt.loan_sub_status,
     pldt.portfolio_version,
     pldt.portfolio_name,
     pldt.del_id,
     pldt.lender_id,
     pldt.gender,
     pldt.amount_collected,
     pldt.date_of_loan_disbursal,
     pldt.initial_loan_amount,
     pldt.principal_outstanding,
     pldt.amount_outstanding_on_date,
     pldt.date_of_last_payment,
     pldt.zipcode,
     pldt.port_job_details_id,
     pldt.is_active,
     NULL::bigint AS loan_version,
     pldt.loan_sanction_date,
     pldt.borrowers_name,
     pldt.address_kyc_document,
     pldt.email_id,
     pldt.phone_number_at_time_of_disbursal,
     pldt.loan_tenure,
     pldt.loan_interest,
     pldt.bank_account_details_of_loan,
     pldt.amount_disbursed_to_loan_account,
     pldt.utr_number_for_payment,
     pldt.interest_value,
     pldt.penal_interest_value,
     pldt.dpd,
     pldt.no_of_payments,
     pldt.amount,
     pldt.mode_of_payment,
     pldt.neft_or_upi_details,
     pldt.current_postal_address,
     pldt.current_phone_number,
     pldt.number_of_emi_paid,
     pldt.loan_document::TEXT,
     pldt.loan_document_mail,
     pldt.bureau_reporting_by_original_lender,
     pldt.purpose_of_loan,
     pldt.family_income,
     pldt.if_restructured_original_loan_details,
     pldt.any_legal_action,
     pldt.date_of_birth,
     pldt.aadhaar_number,
     pldt.pan_card_number,
     pldt.driving_licence_number,
     pldt.passport_number,
     pldt.voters_id_number,
     pldt.electricity_bill,
     pldt.rent_agreement,
     pldt.insurance_receipt,
     pldt.borrower_kyc_number,
     pldt.bank_account_number,
     pldt.bank_ifsc,
     pldt.branch_address,
     pldt.noc_sent,
     pldt.noc_sent_date,
     pldt.email_id2,
     pldt.office_phone_number,
     pldt.other_number,
     pldt.zipcode2,
     pldt.kyc_docs,
     pldt.driving_license_issue_date,
     pldt.driving_license_expiry_date,
     pldt.passport_issue_date,
     pldt.passport_expiry_date,
     pldt.ration_card_number,
     pldt.other_ovd,
     pldt.loan_purchased_intimation_to_borrower::TEXT,
     pldt.principal_outstanding_on_takeover_date,
     pldt.total_outstanding_on_takeover_date,
     pldt.date_of_last_payment_on_takeover_date,
     pldt.interest_amount_on_takeover_date,
     pldt.penal_interest_amount_on_takeover_date,
     pldt.emi_amount,
     pldt.payment_frequency,
     pldt.dpd_on_takeover_date,
     pldt.occupation_type_of_borrower,
     pldt.income_freq,
     pldt.ownership_indicator,
     pldt.no_of_payments_done,
     pldt.account_closed_settled_date,
     pldt.bureau_score,
     pldt.internal_score,
     pldt.date_of_each_payment::TEXT,
     pldt.amount_of_each_payment::TEXT,
     pldt.statement_of_account::TEXT,
     pldt.process_note::TEXT,
     pldt.loan_taken::TEXT,
     pldt.excess_payment,
     pldt.loan_detail_saved,
     NULL::boolean AS is_suppressed
    FROM port_loan_details_temp pldt
 UNION
  SELECT pldh.created_by,
     pldh.creation_date,
     pldh.last_modified_by,
     pldh.last_modified_date,
     pldh.id,
     pldh.user_id,
     pldh.portfolio_details_id,
     pldh.del_loan_id,
     pldh.lender_code,
     pldh.intermediary_code,
     pldh.portfolio_number,
     pldh.restructured,
     pldh.e_seq_no,
     pldh.assigned_status,
     pldh.loan_status,
     pldh.loan_sub_status,
     pldh.portfolio_version,
     pldh.portfolio_name,
     pldh.del_id,
     pldh.lender_id,
     pldh.gender,
     pldh.amount_collected,
     pldh.date_of_loan_disbursal,
     pldh.initial_loan_amount,
     pldh.principal_outstanding,
     pldh.amount_outstanding_on_date,
     pldh.date_of_last_payment,
     pldh.zipcode,
     pldh.port_job_details_id,
     pldh.is_active,
     pldh.loan_version,
     pldh.loan_sanction_date,
     pldh.borrowers_name,
     pldh.address_kyc_document,
     pldh.email_id,
     pldh.phone_number_at_time_of_disbursal,
     pldh.loan_tenure,
     pldh.loan_interest,
     pldh.bank_account_details_of_loan,
     pldh.amount_disbursed_to_loan_account,
     pldh.utr_number_for_payment,
     pldh.interest_value,
     pldh.penal_interest_value,
     pldh.dpd,
     pldh.no_of_payments,
     pldh.amount,
     pldh.mode_of_payment,
     pldh.neft_or_upi_details,
     pldh.current_postal_address,
     pldh.current_phone_number,
     pldh.number_of_emi_paid,
     pldh.loan_document::TEXT,
     pldh.loan_document_mail,
     pldh.bureau_reporting_by_original_lender,
     pldh.purpose_of_loan,
     pldh.family_income,
     pldh.if_restructured_original_loan_details,
     pldh.any_legal_action,
     pldh.date_of_birth,
     pldh.aadhaar_number,
     pldh.pan_card_number,
     pldh.driving_licence_number,
     pldh.passport_number,
     pldh.voters_id_number,
     pldh.electricity_bill,
     pldh.rent_agreement,
     pldh.insurance_receipt,
     pldh.borrower_kyc_number,
     pldh.bank_account_number,
     pldh.bank_ifsc,
     pldh.branch_address,
     pldh.noc_sent,
     pldh.noc_sent_date,
     pldh.email_id2,
     pldh.office_phone_number,
     pldh.other_number,
     pldh.zipcode2,
     pldh.kyc_docs,
     pldh.driving_license_issue_date,
     pldh.driving_license_expiry_date,
     pldh.passport_issue_date,
     pldh.passport_expiry_date,
     pldh.ration_card_number,
     pldh.other_ovd,
     pldh.loan_purchased_intimation_to_borrower::TEXT,
     pldh.principal_outstanding_on_takeover_date,
     pldh.total_outstanding_on_takeover_date,
     pldh.date_of_last_payment_on_takeover_date,
     pldh.interest_amount_on_takeover_date,
     pldh.penal_interest_amount_on_takeover_date,
     pldh.emi_amount,
     pldh.payment_frequency,
     pldh.dpd_on_takeover_date,
     pldh.occupation_type_of_borrower,
     pldh.income_freq,
     pldh.ownership_indicator,
     pldh.no_of_payments_done,
     pldh.account_closed_settled_date,
     pldh.bureau_score,
     pldh.internal_score,
     pldh.date_of_each_payment::TEXT,
     pldh.amount_of_each_payment::TEXT,
     pldh.statement_of_account::TEXT,
     pldh.process_note::TEXT,
     pldh.loan_taken::TEXT,
     pldh.excess_payment,
     NULL::boolean AS loan_detail_saved,
     pldh.is_suppressed
    FROM port_loan_details_history pldh
 UNION
    SELECT pld.created_by,
     pld.creation_date,
     pld.last_modified_by,
     pld.last_modified_date,
     pld.id,
     pld.user_id,
     pld.portfolio_details_id,
     pld.del_loan_id,
     pld.lender_code,
     pld.intermediary_code,
     pld.portfolio_number,
     pld.restructured,
     pld.e_seq_no,
     pld.assigned_status,
     pld.loan_status,
     pld.loan_sub_status,
     pld.portfolio_version,
     pld.portfolio_name,
     pld.del_id,
     pld.lender_id,
     pld.gender,
     pld.amount_collected,
     pld.date_of_loan_disbursal,
     pld.initial_loan_amount,
     pld.principal_outstanding,
     pld.amount_outstanding_on_date,
     pld.date_of_last_payment,
     pld.zipcode,
     pld.port_job_details_id,
     pld.is_active,
     NULL::bigint AS loan_version,
     pldi.loan_sanction_date,
     pldi.borrowers_name,
     pldi.address_kyc_document,
     pldi.email_id,
     pldi.phone_number_at_time_of_disbursal,
     pldi.loan_tenure,
     pldi.loan_interest,
     pldi.bank_account_details_of_loan,
     pldi.amount_disbursed_to_loan_account,
     pldi.utr_number_for_payment,
     pldi.interest_value,
     pldi.penal_interest_value,
     pldi.dpd,
     pldi.no_of_payments,
     pldi.amount,
     pldi.mode_of_payment,
     pldi.neft_or_upi_details,
     pldi.current_postal_address,
     pldi.current_phone_number,
     pldi.number_of_emi_paid,
     pldi.loan_document::TEXT,
     pldi.loan_document_mail,
     pldi.bureau_reporting_by_original_lender,
     pldi.purpose_of_loan,
     pldi.family_income,
     pldi.if_restructured_original_loan_details,
     pldi.any_legal_action,
     pldi.date_of_birth,
     pldi.aadhaar_number,
     pldi.pan_card_number,
     pldi.driving_licence_number,
     pldi.passport_number,
     pldi.voters_id_number,
     pldi.electricity_bill,
     pldi.rent_agreement,
     pldi.insurance_receipt,
     pldi.borrower_kyc_number,
     pldi.bank_account_number,
     pldi.bank_ifsc,
     pldi.branch_address,
     pldi.noc_sent,
     pldi.noc_sent_date,
     pldi.email_id2,
     pldi.office_phone_number,
     pldi.other_number,
     pldi.zipcode2,
     pldi.kyc_docs,
     pldi.driving_license_issue_date,
     pldi.driving_license_expiry_date,
     pldi.passport_issue_date,
     pldi.passport_expiry_date,
     pldi.ration_card_number,
     pldi.other_ovd,
     pldi.loan_purchased_intimation_to_borrower::TEXT,
     pldi.principal_outstanding_on_takeover_date,
     pldi.total_outstanding_on_takeover_date,
     pldi.date_of_last_payment_on_takeover_date,
     pldi.interest_amount_on_takeover_date,
     pldi.penal_interest_amount_on_takeover_date,
     pldi.emi_amount,
     pldi.payment_frequency,
     pldi.dpd_on_takeover_date,
     pldi.occupation_type_of_borrower,
     pldi.income_freq,
     pldi.ownership_indicator,
     pldi.no_of_payments_done,
     pldi.account_closed_settled_date,
     pldi.bureau_score,
     pldi.internal_score,
     pldi.date_of_each_payment::TEXT,
     pldi.amount_of_each_payment::TEXT,
     pldi.statement_of_account::TEXT,
     pldi.process_note::TEXT,
     pldi.loan_taken::TEXT,
     pldi.excess_payment,
     NULL::boolean AS loan_detail_saved,
     pldi.is_suppressed
    FROM port_loan_details pld
      JOIN port_loan_details_info pldi ON pldi.port_loan_details_id = pld.id;

ALTER TABLE public.port_success_loans_view
    OWNER TO postgres;

















