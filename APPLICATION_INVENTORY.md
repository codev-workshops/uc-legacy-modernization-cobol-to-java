# APPLICATION_INVENTORY.md — CardDemo COBOL Estate

Estate: **CardDemo** (AWS Mainframe Modernization sample) — a credit-card
management application. VSAM KSDS data stores, CICS online screens (BMS),
a batch nightly pipeline, plus three satellite sub-applications that
demonstrate IMS/Db2/MQ variants of the same business functions.

| Location | Contents |
|---|---|
| `app/cbl/` | 30 core COBOL programs (16 CICS online, 12 batch, 2 utility/subroutines) |
| `app/cpy/` | 30 data/procedure copybooks |
| `app/cpy-bms/` | 18 BMS-generated map DSECT copybooks |
| `app/bms/` | 18 BMS mapset sources |
| `app/jcl/` | 38 JCL jobs + `app/proc/` 2 cataloged procs |
| `app/asm/` | 2 assembler modules (COBDATFT date formatter, MVSWAIT) |
| `app/app-authorization-ims-db2-mq/` | 8 programs — pending-authorization module (CICS + IMS DL/I + Db2 + MQ) |
| `app/app-transaction-type-db2/` | 3 programs — transaction-type maintenance on Db2 |
| `app/app-vsam-mq/` | 2 programs — MQ-fronted VSAM services |
| `app/scheduler/` | CA-7 (`CardDemo.ca7`) and Control-M (`CardDemo.controlm`) schedules |
| `app/data/` | ASCII + EBCDIC seed data (PS flat files) |

---

## 1. Core programs — `app/cbl/`

### 1.1 Online (CICS) programs

| Program | Purpose (from code) | Classification | Key I/O | Copybooks |
|---|---|---|---|---|
| `COSGN00C.cbl` | Signon screen; validates user/pwd against USRSEC; routes to COMEN01C (user) or COADM01C (admin) | Online (CICS/BMS, map COSGN00) | VSAM `USRSEC` (read); XCTL → COADM01C/COMEN01C | COCOM01Y, COSGN00, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA, DFHATTR |
| `COMEN01C.cbl` | Main menu for regular users; dispatches option → XCTL to program in COMEN02Y table | Online (map COMEN01) | VSAM `USRSEC`; XCTL → menu option pgms | COCOM01Y, COMEN02Y, COMEN01, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| `COADM01C.cbl` | Admin menu; dispatches option → XCTL to program in COADM02Y table | Online (map COADM01) | VSAM `USRSEC`; XCTL → admin option pgms | COCOM01Y, COADM02Y, COADM01, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| `COACTVWC.cbl` | Account view — reads account + cross-reference + card + customer, displays detail | Online (map COACTVW) | VSAM `ACCTDAT`, `CXACAIX` (card→acct AIX path), `CARDDAT`, `CUSTDAT` (reads) | CVCRD01Y, COCOM01Y, COACTVW, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CVACT01Y, CVACT02Y, CVACT03Y, CVCUS01Y |
| `COACTUPC.cbl` | Account update — full field-level validation (names, address, phone area-code/state/zip lookups via CSLKPCDY, FICO, dates), rewrites customer + account | Online (map COACTUP) — **largest program, 4,236 LOC** | VSAM `ACCTDAT` (read/rewrite), `CUSTDAT` (read/rewrite), `CXACAIX`, `CARDDAT` | CVCRD01Y, CSLKPCDY, COCOM01Y, COACTUP, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CVACT01Y, CVACT03Y, CVCUS01Y, CSSETATY (×n proc), DFHAID, DFHBMSCA |
| `COCRDLIC.cbl` | Credit-card list/browse; admin sees all cards, users see cards for their account; select → view/update | Online (maps COCRDLI + COCRDSL) | VSAM `CARDDAT` (STARTBR/READNEXT/ENDBR browse); XCTL → COCRDSLC/COCRDUPC/menu | CVCRD01Y, COCOM01Y, COCRDSL, COCRDLI, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CVACT02Y, DFHAID, DFHBMSCA |
| `COCRDSLC.cbl` | Credit-card detail view — card + account + customer via xref | Online (map COCRDSL) | VSAM `CARDDAT`, `CXACAIX` (reads) | CVCRD01Y, COCOM01Y, COCRDSL, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CVACT01Y, CVACT02Y, CVACT03Y, CVCUS01Y |
| `COCRDUPC.cbl` | Credit-card update — validates embossed name/expiry/status, rewrites card record | Online (map COCRDUP) | VSAM `CARDDAT` (read/rewrite), `CXACAIX` | CVCRD01Y, COCOM01Y, COCRDUP, COTTL01Y, CSDAT01Y, CSMSG01Y, CSMSG02Y, CSUSR01Y, CVACT01Y, CVACT02Y, CVACT03Y, CVCUS01Y |
| `COTRN00C.cbl` | Transaction list — browses TRANSACT, paginated PF7/PF8 | Online (map COTRN00) | VSAM `TRANSACT` (STARTBR/READNEXT/READPREV) | COCOM01Y, COTRN00, COTTL01Y, CSDAT01Y, CSMSG01Y, CVTRA05Y, DFHAID, DFHBMSCA |
| `COTRN01C.cbl` | Transaction view — single transaction detail | Online (map COTRN01) | VSAM `TRANSACT` (read) | COCOM01Y, COTRN01, COTTL01Y, CSDAT01Y, CSMSG01Y, CVTRA05Y, DFHAID, DFHBMSCA |
| `COTRN02C.cbl` | Transaction add — validates card→acct via xref + CXACAIX path, writes new transaction, updates account balance | Online (map COTRN02); CALLs `CSUTLDTC` (date edit) | VSAM `TRANSACT` (write), `ACCTDAT` (rewrite), `CXACAIX`, `CCXREF` | COCOM01Y, COTRN02, COTTL01Y, CSDAT01Y, CSMSG01Y, CVTRA05Y, CVACT01Y, CVACT03Y, DFHAID, DFHBMSCA |
| `COBIL00C.cbl` | Bill payment — pays account balance in full, writes payment transaction | Online (map COBIL00) | VSAM `ACCTDAT` (read/rewrite), `CXACAIX`, `TRANSACT` (write) | COCOM01Y, COBIL00, COTTL01Y, CSDAT01Y, CSMSG01Y, CVACT01Y, CVACT03Y, CVTRA05Y, DFHAID, DFHBMSCA |
| `CORPT00C.cbl` | Transaction reports — builds JCL in working storage and submits batch job `TRNRPT00` (proc TRANREPT) via TDQ `JOBS`→internal reader | Online (map CORPT00); CALLs `CSUTLDTC` | TDQ `JOBS` (WRITEQ); VSAM `TRANSACT` | COCOM01Y, CORPT00, COTTL01Y, CSDAT01Y, CSMSG01Y, CVTRA05Y, DFHAID, DFHBMSCA |
| `COUSR00C.cbl` | User list — browse/delete-select users in USRSEC | Online (map COUSR00) | VSAM `USRSEC` (browse, delete) | COCOM01Y, COUSR00, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| `COUSR01C.cbl` | User add — creates Regular/Admin user in USRSEC | Online (map COUSR01) | VSAM `USRSEC` (write) | COCOM01Y, COUSR01, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA, DFHATTR |
| `COUSR02C.cbl` | User update — modify user record | Online (map COUSR02) | VSAM `USRSEC` (read/rewrite) | COCOM01Y, COUSR02, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| `COUSR03C.cbl` | User delete — remove user record | Online (map COUSR03) | VSAM `USRSEC` (read/delete) | COCOM01Y, COUSR03, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, DFHAID, DFHBMSCA |
| `CSUTLDTC.cbl` | Date-validation utility subprogram — wraps LE `CEEDAYS`/`CEEDATE` calls; called by CORPT00C and COTRN02C | Online utility subprogram (called, not a menu target) | LE date APIs only | — |

### 1.2 Batch programs

| Program | Purpose (from code) | Classification | Key I/O | Copybooks |
|---|---|---|---|---|
| `CBACT01C.cbl` | Read & print account master file (verification/listing report incl. COMP/PIC-edited outputs); CALLs assembler `COBDATFT` for date format | Batch (READACCT.jcl) | ACCTFILE (KSDS, read); OUTFILE, ARRYFILE, VBRCFILE (PS, write) | CVACT01Y, CODATECN |
| `CBACT02C.cbl` | Read & print card data file | Batch (READCARD.jcl) | CARDFILE (KSDS, read) | CVACT02Y |
| `CBACT03C.cbl` | Read & print card cross-reference file | Batch (READXREF.jcl) | XREFFILE (KSDS, read) | CVACT03Y |
| `CBCUS01C.cbl` | Read & print customer data file | Batch (READCUST.jcl) | CUSTFILE (KSDS, read) | CVCUS01Y |
| `CBACT04C.cbl` | Interest calculator — walks TCATBAL category balances, joins XREF→account→DISCGRP for rate, computes interest, emits a system transaction per account | Batch (INTCALC.jcl) | TCATBALF, XREFFILE, ACCTFILE, DISCGRP (KSDS reads); TRANSACT→`SYSTRAN(+1)` GDG (write) | CVTRA01Y, CVACT03Y, CVTRA02Y, CVACT01Y, CVTRA05Y |
| `CBTRN01C.cbl` | Daily-transaction posting (validation variant) — reads DALYTRAN, validates against customer/xref/card/account, posts to TRANFILE. *No JCL references it — superseded by CBTRN02C in POSTTRAN* | Batch (not scheduled) | DALYTRAN (PS read); CUSTFILE, XREFFILE, CARDFILE, ACCTFILE (KSDS reads); TRANFILE (write) | CVTRA06Y, CVCUS01Y, CVACT03Y, CVACT02Y, CVACT01Y, CVTRA05Y |
| `CBTRN02C.cbl` | Daily-transaction posting — core of the nightly pipeline: validates DALYTRAN, writes good records to TRANFILE, rejects to DALYREJS GDG, updates account balance + transaction-category balance | Batch (POSTTRAN.jcl) | DALYTRAN (PS read); TRANFILE (write); XREFFILE, ACCTFILE, TCATBALF (KSDS read/update); DALYREJS GDG (write) | CVTRA06Y, CVTRA05Y, CVACT03Y, CVACT01Y, CVTRA01Y |
| `CBTRN03C.cbl` | Transaction detail report — date-range report joining TRANSACT + xref + TRANTYPE + TRANCATG | Batch (TRANREPT proc, triggered online via CORPT00C TDQ) | TRANFILE, CARDXREF, TRANTYPE, TRANCATG (KSDS reads); DATEPARM (PS read); TRANREPT GDG (write) | CVTRA05Y, CVACT03Y, CVTRA03Y, CVTRA04Y, CVTRA07Y |
| `CBSTM03A.cbl` | Statement generator — reads sorted transactions (TRXFL VSAM), calls CBSTM03B per record, writes statements in plain text (STMTFILE) and HTML (HTMLFILE) | Batch (CREASTMT.jcl); CALLs `CBSTM03B` ×13 | TRNXFILE, XREFFILE, CUSTFILE, ACCTFILE (reads via CBSTM03B); STMTFILE, HTMLFILE (write) | COSTM01, CVACT03Y, CUSTREC, CVACT01Y |
| `CBSTM03B.cbl` | File-processor subroutine for statement writer — encapsulates TRNX/XREF/CUST/ACCT reads | Batch subroutine (called by CBSTM03A) | TRNXFILE, XREFFILE, CUSTFILE, ACCTFILE (reads) | — (record layouts passed via linkage) |
| `CBEXPORT.cbl` | Export — reads 5 normalized files, writes multi-record-type sequential export file for branch migration | Batch (CBEXPORT.jcl) | CUSTFILE, ACCTFILE, XREFFILE, TRANSACT, CARDFILE (reads); EXPFILE `EXPORT.DATA` (write) | CVCUS01Y, CVACT01Y, CVACT03Y, CVTRA05Y, CVACT02Y, CVEXPORT |
| `CBIMPORT.cbl` | Import — reads export file, validates, splits into normalized output files + error file | Batch (CBIMPORT.jcl) | EXPFILE (read); CUSTOUT, ACCTOUT, XREFOUT, TRNXOUT, CARDOUT, ERROUT (write) | CVCUS01Y, CVACT01Y, CVACT03Y, CVTRA05Y, CVACT02Y, CVEXPORT |
| `COBSWAIT.cbl` | Wait utility — PARM in centiseconds; CALLs assembler `MVSWAIT` | Batch utility (WAITSTEP.jcl) | — | — |

### 1.3 Assembler modules — `app/asm/`

| Module | Purpose |
|---|---|
| `COBDATFT.asm` | Date-formatting routine CALLed by CBACT01C (macro COCDATFT in `app/maclib/`) |
| `MVSWAIT.asm` | STIMER-based wait; CALLed by COBSWAIT |

---

## 2. Sub-application: `app/app-authorization-ims-db2-mq/`

Pending card-authorization module: captures auth requests off an MQ queue,
stores them in IMS (HDAM DB `DBPAUTP0` + secondary index `DBPAUTX0`), lets
operators review/mark fraud via BMS screens, and mirrors fraud marks to
Db2 table `CARDDEMO.AUTHFRDS`.

| Program | Purpose | Classification | Key I/O | Copybooks |
|---|---|---|---|---|
| `COPAUA0C.cbl` | Authorization decision engine — MQGET auth request (CCPAURQY), reads account/card via IMS summary segment + VSAM, applies approval rules, MQPUT1 reply (CCPAURLY), ISRT auth segment in IMS, error log (CCPAUERY) | Online (CICS + IMS + MQ) | MQ queues (MQOPEN/MQGET/MQPUT1/MQCLOSE); IMS `PAUTB` (ISRT/GU via EXEC DLI); VSAM ACCTDAT/CARDDAT/CCXREF/CUSTDAT/TRANSACT | CMQ* (7 MQ copybooks), CCPAURQY, CCPAURLY, CCPAUERY, CIPAUSMY, CIPAUDTY, CVACT03Y, CVACT01Y, CVCUS01Y |
| `COPAUS0C.cbl` | Authorization summary — BMS list of pending auth messages | Online (CICS + IMS, map COPAU00) | IMS reads; VSAM files for enrichment | COCOM01Y, COPAU00, COTTL01Y, CSDAT01Y, CSMSG01Y/02Y, CVACT01Y/02Y/03Y, CVCUS01Y, CIPAUSMY, CIPAUDTY |
| `COPAUS1C.cbl` | Authorization detail view | Online (CICS + IMS, map COPAU01) | IMS reads; VSAM TRANSACT | COCOM01Y, COPAU01, COTTL01Y, CSDAT01Y, CSMSG01Y/02Y, CIPAUSMY, CIPAUDTY |
| `COPAUS2C.cbl` | Mark authorization as fraud — INSERT/UPDATE Db2 `CARDDEMO.AUTHFRDS` | Online (CICS + Db2) | Db2 `CARDDEMO.AUTHFRDS` (INSERT, UPDATE) | CIPAUDTY, DFHBMSCA |
| `CBPAUP0C.cbl` | Purge expired pending-authorization segments | Batch IMS BMP (CBPAUP0J.jcl, PSB PSBPAUTB) | IMS DLI (GU/GN/DLET) on PAUTB | CIPAUSMY, CIPAUDTY |
| `DBUNLDGS.CBL` | Unload IMS DB to GSAM flat files (PASFILOP root, PADFILOP child) | Batch IMS DLI (UNLDGSAM.jcl, PSB DLIGSAMP); CALL `CBLTDLI` | IMS reads; GSAM outputs | IMSFUNCS, CIPAUSMY, CIPAUDTY, PAUTBPCB, PASFLPCB, PADFLPCB |
| `PAUDBUNL.CBL` | Unload IMS auth DB to sequential OUTFIL1/OUTFIL2 | Batch IMS DLI (UNLDPADB.jcl, PSB PAUTBUNL); CALL `CBLTDLI` | IMS reads; PS outputs | IMSFUNCS, CIPAUSMY, CIPAUDTY, PAUTBPCB |
| `PAUDBLOD.CBL` | Load IMS auth DB from sequential INFILE1/INFILE2 | Batch IMS BMP (LOADPADB.jcl, PSB PSBPAUTB); CALL `CBLTDLI` | PS inputs; IMS ISRT | IMSFUNCS, CIPAUSMY, CIPAUDTY, PAUTBPCB |

**Sub-app JCL**: `CBPAUP0J` (BMP,CBPAUP0C,PSBPAUTB) · `DBPAUTP0` (ULU,DFSURGU0,DBPAUTP0 — IMS unload utility) · `LOADPADB` (BMP,PAUDBLOD) · `UNLDGSAM` (DLI,DBUNLDGS) · `UNLDPADB` (DLI,PAUDBUNL).
**Sub-app copybooks** (`cpy/`): CCPAURQY (auth request MQ layout), CCPAURLY (auth reply), CCPAUERY (error-log record), CIPAUDTY (auth detail segment), CIPAUSMY (auth summary segment), IMSFUNCS (DL/I function codes), PAUTBPCB/PASFLPCB/PADFLPCB (IMS PCBs). `cpy-bms/`: COPAU00, COPAU01 DSECTs.

## 3. Sub-application: `app/app-transaction-type-db2/`

Db2-based variant of transaction-type maintenance (VSAM TRANTYPE → Db2 table
`CARDDEMO.TRANSACTION_TYPE`).

| Program | Purpose | Classification | Key I/O | Copybooks |
|---|---|---|---|---|
| `COTRTLIC.cbl` | List transaction types (2,098 LOC) | Online (CICS + Db2, map COTRTLI) | Db2 `CARDDEMO.TRANSACTION_TYPE` (SELECT/cursor), VSAM TRANSACT | CVCRD01Y, COCOM01Y, COTRTLI, COTTL01Y, CSDAT01Y, CSMSG01Y, CSUSR01Y, CVACT02Y, CSDB2RPY |
| `COTRTUPC.cbl` | Transaction-type maintenance update | Online (CICS + Db2, map COTRTUP) | Db2 `CARDDEMO.TRANSACTION_TYPE` (SELECT/UPDATE), VSAM TRANSACT | CVCRD01Y, COCOM01Y, COTRTUP, COTTL01Y, CSDAT01Y, CSMSG01Y/02Y, CSUSR01Y, CSDB2RPY, CSSETATY |
| `COBTUPDT.cbl` | Batch transaction-type updater — INPFILE flag records (A=add/U=update/D=delete) applied to Db2 | Batch (MNTTRDB2.jcl via IKJEFT01 `RUN PROGRAM(COBTUPDT)`) | INPFILE (PS read); Db2 `CARDDEMO.TRANSACTION_TYPE` (INSERT/UPDATE/DELETE/SELECT) | — |

**Sub-app JCL**: `CREADB21` (create Db2 objects & load: IKJEFT01 steps FREEPLN/CRCRDDB/LDTTYPE/RUNTEP2/LDTCCAT) · `MNTTRDB2` (RUN COBTUPDT) · `TRANEXTR` (extract tables to PS backups: IEBGENER×2, IEFBR14, IKJEFT01×2).
**Sub-app copybooks** (`cpy/`): CSDB2RPY (Db2 reply/error procedure code), CSDB2RWY (Db2 common work areas).

## 4. Sub-application: `app/app-vsam-mq/`

MQ-fronted services that read VSAM and reply over MQ (request/reply queue pairs).

| Program | Purpose | Classification | Key I/O | Copybooks |
|---|---|---|---|---|
| `COACCT01.cbl` | MQ account-lookup service — MQGET card/account request, VSAM ACCTDAT read, MQPUT reply | Online (CICS + MQ + VSAM) | MQOPEN/MQGET/MQPUT/MQCLOSE; VSAM ACCTDAT | CMQGMOV, CMQPMOV, CMQMDV, CMQODV, CMQV, CMQTML, CVACT01Y |
| `CODATE01.cbl` | MQ date-validation service — same request/reply pattern for date checking | Online (CICS + MQ) | MQOPEN/MQGET/MQPUT/MQCLOSE | CMQGMOV, CMQPMOV, CMQMDV, CMQODV, CMQV, CMQTML |

---

## 5. JCL catalog — `app/jcl/` (+ `app/proc/`)

### 5.1 Data refresh (IDCAMS delete→define→REPRO PS→VSAM KSDS)

| Job | Step sequence | Datasets |
|---|---|---|
| `ACCTFILE.jcl` | STEP05 IDCAMS delete → STEP10 IDCAMS define cluster → STEP15 IDCAMS REPRO | ACCTDATA.PS → ACCTDATA.VSAM.KSDS |
| `CARDFILE.jcl` | CLCIFIL SDSF (close) → STEP05 delete → STEP10 def cluster → STEP15 REPRO → STEP40/50/60 IDCAMS (AIX+PATH) → OPCIFIL SDSF (open) | CARDDATA.PS → CARDDATA.VSAM.KSDS + CARDDATA.VSAM.AIX/PATH |
| `CUSTFILE.jcl` | CLCIFIL SDSF → STEP05 delete → STEP10 define → STEP15 REPRO → OPCIFIL SDSF | CUSTDATA.PS → CUSTDATA.VSAM.KSDS |
| `XREFFILE.jcl` | STEP05 delete → STEP10 define → STEP15 REPRO → STEP20/25/30 IDCAMS (AIX+PATH) | CARDXREF.PS → CARDXREF.VSAM.KSDS + AIX/PATH (CXACAIX) |
| `TRANFILE.jcl` | CLCIFIL SDSF → STEP05 delete → STEP10 define → STEP15 REPRO → STEP20/25/30 IDCAMS → OPCIFIL SDSF | DALYTRAN.PS.INIT → TRANSACT.VSAM.KSDS + AIX/PATH |
| `TRANIDX.jcl` | STEP20/25/30 IDCAMS | Define AIX+PATH on TRANSACT.VSAM.KSDS |
| `TRANTYPE.jcl` | STEP05 delete → STEP10 define → STEP15 REPRO | TRANTYPE.PS → TRANTYPE.VSAM.KSDS |
| `TRANCATG.jcl` | STEP05 delete → STEP10 define → STEP15 REPRO | TRANCATG.PS → TRANCATG.VSAM.KSDS |
| `TCATBALF.jcl` | STEP05 delete → STEP10 define → STEP15 REPRO | TCATBALF.PS → TCATBALF.VSAM.KSDS |
| `DISCGRP.jcl` | STEP05 delete → STEP10 define → STEP15 REPRO | DISCGRP.PS → DISCGRP.VSAM.KSDS |
| `DUSRSECJ.jcl` | PREDEL IEFBR14 → STEP01 IEBGENER → STEP02/03 IDCAMS | USRSEC.PS → USRSEC.VSAM.KSDS |
| `ESDSRRDS.jcl` | PREDEL IEFBR14 → STEP01 IEBGENER → STEP02–05 IDCAMS | USRSEC.PS → USRSEC.VSAM.ESDS + RRDS |
| `DEFCUST.jcl` | STEP05 IDCAMS ×2 | Define CUSTDATA VSAM cluster |
| `DEFGDGB.jcl` | STEP05 IDCAMS | Define GDG bases: SYSTRAN, TCATBALF.BKUP, TRANREPT, TRANSACT.BKUP, TRANSACT.COMBINED, TRANSACT.DALY |
| `DEFGDGD.jcl` | STEP10–60 IDCAMS/IEBGENER ×6 | Define GDGs DISCGRP.BKUP, TRANCATG.PS.BKUP, TRANTYPE.BKUP |
| `DALYREJS.jcl` | STEP05 IDCAMS | Define DALYREJS GDG base |
| `REPTFILE.jcl` | STEP05 IDCAMS | Define TRANREPT GDG base |

### 5.2 Nightly processing pipeline (core)

| Job | Step sequence | Datasets / programs |
|---|---|---|
| `CLOSEFIL.jcl` | CLCIFIL SDSF — CEMT close TRANSACT, CCXREF, ACCTDAT, CXACAIX, USRSEC | CICS region CICSAWSA |
| `POSTTRAN.jcl` | STEP15 **CBTRN02C** | in: DALYTRAN.PS, TRANSACT.KSDS, CARDXREF.KSDS, ACCTDATA.KSDS, TCATBALF.KSDS · out: TRANFILE writes, DALYREJS(+1) |
| `INTCALC.jcl` | STEP15 **CBACT04C** | in: TCATBALF, CARDXREF(+AIX), ACCTDATA, DISCGRP KSDS · out: SYSTRAN(+1) GDG |
| `TRANBKP.jcl` | STEP05R proc REPROC (IDCAMS) → STEP05 IDCAMS → STEP10 IDCAMS | TRANSACT.KSDS → TRANSACT.BKUP(+1) |
| `COMBTRAN.jcl` | STEP05R SORT (merge TRANSACT.BKUP(0)+SYSTRAN(0) → TRANSACT.COMBINED(+1)) → STEP10 IDCAMS REPRO | COMBINED(+1) → TRANSACT.VSAM.KSDS |
| `OPENFIL.jcl` | OPCIFIL SDSF — CEMT open files | CICS region CICSAWSA |
| `READACCT.jcl` | PREDEL IEFBR14 → STEP05 **CBACT01C** | ACCTDATA.KSDS → ACCTDATA.PSCOMP/ARRYPS/VBPS |
| `READCARD.jcl` | STEP05 **CBACT02C** | CARDDATA.KSDS |
| `READCUST.jcl` | STEP05 **CBCUS01C** | CUSTDATA.KSDS |
| `READXREF.jcl` | STEP05 **CBACT03C** | CARDXREF.KSDS |
| `CREASTMT.JCL` | DELDEF01 IDCAMS → STEP010 SORT (TRANSACT→TRXFL.SEQ) → STEP020 IDCAMS REPRO (→TRXFL.VSAM) → STEP030 IEFBR14 → STEP040 **CBSTM03A** | TRXFL.VSAM, CARDXREF, ACCTDATA, CUSTDATA → STATEMNT.PS + STATEMNT.HTML |
| `TXT2PDF1.JCL` | TXT2PDF IKJEFT1B | Statement HTML → PDF |
| `TRANREPT.jcl` | STEP05R proc REPROC (TRANSACT→BKUP(+1)) → STEP05R SORT (BKUP→DALY(+1)) → STEP10R **CBTRN03C** | TRANFILE(+CARDXREF/TRANTYPE/TRANCATG/DATEPARM) → TRANREPT(+1) |
| `WAITSTEP.jcl` | WAIT **COBSWAIT** | pacing between file-close/open steps |
| `CBEXPORT.jcl` | STEP01 IDCAMS → STEP02 **CBEXPORT** | 5 VSAM masters → EXPORT.DATA |
| `CBIMPORT.jcl` | STEP01 **CBIMPORT** | EXPORT.DATA → *.IMPORT files + IMPORT.ERRORS |
| `CBADMCDJ.jcl` | STEP1 DFHCSDUP | CICS CSD resource definitions (programs, mapsets, transactions, TDQ, files) |
| `INTRDRJ1.JCL` | IDCAMS → STEP01 IEBGENER | submits INTRDRJ2 via internal reader; FTP.TEST datasets |
| `INTRDRJ2.JCL` | IDCAMS | FTP.TEST.BKUP → FTP.TEST.BKUP.INTRDR |
| `FTPJCL.JCL` | STEP1 FTP | FTP transfer of test datasets |

### 5.3 Cataloged procedures — `app/proc/`

| Proc | Steps |
|---|---|
| `REPROC.prc` | PRC001 IDCAMS — generic REPRO in→out |
| `TRANREPT.prc` | STEP01R proc REPROC → STEP05R SORT → STEP10R CBTRN03C |

### 5.4 Sub-application JCL

| Job | Steps |
|---|---|
| `app-authorization-ims-db2-mq/jcl/CBPAUP0J` | STEP01 DFSRRC00 `BMP,CBPAUP0C,PSBPAUTB` — purge expired auths |
| `.../DBPAUTP0` | STEPDEL IEFBR14 → UNLOAD DFSRRC00 `ULU,DFSURGU0,DBPAUTP0` — IMS DB unload to IMSDATA.DBPAUTP0 |
| `.../LOADPADB` | STEP01 DFSRRC00 `BMP,PAUDBLOD,PSBPAUTB` — load PAUTDB from ROOT/CHILD.FILEO |
| `.../UNLDGSAM` | STEP01 DFSRRC00 `DLI,DBUNLDGS,DLIGSAMP` — GSAM unload to ROOT/CHILD.GSAM |
| `.../UNLDPADB` | STEP0 IEFBR14 → STEP01 DFSRRC00 `DLI,PAUDBUNL,PAUTBUNL` — unload to ROOT/CHILD.FILEO |
| `app-transaction-type-db2/jcl/CREADB21` | FREEPLN → CRCRDDB → LDTTYPE → RUNTEP2 → LDTCCAT (IKJEFT01 TSO/DSN + IEFBR14) — create & load Db2 objects |
| `.../MNTTRDB2` | STEP1 IKJEFT01 `RUN PROGRAM(COBTUPDT) PLAN(CARDDEMO)` |
| `.../TRANEXTR` | STEP10/20 IEBGENER (TRANTYPE/TRANCATG PS→GDG backups) → STEP30 IEFBR14 → STEP40/50 IKJEFT01 (extract/unload) |

## 6. Scheduler definitions — `app/scheduler/`

- `CardDemo.ca7` — CA-7 trigger chain: CLOSEFIL → CBPAUP0J → POSTTRAN → WAITSTEP → OPENFIL → TRANTYPE → WAITSTEP → CLOSEFIL1 → TRANCATG / CLOSEFIL2 → TCATBALF → WAITSTEP → CLOSEFIL → READACCT → READCARD → READCUST → READXREF → WAITSTEP → OPENFIL → CREASTMT → TXT2PDF1.
- `CardDemo.controlm` — Control-M folders: `DAILY-TransactionBackup` (CLOSEFIL→TRANBKP→WAITSTEP→OPENFIL), `WEEKLY-TransactionTypesDBRefresh` (MNTTRDB2→TRANEXTR), `WEEKLY-DisclosureGroupsRefresh` (CLOSEFIL→DISCGRP→WAITSTEP→OPENFIL).
- `scripts/run_full_batch.sh` — canonical full-refresh order: CLOSEFIL → ACCTFILE → CARDFILE → XREFFILE → CUSTFILE → TRANBKP → DISCGRP → TCATBALF → TRANTYPE → DUSRSECJ → POSTTRAN → INTCALC → TRANBKP → COMBTRAN → TRANIDX → OPENFIL.
