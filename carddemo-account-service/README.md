# CardDemo Account Management Service (`carddemo-account-service`)

Spring Boot 3 (Java 21) reimplementation of the AWS CardDemo Account Management sub-system (`CAVW`, `CAUP`, and `CBACT01C`–`CBACT04C`), preserving COBOL validation semantics, `CSLKPCDY` lookup tables, and `WS-INFO-MSG` / `WS-RETURN-MSG` error literals.

## Scope

- **Online**: Account View (`COACTVWC.cbl` / `CAVW`) and Account/Customer Update (`COACTUPC.cbl` / `CAUP`), replacing the two-phase F5-confirm CICS screen flow with a single `@Transactional` `PUT` endpoint.
- **Batch**: Spring Batch jobs replacing `CBACT01C`–`CBACT04C` and their JCL (`READACCT.jcl`, `READCARD.jcl`, `READXREF.jcl`, `INTCALC.jcl`), triggerable via REST (`/api/batch/*`) or optional cron schedule.
- **Read-only lookups**: Card Xref (`CARDXREF` / `CXACAIX`) and Card (`CARDDAT`) lookups only. Card management, transaction processing, and full security sub-systems are intentionally out of scope.

---

## COBOL Program / JCL to Java Mapping

| Legacy Artifact | Type | Java Class / Component | Endpoint / Job |
|---|---|---|---|
| `app/cbl/COACTVWC.cbl` (tran `CAVW`) | CICS Online | `AccountViewService`, `AccountController` | `GET /api/accounts/{id}` |
| `app/cbl/COACTUPC.cbl` (tran `CAUP`) | CICS Online | `AccountUpdateService`, `AccountValidator`, `AccountController` | `PUT /api/accounts/{id}` |
| `app/cpy/CSLKPCDY.cpy` | Copybook | `LookupCodeTables` (`src/main/resources/lookups/*.txt`) | Area code, US state, state-ZIP prefix validation |
| `app/cpy/CSUTLDPY.cpy` | Copybook | `AccountValidator.editDateCcyymmdd`, `editDateOfBirth` | CCYY-MM-DD, leap year, future DOB validation |
| `app/cpy/CSMSG01Y.cpy`, `CSMSG02Y.cpy` | Copybook | `CobolMessages`, `GlobalExceptionHandler` | HTTP 400/404 responses with COBOL literals |
| `app/cpy/CSUSR01Y.cpy` (`USRSEC`) | Copybook | `SecurityConfig` | HTTP Basic auth (`USER` / `ADMIN` roles) |
| `app/cbl/CBACT01C.cbl` / `READACCT.jcl` | Batch / JCL | `AccountBatchConfig.cbact01cJob` | `POST /api/batch/cbact01c` |
| `app/cbl/CBACT02C.cbl` / `READCARD.jcl` | Batch / JCL | `AccountBatchConfig.cbact02cJob` | `POST /api/batch/cbact02c` |
| `app/cbl/CBACT03C.cbl` / `READXREF.jcl` | Batch / JCL | `AccountBatchConfig.cbact03cJob` | `POST /api/batch/cbact03c` |
| `app/cbl/CBACT04C.cbl` / `INTCALC.jcl` | Batch / JCL | `AccountBatchConfig.cbact04cJob`, `AccountBatchScheduler` | `POST /api/batch/cbact04c?runDate=YYYYMMDD00` |

---

## VSAM File / Copybook to JPA Table Mapping

| VSAM Dataset / AIX | Copybook | JPA Table | JPA Entity | Repository |
|---|---|---|---|---|
| `ACCTDAT` | `CVACT01Y.cpy` (300 bytes) | `accounts` | `Account` | `AccountRepository` |
| `CUSTDAT` | `CVCUS01Y.cpy` (500 bytes) | `customers` | `Customer` | `CustomerRepository` |
| `CARDXREF` + AIX `CXACAIX` | `CVACT03Y.cpy` (50 bytes) | `card_xref` (index `idx_card_xref_acct_id` on `acct_id`) | `CardXref` | `CardXrefRepository` |
| `CARDDAT` (read-only) | `CVACT02Y.cpy` (150 bytes) | `cards` | `Card` | `CardRepository` |
| `TCATBALF` (batch input) | `CVTRA01Y.cpy` (50 bytes) | `tran_cat_bal` | `TransactionCategoryBalance` | `TransactionCategoryBalanceRepository` |
| `DISCGRP` (batch lookup) | `CVTRA02Y.cpy` (50 bytes) | `disclosure_group` | `DisclosureGroup` | `DisclosureGroupRepository` |
| `TRANSACT` (CBACT04C output) | `CVTRA05Y.cpy` (350 bytes) | `interest_transactions` | `InterestTransaction` | `InterestTransactionRepository` |

### COBOL Type Conversions
- `ACCT-ID PIC 9(11)` → `Long` (formatted as 11 zero-padded digits in REST view DTO)
- `S9(10)V99` monetary fields (`ACCT-CURR-BAL`, `ACCT-CREDIT-LIMIT`, `ACCT-CASH-CREDIT-LIMIT`, `ACCT-CURR-CYC-CREDIT`, `ACCT-CURR-CYC-DEBIT`) → `BigDecimal` (`precision = 12, scale = 2`)
- `PIC X(10)` dates (`ACCT-OPEN-DATE`, `ACCT-EXPIRAION-DATE`, `ACCT-REISSUE-DATE`, `CUST-DOB-YYYY-MM-DD`) → `LocalDate`
- Status, group, name, address, phone, SSN, and ID fields → `String`

---

## BMS Screen Field to DTO Field Mapping

| `COACTVW.bms` (View) | `COACTUP.bms` (Update) | Copybook Field | DTO Field (`AccountViewResponse` / `AccountUpdateRequest`) |
|---|---|---|---|
| `ACCTSID` | `ACCTSID` | `ACCT-ID` | `acctId` (path variable `{id}` on PUT) |
| `ACSTTUS` | `ACSTTUS` | `ACCT-ACTIVE-STATUS` | `activeStatus` |
| `ACURBAL` | `ACURBAL` | `ACCT-CURR-BAL` | `currBal` |
| `ACRDLIM` | `ACRDLIM` | `ACCT-CREDIT-LIMIT` | `creditLimit` |
| `ACSHLIM` | `ACSHLIM` | `ACCT-CASH-CREDIT-LIMIT` | `cashCreditLimit` |
| `ADTOPEN` | `OPNYEAR`/`OPNMON`/`OPNDAY` | `ACCT-OPEN-DATE` | `openDate` (`YYYY-MM-DD`) |
| `AEXPDT` | `EXPYEAR`/`EXPMON`/`EXPDAY` | `ACCT-EXPIRAION-DATE` | `expirationDate` (`YYYY-MM-DD`) |
| `AREISDT` | `RISYEAR`/`RISMON`/`RISDAY` | `ACCT-REISSUE-DATE` | `reissueDate` (`YYYY-MM-DD`) |
| `ACRCYCR` | `ACRCYCR` | `ACCT-CURR-CYC-CREDIT` | `currCycCredit` |
| `ACRCYDB` | `ACRCYDB` | `ACCT-CURR-CYC-DEBIT` | `currCycDebit` |
| `AADDGRP` | `AADDGRP` | `ACCT-GROUP-ID` | `groupId` |
| `ACSTNUM` | `ACSTNUM` | `CUST-ID` | `custId` (read-only) |
| `ACSTSSN` | `ACTSSN1`/`ACTSSN2`/`ACTSSN3` | `CUST-SSN` | `ssn` (`XXX-XX-XXXX`) |
| `ACSTDOB` | `DOBYEAR`/`DOBMON`/`DOBDAY` | `CUST-DOB-YYYY-MM-DD` | `dob` (`YYYY-MM-DD`) |
| `ACSTFCO` | `ACSTFCO` | `CUST-FICO-CREDIT-SCORE` | `ficoCreditScore` |
| `ACSFNAM` | `ACSFNAM` | `CUST-FIRST-NAME` | `firstName` |
| `ACSMNAM` | `ACSMNAM` | `CUST-MIDDLE-NAME` | `middleName` |
| `ACSLNAM` | `ACSLNAM` | `CUST-LAST-NAME` | `lastName` |
| `ACSADL1` | `ACSADL1` | `CUST-ADDR-LINE-1` | `addrLine1` |
| `ACSADL2` | `ACSADL2` | `CUST-ADDR-LINE-2` | `addrLine2` |
| `ACSCITY` | `ACSCITY` | `CUST-ADDR-LINE-3` | `city` |
| `ACSSTTE` | `ACSSTTE` | `CUST-ADDR-STATE-CD` | `stateCode` |
| `ACSZIPC` | `ACSZIPC` | `CUST-ADDR-ZIP` | `zipCode` |
| `ACSCTRY` | `ACSCTRY` | `CUST-ADDR-COUNTRY-CD` | `countryCode` |
| `ACSPHN1` | `ACSPHN1` | `CUST-PHONE-NUM-1` | `phoneNum1` (`(XXX)XXX-XXXX`) |
| `ACSPHN2` | `ACSPHN2` | `CUST-PHONE-NUM-2` | `phoneNum2` (`(XXX)XXX-XXXX`) |
| `ACSGOVT` | `ACSGOVT` | `CUST-GOVT-ISSUED-ID` | `govtIssuedId` |
| `ACSEFTC` | `ACSEFTC` | `CUST-EFT-ACCOUNT-ID` | `eftAccountId` |
| `ACSPFLG` | `ACSPFLG` | `CUST-PRI-CARD-HOLDER-IND` | `primaryCardHolderInd` |
| `INFOMSG` / `ERRMSG` | `INFOMSG` / `ERRMSG` | `WS-INFO-MSG` / `WS-RETURN-MSG` | `infoMessage` / `ApiErrorResponse.message` |

---

## Building and Running

Requires Java 21. A Maven Wrapper (`./mvnw`) is included.

```bash
cd carddemo-account-service

# Run all unit, integration, batch, and COBOL parity tests
./mvnw test

# Run the service with CardDemo ASCII sample data preloaded
./mvnw spring-boot:run -Dspring-boot.run.arguments="--carddemo.data.load-on-startup=true"
```

### Default Security (HTTP Basic)
- Regular user (`ROLE_USER`): `USER0001` / `PASSWORD` (access to `/api/accounts/**`)
- Admin user (`ROLE_ADMIN`, `ROLE_USER`): `ADMIN001` / `PASSWORD` (access to `/api/accounts/**` and `/api/batch/**`)
- Override via `carddemo.security.users.*` properties before non-local deployment.

### Example Requests

```bash
# View account 00000000001
curl -u USER0001:PASSWORD http://localhost:8080/api/accounts/00000000001

# Trigger monthly interest calculation (CBACT04C / INTCALC.jcl)
curl -u ADMIN001:PASSWORD -X POST "http://localhost:8080/api/batch/cbact04c?runDate=2022071800"
```
