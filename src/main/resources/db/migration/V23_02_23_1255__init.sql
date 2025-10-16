CREATE TABLE IF NOT EXISTS user (
  id BIGINT PRIMARY KEY UNIQUE NOT NULL AUTO_INCREMENT,
  firstname VARCHAR(255) NOT NULL,
  lastname VARCHAR(255) NOT NULL,
  gender VARCHAR(255) NOT NULL,
  mobile_number BIGINT UNIQUE NOT NULL,
  email VARCHAR(255) UNIQUE NOT NULL,
  location VARCHAR(255) NOT NULL,
  username VARCHAR(255) UNIQUE,
  password VARCHAR(255) UNIQUE,
  is_active BOOLEAN,
  date_created DATE,
  last_updated DATE
);

CREATE TABLE IF NOT EXISTS role (
  id BIGINT PRIMARY KEY UNIQUE NOT NULL AUTO_INCREMENT,
  role VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS permission (
  id BIGINT PRIMARY KEY UNIQUE NOT NULL AUTO_INCREMENT,
  permission VARCHAR(255)
);

CREATE TABLE IF NOT EXISTS user_role (
  user_id BIGINT,
  role_id BIGINT,
  PRIMARY KEY (user_id, role_id),
  FOREIGN KEY (user_id) REFERENCES user(id),
  FOREIGN KEY (role_id) REFERENCES role(id)
);

CREATE TABLE IF NOT EXISTS user_permission (
  user_id BIGINT,
  permission_id BIGINT,
  PRIMARY KEY (user_id, permission_id),
  FOREIGN KEY (user_id) REFERENCES user(id),
  FOREIGN KEY (permission_id) REFERENCES permission(id)
);

CREATE TABLE IF NOT EXISTS role_permissions (
    role_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    PRIMARY KEY (role_id, permission_id)
    );

CREATE TABLE IF NOT EXISTS user_excess_permissions (
    user_id BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME,
    PRIMARY KEY (user_id, permission_id)
    );

CREATE TABLE IF NOT EXISTS notification_template (
    id BIGINT PRIMARY KEY UNIQUE NOT NULL AUTO_INCREMENT,
    name VARCHAR(255) NOT NULL,
    type VARCHAR(255) NOT NULL,
    content LONGTEXT NOT NULL,
    email_subject LONGTEXT NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME
    );

CREATE TABLE IF NOT EXISTS otp_trace (
    id BIGINT PRIMARY KEY UNIQUE NOT NULL AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    otp BIGINT UNIQUE NOT NULL,
    type VARCHAR(255) NOT NULL,
    created_at DATETIME NOT NULL,
    updated_at DATETIME
    );

CREATE TABLE IF NOT EXISTS master_portfolio (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  del_unique_id varchar(255) NOT NULL,
  is_active bit(1) DEFAULT NULL,
  no_of_loan_accounts bigint NOT NULL,
  portfolio_name varchar(255) DEFAULT NULL,
  portfolio_number varchar(255) DEFAULT NULL,
  UNIQUE KEY(portfolio_number,portfolio_name)
);

CREATE TABLE IF NOT EXISTS portfolio_details (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  cut_off_date datetime(6) DEFAULT NULL,
  execution_date datetime(6) DEFAULT NULL,
  file_name varchar(255) DEFAULT NULL,
  file_path varchar(255) DEFAULT NULL,
  is_active bit(1) DEFAULT NULL,
  portfolio_name varchar(255) DEFAULT NULL,
  portfolio_number varchar(255) DEFAULT NULL,
  status varchar(255) DEFAULT NULL,
  total_accounts bigint DEFAULT NULL,
  version_name varchar(255) DEFAULT NULL,
  UNIQUE KEY(portfolio_number,portfolio_name)
);

CREATE TABLE IF NOT EXISTS port_borrower_details (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  unique_id varchar(255) DEFAULT NULL,
  address_kyc_document varchar(255) DEFAULT NULL,
  borrower_kyc_document varchar(255) DEFAULT NULL,
  borrower_name varchar(255) DEFAULT NULL,
  email_id varchar(255) DEFAULT NULL,
  del_loan_id bigint DEFAULT NULL,
  is_active bit(1) DEFAULT NULL,
  kyc_number varchar(255) DEFAULT NULL,
  lender_loan_id varchar(255) DEFAULT NULL,
  phone_number bigint DEFAULT NULL,
  zipcode VARCHAR(10) DEFAULT NULL,
  portfolio_name varchar(255) DEFAULT NULL,
  portfolio_number varchar(255) DEFAULT NULL,
  user_id bigint DEFAULT NULL,
  FOREIGN KEY (portfolio_number,portfolio_name) REFERENCES portfolio_details(portfolio_number,portfolio_name)
);

CREATE TABLE IF NOT EXISTS port_loan_details (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  amount_disburse decimal(19,2) DEFAULT NULL,
  initial_loan_amount decimal(19,2) DEFAULT NULL,
  is_active bit(1) DEFAULT NULL,
  loan_bank_account_details varchar(255) DEFAULT NULL,
  loan_disburse_date datetime(6) DEFAULT NULL,
  loan_interest decimal(19,2) DEFAULT NULL,
  loan_tenor decimal(19,2) DEFAULT NULL,
  portfolio_name varchar(255) DEFAULT NULL,
  portfolio_number varchar(255) DEFAULT NULL,
  user_id bigint DEFAULT NULL,
  utr_number varchar(255) DEFAULT NULL,
  FOREIGN KEY (portfolio_number,portfolio_name) REFERENCES portfolio_details(portfolio_number,portfolio_name)
);
CREATE TABLE IF NOT EXISTS port_loan_document (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  bureau_reporting tinyblob,
  email_attachment tinyblob,
  is_active bit(1) DEFAULT NULL,
  loan_document tinyblob,
  portfolio_name varchar(255) DEFAULT NULL,
  portfolio_number varchar(255) DEFAULT NULL,
  user_id bigint DEFAULT NULL,
  FOREIGN KEY (portfolio_number,portfolio_name) REFERENCES portfolio_details(portfolio_number,portfolio_name)
);
CREATE TABLE IF NOT EXISTS port_loan_outstanding (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  amount_outstanding_on_date decimal(19,2) DEFAULT NULL,
  dpd decimal(19,2) DEFAULT NULL,
  interest_value decimal(19,2) DEFAULT NULL,
  is_active bit(1) DEFAULT NULL,
  penal_interest_value decimal(19,2) DEFAULT NULL,
  portfolio_name varchar(255) DEFAULT NULL,
  portfolio_number varchar(255) DEFAULT NULL,
  pos_value decimal(19,2) DEFAULT NULL,
  user_id bigint DEFAULT NULL,
  FOREIGN KEY (portfolio_number,portfolio_name) REFERENCES portfolio_details(portfolio_number,portfolio_name)
);

CREATE TABLE IF NOT EXISTS port_other_info (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  any_legal_action varchar(255) DEFAULT NULL,
  bureau_reporting varchar(255) DEFAULT NULL,
  current_phone_number bigint DEFAULT NULL,
  current_postal_address varchar(255) DEFAULT NULL,
  family_income varchar(255) DEFAULT NULL,
  if_restructured_original_loan_details varchar(255) DEFAULT NULL,
  is_active bit(1) DEFAULT NULL,
  loan_document varchar(255) DEFAULT NULL,
  loan_purpose varchar(255) DEFAULT NULL,
  mail_loan_document varchar(255) DEFAULT NULL,
  no_of_emi_paid decimal(19,2) DEFAULT NULL,
  portfolio_name varchar(255) DEFAULT NULL,
  portfolio_number varchar(255) DEFAULT NULL,
  restructured varchar(255) DEFAULT NULL,
  user_id bigint DEFAULT NULL,
  FOREIGN KEY (portfolio_number,portfolio_name) REFERENCES portfolio_details(portfolio_number,portfolio_name)
);
CREATE TABLE IF NOT EXISTS port_payments_prior_cutoff_date (
  id bigint PRIMARY KEY NOT NULL AUTO_INCREMENT,
  each_payment_amount decimal(19,2) DEFAULT NULL,
  each_payment_date datetime(6) DEFAULT NULL,
  each_payment_mode varchar(255) DEFAULT NULL,
  each_payment_reference_number varchar(255) DEFAULT NULL,
  is_active bit(1) DEFAULT NULL,
  no_of_payments decimal(19,2) DEFAULT NULL,
  portfolio_name varchar(255) DEFAULT NULL,
  portfolio_number varchar(255) DEFAULT NULL,
  user_id bigint DEFAULT NULL,
  FOREIGN KEY (portfolio_number,portfolio_name) REFERENCES portfolio_details(portfolio_number,portfolio_name)
);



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

