CREATE TABLE IF NOT EXISTS master_excel_template (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  template_name varchar(255) UNIQUE KEY DEFAULT NULL
);

CREATE TABLE IF NOT EXISTS master_excel_headers_template (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  header_name varchar(255) UNIQUE KEY DEFAULT NULL,
  template_id bigint DEFAULT NULL,
  UNIQUE KEY (template_id,header_name),
  FOREIGN KEY (template_id) REFERENCES master_excel_template (id)
);

INSERT INTO `del_capital`.`master_excel_template` (`template_name`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Portfolio', 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_template` (`template_name`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Account Statement (Daily)', 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_template` (`template_name`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Payment Gateway', 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_template` (`template_name`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Original Lender Settlement', 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_template` (`template_name`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Direct Transfer', 'yusuf.khan', now(), 'yusuf.khan', now());

--Portfolio
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('DEL ID (Last 4 Digits)', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Lender ID', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Gender', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Date of loan disbursal', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Initial Loan Amount', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Principal Outstanding', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Amount Outstanding as on Date', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Date of last Payment', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Zip Code', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Loan sanction Date', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Borrower\'s Name', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Address as per KYC document', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Email ID', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Phone number recorded at the time of disbursal', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Loan Tenure', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Loan Interest', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Bank/account details to which loan was given', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Amount Disbursed to the loan account', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('UTR number for the payment', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Interest value', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Penal interest value (Late Payment Charges)', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('DPD', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('No of payments', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Amount', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Mode of Payment', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('NEFT/UPI details', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Current Postal Address', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Current Phone Number', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Number of Emi Paid', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Loan Document', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Mail through which loan document was sent to borrower', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Bureau reporting by original Lender', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Purpose of loan', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Family Income', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Restructured', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('If restructred the original loan details', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Any Legal Action', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Age', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Aadhaar Number', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Pan Card Number', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Driving Licence Number', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Passport Number', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Voter\'s ID Number', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Electricity Bill', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Rent Agreement', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
INSERT INTO `del_capital`.`master_excel_headers_template` (`header_name`, `template_id`, `created_by`, `creation_date`, `last_modified_by`, `last_modified_date`) VALUES ('Insurance Receipt', 1, 'yusuf.khan', now(), 'yusuf.khan', now());
