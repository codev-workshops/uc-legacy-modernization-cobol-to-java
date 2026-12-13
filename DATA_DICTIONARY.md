# DATA_DICTIONARY.md — CardDemo Copybook Reference

All 30 copybooks in `app/cpy/`, grouped by business entity. Type legend:
`X(n)` = alphanumeric · `9(n)` = unsigned display numeric · `S9(n)V99` =
signed packed/zoned decimal with 2 implied decimals · `COMP` = binary ·
`COMP-3` = packed decimal. Record lengths (RECLN) include trailing FILLER.

---

## Entity: ACCOUNT

### `CVACT01Y.cpy` — `ACCOUNT-RECORD` (RECLN 300) — file `ACCTDAT` / `AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS`

| Field | PIC | Type | Business meaning | Validation rules |
|---|---|---|---|---|
| ACCT-ID | 9(11) | numeric key | Account identifier (primary key) | Must be supplied & numeric; matched to XREF-ACCT-ID (enforced in COACTUPC/COTRN02C) |
| ACCT-ACTIVE-STATUS | X(01) | flag | Account status (Y/N) | Y or N enforced by screen edit |
| ACCT-CURR-BAL | S9(10)V99 | decimal(12,2) | Current balance | Signed; updated by bill-pay (COBIL00C), posting (CBTRN02C) |
| ACCT-CREDIT-LIMIT | S9(10)V99 | decimal(12,2) | Credit limit | > 0; used by auth engine |
| ACCT-CASH-CREDIT-LIMIT | S9(10)V99 | decimal(12,2) | Cash-advance limit | ≤ credit limit by convention |
| ACCT-OPEN-DATE | X(10) | date (YYYY-MM-DD) | Account open date | Valid CCYYMMDD date (CSUTLDPY edit) |
| ACCT-EXPIRAION-DATE | X(10) | date | Account expiry (sic, typo in field name) | Valid date; ≥ open date |
| ACCT-REISSUE-DATE | X(10) | date | Reissue date | Valid date or empty |
| ACCT-CURR-CYC-CREDIT | S9(10)V99 | decimal(12,2) | Current-cycle credits | Signed |
| ACCT-CURR-CYC-DEBIT | S9(10)V99 | decimal(12,2) | Current-cycle debits | Signed |
| ACCT-ADDR-ZIP | X(10) | text | Billing ZIP | ZIP validated against CSLKPCDY state+zip table |
| ACCT-GROUP-ID | X(10) | key | Disclosure/interest group → DISCGRP key | Must exist in DISCGRP for interest calc |
| FILLER | X(178) | pad | — | — |

### `CVTRA01Y.cpy` — `TRAN-CAT-BAL-RECORD` (RECLN 50) — file `TCATBALF`

| Field | PIC | Business meaning | Validation rules |
|---|---|---|---|
| TRANCAT-ACCT-ID | 9(11) | Account ID (part of key) | — |
| TRANCAT-TYPE-CD | X(02) | Transaction type (key) | Must exist in TRANTYPE |
| TRANCAT-CD | 9(04) | Transaction category (key) | Must exist in TRANCATG |
| TRAN-CAT-BAL | S9(09)V99 | Running balance for that category | Updated by CBTRN02C; read by interest calc CBACT04C |

### `CVTRA02Y.cpy` — `DIS-GROUP-RECORD` (RECLN 50) — file `DISCGRP`

| Field | PIC | Business meaning | Validation rules |
|---|---|---|---|
| DIS-ACCT-GROUP-ID | X(10) | Account group (key) | Links ACCT-GROUP-ID |
| DIS-TRAN-TYPE-CD | X(02) | Transaction type (key) | — |
| DIS-TRAN-CAT-CD | 9(04) | Transaction category (key) | — |
| DIS-INT-RATE | S9(04)V99 | Interest/disclosure rate % | 0–99.99 |

---

## Entity: CUSTOMER

### `CVCUS01Y.cpy` — `CUSTOMER-RECORD` (RECLN 500) — file `CUSTDAT`

(Identical layout duplicated as `CUSTREC.cpy` used by statement writer CBSTM03A;
note `CUSTREC` names DOB `CUST-DOB-YYYYMMDD` vs `CUST-DOB-YYYY-MM-DD`.)

| Field | PIC | Business meaning | Validation rules |
|---|---|---|---|
| CUST-ID | 9(09) | Customer identifier (primary key) | Numeric; matched via XREF-CUST-ID |
| CUST-FIRST-NAME | X(25) | First name | Required; alphabetic on screen edit |
| CUST-MIDDLE-NAME | X(25) | Middle name | Optional |
| CUST-LAST-NAME | X(25) | Last name | Required |
| CUST-ADDR-LINE-1..3 | X(50) each | Address lines | Line 1 required |
| CUST-ADDR-STATE-CD | X(02) | US state code | Must be in CSLKPCDY state table |
| CUST-ADDR-COUNTRY-CD | X(03) | Country code | e.g. 'USA' |
| CUST-ADDR-ZIP | X(10) | ZIP code | First 2 digits validated vs state (CSLKPCDY); numeric US ZIP |
| CUST-PHONE-NUM-1/2 | X(15) | Phone numbers | Area code (first 3 digits) validated against NANPA list in CSLKPCDY |
| CUST-SSN | 9(09) | Social Security number | Numeric, 9 digits (PII) |
| CUST-GOVT-ISSUED-ID | X(20) | Government ID | Optional |
| CUST-DOB-YYYY-MM-DD | X(10) | Date of birth | Valid date, past date (EDIT-DATE-OF-BIRTH in CSUTLDPY) |
| CUST-EFT-ACCOUNT-ID | X(10) | EFT account | Optional |
| CUST-PRI-CARD-HOLDER-IND | X(01) | Primary cardholder flag | Y/N |
| CUST-FICO-CREDIT-SCORE | 9(03) | FICO score | 300–850 range implied |

---

## Entity: CARD

### `CVACT02Y.cpy` — `CARD-RECORD` (RECLN 150) — file `CARDDAT`

| Field | PIC | Business meaning | Validation rules |
|---|---|---|---|
| CARD-NUM | X(16) | Card number (primary key) | 16 digits; used as display key |
| CARD-ACCT-ID | 9(11) | Owning account | Must exist in ACCTDAT |
| CARD-CVV-CD | 9(03) | CVV (sensitive) | 3 digits |
| CARD-EMBOSSED-NAME | X(50) | Embossed cardholder name | Required |
| CARD-EXPIRAION-DATE | X(10) | Expiry date | Valid date |
| CARD-ACTIVE-STATUS | X(01) | Y/N active flag | Y or N |

### `CVACT03Y.cpy` — `CARD-XREF-RECORD` (RECLN 50) — file `CCXREF` + AIX `CXACAIX`

| Field | PIC | Business meaning | Validation rules |
|---|---|---|---|
| XREF-CARD-NUM | X(16) | Card number (primary key) | Links CARD-NUM |
| XREF-CUST-ID | 9(09) | Customer ID | Links CUST-ID |
| XREF-ACCT-ID | 9(11) | Account ID — also AIX alternate index `CXACAIX` | Links ACCT-ID |

### `CVCRD01Y.cpy` — `CC-WORK-AREAS` — card-screen commarea work structure

| Field | PIC | Business meaning |
|---|---|---|
| CCARD-AID | X(5) + 88s | Attention ID of last key (ENTER/CLEAR/PA1-2/PFK01-12) |
| CCARD-NEXT-PROG | X(8) | Program to XCTL to next (screen flow control) |
| CCARD-NEXT-MAPSET / CCARD-NEXT-MAP | X(7) | Next mapset/map |
| CCARD-ERROR-MSG | X(75) | Error text for screen |
| CCARD-RETURN-MSG | X(75) + 88 OFF | Return/status message |
| CC-ACCT-ID | X(11) REDEFINES 9(11) | Account ID passed between screens |
| CC-CARD-NUM | X(16) REDEFINES 9(16) | Card number passed between screens |
| CC-CUST-ID | X(09) REDEFINES 9(9) | Customer ID passed between screens |

---

## Entity: TRANSACTION

### `CVTRA05Y.cpy` — `TRAN-RECORD` (RECLN 350) — file `TRANSACT` (+AIX)

| Field | PIC | Business meaning | Validation rules |
|---|---|---|---|
| TRAN-ID | X(16) | Transaction ID (primary key) | Generated as `CD`+timestamp in COTRN02C |
| TRAN-TYPE-CD | X(02) | Type code → TRANTYPE | Must exist in TRANTYPE |
| TRAN-CAT-CD | 9(04) | Category → TRANCATG | Must exist in TRANCATG for type |
| TRAN-SOURCE | X(10) | Source channel (POS/ONLINE/etc.) | Free text |
| TRAN-DESC | X(100) | Description | Required |
| TRAN-AMT | S9(09)V99 | Amount | Non-zero; sign = debit/credit |
| TRAN-MERCHANT-ID | 9(09) | Merchant ID | Optional |
| TRAN-MERCHANT-NAME | X(50) | Merchant name | — |
| TRAN-MERCHANT-CITY | X(50) | Merchant city | — |
| TRAN-MERCHANT-ZIP | X(10) | Merchant ZIP | — |
| TRAN-CARD-NUM | X(16) | Card used | Must exist via XREF → valid account |
| TRAN-ORIG-TS | X(26) | Origination timestamp | YYYY-MM-DD-HH.MM.SS.ffffff |
| TRAN-PROC-TS | X(26) | Processing timestamp | set at posting |

### `CVTRA06Y.cpy` — `DALYTRAN-RECORD` (RECLN 350) — file `DALYTRAN.PS` (input feed)

Field-for-field mirror of CVTRA05Y with `DALYTRAN-` prefix — the daily
transaction feed record read by CBTRN01C/CBTRN02C.

### `CVTRA03Y.cpy` — `TRAN-TYPE-RECORD` (RECLN 60) — file `TRANTYPE`

| TRAN-TYPE | X(02) | Type code | reference key |
| TRAN-TYPE-DESC | X(50) | Type description | — |

### `CVTRA04Y.cpy` — `TRAN-CAT-RECORD` (RECLN 60) — file `TRANCATG`

| TRAN-TYPE-CD + TRAN-CAT-CD | X(02)+9(04) | Composite key | — |
| TRAN-CAT-TYPE-DESC | X(50) | Category description | — |

### `CVTRA07Y.cpy` — report layouts for CBTRN03C (Daily Transaction Report)

| Structure | Fields | Business meaning |
|---|---|---|
| REPORT-NAME-HEADER | REPT-SHORT/LONG-NAME, START/END-DATE | Report header with date range |
| TRANSACTION-DETAIL-REPORT | TRAN-REPORT-TRANS-ID, -ACCOUNT-ID, -TYPE-CD, -TYPE-DESC, -CAT-CD, -CAT-DESC, -SOURCE, -AMT (`PIC -ZZZ,ZZZ,ZZZ.ZZ`) | Edited detail line, joined type+category descriptions |
| TRANSACTION-HEADER-1/2 | literal column headings + dash ruler | Report column headers |
| REPORT-PAGE/ACCOUNT/GRAND-TOTALS | `PIC +ZZZ,ZZZ,ZZZ.ZZ` | Accumulator print lines |

### `COSTM01.CPY` — `TRNX-RECORD` — sorted-transaction layout for statements (CBSTM03A/B)

| Field | PIC | Business meaning |
|---|---|---|
| TRNX-KEY (TRNX-CARD-NUM + TRNX-ID) | X(16)+X(16) | Sort key: card then transaction |
| TRNX-TYPE-CD / TRNX-CAT-CD / TRNX-SOURCE / TRNX-DESC / TRNX-AMT / TRNX-MERCHANT-* / TRNX-ORIG-TS / TRNX-PROC-TS | mirror of CVTRA05Y | Statement line content (TRXFL.VSAM) |

---

## Entity: EXPORT (branch migration)

### `CVEXPORT.cpy` — `EXPORT-RECORD` (RECLN 500) — file `EXPORT.DATA`

| Field | PIC | Business meaning | Validation rules |
|---|---|---|---|
| EXPORT-REC-TYPE | X(1) | Record discriminator (C=customer, A=account, X=xref, T=transaction, D=card) | Drives REDEFINES selection in CBIMPORT |
| EXPORT-TIMESTAMP | X(26) REDEFINES → date+time | Extract timestamp | — |
| EXPORT-SEQUENCE-NUM | 9(9) COMP | Sequence within export | — |
| EXPORT-BRANCH-ID | X(4) | Source branch | — |
| EXPORT-REGION-CODE | X(5) | Region | — |
| EXPORT-RECORD-DATA | X(460) | Payload — REDEFINES below | — |
| EXPORT-CUSTOMER-DATA | REDEFINES | Customer payload (CUST fields; FICO COMP-3, addr/phone OCCURS) | Mirrors CVCUS01Y |
| EXPORT-ACCOUNT-DATA | REDEFINES | Account payload (balances COMP-3/COMP mix) | Mirrors CVACT01Y |
| EXPORT-TRANSACTION-DATA | REDEFINES | Transaction payload (amt COMP-3, merchant-id COMP) | Mirrors CVTRA05Y |
| EXPORT-CARD-XREF-DATA | REDEFINES | Xref payload (acct-id COMP) | Mirrors CVACT03Y |
| EXPORT-CARD-DATA | REDEFINES | Card payload | Mirrors CVACT02Y |

---

## Entity: SECURITY / USER

### `CSUSR01Y.cpy` — `SEC-USER-DATA` (RECLN 80) — file `USRSEC`

| Field | PIC | Business meaning | Validation rules |
|---|---|---|---|
| SEC-USR-ID | X(08) | User ID | Key; ≤8 chars; uppercase |
| SEC-USR-FNAME / LNAME | X(20) | Name | Required |
| SEC-USR-PWD | X(08) | Password (cleartext in file) | Required (PII — note for modernization) |
| SEC-USR-TYPE | X(01) | 'A' admin / 'U' user | enforced by signon routing |

### `UNUSED1Y.cpy` — `UNUSED-DATA` — duplicate of CSUSR01Y layout, unreferenced.

---

## Entity: IMS AUTHORIZATION (sub-app `app-authorization-ims-db2-mq/cpy/`)

| Copybook | Structure | Key fields | Meaning |
|---|---|---|---|
| `CCPAURQY` | auth request (MQ msg) | PA-RQ-AUTH-DATE/TIME, CARD-NUM, AUTH-TYPE, CARD-EXPIRY, MSG-TYPE/SOURCE, PROCESSING-CODE, TRANSACTION-AMT `+9(10).99`, MERCHANT-CAT/ID/NAME/CITY/STATE/ZIP, POS-ENTRY-MODE, ACQR-COUNTRY, TRANSACTION-ID | Incoming card-authorization request layout |
| `CCPAURLY` | auth reply (MQ msg) | PA-RL-CARD-NUM, TRANSACTION-ID, AUTH-ID-CODE, RESP-CODE, RESP-REASON, APPROVED-AMT | Authorization decision reply |
| `CCPAUERY` | ERROR-LOG-RECORD | ERR-DATE/TIME/APPLICATION/PROGRAM/LOCATION/LEVEL(88: L/I/W/C)/SUBSYSTEM(88: A/C/I/D/M/F)/CODE-1/2/MESSAGE/EVENT-KEY | Cross-subsystem error/event log |
| `CIPAUSMY` | IMS summary segment | PA-ACCT-ID COMP-3, CUST-ID, AUTH-STATUS, ACCOUNT-STATUS OCCURS 5, CREDIT/CASH-LIMIT COMP-3, CREDIT/CASH-BALANCE COMP-3, APPROVED/DECLINED counts COMP, APPROVED/DECLINED-AMT COMP-3 | PA summary segment (root) |
| `CIPAUDTY` | IMS detail segment | PA-AUTHORIZATION-KEY (date COMP-3 + time COMP-3), card/expiry/msg fields, AUTH-ID-CODE, RESP-CODE (88: '00'=approved), RESP-REASON, TRANSACTION-AMT/APPROVED-AMT COMP-3, merchant fields | PA detail segment (child) |
| `IMSFUNCS` | FUNC-CODES | FUNC-GU/GHU/GN/GHN/GNP/GHNP/REPL/ISRT/DLET, PARMCOUNT | DL/I call function literals |
| `PAUTBPCB`/`PASFLPCB`/`PADFLPCB` | PCB masks | DBDNAME, SEG-LEVEL, PCB-STATUS, PROCOPT, SEG-NAME, KEYFB | IMS PCB layouts for PAUTB/PASFL/PADFL |

## Entity: DB2 TRANSACTION TYPE (sub-app `app-transaction-type-db2/cpy/`)

| Copybook | Purpose |
|---|---|
| `CSDB2RPY` | Procedure copybook: `9998-PRIMING-QUERY` (SELECT 1 FROM SYSIBM.SYSDUMMY1 connectivity check) + `9999-FORMAT-DB2-MESSAGE` (DSNTIAC error formatting); EVALUATE on SQLCODE |
| `CSDB2RWY` | Working-storage: WS-DB2 flags/severity/message areas for the common Db2 error pattern |

---

## Shared / infrastructure copybooks (not entity data)

| Copybook | Contents | Used by |
|---|---|---|
| `COCOM01Y` | `CARDDEMO-COMMAREA` — session context passed on XCTL/RETURN: FROM/TO-TRANID+PROGRAM, USER-ID, USER-TYPE (88: A/U), PGM-CONTEXT (ENTER/REENTER), CUST-INFO (id+names), ACCT-INFO (id+status), CARD-NUM, LAST-MAP/MAPSET | All CICS programs |
| `COTTL01Y` | `CCDA-SCREEN-TITLE` — header literals ('AWS Mainframe Modernization', 'CardDemo', thank-you) | All screen pgms |
| `CSDAT01Y` | `WS-DATE-TIME` — current date/time/timestamp structures (curdate y/m/d + REDEFINES 9(8), MM/DD/YY, HH:MM:SS, full WS-TIMESTAMP 26 chars) | All screen pgms |
| `CSMSG01Y` | `CCDA-COMMON-MESSAGES` — thank-you + invalid-key literals | Screen pgms |
| `CSMSG02Y` | `ABEND-DATA` — abend code/culprit/reason/msg (was CABENDD.CPY) | Screen pgms |
| `CSSETATY` | Parameterized procedure fragment — set BMS attribute red + '*' when field flag NOT-OK/BLANK on re-enter (tokens TESTVAR1/SCRNVAR2/MAPNAME3 substituted by COPY ... REPLACING) | COACTUPC (×30), COTRTUPC |
| `CSSTRPFY` | Procedure `YYYY-STORE-PFKEY` — EVALUATE EIBAID → set CCARD-AID-* 88 flag | CICS pgms (via COPY REPLACING) |
| `CSLKPCDY` | Static lookup tables (1,318 lines): `VALID-PHONE-AREA-CODE` 88-value NANPA area-code list; US state codes; state→ZIP-first-2-digits | COACTUPC validation |
| `CSUTLDPY` | Procedure paragraphs `EDIT-DATE-CCYYMMDD`, `EDIT-YEAR-CCYY`, `EDIT-MONTH`, `EDIT-DAY`, `EDIT-DATE-OF-BIRTH` — full date validation with per-field flags + composed return messages | CICS pgms needing date edits |
| `CSUTLDWY` | Working-storage for CSUTLDPY — WS-EDIT-DATE-CCYYMMDD with century 88s (19/20), month/day 88 valid-ranges, flag bytes, severity/msg result block | paired with CSUTLDPY |
| `CODATECN` | `CODATECN-REC` — date-conversion in/out record, 88s for input types (YYYYMMDD/YYYY-MM-DD) and output types; used with COBDATFT assembler | CBACT01C |
| `COMEN02Y` | `CARDDEMO-MAIN-MENU-OPTIONS` — 11-option table (num, X(35) label, X(8) program, X(1) user-type) OCCURS 12: COACTVWC, COACTUPC, COCRDLIC, COCRDSLC, COCRDUPC, COTRN00C, COTRN01C, COTRN02C, CORPT00C, COBIL00C, COPAUS0C | COMEN01C |
| `COADM02Y` | `CARDDEMO-ADMIN-MENU-OPTIONS` — 6 options OCCURS 9: COUSR00C, COUSR01C, COUSR02C, COUSR03C, COTRTLIC, COTRTUPC | COADM01C |

## BMS map copybooks — `app/cpy-bms/` (generated DSECTs)

`COACTUP, COACTVW, COADM01, COBIL00, COCRDLI, COCRDSL, COCRDUP, COMEN01,
CORPT00, COSGN00, COTRN00, COTRN01, COTRN02, COUSR00–03` (+ `COPAU00/01`,
`COTRTLI/COTRTUP` in sub-app `cpy-bms/`). Each provides the symbolic map
structure (`<field>I` input / `<field>O` output / `<field>C` color /
`<field>A` attribute / `<field>L` length / `<field>F` flag) used by
`EXEC CICS SEND/RECEIVE MAP`.

## Cross-entity validation rules (inferred from code)

- **Key chain**: CUST-ID ← XREF-CUST-ID ; ACCT-ID ← XREF-ACCT-ID + CARD-ACCT-ID ; CARD-NUM ← XREF-CARD-NUM + TRAN-CARD-NUM. XREF is the sole many-to-one bridge; alternate index CXACAIX indexes xref by account.
- **Dates**: all entity dates validated by CSUTLDPY edits — 4-digit year, century ∈ {19,20}, month 1–12, day-range per month (28/29 Feb, 30, 31).
- **Money**: `S9(9)V99`–`S9(10)V99` display-signed; COMP-3 used only in export/IMS structures — a classic packed/unpacked conversion hazard for Java migration (`BigDecimal` + sign nibble semantics).
- **Status flags**: single-char Y/N or subsystem-specific codes (88-level values are the source of truth for enums).
- **Sensitive data**: CUST-SSN, SEC-USR-PWD (cleartext), CARD-CVV-CD — flag for encryption/tokenization in the Java target.
