# CardDemo Application Inventory

Inventory of the COBOL and JCL estate in `codev-workshops/uc-legacy-modernization-cobol-to-java` (branch `main`). Everything here comes from static analysis of the source: header comments, `SELECT/ASSIGN`, `EXEC CICS`, `EXEC SQL`, `EXEC DLI`/`CBLTDLI`, MQ API calls, `COPY`/`EXEC SQL INCLUDE`, JCL `EXEC`/`DD` statements, and the CICS CSD definitions.

## 1. Summary

| Area | Count |
|---|---|
| COBOL programs, `app/cbl/` | 31 |
| COBOL programs, `app/app-authorization-ims-db2-mq/cbl/` | 8 |
| COBOL programs, `app/app-transaction-type-db2/cbl/` | 3 |
| COBOL programs, `app/app-vsam-mq/cbl/` | 2 |
| **Total COBOL programs** | **44** (5 have an uppercase `.CBL` extension) |
| JCL jobs, `app/jcl/` | 38 |
| JCL jobs, `app/app-authorization-ims-db2-mq/jcl/` | 5 |
| JCL jobs, `app/app-transaction-type-db2/jcl/` | 3 |
| Cataloged procs, `app/proc/` | 2 |

| Classification | Programs |
|---|---|
| Online CICS (BMS screen) | 21: COSGN00C, COMEN01C, COADM01C, COACTVWC, COACTUPC, COCRDLIC, COCRDSLC, COCRDUPC, COTRN00C, COTRN01C, COTRN02C, COBIL00C, CORPT00C, COUSR00C, COUSR01C, COUSR02C, COUSR03C, COPAUS0C, COPAUS1C, COTRTLIC, COTRTUPC |
| Online CICS (no screen: MQ-triggered or LINKed) | 4: COPAUA0C, COPAUS2C, COACCT01, CODATE01 |
| Batch | 17: CBACT01C, CBACT02C, CBACT03C, CBACT04C, CBCUS01C, CBEXPORT, CBIMPORT, CBSTM03A, CBTRN01C, CBTRN02C, CBTRN03C, COBSWAIT, CBPAUP0C, DBUNLDGS, PAUDBLOD, PAUDBUNL, COBTUPDT |
| Utility / Subroutine | 2: CSUTLDTC (date validation, called from CICS), CBSTM03B (batch file-I/O subroutine) |

Total: 21 + 4 + 17 + 2 = 44.

### CICS transaction-to-program map (from `app/csd/*`, `app/app-*/csd/*`)

| Tran | Program | Tran | Program | Tran | Program |
|---|---|---|---|---|---|
| CC00 | COSGN00C | CT00 | COTRN00C | CU00 | COUSR00C |
| CM00 | COMEN01C | CT01 | COTRN01C | CU01 | COUSR01C |
| CA00 | COADM01C | CT02 | COTRN02C | CU02 | COUSR02C |
| CAVW | COACTVWC | CB00 | COBIL00C | CU03 | COUSR03C |
| CAUP | COACTUPC | CR00 | CORPT00C | CP00 | COPAUA0C |
| CCLI | COCRDLIC | CTLI | COTRTLIC | CPVS | COPAUS0C |
| CCDL | COCRDSLC | CTTU | COTRTUPC | CPVD | COPAUS1C |
| CCUP | COCRDUPC | CDRA | COACCT01 | CDRD | CODATE01 |

### CICS FILE names to VSAM datasets

| CICS FILE | Dataset (from the JCL) | Content |
|---|---|---|
| ACCTDAT | AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS | Account master |
| CARDDAT | AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS | Card master |
| CARDAIX | AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX.PATH | Card by account ID (AIX path) |
| CUSTDAT | AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS | Customer master |
| CCXREF | AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS | Card-to-account/customer cross-reference |
| CXACAIX | AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX.PATH | Cross-reference by account ID (AIX path) |
| TRANSACT | AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS | Transaction master |
| USRSEC | AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS | User security (sign-on) |

---

## 2. COBOL Program Inventory

Notation for I/O: **R** = read, **W** = write/insert, **U** = update/rewrite, **D** = delete, **B** = browse (STARTBR/READNEXT/READPREV). Batch DD names are listed with their ASSIGN names.

### 2.1 Core CardDemo: `app/cbl/` (31)

#### Batch

| Program | Path | Purpose | Key I/O | Copybooks |
|---|---|---|---|---|
| CBACT01C | app/cbl/CBACT01C.cbl | Reads the account master and writes it out in 3 formats: fixed-length with COMP/COMP-3 fields, an array (OCCURS) layout, and variable-length records. Shows data-type conversion. Calls the assembler routine `COBDATFT` for date formatting. | R: ACCTFILE (ACCTDATA KSDS). W: OUTFILE (ACCTDATA.PSCOMP), ARRYFILE (ACCTDATA.ARRYPS), VBRCFILE (ACCTDATA.VBPS) | CVACT01Y, CODATECN |
| CBACT02C | app/cbl/CBACT02C.cbl | Reads the card data file and prints every record. | R: CARDFILE (CARDDATA KSDS) | CVACT02Y |
| CBACT03C | app/cbl/CBACT03C.cbl | Reads the card/account cross-reference file and prints every record. | R: XREFFILE (CARDXREF KSDS) | CVACT03Y |
| CBACT04C | app/cbl/CBACT04C.cbl | Interest calculator. Reads transaction-category balances, looks up the disclosure-group interest rate (falls back to the DEFAULT group), computes monthly interest, writes an interest transaction for each account, and updates account balances. The run date comes from PARM. | R: TCATBALF (TCATBALF KSDS), XREFFILE (CARDXREF KSDS + AIX path XREFFIL1), DISCGRP (DISCGRP KSDS). U: ACCTFILE (ACCTDATA KSDS). W: TRANSACT (SYSTRAN GDG +1) | CVTRA01Y, CVACT03Y, CVTRA02Y, CVACT01Y, CVTRA05Y |
| CBCUS01C | app/cbl/CBCUS01C.cbl | Reads the customer data file and prints every record. | R: CUSTFILE (CUSTDATA KSDS) | CVCUS01Y |
| CBEXPORT | app/cbl/CBEXPORT.cbl | Branch-migration export. Reads the normalized customer, account, xref, transaction and card files and writes one multi-record-type export file. | R: CUSTFILE, ACCTFILE, XREFFILE, TRANSACT, CARDFILE (all KSDS). W: EXPFILE (EXPORT.DATA KSDS) | CVCUS01Y, CVACT01Y, CVACT03Y, CVTRA05Y, CVACT02Y, CVEXPORT |
| CBIMPORT | app/cbl/CBIMPORT.cbl | Branch-migration import. Reads the multi-record export file, validates it, and splits it into separate normalized customer, account, xref, transaction and card files plus an error file. | R: EXPFILE. W: CUSTOUT, ACCTOUT, XREFOUT, TRNXOUT, CARDOUT, ERROUT | CVCUS01Y, CVACT01Y, CVACT03Y, CVTRA05Y, CVACT02Y, CVEXPORT |
| CBSTM03A | app/cbl/CBSTM03A.CBL | Produces account statements in plain text and HTML. Drives all file I/O through the subroutine `CBSTM03B`. Shows `ALTER`/`GO TO`, COMP/COMP-3 fields, and in-memory tables. | R (through CBSTM03B): TRNXFILE (TRXFL KSDS), XREFFILE, CUSTFILE, ACCTFILE. W: STMTFILE (STATEMNT.PS), HTMLFILE (STATEMNT.HTML) | COSTM01, CVACT03Y, CUSTREC, CVACT01Y |
| CBTRN01C | app/cbl/CBTRN01C.cbl | Daily-transaction validation driver. Reads each daily transaction, looks up the card xref and the account, and displays the results. Posts nothing. No JCL in the repo runs it; POSTTRAN runs CBTRN02C. | R: DALYTRAN (PS), CUSTFILE, XREFFILE, CARDFILE, ACCTFILE, TRANFILE (all opened INPUT) | CVTRA06Y, CVCUS01Y, CVACT03Y, CVACT02Y, CVACT01Y, CVTRA05Y |
| CBTRN02C | app/cbl/CBTRN02C.cbl | Posts daily transactions. Validates each one against the xref, the account, the credit limit and the expiry date. Writes valid transactions to the transaction master, updates the account balance and the category balance (TCATBAL), and writes rejects with a reason code. | R: DALYTRAN (DALYTRAN.PS), XREFFILE. W: TRANFILE (TRANSACT KSDS), DALYREJS (DALYREJS GDG +1). U: ACCTFILE, TCATBALF (KSDS, I-O) | CVTRA06Y, CVTRA05Y, CVACT03Y, CVTRA01Y, CVACT01Y |
| CBTRN03C | app/cbl/CBTRN03C.cbl | Prints the transaction detail report for a date range, with page, account and grand totals. Looks up transaction type and category descriptions. | R: TRANFILE (TRANSACT.DALY GDG), CARDXREF (KSDS), TRANTYPE (KSDS), TRANCATG (KSDS), DATEPARM (PS). W: TRANREPT (TRANREPT GDG +1) | CVTRA05Y, CVACT03Y, CVTRA03Y, CVTRA04Y, CVTRA07Y |
| COBSWAIT | app/cbl/COBSWAIT.cbl | Utility job step that waits for a number of centiseconds read from SYSIN. Calls the assembler routine `MVSWAIT`. | R: SYSIN (wait time) | none |

#### Utility / Subroutine

| Program | Path | Purpose | Key I/O | Copybooks |
|---|---|---|---|---|
| CBSTM03B | app/cbl/CBSTM03B.CBL | Batch file-I/O subroutine for CBSTM03A, called as `CALL 'CBSTM03B' USING LK-M03B-AREA`. Performs open, sequential read, keyed read and close for each file, selected by DD name and operation code. | R: TRNXFILE (KSDS, sequential), XREFFILE (KSDS, sequential), CUSTFILE (KSDS, random), ACCTFILE (KSDS, random) | none (record layouts are inline) |
| CSUTLDTC | app/cbl/CSUTLDTC.cbl | Date-validation subroutine. Wraps the LE `CEEDAYS` service (`USING LS-DATE, LS-DATE-FORMAT, LS-RESULT`) and returns a validity message. Called by COTRN02C and CORPT00C. | none (LE service call only) | none |

#### Online CICS

| Program | Path | Tran | Purpose | Key I/O | Copybooks |
|---|---|---|---|---|---|
| COSGN00C | app/cbl/COSGN00C.cbl | CC00 | Sign-on screen. Checks the user ID and password against USRSEC, then XCTLs to the admin menu (COADM01C) or the user menu (COMEN01C) based on user type. | R: USRSEC. Map COSGN00 | COCOM01Y, COSGN00, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| COMEN01C | app/cbl/COMEN01C.cbl | CM00 | Main menu for regular users. Uses the option table to XCTL to each function. Runs `EXEC CICS INQUIRE PROGRAM` to check that an optional module (such as COPAUS0C) is installed. | Map COMEN01. No file I/O | COCOM01Y, COMEN01, COMEN02Y, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| COADM01C | app/cbl/COADM01C.cbl | CA00 | Admin menu: user list/add/update/delete and transaction-type maintenance (COTRTLIC/COTRTUPC). | Map COADM01. No file I/O | COCOM01Y, COADM01, COADM02Y, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| COACTVWC | app/cbl/COACTVWC.cbl | CAVW | Account view. Finds the card xref by account through the AIX, then reads the account and customer records. | R: CXACAIX, ACCTDAT, CUSTDAT. Map COACTVW | COCOM01Y, COACTVW, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CVACT01Y, CVACT02Y, CVACT03Y, CVCRD01Y, CVCUS01Y, DFHAID, DFHBMSCA |
| COACTUPC | app/cbl/COACTUPC.cbl | CAUP | Account update, the largest program at about 4,200 lines. Edits and validates account and customer fields (dates, SSN, phone, state/ZIP lookup), then updates both records under SYNCPOINT. | R: CXACAIX. R/U: ACCTDAT, CUSTDAT (READ UPDATE + REWRITE). Map COACTUP | COACTUP, COCOM01Y, COTTL01Y, CSDAT01Y, CSLKPCDY, CSMSG01Y, CSMSG02Y, CSSETATY, CSUSR01Y, CSUTLDPY, CVACT01Y, CVACT03Y, CVCRD01Y, CVCUS01Y, DFHAID, DFHBMSCA |
| COCRDLIC | app/cbl/COCRDLIC.cbl | CCLI | Paged credit-card list. Admins see all cards; other users see only the cards for the account in the COMMAREA. Links to card view and card update. | B: CARDDAT (STARTBR/READNEXT/READPREV). Map COCRDLI | COCOM01Y, COCRDLI, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, CVACT02Y, CVCRD01Y, DFHAID, DFHBMSCA |
| COCRDSLC | app/cbl/COCRDSLC.cbl | CCDL | Credit-card detail view, by card number or by account. | R: CARDDAT, CARDAIX. Map COCRDSL | COCOM01Y, COCRDSL, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CVACT02Y, CVCRD01Y, CVCUS01Y, DFHAID, DFHBMSCA |
| COCRDUPC | app/cbl/COCRDUPC.cbl | CCUP | Credit-card update: embossed name, status, expiry. Detects concurrent changes before it rewrites. | R/U: CARDDAT (READ UPDATE + REWRITE). Map COCRDUP | COCOM01Y, COCRDUP, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CVACT02Y, CVCRD01Y, CVCUS01Y, DFHAID, DFHBMSCA |
| COTRN00C | app/cbl/COTRN00C.cbl | CT00 | Paged transaction list. | B: TRANSACT. Map COTRN00 | COCOM01Y, COTRN00, COTTL01Y, CSDAT01Y, CSMSG01Y, CVTRA05Y, DFHAID, DFHBMSCA |
| COTRN01C | app/cbl/COTRN01C.cbl | CT01 | View a single transaction. | R: TRANSACT. Map COTRN01 | COCOM01Y, COTRN01, COTTL01Y, CSDAT01Y, CSMSG01Y, CVTRA05Y, DFHAID, DFHBMSCA |
| COTRN02C | app/cbl/COTRN02C.cbl | CT02 | Add a transaction. Validates the card or account through the xref and the dates through CSUTLDTC, finds the last transaction ID by browsing backwards, then writes the new record. | R: CXACAIX, CCXREF. B: TRANSACT (READPREV). W: TRANSACT. Map COTRN02. CALL CSUTLDTC | COCOM01Y, COTRN02, COTTL01Y, CSDAT01Y, CSMSG01Y, CVACT01Y, CVACT03Y, CVTRA05Y, DFHAID, DFHBMSCA |
| COBIL00C | app/cbl/COBIL00C.cbl | CB00 | Online bill payment. Pays the full account balance, writes a payment transaction, and zeroes the balance. | R/U: ACCTDAT. R: CXACAIX. B: TRANSACT (READPREV). W: TRANSACT. Map COBIL00 | COBIL00, COCOM01Y, COTTL01Y, CSDAT01Y, CSMSG01Y, CVACT01Y, CVACT03Y, CVTRA05Y, DFHAID, DFHBMSCA |
| CORPT00C | app/cbl/CORPT00C.cbl | CR00 | Transaction report request: monthly, yearly or custom date range. Builds JCL in storage that runs `PROC=TRANREPT` (JCLLIB `AWS.M2.CARDDEMO.PROC`) and submits it to the internal reader through the extrapartition TDQ. | W: TDQ `JOBS` (WRITEQ TD). Map CORPT00. CALL CSUTLDTC | COCOM01Y, CORPT00, COTTL01Y, CSDAT01Y, CSMSG01Y, CVTRA05Y, DFHAID, DFHBMSCA |
| COUSR00C | app/cbl/COUSR00C.cbl | CU00 | Paged list of users (admin). | B: USRSEC. Map COUSR00 | COCOM01Y, COTTL01Y, COUSR00, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| COUSR01C | app/cbl/COUSR01C.cbl | CU01 | Add a regular or admin user. | W: USRSEC. Map COUSR01 | COCOM01Y, COTTL01Y, COUSR01, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| COUSR02C | app/cbl/COUSR02C.cbl | CU02 | Update a user. | R/U: USRSEC. Map COUSR02 | COCOM01Y, COTTL01Y, COUSR02, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| COUSR03C | app/cbl/COUSR03C.cbl | CU03 | Delete a user. | R/D: USRSEC. Map COUSR03 | COCOM01Y, COTTL01Y, COUSR03, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |

### 2.2 Authorization module: `app/app-authorization-ims-db2-mq/cbl/` (8)

IMS database: PAUTDB, a HIDAM database with DBDs `DBPAUTP0` and `DBPAUTX0` (index), DD names `DDPAUTP0` and `DDPAUTX0`. Root segment `PAUTSUM0` is the pending-authorization summary per account. Child segment `PAUTDTL1` is the authorization detail. PSBs are in `ims/`: PSBPAUTB, PSBPAUTL, PAUTBUNL, DLIGSAMP.

| Program | Path | Type | Purpose | Key I/O | Copybooks |
|---|---|---|---|---|---|
| CBPAUP0C | app/app-authorization-ims-db2-mq/cbl/CBPAUP0C.cbl | Batch (IMS BMP) | Deletes expired pending authorizations. Walks the summaries (GN) and their details (GNP), deletes expired details, deletes summaries left with no details, and takes checkpoints (CHKP). Expiry-days and checkpoint parameters come from SYSIN. | IMS PSB PSBPAUTB: GN/GNP/DLET on PAUTSUM0 and PAUTDTL1. CHKP | CIPAUSMY, CIPAUDTY |
| COPAUA0C | app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl | Online CICS (MQ-triggered, tran CP00) | Card authorization decision engine. Started by an MQ trigger; the request queue name comes from MQTM. Gets each authorization request, reads the xref, account and customer records, checks available credit, writes an approve or decline reply to the request's MQMD ReplyToQ, and records the authorization in IMS. Errors are logged to TDQ CSSL. | MQ: MQOPEN/MQGET on the request queue, MQPUT1 on the reply queue. CICS R: CCXREF, ACCTDAT, CUSTDAT. IMS PSB PSBPAUTB: GU/REPL/ISRT on PAUTSUM0 and ISRT on PAUTDTL1 | CMQV, CMQODV, CMQMDV, CMQPMOV, CMQGMOV, CMQTML, CCPAURQY, CCPAURLY, CCPAUERY, CIPAUSMY, CIPAUDTY, CVACT01Y, CVACT03Y, CVCUS01Y |
| COPAUS0C | app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl | Online CICS (tran CPVS) | Pending-authorization summary screen for an account: account and customer header plus a paged list of authorizations. | CICS R: CXACAIX, ACCTDAT, CUSTDAT. IMS PSB PSBPAUTB: GU PAUTSUM0, GNP PAUTDTL1. Map COPAU00 | CIPAUSMY, CIPAUDTY, COCOM01Y, COPAU00, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CVACT01Y, CVACT02Y, CVACT03Y, CVCUS01Y, DFHAID, DFHBMSCA |
| COPAUS1C | app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl | Online CICS (tran CPVD) | Authorization detail screen with next/previous paging. PF key marks an authorization as fraud: it `EXEC CICS LINK`s to COPAUS2C, then updates the IMS detail segment. | IMS PSB PSBPAUTB: GU PAUTSUM0, GNP/REPL PAUTDTL1. LINK COPAUS2C. Map COPAU01 | CIPAUSMY, CIPAUDTY, COCOM01Y, COPAU01, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, DFHAID, DFHBMSCA |
| COPAUS2C | app/app-authorization-ims-db2-mq/cbl/COPAUS2C.cbl | Online CICS (LINKed subprogram, no screen) | Marks an authorization as fraud or removes the fraud flag in DB2. Inserts a row and, if the row already exists, updates it instead. | DB2: INSERT/UPDATE `CARDDEMO.AUTHFRDS` | CIPAUDTY. SQL INCLUDE: SQLCA, AUTHFRDS |
| DBUNLDGS | app/app-authorization-ims-db2-mq/cbl/DBUNLDGS.CBL | Batch (IMS DLI) | Unloads the PAUTDB root and child segments to GSAM datasets. | IMS PSB DLIGSAMP: CBLTDLI GN PAUTSUM0 and GNP PAUTDTL1 through PAUTBPCB. GSAM ISRT through PASFLPCB (root, PASFILOP) and PADFLPCB (child, PADFILOP) | IMSFUNCS, CIPAUSMY, CIPAUDTY, PAUTBPCB, PASFLPCB, PADFLPCB |
| PAUDBLOD | app/app-authorization-ims-db2-mq/cbl/PAUDBLOD.CBL | Batch (IMS BMP) | Loads PAUTDB from sequential root and child files: ISRT root, then GU the parent and ISRT the child. | R: INFILE1 (PAUTDB.ROOT.FILEO), INFILE2 (PAUTDB.CHILD.FILEO). IMS PSB PSBPAUTB: ISRT/GU on PAUTSUM0, ISRT on PAUTDTL1 | IMSFUNCS, CIPAUSMY, CIPAUDTY, PAUTBPCB |
| PAUDBUNL | app/app-authorization-ims-db2-mq/cbl/PAUDBUNL.CBL | Batch (IMS DLI) | Unloads PAUTDB to sequential root and child files. | IMS PSB PAUTBUNL: GN PAUTSUM0, GNP PAUTDTL1. W: OUTFIL1 (PAUTDB.ROOT.FILEO), OUTFIL2 (PAUTDB.CHILD.FILEO) | IMSFUNCS, CIPAUSMY, CIPAUDTY, PAUTBPCB |

### 2.3 Transaction-type DB2 module: `app/app-transaction-type-db2/cbl/` (3)

DB2 tables (DDL in `ddl/`): `CARDDEMO.TRANSACTION_TYPE` (TRNTYPE.ddl) and `CARDDEMO.TRANSACTION_TYPE_CATEGORY` (TRNTYCAT.ddl).

| Program | Path | Type | Purpose | Key I/O | Copybooks |
|---|---|---|---|---|---|
| COBTUPDT | app/app-transaction-type-db2/cbl/COBTUPDT.cbl | Batch (DB2, through IKJEFT01 DSN RUN) | Batch maintenance of transaction types. Each input record has an action code: `A` = insert, `U` = update, `D` = delete, `*` = comment. | R: INPFILE (PS). DB2: INSERT/UPDATE/DELETE `CARDDEMO.TRANSACTION_TYPE` | SQL INCLUDE: SQLCA, DCLTRTYP |
| COTRTLIC | app/app-transaction-type-db2/cbl/COTRTLIC.cbl | Online CICS (tran CTLI) | Paged list of transaction types using DB2 cursors forward and backward. Supports inline update and delete, and XCTLs to COTRTUPC to add. | DB2: DECLARE/OPEN/FETCH/CLOSE cursors, SELECT, UPDATE, DELETE on `CARDDEMO.TRANSACTION_TYPE`. Map COTRTLI | COCOM01Y, COTRTLI, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, CVACT02Y, CVCRD01Y, DFHAID, DFHBMSCA. SQL INCLUDE: SQLCA, DCLTRTYP, CSDB2RWY, CSDB2RPY |
| COTRTUPC | app/app-transaction-type-db2/cbl/COTRTUPC.cbl | Online CICS (tran CTTU) | Add, update or delete a single transaction type. | DB2: SELECT/INSERT/UPDATE/DELETE `CARDDEMO.TRANSACTION_TYPE`. DCLTRCAT is included but no SQL statement names the category table. Map COTRTUP | COCOM01Y, COTRTUP, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSSETATY, CSUSR01Y, CVCRD01Y, DFHAID, DFHBMSCA. SQL INCLUDE: SQLCA, DCLTRTYP, DCLTRCAT |

### 2.4 VSAM/MQ module: `app/app-vsam-mq/cbl/` (2)

| Program | Path | Type | Purpose | Key I/O | Copybooks |
|---|---|---|---|---|---|
| COACCT01 | app/app-vsam-mq/cbl/COACCT01.cbl | Online CICS (MQ-triggered, tran CDRA) | MQ account-inquiry service. Gets a request carrying an account ID, reads the account record, and puts the account details on the reply queue. | MQ: GET on the input queue (from the MQTM trigger), PUT on `CARD.DEMO.REPLY.ACCT`, errors to `CARD.DEMO.ERROR`. CICS R: ACCTDAT | CMQGMOV, CMQPMOV, CMQMDV, CMQODV, CMQV, CMQTML, CVACT01Y |
| CODATE01 | app/app-vsam-mq/cbl/CODATE01.cbl | Online CICS (MQ-triggered, tran CDRD) | MQ date service. Replies with the current system date and time (ASKTIME/FORMATTIME). | MQ: GET on the input queue (from the MQTM trigger), PUT on `CARD.DEMO.REPLY.DATE`, errors to `CARD.DEMO.ERROR` | CMQGMOV, CMQPMOV, CMQMDV, CMQODV, CMQV, CMQTML |

### 2.5 Non-COBOL dependencies called from COBOL

| Module | Location | Called by |
|---|---|---|
| COBDATFT | app/asm/COBDATFT.asm | CBACT01C |
| MVSWAIT | app/asm/MVSWAIT.asm | COBSWAIT |
| CEEDAYS (LE service) | system | CSUTLDTC |
| CEE3ABD (LE abend) | system | most batch programs (`9999-ABEND-PROGRAM`) |

---

## 3. JCL Inventory

Dataset prefix `AWS.M2.CARDDEMO.` is shortened to `…` below.

### 3.1 Core jobs: `app/jcl/` (38)

#### VSAM file setup and reload (IDCAMS)

| Job | File | Steps (PGM / PROC) | Step purposes | Key datasets |
|---|---|---|---|---|
| ACCTFILE | ACCTFILE.jcl | STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS | Delete the cluster, define the KSDS, REPRO from the flat file | …ACCTDATA.PS → …ACCTDATA.VSAM.KSDS |
| CARDFILE | CARDFILE.jcl | CLCIFIL SDSF, STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS, STEP40 IDCAMS, STEP50 IDCAMS, STEP60 IDCAMS, OPCIFIL SDSF | Close CICS files, delete the KSDS and AIX, define the KSDS, REPRO, define the AIX on account ID, define the PATH, BLDINDEX, reopen CICS files | …CARDDATA.PS → …CARDDATA.VSAM.KSDS, …CARDDATA.VSAM.AIX(.PATH) |
| CUSTFILE | CUSTFILE.jcl | CLCIFIL SDSF, STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS, OPCIFIL SDSF | Close CICS files, delete, define, REPRO, reopen | …CUSTDATA.PS → …CUSTDATA.VSAM.KSDS |
| XREFFILE | XREFFILE.jcl | STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS, STEP20 IDCAMS, STEP25 IDCAMS, STEP30 IDCAMS | Delete the KSDS and AIX, define, REPRO, define the AIX on account ID, define the PATH, BLDINDEX | …CARDXREF.PS → …CARDXREF.VSAM.KSDS, …CARDXREF.VSAM.AIX(.PATH) |
| TRANFILE | TRANFILE.jcl | CLCIFIL SDSF, STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS, STEP20 IDCAMS, STEP25 IDCAMS, STEP30 IDCAMS, OPCIFIL SDSF | Close CICS files, delete the KSDS and AIX, define, REPRO the initial load, define the AIX on processed timestamp, define the PATH, BLDINDEX, reopen | …DALYTRAN.PS.INIT → …TRANSACT.VSAM.KSDS, …TRANSACT.VSAM.AIX(.PATH) |
| TRANIDX | TRANIDX.jcl | STEP20 IDCAMS, STEP25 IDCAMS, STEP30 IDCAMS | Rebuild the transaction AIX: define the AIX, define the PATH, BLDINDEX | …TRANSACT.VSAM.AIX(.PATH) |
| TCATBALF | TCATBALF.jcl | STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS | Delete, define, REPRO the transaction-category balance file | …TCATBALF.PS → …TCATBALF.VSAM.KSDS |
| TRANCATG | TRANCATG.jcl | STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS | Delete, define, REPRO the transaction-category reference file | …TRANCATG.PS → …TRANCATG.VSAM.KSDS |
| TRANTYPE | TRANTYPE.jcl | STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS | Delete, define, REPRO the transaction-type reference file | …TRANTYPE.PS → …TRANTYPE.VSAM.KSDS |
| DISCGRP | DISCGRP.jcl | STEP05 IDCAMS, STEP10 IDCAMS, STEP15 IDCAMS | Delete, define, REPRO the disclosure-group (interest rate) file | …DISCGRP.PS → …DISCGRP.VSAM.KSDS |
| DUSRSECJ | DUSRSECJ.jcl | PREDEL IEFBR14, STEP01 IEBGENER, STEP02 IDCAMS, STEP03 IDCAMS | Delete the old PS, create the user security PS from instream data, define the KSDS, REPRO | …USRSEC.PS → …USRSEC.VSAM.KSDS |
| ESDSRRDS | ESDSRRDS.jcl | PREDEL IEFBR14, STEP01 IEBGENER, STEP02 IDCAMS, STEP03 IDCAMS, STEP04 IDCAMS, STEP05 IDCAMS | Demo: build user security data as an ESDS and as an RRDS | …ESDSRRDS.PS → …USRSEC.VSAM.ESDS, …USRSEC.VSAM.RRDS |
| DEFCUST | DEFCUST.jcl | STEP05 IDCAMS, STEP05 IDCAMS (duplicate step name) | Delete and define a customer cluster. Legacy job that uses the non-standard names `AWS.CCDA.CUSTDATA.CLUSTER` and `AWS.CUSTDATA.CLUSTER` | AWS.CUSTDATA.CLUSTER |

#### GDG definitions

| Job | File | Steps | Step purposes | Key datasets |
|---|---|---|---|---|
| DEFGDGB | DEFGDGB.jcl | STEP05 IDCAMS | Define the GDG bases the batch cycle needs | …TRANSACT.BKUP, …TRANSACT.DALY, …TRANREPT, …TCATBALF.BKUP, …SYSTRAN, …TRANSACT.COMBINED |
| DEFGDGD | DEFGDGD.jcl | STEP10 IDCAMS, STEP20 IEBGENER, STEP30 IDCAMS, STEP40 IEBGENER, STEP50 IDCAMS, STEP60 IEBGENER | Define GDGs for the reference data and copy the first generation of each | …TRANTYPE.BKUP, …TRANCATG.PS.BKUP, …DISCGRP.BKUP |
| DALYREJS | DALYREJS.jcl | STEP05 IDCAMS | Define the daily-rejects GDG base | …DALYREJS |
| REPTFILE | REPTFILE.jcl | STEP05 IDCAMS | Define the transaction-report GDG base | …TRANREPT |

#### Batch business processing

| Job | File | Steps | Step purposes | Key datasets |
|---|---|---|---|---|
| POSTTRAN | POSTTRAN.jcl | STEP15 **CBTRN02C** | Post daily transactions; update accounts and category balances; write rejects | In: …DALYTRAN.PS, …CARDXREF.VSAM.KSDS. I-O: …ACCTDATA.VSAM.KSDS, …TCATBALF.VSAM.KSDS, …TRANSACT.VSAM.KSDS. Out: …DALYREJS(+1) |
| INTCALC | INTCALC.jcl | STEP15 **CBACT04C** (PARM='2022071800') | Compute interest and fees from the category balances | In: …TCATBALF.VSAM.KSDS, …CARDXREF.VSAM.KSDS (+ AIX.PATH), …DISCGRP.VSAM.KSDS. I-O: …ACCTDATA.VSAM.KSDS. Out: …SYSTRAN(+1) |
| TRANBKP | TRANBKP.jcl | STEP05R PROC=**REPROC**, STEP05 IDCAMS, STEP10 IDCAMS | Back up the transaction master to a GDG, delete the KSDS and AIX, redefine an empty KSDS | …TRANSACT.VSAM.KSDS → …TRANSACT.BKUP(+1) |
| COMBTRAN | COMBTRAN.jcl | STEP05R SORT, STEP10 IDCAMS | Merge and sort the backed-up transactions with the system-generated interest transactions, then REPRO into the transaction master | In: …TRANSACT.BKUP(0), …SYSTRAN(0). Out: …TRANSACT.COMBINED(+1) → …TRANSACT.VSAM.KSDS |
| TRANREPT | TRANREPT.jcl | STEP05R PROC=**REPROC**, STEP05R SORT, STEP10R **CBTRN03C** | Unload transactions, filter them to the date range and sort by card number, print the report | …TRANSACT.VSAM.KSDS → …TRANSACT.BKUP(+1) → …TRANSACT.DALY(+1). Lookups: …CARDXREF, …TRANTYPE, …TRANCATG KSDS, …DATEPARM. Out: …TRANREPT(+1) |
| PRTCATBL | PRTCATBL.jcl | DELDEF IEFBR14, STEP05R PROC=**REPROC**, STEP10R SORT | Delete the old report, unload the category balances to a GDG, sort by account, type and category into a report file | …TCATBALF.VSAM.KSDS → …TCATBALF.BKUP(+1) → …TCATBALF.REPT |
| CREASTMT | CREASTMT.JCL | DELDEF01 IDCAMS, STEP010 SORT, STEP020 IDCAMS, STEP030 IEFBR14, STEP040 **CBSTM03A** | Define a work KSDS, sort transactions by card number and transaction ID, load the KSDS, delete old statements, produce text and HTML statements | …TRANSACT.VSAM.KSDS → …TRXFL.SEQ → …TRXFL.VSAM.KSDS. In: …CARDXREF, …ACCTDATA, …CUSTDATA KSDS. Out: …STATEMNT.PS, …STATEMNT.HTML |
| CBEXPORT | CBEXPORT.jcl | STEP01 IDCAMS, STEP02 **CBEXPORT** | Define the export KSDS and run the export | In: …CUSTDATA, …ACCTDATA, …CARDXREF, …TRANSACT, …CARDDATA KSDS. Out: …EXPORT.DATA |
| CBIMPORT | CBIMPORT.jcl | STEP01 **CBIMPORT** | Split the export file into normalized files | In: …EXPORT.DATA. Out: …CUSTDATA.IMPORT, …ACCTDATA.IMPORT, …CARDXREF.IMPORT, …TRANSACT.IMPORT, …IMPORT.ERRORS. The program also opens a `CARDOUT` DD that this JCL does not define |
| READACCT | READACCT.jcl | PREDEL IEFBR14, STEP05 **CBACT01C** | Delete old outputs; dump the account file in 3 formats | In: …ACCTDATA.VSAM.KSDS. Out: …ACCTDATA.PSCOMP, …ACCTDATA.ARRYPS, …ACCTDATA.VBPS |
| READCARD | READCARD.jcl | STEP05 **CBACT02C** | Print the card file | …CARDDATA.VSAM.KSDS |
| READCUST | READCUST.jcl | STEP05 **CBCUS01C** | Print the customer file | …CUSTDATA.VSAM.KSDS |
| READXREF | READXREF.jcl | STEP05 **CBACT03C** | Print the xref file | …CARDXREF.VSAM.KSDS |
| WAITSTEP | WAITSTEP.jcl | WAIT **COBSWAIT** | Wait for the time on SYSIN (00003600 centiseconds = 36 s) | SYSIN instream |

#### CICS / operations / utilities

| Job | File | Steps | Step purposes | Key datasets |
|---|---|---|---|---|
| CLOSEFIL | CLOSEFIL.jcl | CLCIFIL SDSF | Issue CEMT commands through SDSF to close the CardDemo files in the CICS region | instream ISFIN |
| OPENFIL | OPENFIL.jcl | OPCIFIL SDSF | Issue CEMT commands to open the CardDemo files in CICS | instream ISFIN |
| CBADMCDJ | CBADMCDJ.jcl | STEP1 DFHCSDUP | Define the CICS CSD group CARDDEMO: library, mapsets, programs, transactions. Some program and mapset names in it (COACT00C, COTRNVWC, COTSTP*C and others) do not exist in `app/cbl/`; see `app/csd/` for the current definitions | OEM.CICSTS.DFHCSD |
| FTPJCL | FTPJCL.JCL | STEP1 FTP | Sample FTP PUT of a mainframe file to a remote server | AWS.M2.CARDEMO.FTP.TEST |
| INTRDRJ1 | INTRDRJ1.JCL | IDCAMS IDCAMS, STEP01 IEBGENER | REPRO a backup, then submit INTRDRJ2 through the internal reader | AWS.M2.CARDEMO.FTP.TEST(.BKUP), …JCL(INTRDRJ2) → INTRDR |
| INTRDRJ2 | INTRDRJ2.JCL | IDCAMS IDCAMS | Job submitted by INTRDRJ1; REPROs the backup again | AWS.M2.CARDEMO.FTP.TEST.BKUP(.INTRDR) |
| TXT2PDF1 | TXT2PDF1.JCL | TXT2PDF IKJEFT1B (REXX TXT2PDF) | Convert the text statement to PDF | In: …STATEMNT.PS. EXEC lib AWS.M2.LBD.TXT2PDF.EXEC |

### 3.2 Authorization module jobs: `app/app-authorization-ims-db2-mq/jcl/` (5)

| Job | File | Steps | Step purposes | Key datasets |
|---|---|---|---|---|
| CBPAUP0J | CBPAUP0J.jcl | STEP01 DFSRRC00 PARM='BMP,**CBPAUP0C**,PSBPAUTB' | IMS BMP that purges expired authorizations | SYSIN parms (`00,00001,00001,Y`), IMS.PSBLIB/DBDLIB |
| DBPAUTP0 | DBPAUTP0.jcl | STEPDEL IEFBR14, UNLOAD DFSRRC00 PARM=(ULU,DFSURGU0,DBPAUTP0) | Delete the old unload, then unload the PAUTDB database with the IMS HD Reorganization Unload utility | DDPAUTP0 OEM.IMS.IMSP.PAUTHDB, DDPAUTX0 …PAUTHDBX → DFSURGU1 …IMSDATA.DBPAUTP0. RECON1-3 |
| LOADPADB | LOADPADB.JCL | STEP01 DFSRRC00 PARM='BMP,**PAUDBLOD**,PSBPAUTB' | Load PAUTDB from the sequential root and child files | INFILE1 …PAUTDB.ROOT.FILEO, INFILE2 …PAUTDB.CHILD.FILEO |
| UNLDPADB | UNLDPADB.JCL | STEP0 IEFBR14, STEP01 DFSRRC00 PARM='DLI,**PAUDBUNL**,PAUTBUNL' | Delete old outputs, then unload PAUTDB to sequential files | DDPAUTP0/DDPAUTX0 → OUTFIL1 …PAUTDB.ROOT.FILEO, OUTFIL2 …PAUTDB.CHILD.FILEO |
| UNLDGSAM | UNLDGSAM.JCL | STEP01 DFSRRC00 PARM='DLI,**DBUNLDGS**,DLIGSAMP' | Unload PAUTDB to GSAM datasets | DDPAUTP0/DDPAUTX0 → PASFILOP …PAUTDB.ROOT.GSAM, PADFILOP …PAUTDB.CHILD.GSAM |

### 3.3 Transaction-type DB2 jobs: `app/app-transaction-type-db2/jcl/` (3)

| Job | File | Steps | Step purposes | Key datasets |
|---|---|---|---|---|
| CREADB2 | CREADB21.jcl | FREEPLN IKJEFT01, CRCRDDB IKJEFT01 (DSNTIAD), LDTTYPE IEFBR14, RUNTEP2 IKJEFT01 (DSNTEP4), LDTCCAT IKJEFT01 (DSNTEP4) | Free old plans and packages, create the CARDDEMO database and tables, load TRANSACTION_TYPE, load TRANSACTION_TYPE_CATEGORY (DB2 subsystem DAZ1) | …CNTL(DB2FREE, DB2TIAD1, DB2CREAT, DB2TEP41, DB2LTTYP, DB2LTCAT) |
| MNTTRDB2 | MNTTRDB2.jcl | STEP1 IKJEFT01 → `DSN RUN PROGRAM(`**COBTUPDT**`) PLAN(CARDDEMO)` | Batch insert, update or delete of transaction types | INPFILE (A/U/D records), …DBRMLIB, …LOADLIB |
| TRANEXTR | TRANEXTR.jcl | STEP10 IEBGENER, STEP20 IEBGENER, STEP30 IEFBR14, STEP40 IKJEFT01 (DSNTIAUL), STEP50 IKJEFT01 (DSNTIAUL) | Back up the current TRANTYPE and TRANCATG files to GDGs, delete them, then unload the DB2 TRANSACTION_TYPE and TRANSACTION_TYPE_CATEGORY tables to new flat files. Runs daily to refresh the report reference data | …TRANTYPE.PS → …TRANTYPE.BKUP(+1). …TRANCATG.PS → …TRANCATG.PS.BKUP(+1). SYSREC00 → …TRANTYPE.PS, …TRANCATG.PS |

### 3.4 Cataloged procedures: `app/proc/` (2)

| Proc | File | Steps | Purpose | Key datasets / symbolics |
|---|---|---|---|---|
| REPROC | REPROC.prc | PRC001 IDCAMS | Generic IDCAMS REPRO to load or unload a VSAM file. Callers override FILEIN and FILEOUT. Used by TRANBKP, TRANREPT and PRTCATBL | FILEIN/FILEOUT (default NULLFILE), SYSIN `&CNTLLIB(REPROCT)` |
| TRANREPT | TRANREPT.prc | STEP01R PROC=REPROC, STEP05R SORT, STEP10R **CBTRN03C** | Proc version of the TRANREPT job, called by the JCL that CORPT00C generates online. The member's PROC statement is labelled `REPROC`, not `TRANREPT` | …TRANSACT.VSAM.KSDS → …TRANSACT.BKUP(+1) → …TRANSACT.DALY(+1) → …TRANREPT(+1) |

---

## 4. Cross-reference: programs to JCL

| Program | Run by |
|---|---|
| CBACT01C | READACCT |
| CBACT02C | READCARD |
| CBACT03C | READXREF |
| CBACT04C | INTCALC |
| CBCUS01C | READCUST |
| CBEXPORT | CBEXPORT |
| CBIMPORT | CBIMPORT |
| CBSTM03A (+ CBSTM03B) | CREASTMT |
| CBTRN01C | none (no JCL in the repo) |
| CBTRN02C | POSTTRAN |
| CBTRN03C | TRANREPT job, TRANREPT proc (submitted online by CORPT00C) |
| COBSWAIT | WAITSTEP |
| CBPAUP0C | CBPAUP0J |
| PAUDBLOD | LOADPADB |
| PAUDBUNL | UNLDPADB |
| DBUNLDGS | UNLDGSAM |
| COBTUPDT | MNTTRDB2 |
| CICS programs | CICS region (CSD in `app/csd/`, `app/app-*/csd/`; definitions also in CBADMCDJ) |

### Scheduled job chains (from `app/scheduler/CardDemo.controlm`; a CA-7 export is in `CardDemo.ca7`)

| Folder | Job chain |
|---|---|
| DAILY-TransactionBackup | CLOSEFIL → TRANBKP → WAITSTEP → OPENFIL |
| WEEKLY-TransactionTypesDBRefresh | MNTTRDB2 |
| WEEKLY-DisclosureGroupsRefresh (after MNTTRDB2) | CLOSEFIL → DISCGRP → WAITSTEP → OPENFIL → TRANEXTR |
| MONTHLY-InterestCalculation | CLOSEFIL → INTCALC → COMBTRAN → WAITSTEP → OPENFIL |

POSTTRAN, TRANREPT, PRTCATBL, CREASTMT, CBEXPORT/CBIMPORT and the READ* jobs are not in the scheduler definitions, so they are run on demand or, for TRANREPT, submitted online by CORPT00C.
