# CardDemo Data Dictionary

Comprehensive data dictionary covering all **41 COBOL copybooks** in `codev-workshops/uc-legacy-modernization-cobol-to-java` (excluding generated BMS screen maps in `app/cpy-bms/`):
- **30 copybooks** in `app/cpy/`
- **9 copybooks** in `app/app-authorization-ims-db2-mq/cpy/`
- **2 copybooks** in `app/app-transaction-type-db2/cpy/`

---

## Table of Contents

1. [COBOL-to-Java Data Type & Storage Reference](#cobol-to-java-data-type--storage-reference)
2. [Complete Copybook Inventory (41 Files)](#complete-copybook-inventory-41-files)
3. [Entity 1: Account](#entity-1-account)
4. [Entity 2: Customer](#entity-2-customer)
5. [Entity 3: Card & Card Cross-Reference](#entity-3-card--card-cross-reference)
6. [Entity 4: Transaction](#entity-4-transaction)
7. [Entity 5: User & Security](#entity-5-user--security)
8. [Entity 6: Authorization (IMS / DB2 / MQ)](#entity-6-authorization-ims--db2--mq)
9. [Entity 7: Reference, Category & Lookup Data](#entity-7-reference-category--lookup-data)
10. [Entity 8: Multi-Record Export / Migration Layout](#entity-8-multi-record-export--migration-layout)
11. [Entity 9: CICS Commarea, Navigation & Menus](#entity-9-cics-commarea-navigation--menus)
12. [Entity 10: Date, Messaging, DB2 & Utility Copybooks](#entity-10-date-messaging-db2--utility-copybooks)
13. [Modernization Notes & Legacy Data Anomalies](#modernization-notes--legacy-data-anomalies)

---

## COBOL-to-Java Data Type & Storage Reference

All byte lengths follow **IBM Enterprise COBOL for z/OS** storage rules:

| COBOL Declaration | Storage Format | Byte Length Formula | Resolved Type | Recommended Java Type |
|---|---|---|---|---|
| `PIC X(n)` | EBCDIC Alphanumeric (`DISPLAY`) | `n` bytes | Fixed-length String | `String` |
| `PIC 9(n)` | Unsigned Zoned Decimal (`DISPLAY`) | `n` bytes | Unsigned Integer | `int` (≤9), `long` (10–18), or `String` (IDs/codes) |
| `PIC S9(n)V9(m)` | Signed Zoned Decimal (`DISPLAY`) | `n + m` bytes (`V` = 0 bytes; sign overpunched in last byte) | Signed Fixed-Point Decimal | `BigDecimal` |
| `PIC [S]9(n)[V9(m)] COMP-3` | Packed Decimal (BCD) | `floor((n + m) / 2) + 1` bytes | Packed Integer / Decimal | `int`/`long` or `BigDecimal` |
| `PIC [S]9(1..4) COMP` / `BINARY` / `COMP-5` | Binary Halfword (Big-Endian) | 2 bytes | 16-bit Integer | `short` / `int` |
| `PIC [S]9(5..9) COMP` / `BINARY` / `COMP-5` | Binary Fullword (Big-Endian) | 4 bytes | 32-bit Integer | `int` |
| `PIC [S]9(10..18) COMP` / `BINARY` / `COMP-5` | Binary Doubleword (Big-Endian) | 8 bytes | 64-bit Integer / Scaled Decimal | `long` / `BigDecimal` |
| `PIC +9(10).99`, `-ZZZ,ZZZ,ZZZ.ZZ`, `----9` | Numeric Edited (`DISPLAY`) | Exact count of edit characters | Formatted Display String | `String` (formatted `BigDecimal`/`int`) |
| `88 <name> VALUE ...` | Condition Name | 0 bytes (logical predicate on parent) | Boolean / Enum | `enum` / `boolean` |

---

## Complete Copybook Inventory (41 Files)

| # | Copybook | Directory | Entity / Section | Kind / Medium | Record Length | Referencing COBOL Programs |
|---:|---|---|---|---|---:|---|
| 1 | `CVACT01Y.cpy` | `app/cpy/` | Account | VSAM KSDS (`ACCTDAT`) | 300 B | `CBACT01C`, `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03A`, `CBTRN01C`, `CBTRN02C`, `COACCT01`, `COACTUPC`, `COACTVWC`, `COBIL00C`, `COPAUA0C`, `COPAUS0C`, `COTRN02C` |
| 2 | `CVCUS01Y.cpy` | `app/cpy/` | Customer | VSAM KSDS (`CUSTDAT`) | 500 B | `CBCUS01C`, `CBEXPORT`, `CBIMPORT`, `CBTRN01C`, `COACTUPC`, `COACTVWC`, `COCRDSLC`, `COCRDUPC`, `COPAUA0C`, `COPAUS0C` |
| 3 | `CUSTREC.cpy` | `app/cpy/` | Customer | VSAM KSDS (`CUSTDAT` alt) | 500 B | `CBSTM03A` |
| 4 | `CVACT02Y.cpy` | `app/cpy/` | Card | VSAM KSDS (`CARDDAT`) | 150 B | `CBACT02C`, `CBEXPORT`, `CBIMPORT`, `CBTRN01C`, `COACTVWC`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COPAUS0C`, `COTRTLIC` |
| 5 | `CVACT03Y.cpy` | `app/cpy/` | Card (XREF) | VSAM KSDS (`CXACAIX`/`CARDXREF`) | 50 B | `CBACT03C`, `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03A`, `CBTRN01C`, `CBTRN02C`, `CBTRN03C`, `COACTUPC`, `COACTVWC`, `COBIL00C`, `COPAUA0C`, `COPAUS0C`, `COTRN02C` |
| 6 | `CVTRA05Y.cpy` | `app/cpy/` | Transaction | VSAM KSDS (`TRANSACT`) | 350 B | `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBTRN01C`, `CBTRN02C`, `CBTRN03C`, `COBIL00C`, `CORPT00C`, `COTRN00C`, `COTRN01C`, `COTRN02C` |
| 7 | `CVTRA06Y.cpy` | `app/cpy/` | Transaction | Sequential (`DALYTRAN`) | 350 B | `CBTRN01C`, `CBTRN02C` |
| 8 | `COSTM01.CPY` | `app/cpy/` | Transaction | Sequential (`TRNXFILE` stmt) | 350 B | `CBSTM03A` |
| 9 | `CVTRA01Y.cpy` | `app/cpy/` | Transaction | VSAM KSDS (`TCATBALF`) | 50 B | `CBACT04C`, `CBTRN02C` |
| 10 | `CVTRA07Y.cpy` | `app/cpy/` | Transaction | Print Report (`DALYREPT`) | 112–133 B | `CBTRN03C` |
| 11 | `CSUSR01Y.cpy` | `app/cpy/` | User / Security | VSAM KSDS (`USRSEC`) | 80 B | `COACTUPC`, `COACTVWC`, `COADM01C`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COMEN01C`, `COSGN00C`, `COTRTLIC`, `COTRTUPC`, `COUSR00C`, `COUSR01C`, `COUSR02C`, `COUSR03C` |
| 12 | `UNUSED1Y.cpy` | `app/cpy/` | User / Security | Unused (`USRSEC` copy) | 80 B | *(none)* |
| 13 | `CIPAUSMY.cpy` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | IMS Root Segment (`PAUTSUM0`) | 100 B | `CBPAUP0C`, `COPAUA0C`, `COPAUS0C`, `COPAUS1C`, `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL` |
| 14 | `CIPAUDTY.cpy` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | IMS Child Segment (`PAUTDTL1`) | 200 B | `CBPAUP0C`, `COPAUA0C`, `COPAUS0C`, `COPAUS1C`, `COPAUS2C`, `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL` |
| 15 | `CCPAURQY.cpy` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | MQ Request Message | 153 B | `COPAUA0C` |
| 16 | `CCPAURLY.cpy` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | MQ Reply Message | 57 B | `COPAUA0C` |
| 17 | `CCPAUERY.cpy` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | Error Log Record | 122 B | `COPAUA0C` |
| 18 | `IMSFUNCS.cpy` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | IMS DL/I Function Codes | 40 B | `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL` |
| 19 | `PADFLPCB.CPY` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | IMS PCB Mask (GSAM Detail) | 291 B | `DBUNLDGS` |
| 20 | `PASFLPCB.CPY` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | IMS PCB Mask (GSAM Summary) | 136 B | `DBUNLDGS` |
| 21 | `PAUTBPCB.CPY` | `app/app-authorization-ims-db2-mq/cpy/` | Authorization | IMS PCB Mask (Auth DB) | 291 B | `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL` |
| 22 | `CVTRA02Y.cpy` | `app/cpy/` | Reference / Category | VSAM KSDS (`DISCGRP`) | 50 B | `CBACT04C` |
| 23 | `CVTRA03Y.cpy` | `app/cpy/` | Reference / Category | VSAM KSDS (`TRANTYPE`) | 60 B | `CBTRN03C` |
| 24 | `CVTRA04Y.cpy` | `app/cpy/` | Reference / Category | VSAM KSDS (`TRANCATG`) | 60 B | `CBTRN03C` |
| 25 | `CSLKPCDY.cpy` | `app/cpy/` | Reference / Category | Working-Storage Lookup Tables | 9 B (3 items) | `COACTUPC` |
| 26 | `CVEXPORT.cpy` | `app/cpy/` | Export / Migration | Sequential Multi-Record File | 500 B | `CBEXPORT`, `CBIMPORT` |
| 27 | `COCOM01Y.cpy` | `app/cpy/` | Commarea / Menu | CICS COMMAREA | 160 B | 21 online CICS programs (`COSGN00C`, `COMEN01C`, `COADM01C`, `COACT*`, `COCRD*`, `COTRN*`, `COUSR*`, `COBIL00C`, `CORPT00C`, `COPAUS0C`, `COPAUS1C`, `COTRTLIC`, `COTRTUPC`) |
| 28 | `CVCRD01Y.cpy` | `app/cpy/` | Commarea / Menu | CICS Screen Work Area | 213 B | `COACTUPC`, `COACTVWC`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COTRTLIC`, `COTRTUPC` |
| 29 | `COMEN02Y.cpy` | `app/cpy/` | Commarea / Menu | Main Menu Options Table | 508 B (552 B redef) | `COMEN01C` |
| 30 | `COADM02Y.cpy` | `app/cpy/` | Commarea / Menu | Admin Menu Options Table | 272 B (405 B redef) | `COADM01C` |
| 31 | `COTTL01Y.cpy` | `app/cpy/` | Commarea / Menu | Screen Header Titles | 120 B | 21 online CICS programs |
| 32 | `CODATECN.cpy` | `app/cpy/` | Date / Utility | Date Conversion Commarea | 80 B | `CBACT01C` |
| 33 | `CSDAT01Y.cpy` | `app/cpy/` | Date / Utility | Current Date/Time Work Area | 58 B | 21 online CICS programs |
| 34 | `CSUTLDWY.cpy` | `app/cpy/` | Date / Utility | Date Validation Work Area | 115 B | `COACTUPC`, `COTRTUPC` |
| 35 | `CSUTLDPY.cpy` | `app/cpy/` | Date / Utility | Procedure Division Copybook | N/A | `COACTUPC` |
| 36 | `CSMSG01Y.cpy` | `app/cpy/` | Messaging / Utility | Common CICS Messages | 100 B | 21 online CICS programs |
| 37 | `CSMSG02Y.cpy` | `app/cpy/` | Messaging / Utility | Abend Work Area | 134 B | `COACTUPC`, `COACTVWC`, `COCRDSLC`, `COCRDUPC`, `COPAUS0C`, `COPAUS1C`, `COTRTUPC` |
| 38 | `CSSETATY.cpy` | `app/cpy/` | Messaging / Utility | Procedure Division Template | N/A | `COACTUPC`, `COTRTUPC` |
| 39 | `CSSTRPFY.cpy` | `app/cpy/` | Messaging / Utility | Procedure Division Copybook | N/A | `COACTUPC`, `COACTVWC`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COTRTLIC`, `COTRTUPC` |
| 40 | `CSDB2RWY.cpy` | `app/app-transaction-type-db2/cpy/` | DB2 Utility | DB2 Working Storage | 817 B | `COTRTLIC` (`EXEC SQL INCLUDE`) |
| 41 | `CSDB2RPY.cpy` | `app/app-transaction-type-db2/cpy/` | DB2 Utility | DB2 Procedure Copybook | N/A | `COTRTLIC` (`EXEC SQL INCLUDE`) |

---

## Entity 1: Account

### `CVACT01Y.cpy` — `ACCOUNT-RECORD`
- **Path**: `app/cpy/CVACT01Y.cpy`
- **Storage**: VSAM KSDS (`ACCTDAT`), Primary Key: `ACCT-ID` (11 bytes), Total Record Length: **300 bytes**
- **Referencing Programs**: `CBACT01C`, `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03A`, `CBTRN01C`, `CBTRN02C`, `COACCT01`, `COACTUPC`, `COACTVWC`, `COBIL00C`, `COPAUA0C`, `COPAUS0C`, `COTRN02C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules (88-Levels & Program Logic) |
|---:|---|---|---|---:|---|---|
| 01 | `ACCOUNT-RECORD` | Group | Record (`Account`) | 300 | Master credit card account record | — |
| 05 | `ACCT-ID` | `PIC 9(11)` | Unsigned Zoned Int (`long` / `String`) | 11 | Unique 11-digit account identifier (VSAM primary key) | `COACTUPC` (`1210-EDIT-ACCOUNT`): required, all numeric, non-zero (`> 0`). `COCRDUPC` (`1210-EDIT-ACCOUNT`): 11-digit numeric when supplied. |
| 05 | `ACCT-ACTIVE-STATUS` | `PIC X(01)` | String (`char`/`enum`) | 1 | Account active flag (`Y` = Active, `N` = Closed/Inactive) | `COACTUPC` (`1220-EDIT-YESNO`): mandatory; must be `'Y'` or `'N'` (`FLG-YES-NO-ISVALID`). |
| 05 | `ACCT-CURR-BAL` | `PIC S9(10)V99` | Signed Zoned Decimal (`BigDecimal(12,2)`) | 12 | Current account balance (positive = amount owed) | `COACTUPC` (`1250-EDIT-SIGNED-9V2`): required, valid signed decimal. `COBIL00C`: must be `> 0` to process bill payment (`ACCT-CURR-BAL <= ZEROS` rejected with "You have nothing to pay..."). `CBTRN02C`: updated on daily posting. |
| 05 | `ACCT-CREDIT-LIMIT` | `PIC S9(10)V99` | Signed Zoned Decimal (`BigDecimal(12,2)`) | 12 | Total credit line assigned to the account | `COACTUPC` (`1250-EDIT-SIGNED-9V2`): required, valid signed decimal. `CBTRN02C` (`1500-B-LOOKUP-ACCT`): daily posting rejects transaction as `OVERLIMIT TRANSACTION` if `ACCT-CREDIT-LIMIT < (ACCT-CURR-CYC-CREDIT - ACCT-CURR-CYC-DEBIT + DALYTRAN-AMT)`. `COPAUA0C`: declines auth (`4100`) if `WS-TRANSACTION-AMT > (ACCT-CREDIT-LIMIT - ACCT-CURR-BAL)`. |
| 05 | `ACCT-CASH-CREDIT-LIMIT` | `PIC S9(10)V99` | Signed Zoned Decimal (`BigDecimal(12,2)`) | 12 | Cash advance sub-limit | `COACTUPC` (`1250-EDIT-SIGNED-9V2`): required, valid signed decimal. |
| 05 | `ACCT-OPEN-DATE` | `PIC X(10)` | String (`LocalDate`, `YYYY-MM-DD`) | 10 | Date account was opened | `COACTUPC`: validated via `EDIT-DATE-CCYYMMDD` (`CSUTLDPY`): century `19` or `20`, month `01–12`, valid calendar day (including leap-year check), verified via LE service `CSUTLDTC`. |
| 05 | `ACCT-EXPIRAION-DATE` | `PIC X(10)` | String (`LocalDate`, `YYYY-MM-DD`) | 10 | Account expiration date *(legacy typo: missing `T`)* | `COACTUPC`: validated via `EDIT-DATE-CCYYMMDD`. `CBTRN02C` (`1500-B-LOOKUP-ACCT`): daily posting rejects transaction (`TRANSACTION RECEIVED AFTER ACCT EXPIRATION`) if `ACCT-EXPIRAION-DATE < DALYTRAN-ORIG-TS(1:10)`. |
| 05 | `ACCT-REISSUE-DATE` | `PIC X(10)` | String (`LocalDate`, `YYYY-MM-DD`) | 10 | Date account/card was last reissued | `COACTUPC`: validated via `EDIT-DATE-CCYYMMDD`. |
| 05 | `ACCT-CURR-CYC-CREDIT` | `PIC S9(10)V99` | Signed Zoned Decimal (`BigDecimal(12,2)`) | 12 | Cumulative credit (positive) transactions in current billing cycle | `COACTUPC` (`1250-EDIT-SIGNED-9V2`): required, valid signed decimal. `CBTRN02C`: incremented when `DALYTRAN-AMT >= 0`. Reset to 0 in `CBACT04C` after interest posting. |
| 05 | `ACCT-CURR-CYC-DEBIT` | `PIC S9(10)V99` | Signed Zoned Decimal (`BigDecimal(12,2)`) | 12 | Cumulative debit/refund (negative) transactions in current billing cycle | `COACTUPC` (`1250-EDIT-SIGNED-9V2`): required, valid signed decimal. `CBTRN02C`: accumulated when `DALYTRAN-AMT < 0`. Reset to 0 in `CBACT04C`. |
| 05 | `ACCT-ADDR-ZIP` | `PIC X(10)` | String | 10 | Account billing ZIP / postal code | `COACTUPC`: synced with customer ZIP (`1245-EDIT-NUM-REQD` + `1280-EDIT-US-STATE-ZIP-CD` state/ZIP prefix cross-check). |
| 05 | `ACCT-GROUP-ID` | `PIC X(10)` | String | 10 | Disclosure / interest rate group identifier (FK to `CVTRA02Y.DIS-ACCT-GROUP-ID`) | `CBACT04C` (`1200-GET-INTEREST-RATE`): looked up in `DISCGRP`; falls back to `'DEFAULT'` if not found (status `'23'`). |
| 05 | `FILLER` | `PIC X(178)` | Reserved Bytes | 178 | Unused padding to 300-byte record length | — |

> **Related Account Structures**:
> - `CVEXPORT.cpy` → `EXPORT-ACCOUNT-DATA` (`REDEFINES EXPORT-RECORD-DATA`, `EXPORT-REC-TYPE = 'A'`): stores `EXP-ACCT-CURR-BAL` and `EXP-ACCT-CASH-CREDIT-LIMIT` as `COMP-3` (7 B each) and `EXP-ACCT-CURR-CYC-DEBIT` as `COMP` (8 B). See [Entity 8](#entity-8-multi-record-export--migration-layout).
> - `CVTRA01Y.cpy` → `TRAN-CAT-BAL-RECORD`: per-account, per-transaction-type/category balance. See [Entity 4](#entity-4-transaction).

---

## Entity 2: Customer

### `CVCUS01Y.cpy` — `CUSTOMER-RECORD`
- **Path**: `app/cpy/CVCUS01Y.cpy`
- **Storage**: VSAM KSDS (`CUSTDAT`), Primary Key: `CUST-ID` (9 bytes), Total Record Length: **500 bytes**
- **Referencing Programs**: `CBCUS01C`, `CBEXPORT`, `CBIMPORT`, `CBTRN01C`, `COACTUPC`, `COACTVWC`, `COCRDSLC`, `COCRDUPC`, `COPAUA0C`, `COPAUS0C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules (88-Levels & Program Logic) |
|---:|---|---|---|---:|---|---|
| 01 | `CUSTOMER-RECORD` | Group | Record (`Customer`) | 500 | Master customer profile record | — |
| 05 | `CUST-ID` | `PIC 9(09)` | Unsigned Zoned Int (`int`/`long`) | 9 | Unique 9-digit customer identifier (VSAM primary key) | Numeric, non-zero; linked via `CVACT03Y.XREF-CUST-ID`. |
| 05 | `CUST-FIRST-NAME` | `PIC X(25)` | String | 25 | Customer first name | `COACTUPC` (`1225-EDIT-ALPHA-REQD`): mandatory; alphabetic characters and spaces only. |
| 05 | `CUST-MIDDLE-NAME` | `PIC X(25)` | String | 25 | Customer middle name | `COACTUPC` (`1235-EDIT-ALPHA-OPT`): optional; if supplied, alphabetic characters and spaces only. |
| 05 | `CUST-LAST-NAME` | `PIC X(25)` | String | 25 | Customer last name | `COACTUPC` (`1225-EDIT-ALPHA-REQD`): mandatory; alphabetic characters and spaces only. |
| 05 | `CUST-ADDR-LINE-1` | `PIC X(50)` | String | 50 | Street address line 1 | `COACTUPC` (`1215-EDIT-MANDATORY`): mandatory (cannot be spaces or `LOW-VALUES`). |
| 05 | `CUST-ADDR-LINE-2` | `PIC X(50)` | String | 50 | Street address line 2 (apt/suite) | Optional in `COACTUPC`. |
| 05 | `CUST-ADDR-LINE-3` | `PIC X(50)` | String | 50 | City (used as City field on `COACTUPC` screen) | `COACTUPC` (`1225-EDIT-ALPHA-REQD`): mandatory; alphabetic characters and spaces only. |
| 05 | `CUST-ADDR-STATE-CD` | `PIC X(02)` | String (US State Code) | 2 | 2-letter US state/territory code | `COACTUPC` (`1225-EDIT-ALPHA-REQD` + `1270-EDIT-US-STATE-CD`): mandatory, alpha, must match `VALID-US-STATE-CODE` (56 codes in `CSLKPCDY`). |
| 05 | `CUST-ADDR-COUNTRY-CD` | `PIC X(03)` | String (ISO-3166 Alpha-3) | 3 | 3-letter country code (e.g., `USA`) | `COACTUPC` (`1225-EDIT-ALPHA-REQD`): mandatory; alphabetic only. |
| 05 | `CUST-ADDR-ZIP` | `PIC X(10)` | String | 10 | Postal / ZIP code | `COACTUPC` (`1245-EDIT-NUM-REQD` + `1280-EDIT-US-STATE-ZIP-CD`): mandatory, all numeric, non-zero; `STATE-CD + ZIP(1:2)` must match `VALID-US-STATE-ZIP-CD2-COMBO` (240 combos in `CSLKPCDY`). |
| 05 | `CUST-PHONE-NUM-1` | `PIC X(15)` | String (`(XXX)XXX-XXXX`) | 15 | Primary phone number | `COACTUPC` (`1260-EDIT-US-PHONE-NUM`): area code (3 digits, non-zero, in `VALID-GENERAL-PURP-CODE` — 410 NANPA codes in `CSLKPCDY`), prefix (3 digits, non-zero), line number (4 digits, non-zero). |
| 05 | `CUST-PHONE-NUM-2` | `PIC X(15)` | String (`(XXX)XXX-XXXX`) | 15 | Secondary phone number | `COACTUPC` (`1260-EDIT-US-PHONE-NUM`): optional; if supplied, same area-code/prefix/line validation as `CUST-PHONE-NUM-1`. |
| 05 | `CUST-SSN` | `PIC 9(09)` | Unsigned Zoned Int (`String(9)`) | 9 | US Social Security Number (PII) | `COACTUPC` (`1265-EDIT-US-SSN`): 3 parts (3-2-4), all numeric & non-zero; Part 1 must NOT be `000`, `666`, or `900–999` (`INVALID-SSN-PART1`). |
| 05 | `CUST-GOVT-ISSUED-ID` | `PIC X(20)` | String | 20 | Government-issued ID (driver's license / passport) | Optional alphanumeric in `COACTUPC`. |
| 05 | `CUST-DOB-YYYY-MM-DD` | `PIC X(10)` | String (`LocalDate`, `YYYY-MM-DD`) | 10 | Date of birth | `COACTUPC`: validated via `EDIT-DATE-CCYYMMDD` + `EDIT-DATE-OF-BIRTH` (`CSUTLDPY`): valid calendar date and strictly in the past (`WS-CURRENT-DATE-BINARY > WS-EDIT-DATE-BINARY`). |
| 05 | `CUST-EFT-ACCOUNT-ID` | `PIC X(10)` | String | 10 | Linked EFT bank account identifier | `COACTUPC` (`1245-EDIT-NUM-REQD`): mandatory, all numeric, non-zero. |
| 05 | `CUST-PRI-CARD-HOLDER-IND` | `PIC X(01)` | String (`boolean`/`char`) | 1 | Primary cardholder indicator (`Y`/`N`) | `COACTUPC` (`1220-EDIT-YESNO`): mandatory; must be `'Y'` or `'N'`. |
| 05 | `CUST-FICO-CREDIT-SCORE` | `PIC 9(03)` | Unsigned Zoned Int (`int`) | 3 | FICO credit score | `COACTUPC` (`1245-EDIT-NUM-REQD` + `1275-EDIT-FICO-SCORE`): mandatory, numeric, must be between `300` and `850` inclusive. |
| 05 | `FILLER` | `PIC X(168)` | Reserved Bytes | 168 | Unused padding to 500-byte record length | — |

### `CUSTREC.cpy` — `CUSTOMER-RECORD` (Statement Batch Variant)
- **Path**: `app/cpy/CUSTREC.cpy`
- **Storage**: VSAM KSDS (`CUSTDAT`), Total Record Length: **500 bytes**
- **Referencing Programs**: `CBSTM03A`
- **Layout & Differences vs `CVCUS01Y.cpy`**: Byte-for-byte identical to `CVCUS01Y.cpy` (all 19 fields, same PIC clauses and byte offsets, 500 bytes total), with one field rename:
  - Level `05` `CUST-DOB-YYYYMMDD` (`PIC X(10)`, 10 B) instead of `CUST-DOB-YYYY-MM-DD`. (Despite the name, it still holds the 10-byte `YYYY-MM-DD` value from `CUSTDAT`.)

> **Related Customer Structure**: `CVEXPORT.cpy` → `EXPORT-CUSTOMER-DATA` (`EXPORT-REC-TYPE = 'C'`) compacts `EXP-CUST-ID` to `PIC 9(09) COMP` (4 B), `EXP-CUST-FICO-CREDIT-SCORE` to `PIC 9(03) COMP-3` (2 B), and uses `OCCURS 3 TIMES` for address lines and `OCCURS 2 TIMES` for phone numbers.

---

## Entity 3: Card & Card Cross-Reference

### `CVACT02Y.cpy` — `CARD-RECORD`
- **Path**: `app/cpy/CVACT02Y.cpy`
- **Storage**: VSAM KSDS (`CARDDAT`), Primary Key: `CARD-NUM` (16 bytes), Alternate Index: `CARD-ACCT-ID` (`CARDAIX`), Total Record Length: **150 bytes**
- **Referencing Programs**: `CBACT02C`, `CBEXPORT`, `CBIMPORT`, `CBTRN01C`, `COACTVWC`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COPAUS0C`, `COTRTLIC`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules (88-Levels & Program Logic) |
|---:|---|---|---|---:|---|---|
| 01 | `CARD-RECORD` | Group | Record (`Card`) | 150 | Credit card master record | — |
| 05 | `CARD-NUM` | `PIC X(16)` | String (16-digit PAN) | 16 | 16-digit credit card number (VSAM primary key) | `COCRDUPC` (`1220-EDIT-CARD`): mandatory, 16-digit numeric, non-zero. |
| 05 | `CARD-ACCT-ID` | `PIC 9(11)` | Unsigned Zoned Int (`long`/`String`) | 11 | Owning account ID (FK to `CVACT01Y.ACCT-ID`; AIX key) | `COCRDUPC` (`1210-EDIT-ACCOUNT`): mandatory, 11-digit numeric, non-zero. |
| 05 | `CARD-CVV-CD` | `PIC 9(03)` | Unsigned Zoned Int (`String(3)`) | 3 | 3-digit Card Verification Value (CVV) | Numeric 3-digit code; read-only on `COCRDUPC` update screen. |
| 05 | `CARD-EMBOSSED-NAME` | `PIC X(50)` | String | 50 | Cardholder name embossed on the physical card | `COCRDUPC` (`1230-EDIT-NAME`): mandatory (not spaces/zeros/`LOW-VALUES`); alphabetic characters and spaces only (`WS-NAME-MUST-BE-ALPHA`). |
| 05 | `CARD-EXPIRAION-DATE` | `PIC X(10)` | String (`LocalDate`, `YYYY-MM-DD`) | 10 | Card expiration date *(legacy typo: missing `T`)* | `COCRDUPC` (`1250-EDIT-EXPIRY-MON` & `1260-EDIT-EXPIRY-YEAR`): month must be `01–12` (`VALID-MONTH`), year must be `1950–2099` (`VALID-YEAR`); day preserved from existing record. |
| 05 | `CARD-ACTIVE-STATUS` | `PIC X(01)` | String (`char`/`boolean`) | 1 | Card active indicator (`Y` = Active, `N` = Inactive) | `COCRDUPC` (`1240-EDIT-CARDSTATUS`): mandatory; must be `'Y'` or `'N'` (`FLG-YES-NO-VALID`). |
| 05 | `FILLER` | `PIC X(59)` | Reserved Bytes | 59 | Unused padding to 150-byte record length | — |

### `CVACT03Y.cpy` — `CARD-XREF-RECORD`
- **Path**: `app/cpy/CVACT03Y.cpy`
- **Storage**: VSAM KSDS (`CARDXREF`), Primary Key: `XREF-CARD-NUM` (16 bytes), Alternate Index: `XREF-ACCT-ID` (`CXACAIX`), Total Record Length: **50 bytes**
- **Referencing Programs**: `CBACT03C`, `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03A`, `CBTRN01C`, `CBTRN02C`, `CBTRN03C`, `COACTUPC`, `COACTVWC`, `COBIL00C`, `COPAUA0C`, `COPAUS0C`, `COTRN02C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules (88-Levels & Program Logic) |
|---:|---|---|---|---:|---|---|
| 01 | `CARD-XREF-RECORD` | Group | Record (`CardXref`) | 50 | Cross-reference linking Card, Customer, and Account | — |
| 05 | `XREF-CARD-NUM` | `PIC X(16)` | String | 16 | Credit card number (VSAM primary key; FK to `CVACT02Y`) | `CBTRN02C` (`1500-A-LOOKUP-XREF`): missing key rejects daily transaction (`INVALID CARD NUMBER FOUND`). `COTRN02C`: numeric 16-digit lookup. `COPAUA0C`: missing key declines auth (`3100`). |
| 05 | `XREF-CUST-ID` | `PIC 9(09)` | Unsigned Zoned Int (`int`/`long`) | 9 | Customer ID (FK to `CVCUS01Y.CUST-ID`) | Used by `COACTVWC`, `COACTUPC`, `COPAUA0C`, `CBSTM03A` to locate customer record. |
| 05 | `XREF-ACCT-ID` | `PIC 9(11)` | Unsigned Zoned Int (`long`) | 11 | Account ID (AIX key `CXACAIX`; FK to `CVACT01Y.ACCT-ID`) | `COTRN02C`: numeric 11-digit lookup when account ID entered instead of card number. |
| 05 | `FILLER` | `PIC X(14)` | Reserved Bytes | 14 | Unused padding to 50-byte record length | — |

---

## Entity 4: Transaction

### `CVTRA05Y.cpy` — `TRAN-RECORD`
- **Path**: `app/cpy/CVTRA05Y.cpy`
- **Storage**: VSAM KSDS (`TRANSACT`), Primary Key: `TRAN-ID` (16 bytes), Total Record Length: **350 bytes**
- **Referencing Programs**: `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBTRN01C`, `CBTRN02C`, `CBTRN03C`, `COBIL00C`, `CORPT00C`, `COTRN00C`, `COTRN01C`, `COTRN02C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules (88-Levels & Program Logic) |
|---:|---|---|---|---:|---|---|
| 01 | `TRAN-RECORD` | Group | Record (`Transaction`) | 350 | Posted credit card transaction record | — |
| 05 | `TRAN-ID` | `PIC X(16)` | String | 16 | Unique 16-char transaction ID (VSAM primary key) | `COTRN02C` / `COBIL00C`: auto-generated by reading highest `TRAN-ID` (`STARTBR` with `HIGH-VALUES`, `READPREV`) and incrementing by 1. |
| 05 | `TRAN-TYPE-CD` | `PIC X(02)` | String (FK to `CVTRA03Y`) | 2 | Transaction type code (e.g., `'01'` Purchase, `'02'` Payment) | `COTRN02C`: mandatory, numeric. `COBIL00C`: hardcoded to `'02'` for bill payments. |
| 05 | `TRAN-CAT-CD` | `PIC 9(04)` | Unsigned Zoned Int (`int`) | 4 | Transaction category code (FK to `CVTRA04Y`) | `COTRN02C`: mandatory, numeric. `COBIL00C`: hardcoded to `2` (`0002`). |
| 05 | `TRAN-SOURCE` | `PIC X(10)` | String | 10 | Originating channel/system (e.g., `'POS TERM'`, `'ONLINE'`, `'System'`) | `COTRN02C`: mandatory (non-empty). `COBIL00C`: `'POS TERM'`. `CBACT04C`: `'System'` for interest postings. |
| 05 | `TRAN-DESC` | `PIC X(100)` | String | 100 | Free-text transaction description | `COTRN02C`: mandatory (non-empty). `COBIL00C`: `'BILL PAYMENT - ONLINE'`. |
| 05 | `TRAN-AMT` | `PIC S9(09)V99` | Signed Zoned Decimal (`BigDecimal(11,2)`) | 11 | Transaction amount (signed) | `COTRN02C`: mandatory; input format strictly `[+-]99999999.99` (12 chars). `CBTRN02C`: checked against `ACCT-CREDIT-LIMIT`. |
| 05 | `TRAN-MERCHANT-ID` | `PIC 9(09)` | Unsigned Zoned Int (`int`/`long`) | 9 | Merchant numeric identifier | `COTRN02C`: mandatory, all numeric. `COBIL00C`: `999999999`. |
| 05 | `TRAN-MERCHANT-NAME` | `PIC X(50)` | String | 50 | Merchant DBA name | `COTRN02C`: mandatory (non-empty). |
| 05 | `TRAN-MERCHANT-CITY` | `PIC X(50)` | String | 50 | Merchant city | `COTRN02C`: mandatory (non-empty). |
| 05 | `TRAN-MERCHANT-ZIP` | `PIC X(10)` | String | 10 | Merchant postal/ZIP code | `COTRN02C`: mandatory (non-empty). |
| 05 | `TRAN-CARD-NUM` | `PIC X(16)` | String (FK to `CVACT02Y`) | 16 | Card number used for transaction | `COTRN02C`: validated against `CARDXREF` (either card number or account ID must resolve). |
| 05 | `TRAN-ORIG-TS` | `PIC X(26)` | String (`LocalDateTime`, `YYYY-MM-DD-HH.MM.SS.SSSSSS`) | 26 | Transaction origination timestamp | `COTRN02C`: mandatory; date part validated as `YYYY-MM-DD` and verified via `CSUTLDTC` (`SEV-CD = '0000'` or `MSG-NUM = '2513'`). |
| 05 | `TRAN-PROC-TS` | `PIC X(26)` | String (`LocalDateTime`) | 26 | Transaction posting/processing timestamp | `COTRN02C`: mandatory; date part validated as `YYYY-MM-DD` via `CSUTLDTC`. `CBTRN02C`: populated with current DB2-style timestamp on posting. |
| 05 | `FILLER` | `PIC X(20)` | Reserved Bytes | 20 | Unused padding to 350-byte record length | — |

### `CVTRA06Y.cpy` — `DALYTRAN-RECORD`
- **Path**: `app/cpy/CVTRA06Y.cpy`
- **Storage**: Sequential File (`DALYTRAN`), Total Record Length: **350 bytes**
- **Referencing Programs**: `CBTRN01C`, `CBTRN02C`
- **Layout**: Byte-for-byte identical to `CVTRA05Y.cpy` (`TRAN-RECORD`), with field prefix `DALYTRAN-` instead of `TRAN-`:
  - `01 DALYTRAN-RECORD` (350 B): `05 DALYTRAN-ID` (`X(16)`), `DALYTRAN-TYPE-CD` (`X(02)`), `DALYTRAN-CAT-CD` (`9(04)`), `DALYTRAN-SOURCE` (`X(10)`), `DALYTRAN-DESC` (`X(100)`), `DALYTRAN-AMT` (`S9(09)V99`), `DALYTRAN-MERCHANT-ID` (`9(09)`), `DALYTRAN-MERCHANT-NAME` (`X(50)`), `DALYTRAN-MERCHANT-CITY` (`X(50)`), `DALYTRAN-MERCHANT-ZIP` (`X(10)`), `DALYTRAN-CARD-NUM` (`X(16)`), `DALYTRAN-ORIG-TS` (`X(26)`), `DALYTRAN-PROC-TS` (`X(26)`), `FILLER` (`X(20)`).
- **Batch Validation (`CBTRN02C`)**:
  1. `DALYTRAN-CARD-NUM` must exist in `CARDXREF` → else rejected (`INVALID CARD NUMBER FOUND`).
  2. Linked `XREF-ACCT-ID` must exist in `ACCTDAT` → else rejected (`ACCOUNT RECORD NOT FOUND`).
  3. `ACCT-CREDIT-LIMIT >= (ACCT-CURR-CYC-CREDIT - ACCT-CURR-CYC-DEBIT + DALYTRAN-AMT)` → else rejected (`OVERLIMIT TRANSACTION`).
  4. `ACCT-EXPIRAION-DATE >= DALYTRAN-ORIG-TS(1:10)` → else rejected (`TRANSACTION RECEIVED AFTER ACCT EXPIRATION`).

### `COSTM01.CPY` — `TRNX-RECORD`
- **Path**: `app/cpy/COSTM01.CPY`
- **Storage**: Sequential File (`TRNXFILE`, sorted by card number + transaction ID for statement generation), Total Record Length: **350 bytes**
- **Referencing Programs**: `CBSTM03A`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules |
|---:|---|---|---|---:|---|---|
| 01 | `TRNX-RECORD` | Group | Record | 350 | Re-keyed transaction layout for statement printing | Same fields as `CVTRA05Y`, reordered so `TRNX-CARD-NUM` leads the composite key |
| 05 | `TRNX-KEY` | Group | Composite Key | 32 | Sort/control-break key for statement generation | — |
| 10 | `TRNX-CARD-NUM` | `PIC X(16)` | String | 16 | Credit card number | Control break key in `CBSTM03A` |
| 10 | `TRNX-ID` | `PIC X(16)` | String | 16 | Transaction ID | Secondary sort key |
| 05 | `TRNX-REST` | Group | Remaining Payload | 318 | Remaining transaction attributes | — |
| 10 | `TRNX-TYPE-CD` | `PIC X(02)` | String | 2 | Transaction type code | — |
| 10 | `TRNX-CAT-CD` | `PIC 9(04)` | Unsigned Zoned Int (`int`) | 4 | Transaction category code | — |
| 10 | `TRNX-SOURCE` | `PIC X(10)` | String | 10 | Transaction source | — |
| 10 | `TRNX-DESC` | `PIC X(100)` | String | 100 | Transaction description | Printed on customer statement |
| 10 | `TRNX-AMT` | `PIC S9(09)V99` | Signed Zoned Decimal (`BigDecimal(11,2)`) | 11 | Transaction amount | Summed into statement total |
| 10 | `TRNX-MERCHANT-ID` | `PIC 9(09)` | Unsigned Zoned Int (`int`/`long`) | 9 | Merchant ID | — |
| 10 | `TRNX-MERCHANT-NAME` | `PIC X(50)` | String | 50 | Merchant name | — |
| 10 | `TRNX-MERCHANT-CITY` | `PIC X(50)` | String | 50 | Merchant city | — |
| 10 | `TRNX-MERCHANT-ZIP` | `PIC X(10)` | String | 10 | Merchant ZIP | — |
| 10 | `TRNX-ORIG-TS` | `PIC X(26)` | String | 26 | Origination timestamp | — |
| 10 | `TRNX-PROC-TS` | `PIC X(26)` | String | 26 | Processing timestamp | — |
| 10 | `FILLER` | `PIC X(20)` | Reserved Bytes | 20 | Unused padding | — |

### `CVTRA01Y.cpy` — `TRAN-CAT-BAL-RECORD`
- **Path**: `app/cpy/CVTRA01Y.cpy`
- **Storage**: VSAM KSDS (`TCATBALF`), Primary Key: `TRAN-CAT-KEY` (17 bytes), Total Record Length: **50 bytes**
- **Referencing Programs**: `CBACT04C`, `CBTRN02C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules |
|---:|---|---|---|---:|---|---|
| 01 | `TRAN-CAT-BAL-RECORD` | Group | Record (`TransactionCategoryBalance`) | 50 | Running balance per account + transaction type + category (used for interest calculation) | — |
| 05 | `TRAN-CAT-KEY` | Group | Composite Primary Key | 17 | VSAM KSDS key | — |
| 10 | `TRANCAT-ACCT-ID` | `PIC 9(11)` | Unsigned Zoned Int (`long`) | 11 | Account ID (FK to `CVACT01Y.ACCT-ID`) | Must exist in `ACCTDAT` (`CBACT04C`) |
| 10 | `TRANCAT-TYPE-CD` | `PIC X(02)` | String | 2 | Transaction type code (FK to `CVTRA03Y`) | — |
| 10 | `TRANCAT-CD` | `PIC 9(04)` | Unsigned Zoned Int (`int`) | 4 | Transaction category code (FK to `CVTRA04Y`) | — |
| 05 | `TRAN-CAT-BAL` | `PIC S9(09)V99` | Signed Zoned Decimal (`BigDecimal(11,2)`) | 11 | Accumulated balance for this account/type/category | `CBTRN02C`: adds `DALYTRAN-AMT` (inserts record if not found). `CBACT04C`: monthly interest = `(TRAN-CAT-BAL * DIS-INT-RATE) / 1200`. |
| 05 | `FILLER` | `PIC X(22)` | Reserved Bytes | 22 | Unused padding to 50-byte record length | — |

### `CVTRA07Y.cpy` — Daily Transaction Report Print Layouts
- **Path**: `app/cpy/CVTRA07Y.cpy`
- **Storage**: Sequential Print File (`DALYREPT`, 133-byte line), **7 `01`-level print line structures**
- **Referencing Programs**: `CBTRN03C`

| 01 Record / Line | Total Bytes | Key Fields (`05`-level) | PIC / Clauses | Bytes | Business Meaning |
|---|---:|---|---|---:|---|
| `REPORT-NAME-HEADER` | 115 | `REPT-SHORT-NAME` (`VALUE 'DALYREPT'`), `REPT-LONG-NAME` (`VALUE 'Daily Transaction Report'`), `REPT-DATE-HEADER` (`VALUE 'Date Range: '`), `REPT-START-DATE`, `FILLER` (`' to '`), `REPT-END-DATE` | `X(38)`, `X(41)`, `X(12)`, `X(10)`, `X(04)`, `X(10)` | 38, 41, 12, 10, 4, 10 | Report title banner with start/end date range (`YYYY-MM-DD`) |
| `TRANSACTION-DETAIL-REPORT` | 114 | `TRAN-REPORT-TRANS-ID`, `TRAN-REPORT-ACCOUNT-ID`, `TRAN-REPORT-TYPE-CD`, `TRAN-REPORT-TYPE-DESC`, `TRAN-REPORT-CAT-CD`, `TRAN-REPORT-CAT-DESC`, `TRAN-REPORT-SOURCE`, `TRAN-REPORT-AMT` (plus `FILLER` spacing/hyphens) | `X(16)`, `X(11)`, `X(02)`, `X(15)`, `9(04)`, `X(29)`, `X(10)`, `-ZZZ,ZZZ,ZZZ.ZZ` (15 B) | 16, 11, 2, 15, 4, 29, 10, 15 (+12 B fillers) | One formatted detail line per posted transaction |
| `TRANSACTION-HEADER-1` | 114 | 6 `FILLER` column headings (`Transaction ID`, `Account ID`, `Transaction Type`, `Tran Category`, `Tran Source`, `        Amount`) | `X(17)`, `X(12)`, `X(19)`, `X(35)`, `X(14)`, `X(1)`, `X(16)` | 114 | Column header line |
| `TRANSACTION-HEADER-2` | 133 | Elementary `01` `PIC X(133) VALUE ALL '-'` | `PIC X(133)` | 133 | Horizontal dashed rule separator |
| `REPORT-PAGE-TOTALS` | 112 | `FILLER` (`'Page Total'`, 11 B), `FILLER` (`ALL '.'`, 86 B), `REPT-PAGE-TOTAL` | `PIC +ZZZ,ZZZ,ZZZ.ZZ` | 15 | Page subtotal (numeric edited, signed) |
| `REPORT-ACCOUNT-TOTALS` | 112 | `FILLER` (`'Account Total'`, 13 B), `FILLER` (`ALL '.'`, 84 B), `REPT-ACCOUNT-TOTAL` | `PIC +ZZZ,ZZZ,ZZZ.ZZ` | 15 | Per-account subtotal |
| `REPORT-GRAND-TOTALS` | 112 | `FILLER` (`'Grand Total'`, 11 B), `FILLER` (`ALL '.'`, 86 B), `REPT-GRAND-TOTAL` | `PIC +ZZZ,ZZZ,ZZZ.ZZ` | 15 | Grand total across report |

---

## Entity 5: User & Security

### `CSUSR01Y.cpy` — `SEC-USER-DATA`
- **Path**: `app/cpy/CSUSR01Y.cpy`
- **Storage**: VSAM KSDS (`USRSEC`), Primary Key: `SEC-USR-ID` (8 bytes), Total Record Length: **80 bytes**
- **Referencing Programs**: `COACTUPC`, `COACTVWC`, `COADM01C`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COMEN01C`, `COSGN00C`, `COTRTLIC`, `COTRTUPC`, `COUSR00C`, `COUSR01C`, `COUSR02C`, `COUSR03C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules (88-Levels & Program Logic) |
|---:|---|---|---|---:|---|---|
| 01 | `SEC-USER-DATA` | Group | Record (`SecurityUser`) | 80 | Application user credentials and role record | — |
| 05 | `SEC-USR-ID` | `PIC X(08)` | String | 8 | Unique 8-char login user ID (VSAM primary key) | `COSGN00C`: mandatory, uppercased before lookup. `COUSR01C`: mandatory; duplicate key rejected (`DFHRESP(DUPKEY)`/`DUPREC`). |
| 05 | `SEC-USR-FNAME` | `PIC X(20)` | String | 20 | User first name | `COUSR01C` / `COUSR02C`: mandatory (cannot be spaces or `LOW-VALUES`). |
| 05 | `SEC-USR-LNAME` | `PIC X(20)` | String | 20 | User last name | `COUSR01C` / `COUSR02C`: mandatory. |
| 05 | `SEC-USR-PWD` | `PIC X(08)` | String (Plaintext — **must hash in Java**) | 8 | User login password | `COSGN00C`: mandatory, uppercased and compared directly to `SEC-USR-PWD`. `COUSR01C` / `COUSR02C`: mandatory. |
| 05 | `SEC-USR-TYPE` | `PIC X(01)` | String (`enum`: `ADMIN`/`USER`) | 1 | Role code: `'A'` = Admin, `'U'` = Regular User | `COUSR01C` / `COUSR02C`: mandatory. `COSGN00C`: `'A'` routes to `COADM01C` (Admin Menu), `'U'` routes to `COMEN01C` (Main Menu); matches `COCOM01Y` 88-levels `CDEMO-USRTYP-ADMIN` (`'A'`) / `CDEMO-USRTYP-USER` (`'U'`). |
| 05 | `SEC-USR-FILLER` | `PIC X(23)` | Reserved Bytes | 23 | Unused padding to 80-byte record length | — |

### `UNUSED1Y.cpy` — `UNUSED-DATA`
- **Path**: `app/cpy/UNUSED1Y.cpy`
- **Storage**: Unused copybook (exact structural mirror of `CSUSR01Y.cpy`, **80 bytes**)
- **Referencing Programs**: *(none)*

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `UNUSED-DATA` | Group | Unused Record | 80 | Unreferenced copy of `SEC-USER-DATA` (candidate for removal) |
| 05 | `UNUSED-ID` | `PIC X(08)` | String | 8 | Mirrors `SEC-USR-ID` |
| 05 | `UNUSED-FNAME` | `PIC X(20)` | String | 20 | Mirrors `SEC-USR-FNAME` |
| 05 | `UNUSED-LNAME` | `PIC X(20)` | String | 20 | Mirrors `SEC-USR-LNAME` |
| 05 | `UNUSED-PWD` | `PIC X(08)` | String | 8 | Mirrors `SEC-USR-PWD` |
| 05 | `UNUSED-TYPE` | `PIC X(01)` | String | 1 | Mirrors `SEC-USR-TYPE` |
| 05 | `UNUSED-FILLER` | `PIC X(23)` | Reserved Bytes | 23 | Padding |

---

## Entity 6: Authorization (IMS / DB2 / MQ)

All 9 copybooks in `app/app-authorization-ims-db2-mq/cpy/` belong to the Pending Authorization subsystem (real-time MQ request/reply processing, IMS hierarchical DB storage, and DB2 fraud reporting).

### `CIPAUSMY.cpy` — Pending Authorization Summary (IMS Root Segment `PAUTSUM0`)
- **Path**: `app/app-authorization-ims-db2-mq/cpy/CIPAUSMY.cpy`
- **Storage**: IMS DB Root Segment (`PAUTSUM0`, copied under an `01` in programs), Key: `PA-ACCT-ID` (6 bytes packed), Total Segment Length: **100 bytes**
- **Referencing Programs**: `CBPAUP0C`, `COPAUA0C`, `COPAUS0C`, `COPAUS1C`, `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation / Usage Rules |
|---:|---|---|---|---:|---|---|
| 05 | `PA-ACCT-ID` | `PIC S9(11) COMP-3` | Packed Decimal (`long`) | 6 | Account ID (IMS root segment key) | Links to `CVACT01Y.ACCT-ID` |
| 05 | `PA-CUST-ID` | `PIC 9(09)` | Unsigned Zoned Int (`int`/`long`) | 9 | Customer ID | Links to `CVCUS01Y.CUST-ID` |
| 05 | `PA-AUTH-STATUS` | `PIC X(01)` | String | 1 | Account-level authorization status flag | Copied from account active status |
| 05 | `PA-ACCOUNT-STATUS` | `PIC X(02) OCCURS 5 TIMES` | `String[5]` (2 chars each) | 10 | Array of up to 5 account status/hold codes | 5 × 2 bytes = 10 bytes |
| 05 | `PA-CREDIT-LIMIT` | `PIC S9(09)V99 COMP-3` | Packed Decimal (`BigDecimal(11,2)`) | 6 | Account credit limit cached in IMS | `COPAUA0C`: available credit = `PA-CREDIT-LIMIT - PA-CREDIT-BALANCE`; declines (`4100`) if `WS-TRANSACTION-AMT > WS-AVAILABLE-AMT`. |
| 05 | `PA-CASH-LIMIT` | `PIC S9(09)V99 COMP-3` | Packed Decimal (`BigDecimal(11,2)`) | 6 | Cash advance limit cached in IMS | — |
| 05 | `PA-CREDIT-BALANCE` | `PIC S9(09)V99 COMP-3` | Packed Decimal (`BigDecimal(11,2)`) | 6 | Current credit balance including pending auths | Updated on approval in `COPAUA0C` |
| 05 | `PA-CASH-BALANCE` | `PIC S9(09)V99 COMP-3` | Packed Decimal (`BigDecimal(11,2)`) | 6 | Current cash balance | — |
| 05 | `PA-APPROVED-AUTH-CNT` | `PIC S9(04) COMP` | Binary Halfword (`short`/`int`) | 2 | Count of approved pending authorizations | Incremented in `COPAUA0C`; decremented on expiry purge in `CBPAUP0C` |
| 05 | `PA-DECLINED-AUTH-CNT` | `PIC S9(04) COMP` | Binary Halfword (`short`/`int`) | 2 | Count of declined authorizations | Incremented in `COPAUA0C`; decremented on expiry purge in `CBPAUP0C` |
| 05 | `PA-APPROVED-AUTH-AMT` | `PIC S9(09)V99 COMP-3` | Packed Decimal (`BigDecimal(11,2)`) | 6 | Total dollar amount of approved pending auths | Updated in `COPAUA0C`; adjusted on purge in `CBPAUP0C` |
| 05 | `PA-DECLINED-AUTH-AMT` | `PIC S9(09)V99 COMP-3` | Packed Decimal (`BigDecimal(11,2)`) | 6 | Total dollar amount of declined auths | Updated in `COPAUA0C`; adjusted on purge in `CBPAUP0C` |
| 05 | `FILLER` | `PIC X(34)` | Reserved Bytes | 34 | Padding to 100-byte IMS segment | — |

### `CIPAUDTY.cpy` — Pending Authorization Details (IMS Child Segment `PAUTDTL1`)
- **Path**: `app/app-authorization-ims-db2-mq/cpy/CIPAUDTY.cpy`
- **Storage**: IMS DB Child Segment (`PAUTDTL1`, under `PAUTSUM0`), Key: `PA-AUTHORIZATION-KEY` (8 bytes packed), Total Segment Length: **200 bytes**
- **Referencing Programs**: `CBPAUP0C`, `COPAUA0C`, `COPAUS0C`, `COPAUS1C`, `COPAUS2C`, `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules (88-Levels & Program Logic) |
|---:|---|---|---|---:|---|---|
| 05 | `PA-AUTHORIZATION-KEY` | Group | Composite IMS Key | 8 | Reverse-chronological IMS sequence key | — |
| 10 | `PA-AUTH-DATE-9C` | `PIC S9(05) COMP-3` | Packed Decimal (`int`) | 3 | 9's complement of Julian date `YYDDD` (`99999 - WS-YYDDD`) | Ensures newest auths sort first in IMS (`COPAUA0C` L874). `CBPAUP0C` recovers date via `99999 - PA-AUTH-DATE-9C` to purge expired auths (`WS-DAY-DIFF >= WS-EXPIRY-DAYS`). |
| 10 | `PA-AUTH-TIME-9C` | `PIC S9(09) COMP-3` | Packed Decimal (`int`) | 5 | 9's complement of time with ms (`999999999 - WS-TIME-WITH-MS`) | Reverse-chronological tie-breaker within same date (`COPAUA0C` L875). |
| 05 | `PA-AUTH-ORIG-DATE` | `PIC X(06)` | String (`YYMMDD`) | 6 | Original authorization date | Copied from `PA-RQ-AUTH-DATE` |
| 05 | `PA-AUTH-ORIG-TIME` | `PIC X(06)` | String (`HHMMSS`) | 6 | Original authorization time | Copied from `PA-RQ-AUTH-TIME` |
| 05 | `PA-CARD-NUM` | `PIC X(16)` | String | 16 | 16-digit card number | Must exist in `CARDXREF` |
| 05 | `PA-AUTH-TYPE` | `PIC X(04)` | String | 4 | Authorization type code | Copied from MQ request |
| 05 | `PA-CARD-EXPIRY-DATE` | `PIC X(04)` | String (`MMYY` / `YYMM`) | 4 | Card expiration date from POS request | — |
| 05 | `PA-MESSAGE-TYPE` | `PIC X(06)` | String | 6 | ISO-8583 / network message type | — |
| 05 | `PA-MESSAGE-SOURCE` | `PIC X(06)` | String | 6 | Originating network/acquirer source | — |
| 05 | `PA-AUTH-ID-CODE` | `PIC X(06)` | String | 6 | Authorization approval code | Populated with `PA-RQ-AUTH-TIME` in `COPAUA0C` |
| 05 | `PA-AUTH-RESP-CODE` | `PIC X(02)` | String (`enum`) | 2 | Authorization decision code | `88 PA-AUTH-APPROVED VALUE '00'`. `'05'` = Declined (`COPAUA0C` L688/693). |
| 05 | `PA-AUTH-RESP-REASON` | `PIC X(04)` | String (`enum`) | 4 | Decline reason code | `COPAUA0C`: `'0000'` Approved; `'3100'` Card/Acct/Cust not found; `'4100'` Insufficient funds; `'4200'` Card not active; `'4300'` Account closed; `'5100'` Card fraud; `'5200'` Merchant fraud; `'9000'` Other. |
| 05 | `PA-PROCESSING-CODE` | `PIC 9(06)` | Unsigned Zoned Int (`int`) | 6 | ISO-8583 processing code | — |
| 05 | `PA-TRANSACTION-AMT` | `PIC S9(10)V99 COMP-3` | Packed Decimal (`BigDecimal(12,2)`) | 7 | Requested authorization amount | Compared against available credit in `COPAUA0C` |
| 05 | `PA-APPROVED-AMT` | `PIC S9(10)V99 COMP-3` | Packed Decimal (`BigDecimal(12,2)`) | 7 | Approved amount (`0` if declined) | Equals `PA-TRANSACTION-AMT` if approved, else `0` |
| 05 | `PA-MERCHANT-CATAGORY-CODE` | `PIC X(04)` | String (MCC) | 4 | 4-char Merchant Category Code *(legacy spelling: `CATAGORY`)* | — |
| 05 | `PA-ACQR-COUNTRY-CODE` | `PIC X(03)` | String | 3 | Acquirer 3-char country code | — |
| 05 | `PA-POS-ENTRY-MODE` | `PIC 9(02)` | Unsigned Zoned Int (`int`) | 2 | Point-of-Sale entry mode code | — |
| 05 | `PA-MERCHANT-ID` | `PIC X(15)` | String | 15 | Merchant identifier | — |
| 05 | `PA-MERCHANT-NAME` | `PIC X(22)` | String | 22 | Merchant name | — |
| 05 | `PA-MERCHANT-CITY` | `PIC X(13)` | String | 13 | Merchant city | — |
| 05 | `PA-MERCHANT-STATE` | `PIC X(02)` | String | 2 | Merchant 2-letter state code | — |
| 05 | `PA-MERCHANT-ZIP` | `PIC X(09)` | String | 9 | Merchant ZIP code | — |
| 05 | `PA-TRANSACTION-ID` | `PIC X(15)` | String | 15 | External network transaction ID | — |
| 05 | `PA-MATCH-STATUS` | `PIC X(01)` | String (`enum`) | 1 | Settlement matching lifecycle status | `88 PA-MATCH-PENDING VALUE 'P'`; `88 PA-MATCH-AUTH-DECLINED VALUE 'D'`; `88 PA-MATCH-PENDING-EXPIRED VALUE 'E'`; `88 PA-MATCHED-WITH-TRAN VALUE 'M'`. |
| 05 | `PA-AUTH-FRAUD` | `PIC X(01)` | String (`enum`) | 1 | Fraud disposition flag | `88 PA-FRAUD-CONFIRMED VALUE 'F'`; `88 PA-FRAUD-REMOVED VALUE 'R'`. Updated via `COPAUS1C`/`COPAUS2C` (inserts/deletes DB2 `AUTHFRDS` row). |
| 05 | `PA-FRAUD-RPT-DATE` | `PIC X(08)` | String (`YYYYMMDD`) | 8 | Date fraud was reported/removed | Displayed as `F-YYYYMMDD` or `R-YYYYMMDD` in `COPAUS1C` |
| 05 | `FILLER` | `PIC X(17)` | Reserved Bytes | 17 | Padding to 200-byte IMS segment | — |

### `CCPAURQY.cpy` — Pending Authorization MQ Request
- **Path**: `app/app-authorization-ims-db2-mq/cpy/CCPAURQY.cpy`
- **Storage**: WebSphere MQ Request Message (parsed from comma-delimited MQ payload via `UNSTRING` in `COPAUA0C`), Total Length: **153 bytes**
- **Referencing Programs**: `COPAUA0C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 05 | `PA-RQ-AUTH-DATE` | `PIC X(06)` | String (`YYMMDD`) | 6 | Request authorization date |
| 05 | `PA-RQ-AUTH-TIME` | `PIC X(06)` | String (`HHMMSS`) | 6 | Request authorization time |
| 05 | `PA-RQ-CARD-NUM` | `PIC X(16)` | String | 16 | 16-digit card number |
| 05 | `PA-RQ-AUTH-TYPE` | `PIC X(04)` | String | 4 | Authorization type |
| 05 | `PA-RQ-CARD-EXPIRY-DATE` | `PIC X(04)` | String | 4 | Card expiry date |
| 05 | `PA-RQ-MESSAGE-TYPE` | `PIC X(06)` | String | 6 | Network message type |
| 05 | `PA-RQ-MESSAGE-SOURCE` | `PIC X(06)` | String | 6 | Message source |
| 05 | `PA-RQ-PROCESSING-CODE` | `PIC 9(06)` | Unsigned Zoned Int (`int`) | 6 | Processing code |
| 05 | `PA-RQ-TRANSACTION-AMT` | `PIC +9(10).99` | Numeric Edited (`BigDecimal(12,2)`) | 14 | Requested amount (leading sign + decimal point) |
| 05 | `PA-RQ-MERCHANT-CATAGORY-CODE` | `PIC X(04)` | String | 4 | Merchant Category Code *(legacy spelling: `CATAGORY`)* |
| 05 | `PA-RQ-ACQR-COUNTRY-CODE` | `PIC X(03)` | String | 3 | Acquirer country code |
| 05 | `PA-RQ-POS-ENTRY-MODE` | `PIC 9(02)` | Unsigned Zoned Int (`int`) | 2 | POS entry mode |
| 05 | `PA-RQ-MERCHANT-ID` | `PIC X(15)` | String | 15 | Merchant ID |
| 05 | `PA-RQ-MERCHANT-NAME` | `PIC X(22)` | String | 22 | Merchant name |
| 05 | `PA-RQ-MERCHANT-CITY` | `PIC X(13)` | String | 13 | Merchant city |
| 05 | `PA-RQ-MERCHANT-STATE` | `PIC X(02)` | String | 2 | Merchant state |
| 05 | `PA-RQ-MERCHANT-ZIP` | `PIC X(09)` | String | 9 | Merchant ZIP |
| 05 | `PA-RQ-TRANSACTION-ID` | `PIC X(15)` | String | 15 | External transaction ID |

### `CCPAURLY.cpy` — Pending Authorization MQ Reply
- **Path**: `app/app-authorization-ims-db2-mq/cpy/CCPAURLY.cpy`
- **Storage**: WebSphere MQ Reply Message (serialized as comma-delimited string via `STRING` in `COPAUA0C`), Total Length: **57 bytes**
- **Referencing Programs**: `COPAUA0C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation / Allowed Values |
|---:|---|---|---|---:|---|---|
| 05 | `PA-RL-CARD-NUM` | `PIC X(16)` | String | 16 | Card number echoed from request | — |
| 05 | `PA-RL-TRANSACTION-ID` | `PIC X(15)` | String | 15 | Transaction ID echoed from request | — |
| 05 | `PA-RL-AUTH-ID-CODE` | `PIC X(06)` | String | 6 | Generated authorization approval code | Set to `PA-RQ-AUTH-TIME` |
| 05 | `PA-RL-AUTH-RESP-CODE` | `PIC X(02)` | String (`enum`) | 2 | Decision code | `'00'` = Approved, `'05'` = Declined |
| 05 | `PA-RL-AUTH-RESP-REASON` | `PIC X(04)` | String (`enum`) | 4 | Reason code | `'0000'`, `'3100'`, `'4100'`, `'4200'`, `'4300'`, `'5100'`, `'5200'`, `'9000'` |
| 05 | `PA-RL-APPROVED-AMT` | `PIC +9(10).99` | Numeric Edited (`BigDecimal(12,2)`) | 14 | Approved amount (`0.00` when declined) | — |

### `CCPAUERY.cpy` — `ERROR-LOG-RECORD`
- **Path**: `app/app-authorization-ims-db2-mq/cpy/CCPAUERY.cpy`
- **Storage**: CICS TDQ / Error Log Record, Total Length: **122 bytes**
- **Referencing Programs**: `COPAUA0C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation Rules (88-Levels) |
|---:|---|---|---|---:|---|---|
| 01 | `ERROR-LOG-RECORD` | Group | Record (`AuthErrorLog`) | 122 | Structured error log entry for authorization processing | — |
| 05 | `ERR-DATE` | `PIC X(06)` | String (`YYMMDD`) | 6 | Error date | — |
| 05 | `ERR-TIME` | `PIC X(06)` | String (`HHMMSS`) | 6 | Error time | — |
| 05 | `ERR-APPLICATION` | `PIC X(08)` | String | 8 | Application name | — |
| 05 | `ERR-PROGRAM` | `PIC X(08)` | String | 8 | Failing program name | — |
| 05 | `ERR-LOCATION` | `PIC X(04)` | String | 4 | Paragraph/section sequence location code | — |
| 05 | `ERR-LEVEL` | `PIC X(01)` | String (`enum`) | 1 | Severity level | `88 ERR-LOG VALUE 'L'`; `88 ERR-INFO VALUE 'I'`; `88 ERR-WARNING VALUE 'W'`; `88 ERR-CRITICAL VALUE 'C'` |
| 05 | `ERR-SUBSYSTEM` | `PIC X(01)` | String (`enum`) | 1 | Failing subsystem | `88 ERR-APP VALUE 'A'`; `88 ERR-CICS VALUE 'C'`; `88 ERR-IMS VALUE 'I'`; `88 ERR-DB2 VALUE 'D'`; `88 ERR-MQ VALUE 'M'`; `88 ERR-FILE VALUE 'F'` |
| 05 | `ERR-CODE-1` | `PIC X(09)` | String | 9 | Primary error/status code (e.g., `EIBRESP`, `SQLCODE`, `MQRC`) | — |
| 05 | `ERR-CODE-2` | `PIC X(09)` | String | 9 | Secondary error/reason code (`EIBRESP2`, `DIBSTAT`) | — |
| 05 | `ERR-MESSAGE` | `PIC X(50)` | String | 50 | Human-readable error description | — |
| 05 | `ERR-EVENT-KEY` | `PIC X(20)` | String | 20 | Business key (card/account/transaction ID) for correlation | — |

### `IMSFUNCS.cpy` — `FUNC-CODES`
- **Path**: `app/app-authorization-ims-db2-mq/cpy/IMSFUNCS.cpy`
- **Storage**: Working-Storage DL/I Call Constants, Total Length: **40 bytes**
- **Referencing Programs**: `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL`

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `FUNC-CODES` | Group | Constants | 40 | Standard IMS DL/I call function codes |
| 05 | `FUNC-GU` | `PIC X(04) VALUE 'GU  '` | String | 4 | Get Unique |
| 05 | `FUNC-GHU` | `PIC X(04) VALUE 'GHU '` | String | 4 | Get Hold Unique |
| 05 | `FUNC-GN` | `PIC X(04) VALUE 'GN  '` | String | 4 | Get Next |
| 05 | `FUNC-GHN` | `PIC X(04) VALUE 'GHN '` | String | 4 | Get Hold Next |
| 05 | `FUNC-GNP` | `PIC X(04) VALUE 'GNP '` | String | 4 | Get Next within Parent |
| 05 | `FUNC-GHNP` | `PIC X(04) VALUE 'GHNP'` | String | 4 | Get Hold Next within Parent |
| 05 | `FUNC-REPL` | `PIC X(04) VALUE 'REPL'` | String | 4 | Replace segment |
| 05 | `FUNC-ISRT` | `PIC X(04) VALUE 'ISRT'` | String | 4 | Insert segment |
| 05 | `FUNC-DLET` | `PIC X(04) VALUE 'DLET'` | String | 4 | Delete segment |
| 05 | `PARMCOUNT` | `PIC S9(05) VALUE +4 COMP-5` | Native Binary Fullword (`int`) | 4 | Parameter count passed to `CBLTDLI` |

### IMS PCB Masks: `PADFLPCB.CPY`, `PASFLPCB.CPY`, `PAUTBPCB.CPY`
- **Paths**: `app/app-authorization-ims-db2-mq/cpy/{PADFLPCB.CPY, PASFLPCB.CPY, PAUTBPCB.CPY}`
- **Storage**: Linkage Section IMS Program Communication Block (PCB) masks
- **Referencing Programs**: `PADFLPCB` (`DBUNLDGS`), `PASFLPCB` (`DBUNLDGS`), `PAUTBPCB` (`DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL`)
- All three share the exact standard IMS DB PCB structure, differing only in field prefix (`PADFL-`, `PASFL-`, `PAUT-`) and Key Feedback Area (`KEYFB`) length:

| Level | Field Pattern (`{P}` = `PADFL`/`PASFL`/`PAUT`) | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `PADFLPCB` / `PASFLPCB` / `PAUTBPCB` | Group | IMS PCB Mask | 291 / 136 / 291 | IMS database communication block (`PADFL`: GSAM detail unload; `PASFL`: GSAM summary unload; `PAUTB`: Authorization DB) |
| 05 | `{P}-DBDNAME` | `PIC X(08)` | String | 8 | IMS Database Description (DBD) name |
| 05 | `{P}-SEG-LEVEL` | `PIC X(02)` | String | 2 | Hierarchical level of last retrieved segment (`'01'`, `'02'`) |
| 05 | `{P}-PCB-STATUS` | `PIC X(02)` | String | 2 | DL/I return status code (`'  '` OK, `'GE'` Not Found, `'GB'` End of DB, `'II'` Duplicate) |
| 05 | `{P}-PCB-PROCOPT` | `PIC X(04)` | String | 4 | Processing options (`G`, `I`, `R`, `D`, `L`, `A`) |
| 05 | `FILLER` | `PIC S9(05) COMP` | Binary Fullword (`int`) | 4 | Reserved for IMS (JCB address) |
| 05 | `{P}-SEG-NAME` | `PIC X(08)` | String | 8 | Name of last accessed segment (`PAUTSUM0`/`PAUTDTL1`) |
| 05 | `{P}-KEYFB-NAME` | `PIC S9(05) COMP` | Binary Fullword (`int`) | 4 | Length of key feedback area returned |
| 05 | `{P}-NUM-SENSEGS` | `PIC S9(05) COMP` | Binary Fullword (`int`) | 4 | Number of sensitive segments in PSB |
| 05 | `{P}-KEYFB` | `PIC X(255)` (`PADFL`/`PAUT`) or `PIC X(100)` (`PASFL`) | String | 255 / 100 | Concatenated key feedback area |

---

## Entity 7: Reference, Category & Lookup Data

### `CVTRA02Y.cpy` — `DIS-GROUP-RECORD` (Disclosure / Interest Rate Group)
- **Path**: `app/cpy/CVTRA02Y.cpy`
- **Storage**: VSAM KSDS (`DISCGRP`), Primary Key: `DIS-GROUP-KEY` (16 bytes), Total Record Length: **50 bytes**
- **Referencing Programs**: `CBACT04C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation / Usage Rules |
|---:|---|---|---|---:|---|---|
| 01 | `DIS-GROUP-RECORD` | Group | Record (`DisclosureGroup`) | 50 | Annual interest rate schedule by account group, transaction type, and category | — |
| 05 | `DIS-GROUP-KEY` | Group | Composite Primary Key | 16 | VSAM KSDS key | — |
| 10 | `DIS-ACCT-GROUP-ID` | `PIC X(10)` | String | 10 | Account disclosure group ID (FK from `CVACT01Y.ACCT-GROUP-ID`) | `CBACT04C`: falls back to `'DEFAULT'` if specific group not found (`DISCGRP-STATUS = '23'`). |
| 10 | `DIS-TRAN-TYPE-CD` | `PIC X(02)` | String | 2 | Transaction type code | — |
| 10 | `DIS-TRAN-CAT-CD` | `PIC 9(04)` | Unsigned Zoned Int (`int`) | 4 | Transaction category code | — |
| 05 | `DIS-INT-RATE` | `PIC S9(04)V99` | Signed Zoned Decimal (`BigDecimal(6,2)`) | 6 | Annual percentage interest rate (APR, e.g., `18.50`) | `CBACT04C`: if `DIS-INT-RATE NOT = 0`, computes monthly interest `= (TRAN-CAT-BAL * DIS-INT-RATE) / 1200`. |
| 05 | `FILLER` | `PIC X(28)` | Reserved Bytes | 28 | Padding to 50-byte record length | — |

### `CVTRA03Y.cpy` — `TRAN-TYPE-RECORD`
- **Path**: `app/cpy/CVTRA03Y.cpy`
- **Storage**: VSAM KSDS (`TRANTYPE`; also mirrored in DB2 `CARDDEMO.TRANSACTION_TYPE`), Primary Key: `TRAN-TYPE` (2 bytes), Total Record Length: **60 bytes**
- **Referencing Programs**: `CBTRN03C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `TRAN-TYPE-RECORD` | Group | Record (`TransactionType`) | 60 | Reference table of transaction type codes |
| 05 | `TRAN-TYPE` | `PIC X(02)` | String | 2 | 2-char transaction type code (PK) |
| 05 | `TRAN-TYPE-DESC` | `PIC X(50)` | String | 50 | Human-readable transaction type description |
| 05 | `FILLER` | `PIC X(08)` | Reserved Bytes | 8 | Padding to 60-byte record length |

### `CVTRA04Y.cpy` — `TRAN-CAT-RECORD`
- **Path**: `app/cpy/CVTRA04Y.cpy`
- **Storage**: VSAM KSDS (`TRANCATG`; also mirrored in DB2 `CARDDEMO.TRANSACTION_TYPE_CATEGORY`), Primary Key: `TRAN-CAT-KEY` (6 bytes), Total Record Length: **60 bytes**
- **Referencing Programs**: `CBTRN03C`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `TRAN-CAT-RECORD` | Group | Record (`TransactionCategory`) | 60 | Reference table of transaction categories within each type |
| 05 | `TRAN-CAT-KEY` | Group | Composite Primary Key | 6 | VSAM KSDS key |
| 10 | `TRAN-TYPE-CD` | `PIC X(02)` | String | 2 | Transaction type code (FK to `CVTRA03Y.TRAN-TYPE`) |
| 10 | `TRAN-CAT-CD` | `PIC 9(04)` | Unsigned Zoned Int (`int`) | 4 | 4-digit category code |
| 05 | `TRAN-CAT-TYPE-DESC` | `PIC X(50)` | String | 50 | Human-readable category description |
| 05 | `FILLER` | `PIC X(04)` | Reserved Bytes | 4 | Padding to 60-byte record length |

### `CSLKPCDY.cpy` — US Phone Area Codes, State Codes & State-ZIP Lookup Tables
- **Path**: `app/cpy/CSLKPCDY.cpy` (1,318 lines)
- **Storage**: Working-Storage 88-level validation lookup tables, Total Storage: **9 bytes** across three `01` items
- **Referencing Programs**: `COACTUPC`

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning | Validation Rules (88-Level Conditions) |
|---:|---|---|---|---:|---|---|
| 01 | `WS-US-PHONE-AREA-CODE-TO-EDIT` | `PIC XXX` | String(3) | 3 | 3-digit North American phone area code (NANPA) | `88 VALID-PHONE-AREA-CODE`: **410** valid area codes (`'201'`..`'989'`); `88 VALID-GENERAL-PURP-CODE`: **410** general-purpose area codes (used by `COACTUPC` `1260-EDIT-US-PHONE-NUM`); `88 VALID-EASY-RECOG-AREA-CODE`: **80** easily recognizable codes (`'200'`, `'211'`, ..., `'999'`). |
| 01 | `US-STATE-CODE-TO-EDIT` | `PIC X(2)` | String(2) | 2 | 2-letter US state or territory code | `88 VALID-US-STATE-CODE`: **56** codes (50 US states + `DC`, `AS`, `GU`, `MP`, `PR`, `VI`; used by `COACTUPC` `1270-EDIT-US-STATE-CD`). |
| 01 | `US-STATE-ZIPCODE-TO-EDIT` | Group | Group | 4 | State + ZIP prefix validator | — |
| 02 | `US-STATE-AND-FIRST-ZIP2` | `PIC X(4)` | String(4) | 4 | Concatenation of 2-char state + first 2 digits of ZIP | `88 VALID-US-STATE-ZIP-CD2-COMBO`: **240** valid combinations (`'AA34'`, `'AE90'`..`'WY83'`; used by `COACTUPC` `1280-EDIT-US-STATE-ZIP-CD`). |

---

## Entity 8: Multi-Record Export / Migration Layout

### `CVEXPORT.cpy` — `EXPORT-RECORD`
- **Path**: `app/cpy/CVEXPORT.cpy`
- **Storage**: Sequential File (`EXPFILE`), Total Record Length: **500 bytes** (40-byte common header + 460-byte polymorphic `REDEFINES` payload)
- **Referencing Programs**: `CBEXPORT`, `CBIMPORT`
- **Storage Optimization**: Uses `COMP` (binary) and `COMP-3` (packed decimal) on selected numeric fields across the 5 entity overlays.

#### Common Header (`EXPORT-RECORD` bytes 1–40)
| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Discriminator / Validation |
|---:|---|---|---|---:|---|---|
| 01 | `EXPORT-RECORD` | Group | Polymorphic Record | 500 | Branch migration multi-entity export record | — |
| 05 | `EXPORT-REC-TYPE` | `PIC X(1)` | String (`enum`) | 1 | Record type discriminator | Set by `CBEXPORT`: `'C'` Customer, `'A'` Account, `'X'` Card XREF, `'T'` Transaction, `'D'` Card (`CVACT02Y`). |
| 05 | `EXPORT-TIMESTAMP` | `PIC X(26)` | String (`LocalDateTime`) | 26 | Export timestamp (`YYYY-MM-DD-HH.MM.SS.SSSSSS`) | — |
| 05 | `EXPORT-TIMESTAMP-R` | `REDEFINES EXPORT-TIMESTAMP` | Group | (26) | Sub-field view of `EXPORT-TIMESTAMP` | — |
| 10 | `EXPORT-DATE` | `PIC X(10)` | String (`YYYY-MM-DD`) | (10) | Date portion of export timestamp | — |
| 10 | `EXPORT-DATE-TIME-SEP` | `PIC X(1)` | String | (1) | Date/time separator (`'-'` or `' '`) | — |
| 10 | `EXPORT-TIME` | `PIC X(15)` | String | (15) | Time portion of export timestamp | — |
| 05 | `EXPORT-SEQUENCE-NUM` | `PIC 9(9) COMP` | Binary Fullword (`int`) | 4 | Monotonic record sequence number | — |
| 05 | `EXPORT-BRANCH-ID` | `PIC X(4)` | String | 4 | Source branch identifier | — |
| 05 | `EXPORT-REGION-CODE` | `PIC X(5)` | String | 5 | Source region code | — |
| 05 | `EXPORT-RECORD-DATA` | `PIC X(460)` | Raw Payload | 460 | Entity-specific payload overlaid by 5 `REDEFINES` below | — |

#### Five `REDEFINES EXPORT-RECORD-DATA` Overlays (each exactly **460 bytes**)

| Discriminator | `05` REDEFINES Group | Source Copybook | Key COMP / COMP-3 / OCCURS Differences vs Master Copybook | Payload + Filler = 460 B |
|---|---|---|---|---|
| `'C'` | `EXPORT-CUSTOMER-DATA` | `CVCUS01Y.cpy` | `EXP-CUST-ID` `PIC 9(09) COMP` (4 B); `EXP-CUST-ADDR-LINES OCCURS 3 TIMES` (`15 EXP-CUST-ADDR-LINE PIC X(50)`, 150 B); `EXP-CUST-PHONE-NUMS OCCURS 2 TIMES` (`15 EXP-CUST-PHONE-NUM PIC X(15)`, 30 B); `EXP-CUST-FICO-CREDIT-SCORE` `PIC 9(03) COMP-3` (2 B). Remaining fields match `CVCUS01Y` (`EXP-CUST-*`). | 326 B + `FILLER X(134)` = 460 B |
| `'A'` | `EXPORT-ACCOUNT-DATA` | `CVACT01Y.cpy` | `EXP-ACCT-CURR-BAL` `PIC S9(10)V99 COMP-3` (7 B); `EXP-ACCT-CASH-CREDIT-LIMIT` `PIC S9(10)V99 COMP-3` (7 B); `EXP-ACCT-CURR-CYC-DEBIT` `PIC S9(10)V99 COMP` (8 B). (`EXP-ACCT-CREDIT-LIMIT` & `EXP-ACCT-CURR-CYC-CREDIT` remain DISPLAY `S9(10)V99`, 12 B). | 108 B + `FILLER X(352)` = 460 B |
| `'T'` | `EXPORT-TRANSACTION-DATA` | `CVTRA05Y.cpy` | `EXP-TRAN-AMT` `PIC S9(09)V99 COMP-3` (6 B); `EXP-TRAN-MERCHANT-ID` `PIC 9(09) COMP` (4 B). Remaining fields match `CVTRA05Y` (`EXP-TRAN-*`). | 320 B + `FILLER X(140)` = 460 B |
| `'X'` | `EXPORT-CARD-XREF-DATA` | `CVACT03Y.cpy` | `EXP-XREF-CARD-NUM` `PIC X(16)` (16 B); `EXP-XREF-CUST-ID` `PIC 9(09)` (9 B); `EXP-XREF-ACCT-ID` `PIC 9(11) COMP` (8 B). | 33 B + `FILLER X(427)` = 460 B |
| `'D'` | `EXPORT-CARD-DATA` | `CVACT02Y.cpy` | `EXP-CARD-NUM` `PIC X(16)` (16 B); `EXP-CARD-ACCT-ID` `PIC 9(11) COMP` (8 B); `EXP-CARD-CVV-CD` `PIC 9(03) COMP` (2 B); `EXP-CARD-EMBOSSED-NAME` `X(50)` (50 B); `EXP-CARD-EXPIRAION-DATE` `X(10)` (10 B); `EXP-CARD-ACTIVE-STATUS` `X(01)` (1 B). | 87 B + `FILLER X(373)` = 460 B |

---

## Entity 9: CICS Commarea, Navigation & Menus

### `COCOM01Y.cpy` — `CARDDEMO-COMMAREA`
- **Path**: `app/cpy/COCOM01Y.cpy`
- **Storage**: CICS `DFHCOMMAREA` session state passed across pseudo-conversational transactions (`XCTL` / `RETURN TRANSID`), Total Length: **160 bytes**
- **Referencing Programs**: All 21 online CICS programs

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation / 88-Levels |
|---:|---|---|---|---:|---|---|
| 01 | `CARDDEMO-COMMAREA` | Group | Session DTO | 160 | Shared CICS inter-program session state | — |
| 05 | `CDEMO-GENERAL-INFO` | Group | Group | 34 | Navigation & authenticated user context | — |
| 10 | `CDEMO-FROM-TRANID` | `PIC X(04)` | String | 4 | Calling CICS transaction ID (e.g., `CC00`) | — |
| 10 | `CDEMO-FROM-PROGRAM` | `PIC X(08)` | String | 8 | Calling COBOL program name | — |
| 10 | `CDEMO-TO-TRANID` | `PIC X(04)` | String | 4 | Target CICS transaction ID | — |
| 10 | `CDEMO-TO-PROGRAM` | `PIC X(08)` | String | 8 | Target COBOL program name for `XCTL` | Defaults to `'COSGN00C'` if blank |
| 10 | `CDEMO-USER-ID` | `PIC X(08)` | String | 8 | Signed-on user ID | Populated by `COSGN00C` |
| 10 | `CDEMO-USER-TYPE` | `PIC X(01)` | String (`enum`) | 1 | Signed-on user role | `88 CDEMO-USRTYP-ADMIN VALUE 'A'`; `88 CDEMO-USRTYP-USER VALUE 'U'` |
| 10 | `CDEMO-PGM-CONTEXT` | `PIC 9(01)` | Unsigned Zoned Int (`int`) | 1 | Screen entry state | `88 CDEMO-PGM-ENTER VALUE 0` (initial entry); `88 CDEMO-PGM-REENTER VALUE 1` (re-entry after user input) |
| 05 | `CDEMO-CUSTOMER-INFO` | Group | Group | 84 | Currently selected customer context | — |
| 10 | `CDEMO-CUST-ID` | `PIC 9(09)` | Unsigned Zoned Int (`int`/`long`) | 9 | Selected customer ID | — |
| 10 | `CDEMO-CUST-FNAME` | `PIC X(25)` | String | 25 | Selected customer first name | — |
| 10 | `CDEMO-CUST-MNAME` | `PIC X(25)` | String | 25 | Selected customer middle name | — |
| 10 | `CDEMO-CUST-LNAME` | `PIC X(25)` | String | 25 | Selected customer last name | — |
| 05 | `CDEMO-ACCOUNT-INFO` | Group | Group | 12 | Currently selected account context | — |
| 10 | `CDEMO-ACCT-ID` | `PIC 9(11)` | Unsigned Zoned Int (`long`) | 11 | Selected account ID | — |
| 10 | `CDEMO-ACCT-STATUS` | `PIC X(01)` | String | 1 | Selected account active status | — |
| 05 | `CDEMO-CARD-INFO` | Group | Group | 16 | Currently selected card context | — |
| 10 | `CDEMO-CARD-NUM` | `PIC 9(16)` | Unsigned Zoned Int (`String(16)`) | 16 | Selected 16-digit card number | — |
| 05 | `CDEMO-MORE-INFO` | Group | Group | 14 | Last displayed BMS map metadata | — |
| 10 | `CDEMO-LAST-MAP` | `PIC X(7)` | String | 7 | Last BMS map name | — |
| 10 | `CDEMO-LAST-MAPSET` | `PIC X(7)` | String | 7 | Last BMS mapset name | — |

### `CVCRD01Y.cpy` — `CC-WORK-AREAS`
- **Path**: `app/cpy/CVCRD01Y.cpy`
- **Storage**: Working-Storage CICS Screen/AID Work Area, Total Length: **213 bytes**
- **Referencing Programs**: `COACTUPC`, `COACTVWC`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COTRTLIC`, `COTRTUPC`

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning | Validation / 88-Levels |
|---:|---|---|---|---:|---|---|
| 01 | `CC-WORK-AREAS` | Group | Group | 213 | Common screen navigation & key-filter work area | — |
| 05 | `CC-WORK-AREA` | Group | Group | 213 | Inner group | — |
| 10 | `CCARD-AID` | `PIC X(5)` | String (`enum`) | 5 | Normalized 3270 AID key pressed (populated by `CSSTRPFY`) | 16 88-levels: `CCARD-AID-ENTER` (`'ENTER'`), `CLEAR`, `PA1  `, `PA2  `, `PFK01`..`PFK12` (PF13–PF24 mapped to `PFK01`..`PFK12`) |
| 10 | `CCARD-NEXT-PROG` | `PIC X(8)` | String | 8 | Next CICS program to `XCTL` to | — |
| 10 | `CCARD-NEXT-MAPSET` | `PIC X(7)` | String | 7 | Next BMS mapset name | — |
| 10 | `CCARD-NEXT-MAP` | `PIC X(7)` | String | 7 | Next BMS map name | — |
| 10 | `CCARD-ERROR-MSG` | `PIC X(75)` | String | 75 | Screen error message buffer | — |
| 10 | `CCARD-RETURN-MSG` | `PIC X(75)` | String | 75 | Return status message buffer | `88 CCARD-RETURN-MSG-OFF VALUE LOW-VALUES` |
| 10 | `CC-ACCT-ID` | `PIC X(11) VALUE SPACES` | String | 11 | Account ID screen filter (alphanumeric) | Validated numeric in `COACTVWC`/`COACTUPC`/`COCRDUPC` |
| 10 | `CC-ACCT-ID-N` | `REDEFINES CC-ACCT-ID PIC 9(11)` | Unsigned Zoned Int | (11) | Numeric overlay of `CC-ACCT-ID` | — |
| 10 | `CC-CARD-NUM` | `PIC X(16) VALUE SPACES` | String | 16 | Card number screen filter (alphanumeric) | — |
| 10 | `CC-CARD-NUM-N` | `REDEFINES CC-CARD-NUM PIC 9(16)` | Unsigned Zoned Int | (16) | Numeric overlay of `CC-CARD-NUM` | — |
| 10 | `CC-CUST-ID` | `PIC X(09) VALUE SPACES` | String | 9 | Customer ID screen filter (alphanumeric) | — |
| 10 | `CC-CUST-ID-N` | `REDEFINES CC-CUST-ID PIC 9(9)` | Unsigned Zoned Int | (9) | Numeric overlay of `CC-CUST-ID` | — |

### `COMEN02Y.cpy` — `CARDDEMO-MAIN-MENU-OPTIONS`
- **Path**: `app/cpy/COMEN02Y.cpy`
- **Storage**: Working-Storage Static Menu Table, Defined Data Length: **508 bytes** (`2 + 11 × 46`); `REDEFINES OCCURS 12 TIMES` spans **552 bytes**
- **Referencing Programs**: `COMEN01C`

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `CARDDEMO-MAIN-MENU-OPTIONS` | Group | Static Menu Config | 508 (554 w/ redef) | Main user menu items (11 active options) |
| 05 | `CDEMO-MENU-OPT-COUNT` | `PIC 9(02) VALUE 11` | Unsigned Zoned Int (`int`) | 2 | Count of active main menu options (bounds `COMEN01C` option validation: `1..11`) |
| 05 | `CDEMO-MENU-OPTIONS-DATA` | Group (`FILLER` literals) | Static Table | 506 | Hardcoded 11 menu entries: (1) Account View `COACTVWC`, (2) Account Update `COACTUPC`, (3) Credit Card List `COCRDLIC`, (4) Credit Card View `COCRDSLC`, (5) Credit Card Update `COCRDUPC`, (6) Transaction List `COTRN00C`, (7) Transaction View `COTRN01C`, (8) Transaction Add `COTRN02C`, (9) Transaction Reports `CORPT00C`, (10) Bill Payment `COBIL00C`, (11) Pending Authorization View `COPAUS0C` — all `USRTYPE = 'U'` |
| 05 | `CDEMO-MENU-OPTIONS` | `REDEFINES CDEMO-MENU-OPTIONS-DATA` | Array | (552) | Indexed view of menu options |
| 10 | `CDEMO-MENU-OPT` | `OCCURS 12 TIMES` | `MenuOption[12]` | (46 × 12) | One menu item (note: 12 slots vs 11 defined literals) |
| 15 | `CDEMO-MENU-OPT-NUM` | `PIC 9(02)` | Unsigned Zoned Int (`int`) | (2) | Menu option number (`01`–`11`) |
| 15 | `CDEMO-MENU-OPT-NAME` | `PIC X(35)` | String | (35) | Display label |
| 15 | `CDEMO-MENU-OPT-PGMNAME` | `PIC X(08)` | String | (8) | Target CICS program name |
| 15 | `CDEMO-MENU-OPT-USRTYPE` | `PIC X(01)` | String | (1) | Required user type (`'U'` = User, `'A'` = Admin) |

### `COADM02Y.cpy` — `CARDDEMO-ADMIN-MENU-OPTIONS`
- **Path**: `app/cpy/COADM02Y.cpy`
- **Storage**: Working-Storage Static Menu Table, Defined Data Length: **272 bytes** (`2 + 6 × 45`); `REDEFINES OCCURS 9 TIMES` spans **405 bytes**
- **Referencing Programs**: `COADM01C`

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `CARDDEMO-ADMIN-MENU-OPTIONS` | Group | Static Menu Config | 272 (407 w/ redef) | Admin menu items (6 active options, including 2 DB2 options) |
| 05 | `CDEMO-ADMIN-OPT-COUNT` | `PIC 9(02) VALUE 6` | Unsigned Zoned Int (`int`) | 2 | Count of active admin menu options (bounds `COADM01C` validation: `1..6`) |
| 05 | `CDEMO-ADMIN-OPTIONS-DATA` | Group (`FILLER` literals) | Static Table | 270 | Hardcoded 6 entries: (1) User List `COUSR00C`, (2) User Add `COUSR01C`, (3) User Update `COUSR02C`, (4) User Delete `COUSR03C`, (5) Transaction Type List/Update (Db2) `COTRTLIC`, (6) Transaction Type Maintenance (Db2) `COTRTUPC` |
| 05 | `CDEMO-ADMIN-OPTIONS` | `REDEFINES CDEMO-ADMIN-OPTIONS-DATA` | Array | (405) | Indexed view of admin menu options |
| 10 | `CDEMO-ADMIN-OPT` | `OCCURS 9 TIMES` | `AdminMenuOption[9]` | (45 × 9) | One admin menu item (note: 9 slots vs 6 defined literals) |
| 15 | `CDEMO-ADMIN-OPT-NUM` | `PIC 9(02)` | Unsigned Zoned Int (`int`) | (2) | Option number (`01`–`06`) |
| 15 | `CDEMO-ADMIN-OPT-NAME` | `PIC X(35)` | String | (35) | Display label |
| 15 | `CDEMO-ADMIN-OPT-PGMNAME` | `PIC X(08)` | String | (8) | Target CICS program name |

### `COTTL01Y.cpy` — `CCDA-SCREEN-TITLE`
- **Path**: `app/cpy/COTTL01Y.cpy`
- **Storage**: Working-Storage Screen Title Constants, Total Length: **120 bytes**
- **Referencing Programs**: All 21 online CICS programs

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `CCDA-SCREEN-TITLE` | Group | Constants | 120 | Standard 3270 screen header titles |
| 05 | `CCDA-TITLE01` | `PIC X(40) VALUE '      AWS Mainframe Modernization       '` | String | 40 | Screen header line 1 |
| 05 | `CCDA-TITLE02` | `PIC X(40) VALUE '              CardDemo                  '` | String | 40 | Screen header line 2 |
| 05 | `CCDA-THANK-YOU` | `PIC X(40) VALUE 'Thank you for using CCDA application... '` | String | 40 | Sign-off message |

---

## Entity 10: Date, Messaging, DB2 & Utility Copybooks

### `CODATECN.cpy` — `CODATECN-REC` (Date Format Conversion Interface)
- **Path**: `app/cpy/CODATECN.cpy`
- **Storage**: Batch Subprogram Interface (`CALL 'COBDATFT'`), Total Length: **80 bytes**
- **Referencing Programs**: `CBACT01C`

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning | Validation / 88-Levels |
|---:|---|---|---|---:|---|---|
| 01 | `CODATECN-REC` | Group | Interface DTO | 80 | Date conversion request/response area | — |
| 05 | `CODATECN-IN-REC` | Group | Input Group | 21 | Input date & format selector | — |
| 10 | `CODATECN-TYPE` | `PIC X` | String (`enum`) | 1 | Input date format code | `88 YYYYMMDD-IN VALUE "1"`; `88 YYYY-MM-DD-IN VALUE "2"` |
| 10 | `CODATECN-INP-DATE` | `PIC X(20)` | String | 20 | Input date string | — |
| 10 | `CODATECN-1INP` | `REDEFINES CODATECN-INP-DATE` | Group | (20) | `YYYYMMDD` overlay: `15 CODATECN-1YYYY` (`X(4)`), `CODATECN-1MM` (`X(2)`), `CODATECN-1DD` (`X(2)`), `CODATECN-1FIL` (`X(12)`) | — |
| 10 | `CODATECN-2INP` | `REDEFINES CODATECN-INP-DATE` | Group | (20) | `YYYY-MM-DD` overlay: `15 CODATECN-1O-YYYY` (`X(4)`), `CODATECN-1I-S1` (`X`), `CODATECN-1MM` (`X(2)`), `CODATECN-1I-S2` (`X`), `CODATECN-2YY` (`X(2)` — day), `CODATECN-2FIL` (`X(10)`) | — |
| 05 | `CODATECN-OUT-REC` | Group | Output Group | 21 | Output date & format selector | — |
| 10 | `CODATECN-OUTTYPE` | `PIC X` | String (`enum`) | 1 | Desired output format code | `88 YYYY-MM-DD-OP VALUE "1"`; `88 YYYYMMDD-OP VALUE "2"` |
| 10 | `CODATECN-0UT-DATE` | `PIC X(20)` | String | 20 | Converted output date *(leading zero `0` in name)* | — |
| 10 | `CODATECN-1OUT` | `REDEFINES CODATECN-0UT-DATE` | Group | (20) | `YYYY-MM-DD` overlay: `15 CODATECN-1O-YYYY` (`X(4)`), `1O-S1` (`X`), `1O-MM` (`X(2)`), `1O-S2` (`X`), `1O-DD` (`X(2)`), `1OFIL` (`X(10)`) | — |
| 10 | `CODATECN-2OUT` | `REDEFINES CODATECN-0UT-DATE` | Group | (20) | `YYYYMMDD` overlay: `15 CODATECN-2O-YYYY` (`X(4)`), `2O-MM` (`X(2)`), `2O-DD` (`X(2)`), `2OFIL` (`X(12)`) | — |
| 05 | `CODATECN-ERROR-MSG` | `PIC X(38)` | String | 38 | Conversion error message | — |

### `CSDAT01Y.cpy` — `WS-DATE-TIME`
- **Path**: `app/cpy/CSDAT01Y.cpy`
- **Storage**: Working-Storage Current Date/Time Formatter, Total Length: **58 bytes**
- **Referencing Programs**: All 21 online CICS programs

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `WS-DATE-TIME` | Group | Work Area | 58 | Holds `FUNCTION CURRENT-DATE` and formatted display date/time/timestamp |
| 05 | `WS-CURDATE-DATA` | Group | Group | 16 | Raw `CURRENT-DATE` target (`YYYYMMDDHHMMSShh`) |
| 10 | `WS-CURDATE` | Group (`15 WS-CURDATE-YEAR 9(4)`, `MONTH 9(2)`, `DAY 9(2)`) | Date Components | 8 | Current date parts |
| 10 | `WS-CURDATE-N` | `REDEFINES WS-CURDATE PIC 9(08)` | Unsigned Zoned Int | (8) | Numeric `YYYYMMDD` |
| 10 | `WS-CURTIME` | Group (`15 WS-CURTIME-HOURS 9(2)`, `MINUTE 9(2)`, `SECOND 9(2)`, `MILSEC 9(2)`) | Time Components | 8 | Current time parts |
| 10 | `WS-CURTIME-N` | `REDEFINES WS-CURTIME PIC 9(08)` | Unsigned Zoned Int | (8) | Numeric `HHMMSShh` |
| 05 | `WS-CURDATE-MM-DD-YY` | Group (`10 WS-CURDATE-MM 9(2)`, `'/'`, `DD 9(2)`, `'/'`, `YY 9(2)`) | Formatted String | 8 | Screen header date `MM/DD/YY` |
| 05 | `WS-CURTIME-HH-MM-SS` | Group (`10 WS-CURTIME-HH 9(2)`, `':'`, `MM 9(2)`, `':'`, `SS 9(2)`) | Formatted String | 8 | Screen header time `HH:MM:SS` |
| 05 | `WS-TIMESTAMP` | Group (`10 WS-TIMESTAMP-DT-YYYY 9(4)`, `'-'`, `MM 9(2)`, `'-'`, `DD 9(2)`, `' '`, `TM-HH 9(2)`, `':'`, `MM 9(2)`, `':'`, `SS 9(2)`, `'.'`, `MS6 9(6)`) | Formatted String | 26 | ISO/DB2 timestamp `YYYY-MM-DD HH:MM:SS.SSSSSS` |

### `CSUTLDWY.cpy` — Date Validation Working Storage
- **Path**: `app/cpy/CSUTLDWY.cpy`
- **Storage**: Working-Storage (`10`-level fields copied inside a program's `05` group), Total Length: **115 bytes**
- **Referencing Programs**: `COACTUPC`, `COTRTUPC`

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning | Validation / 88-Levels |
|---:|---|---|---|---:|---|---|
| 10 | `WS-EDIT-DATE-CCYYMMDD` | Group (`20 WS-EDIT-DATE-CCYY` → `25 CC X(2)`/`CC-N 9(2)`, `25 YY X(2)`/`YY-N 9(2)`; `20 CCYY-N REDEFINES 9(4)`; `20 MM X(2)`/`MM-N 9(2)`; `20 DD X(2)`/`DD-N 9(2)`) | Date Work Area | 8 | Date under validation (`CCYYMMDD`) | `THIS-CENTURY` (`20`), `LAST-CENTURY` (`19`); `WS-VALID-MONTH` (`1..12`), `WS-31-DAY-MONTH` (`1,3,5,7,8,10,12`), `WS-FEBRUARY` (`2`); `WS-VALID-DAY` (`1..31`), `WS-DAY-31` (`31`), `WS-DAY-30` (`30`), `WS-DAY-29` (`29`), `WS-VALID-FEB-DAY` (`1..28`). |
| 10 | `WS-EDIT-DATE-CCYYMMDD-N` | `REDEFINES WS-EDIT-DATE-CCYYMMDD PIC 9(8)` | Unsigned Zoned Int | (8) | Numeric 8-digit date | Passed to `FUNCTION INTEGER-OF-DATE` |
| 10 | `WS-EDIT-DATE-BINARY` | `PIC S9(9) BINARY` | Binary Fullword (`int`) | 4 | Lilian/integer day count of input date | — |
| 10 | `WS-CURRENT-DATE` | Group (`20 WS-CURRENT-DATE-YYYYMMDD X(8)` / `REDEFINES 9(8)`, `20 WS-CURRENT-DATE-BINARY S9(9) BINARY`) | Group | 12 | Current date in text/numeric (8 B) + integer day count (4 B) | Compared against `WS-EDIT-DATE-BINARY` for DOB future-date check |
| 10 | `WS-EDIT-DATE-FLGS` | Group (`20 WS-EDIT-YEAR-FLG X(1)`, `WS-EDIT-MONTH X(1)`, `WS-EDIT-DAY X(1)`) | Flags | 3 | Validation result flags | Group: `WS-EDIT-DATE-IS-VALID` (`LOW-VALUES`), `IS-INVALID` (`'000'`); Per-part: `ISVALID` (`LOW-VALUES`), `NOT-OK` (`'0'`), `BLANK` (`'B'`) |
| 10 | `WS-DATE-FORMAT` | `PIC X(08) VALUE 'YYYYMMDD'` | String | 8 | Format mask passed to `CSUTLDTC` | — |
| 10 | `WS-DATE-VALIDATION-RESULT` | Group (`20 WS-SEVERITY X(4)`/`REDEFINES 9(4)`, `FILLER X(11)`, `WS-MSG-NO X(4)`/`REDEFINES 9(4)`, `FILLER X(1)`, `WS-RESULT X(15)`, `FILLER X(1)`, `FILLER X(9)`, `WS-DATE X(10)`, `FILLER X(1)`, `FILLER X(10)`, `WS-DATE-FMT X(10)`, `FILLER X(1)`, `FILLER X(3)`) | Result Buffer | 80 | Formatted output returned by LE date validator `CSUTLDTC` | `WS-SEVERITY-N = 0` indicates valid date |

### `CSUTLDPY.cpy` — Reusable Date Validation Procedures (Procedure Division)
- **Path**: `app/cpy/CSUTLDPY.cpy` (375 lines)
- **Kind**: Procedure Division copybook (no data declarations; operates on `CSUTLDWY.cpy`)
- **Referencing Programs**: `COACTUPC`
- **Paragraphs & Validation Rules**:
  - `EDIT-YEAR-CCYY`: Non-blank, 4-digit numeric, century must be `19` or `20` (`LAST-CENTURY` / `THIS-CENTURY`).
  - `EDIT-MONTH`: Non-blank, numeric `1–12` (`WS-VALID-MONTH`).
  - `EDIT-DAY`: Non-blank, numeric `1–31` (`WS-VALID-DAY`).
  - `EDIT-DAY-MONTH-YEAR`: Rejects day 31 in 30-day months, day 30 in February, and Feb 29 in non-leap years (divisible by 4, or by 400 when `YY = 00`).
  - `EDIT-DATE-LE`: Calls LE date validation subprogram `CSUTLDTC` with `'YYYYMMDD'` mask; checks `WS-SEVERITY-N = 0`.
  - `EDIT-DATE-OF-BIRTH`: Ensures date is strictly before `FUNCTION CURRENT-DATE` (`WS-CURRENT-DATE-BINARY > WS-EDIT-DATE-BINARY`).

### `CSMSG01Y.cpy` — `CCDA-COMMON-MESSAGES`
- **Path**: `app/cpy/CSMSG01Y.cpy`
- **Storage**: Working-Storage Common Message Literals, Total Length: **100 bytes**
- **Referencing Programs**: All 21 online CICS programs

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `CCDA-COMMON-MESSAGES` | Group | Constants | 100 | Standard user-facing CICS status messages |
| 05 | `CCDA-MSG-THANK-YOU` | `PIC X(50) VALUE 'Thank you for using CardDemo application...      '` | String | 50 | Exit confirmation message |
| 05 | `CCDA-MSG-INVALID-KEY` | `PIC X(50) VALUE 'Invalid key pressed. Please see below...         '` | String | 50 | Invalid PF/AID key error message |

### `CSMSG02Y.cpy` — `ABEND-DATA`
- **Path**: `app/cpy/CSMSG02Y.cpy`
- **Storage**: Working-Storage Abend Diagnostic Structure, Total Length: **134 bytes**
- **Referencing Programs**: `COACTUPC`, `COACTVWC`, `COCRDSLC`, `COCRDUPC`, `COPAUS0C`, `COPAUS1C`, `COTRTUPC`

| Level | Field Name | PIC / Clauses | Resolved Type | Bytes | Business Meaning |
|---:|---|---|---|---:|---|
| 01 | `ABEND-DATA` | Group | Error DTO | 134 | Structured diagnostic payload displayed before `EXEC CICS ABEND` |
| 05 | `ABEND-CODE` | `PIC X(4) VALUE SPACES` | String | 4 | 4-char CICS/application abend code |
| 05 | `ABEND-CULPRIT` | `PIC X(8) VALUE SPACES` | String | 8 | Program name causing abend |
| 05 | `ABEND-REASON` | `PIC X(50) VALUE SPACES` | String | 50 | Short abend reason description |
| 05 | `ABEND-MSG` | `PIC X(72) VALUE SPACES` | String | 72 | Detailed operator diagnostic message |

### `CSSETATY.cpy` — BMS Field Error Attribute Template (Procedure Division)
- **Path**: `app/cpy/CSSETATY.cpy` (30 lines)
- **Kind**: Procedure Division `COPY ... REPLACING` snippet (no data declarations)
- **Referencing Programs**: `COACTUPC`, `COTRTUPC`
- **Behavior**: Parameterized with `(TESTVAR1)`, `(SCRNVAR2)`, and `(MAPNAME3)`. When `FLG-(TESTVAR1)-NOT-OK` or `FLG-(TESTVAR1)-BLANK` during `CDEMO-PGM-REENTER`, sets the BMS field color attribute to `DFHRED` and moves `'*'` into blank required fields.

### `CSSTRPFY.cpy` — `YYYY-STORE-PFKEY` (Procedure Division)
- **Path**: `app/cpy/CSSTRPFY.cpy` (85 lines)
- **Kind**: Procedure Division copybook (no data declarations; populates `CVCRD01Y.CCARD-AID`)
- **Referencing Programs**: `COACTUPC`, `COACTVWC`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COTRTLIC`, `COTRTUPC`
- **Behavior**: Maps CICS `EIBAID` (`DFHENTER`, `DFHCLEAR`, `DFHPA1`, `DFHPA2`, `DFHPF1`–`DFHPF24`) to `CCARD-AID-*` 88-level conditions, aliasing `PF13`–`PF24` to `PFK01`–`PFK12`.

### `CSDB2RWY.cpy` — DB2 Common Working Storage
- **Path**: `app/app-transaction-type-db2/cpy/CSDB2RWY.cpy`
- **Storage**: Working-Storage (`05`-level items included via `EXEC SQL INCLUDE CSDB2RWY`), Total Length: **817 bytes**
- **Referencing Programs**: `COTRTLIC`

| Level | Field Name | PIC / Clauses | Resolved Type (Java) | Bytes | Business Meaning | Validation / 88-Levels |
|---:|---|---|---|---:|---|---|
| 05 | `WS-DB2-COMMON-VARS` | Group | Group | 81 | DB2 status & error tracking variables | — |
| 10 | `WS-DISP-SQLCODE` | `PIC ----9` | Numeric Edited (`String(5)`) | 5 | Display-formatted `SQLCODE` | — |
| 10 | `WS-DUMMY-DB2-INT` | `PIC S9(4) COMP-3 VALUE 0` | Packed Decimal (`short`/`int`) | 3 | Target host variable for `SELECT 1 FROM SYSIBM.SYSDUMMY1` | — |
| 10 | `WS-DB2-PROCESSING-FLAG` | `PIC X(1)` | String (`boolean`) | 1 | DB2 call outcome flag | `88 WS-DB2-OK VALUE '0'`; `88 WS-DB2-ERROR VALUE '1'` |
| 10 | `WS-DB2-CURRENT-ACTION` | `PIC X(72) VALUE SPACES` | String | 72 | Description of current DB2 operation for error messages | — |
| 05 | `WS-DSNTIAC-FORMATTED` | Group | Group | 722 | Output buffer for IBM DB2 `DSNTIAC` SQLCA formatter | — |
| 10 | `WS-DSNTIAC-MESG-LEN` | `PIC S9(4) USAGE COMP VALUE +720` | Binary Halfword (`short`) | 2 | Total buffer length (`720` bytes) | — |
| 10 | `WS-DSNTIAC-FMTD-TEXT` | Group | Group | 720 | Formatted error text block | — |
| 15 | `WS-DSNTIAC-FMTD-TEXT-LINE` | `PIC X(72) OCCURS 10 TIMES VALUE SPACES` | `String[10]` | 720 | 10 lines × 72 bytes of formatted DB2 SQLCA message | — |
| 05 | `WS-DSNTIAC-LRECL` | `PIC S9(4) USAGE COMP VALUE +72` | Binary Halfword (`short`) | 2 | Line length (`72`) passed to `DSNTIAC` | — |
| 05 | `WS-DSNTIAC-ERROR` | Group | Group | 12 | Fallback error message if `DSNTIAC` returns non-zero | — |
| 10 | `WS-DSNTIAC-ERR-MSG` | `PIC X(10) VALUE 'DSNTIAC CD'` | String | 10 | Error prefix literal | — |
| 10 | `WS-DSNTIAC-ERR-CD-X` | `PIC X(02) VALUE SPACES` | String | 2 | `DSNTIAC` return code (alphanumeric) | — |
| 10 | `WS-DSNTIAC-ERR-CD` | `REDEFINES WS-DSNTIAC-ERR-CD-X PIC 9(02)` | Unsigned Zoned Int (`int`) | (2) | `DSNTIAC` return code (numeric) | `0` = success |

### `CSDB2RPY.cpy` — DB2 Common Procedures (Procedure Division)
- **Path**: `app/app-transaction-type-db2/cpy/CSDB2RPY.cpy` (89 lines)
- **Kind**: Procedure Division copybook (included via `EXEC SQL INCLUDE CSDB2RPY`; operates on `CSDB2RWY.cpy`)
- **Referencing Programs**: `COTRTLIC`
- **Paragraphs**:
  - `9998-PRIMING-QUERY`: Executes `SELECT 1 INTO :WS-DUMMY-DB2-INT FROM SYSIBM.SYSDUMMY1 FETCH FIRST 1 ROW ONLY` to verify DB2 connectivity; on non-zero `SQLCODE`, sets `WS-DB2-ERROR` and calls `9999-FORMAT-DB2-MESSAGE`.
  - `9999-FORMAT-DB2-MESSAGE`: Calls `DSNTIAC` to format `SQLCA` into `WS-DSNTIAC-FORMATTED` and concatenates `WS-DB2-CURRENT-ACTION`, `WS-DISP-SQLCODE`, and formatted text into `WS-RETURN-MSG`.

---

## Modernization Notes & Legacy Data Anomalies

| Category | Copybook(s) | Finding & Java Modernization Guidance |
|---|---|---|
| **Field Name Typos** | `CVACT01Y`, `CVACT02Y`, `CVEXPORT`, `CCPAURQY`, `CIPAUDTY`, `CODATECN` | `ACCT-EXPIRAION-DATE`, `CARD-EXPIRAION-DATE`, `PA-MERCHANT-CATAGORY-CODE`, `CODATECN-0UT-DATE` (zero `0`), `CODATECN-2YY` (represents day). Normalize spelling in Java domain models while preserving COBOL mapping annotations for ETL/file bridges. |
| **9's Complement IMS Keys** | `CIPAUDTY` (`COPAUA0C`, `CBPAUP0C`) | `PA-AUTH-DATE-9C = 99999 - YYDDD` and `PA-AUTH-TIME-9C = 999999999 - HHMMSSmmm` are inverted solely for descending IMS key order. Replace with standard `LocalDateTime` / `Instant` + `ORDER BY auth_timestamp DESC` index in SQL. |
| **REDEFINES Size Overrun** | `COADM02Y`, `COMEN02Y` | `CDEMO-ADMIN-OPTIONS` (`OCCURS 9`, 405 B) redefines 6 literals (270 B); `CDEMO-MENU-OPTIONS` (`OCCURS 12`, 552 B) redefines 11 literals (506 B). Safe only because `OPT-COUNT` bounds iteration. Replace with typed `List<MenuOption>`. |
| **Duplicate / Dead Copybooks** | `CUSTREC`, `UNUSED1Y` | `CUSTREC.cpy` duplicates `CVCUS01Y.cpy` (only `CUST-DOB-YYYYMMDD` differs). `UNUSED1Y.cpy` duplicates `CSUSR01Y.cpy` and is unreferenced. Consolidate into single `Customer` and `SecurityUser` entities. |
| **Plaintext Passwords & PII** | `CSUSR01Y`, `CVCUS01Y`, `CVACT02Y` | `SEC-USR-PWD` is stored in uppercase plaintext (8 chars); `CUST-SSN` and `CARD-NUM`/`CARD-CVV-CD` are unencrypted. Replace with salted password hashing (BCrypt/Argon2) and encryption/tokenization for PAN/SSN/CVV. |
| **Century Hardcoding** | `CSUTLDWY`, `CSUTLDPY`, `COCRDUPC` | `CSUTLDPY` restricts centuries to `19` and `20` (1900–2099); `COCRDUPC` restricts card expiry years to `1950–2099`. Use `java.time.LocalDate` with business-appropriate bounds. |
| **Signed Zoned Decimal** | `CVACT01Y`, `CVTRA01Y`, `CVTRA02Y`, `CVTRA05Y`, `CVTRA06Y`, `COSTM01` | `PIC S9(n)V99` stores sign as EBCDIC zone nibble overpunch on the final byte (e.g., `0xC1` = `+1`, `0xD1` = `-1`). EBCDIC-to-UTF8 migration ETL must decode signed zoned decimals and `COMP`/`COMP-3` binary fields before loading into relational DB / Java `BigDecimal`. |
