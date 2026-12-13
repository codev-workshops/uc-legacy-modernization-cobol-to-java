# CardDemo Dependency Map

Comprehensive inter-program call graph, dataset lineage, and end-to-end batch pipeline analysis for `codev-workshops/uc-legacy-modernization-cobol-to-java` (branch `main`).

## Inventory Summary

| Component Category | Count | Locations |
| --- | ---: | --- |
| Core COBOL Programs (Online + Batch + Utility) | 31 | `app/cbl/` |
| Sub-App COBOL Programs (Auth IMS/DB2/MQ) | 8 | `app/app-authorization-ims-db2-mq/cbl/` |
| Sub-App COBOL Programs (Tran Type DB2) | 3 | `app/app-transaction-type-db2/cbl/` |
| Sub-App COBOL Programs (VSAM/MQ) | 2 | `app/app-vsam-mq/cbl/` |
| Assembler Modules & Macros | 2 + 2 | `app/asm/`, `app/maclib/` |
| CICS CSD Definition Files | 4 | `app/csd/CARDDEMO.CSD`, `app/app-*/csd/*.csd` |
| JCL Jobs (Core + Sub-Apps) | 45 | `app/jcl/` (37), `app/app-authorization-ims-db2-mq/jcl/` (5), `app/app-transaction-type-db2/jcl/` (3) |
| Cataloged Procedures (PROCs) | 2 | `app/proc/REPROC.prc`, `app/proc/TRANREPT.prc` |
| Batch Scheduler Exports & Orchestration Scripts | 2 + 3 | `app/scheduler/` (`CardDemo.ca7`, `CardDemo.controlm`), `scripts/run_*.sh` |

---

## 1. Inter-Program Call Graph

### 1.1 Program-to-Program & Subroutine Invocations

| Caller | Target | Mechanism | Context / Trigger | Source |
| --- | --- | --- | --- | --- |
| `COSGN00C` | `COADM01C` | `EXEC CICS XCTL` | Sign-on with admin user type (`'A'`) | `app/cbl/COSGN00C.cbl` |
| `COSGN00C` | `COMEN01C` | `EXEC CICS XCTL` | Sign-on with regular user type (`'U'`) | `app/cbl/COSGN00C.cbl` |
| `COMEN01C` | `COACTVWC` | `EXEC CICS XCTL` | Main menu option 1 (`COMEN02Y.cpy`) | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COACTUPC` | `EXEC CICS XCTL` | Main menu option 2 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COCRDLIC` | `EXEC CICS XCTL` | Main menu option 3 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COCRDSLC` | `EXEC CICS XCTL` | Main menu option 4 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COCRDUPC` | `EXEC CICS XCTL` | Main menu option 5 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COTRN00C` | `EXEC CICS XCTL` | Main menu option 6 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COTRN01C` | `EXEC CICS XCTL` | Main menu option 7 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COTRN02C` | `EXEC CICS XCTL` | Main menu option 8 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `CORPT00C` | `EXEC CICS XCTL` | Main menu option 9 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COBIL00C` | `EXEC CICS XCTL` | Main menu option 10 | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COPAUS0C` | `EXEC CICS XCTL` | Main menu option 11 (Auth IMS/DB2/MQ sub-app) | `app/cbl/COMEN01C.cbl` |
| `COMEN01C` | `COSGN00C` | `EXEC CICS XCTL` | PF3 sign-off / missing COMMAREA | `app/cbl/COMEN01C.cbl` |
| `COADM01C` | `COUSR00C` | `EXEC CICS XCTL` | Admin menu option 1 (`COADM02Y.cpy`) | `app/cbl/COADM01C.cbl` |
| `COADM01C` | `COUSR01C` | `EXEC CICS XCTL` | Admin menu option 2 | `app/cbl/COADM01C.cbl` |
| `COADM01C` | `COUSR02C` | `EXEC CICS XCTL` | Admin menu option 3 | `app/cbl/COADM01C.cbl` |
| `COADM01C` | `COUSR03C` | `EXEC CICS XCTL` | Admin menu option 4 | `app/cbl/COADM01C.cbl` |
| `COADM01C` | `COTRTLIC` | `EXEC CICS XCTL` | Admin menu option 5 (Tran Type DB2 sub-app) | `app/cbl/COADM01C.cbl` |
| `COADM01C` | `COTRTUPC` | `EXEC CICS XCTL` | Admin menu option 6 (Tran Type DB2 sub-app) | `app/cbl/COADM01C.cbl` |
| `COADM01C` | `COSGN00C` | `EXEC CICS XCTL` | PF3 sign-off / missing COMMAREA | `app/cbl/COADM01C.cbl` |
| `COACTVWC` | `COMEN01C` / `CDEMO-FROM-PROGRAM` | `EXEC CICS XCTL` | PF3 return to caller or main menu | `app/cbl/COACTVWC.cbl` |
| `COACTUPC` | `CSUTLDTC` | `CALL 'CSUTLDTC'` (via `COPY CSUTLDPY`) | Date validation (open/expiry/reissue/DOB dates) | `app/cbl/COACTUPC.cbl`, `app/cpy/CSUTLDPY.cpy` |
| `COACTUPC` | `COMEN01C` / `CDEMO-FROM-PROGRAM` | `EXEC CICS XCTL` | PF3 return to caller or main menu | `app/cbl/COACTUPC.cbl` |
| `COCRDLIC` | `COCRDSLC` | `EXEC CICS XCTL` | Row selection `'S'` (view card detail) | `app/cbl/COCRDLIC.cbl` |
| `COCRDLIC` | `COCRDUPC` | `EXEC CICS XCTL` | Row selection `'U'` (update card) | `app/cbl/COCRDLIC.cbl` |
| `COCRDLIC` | `COMEN01C` | `EXEC CICS XCTL` | PF3 return to main menu | `app/cbl/COCRDLIC.cbl` |
| `COCRDSLC` | `COMEN01C` / `COCRDLIC` | `EXEC CICS XCTL` | PF3 return to caller (`CDEMO-FROM-PROGRAM`) or menu | `app/cbl/COCRDSLC.cbl` |
| `COCRDUPC` | `COMEN01C` / `COCRDLIC` | `EXEC CICS XCTL` | PF3 return to caller (`CDEMO-FROM-PROGRAM`) or menu | `app/cbl/COCRDUPC.cbl` |
| `COTRN00C` | `COTRN01C` | `EXEC CICS XCTL` | Row selection `'S'` (view transaction detail) | `app/cbl/COTRN00C.cbl` |
| `COTRN00C` | `COMEN01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to menu / missing COMMAREA -> sign-on | `app/cbl/COTRN00C.cbl` |
| `COTRN01C` | `COTRN00C` / `COMEN01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to caller / PF5 -> `COTRN00C` / sign-on | `app/cbl/COTRN01C.cbl` |
| `COTRN02C` | `CSUTLDTC` | `CALL 'CSUTLDTC'` | Validate origination & processing dates | `app/cbl/COTRN02C.cbl` |
| `COTRN02C` | `COMEN01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to menu / missing COMMAREA -> sign-on | `app/cbl/COTRN02C.cbl` |
| `CORPT00C` | `CSUTLDTC` | `CALL 'CSUTLDTC'` | Validate report start & end dates | `app/cbl/CORPT00C.cbl` |
| `CORPT00C` | `TRNRPT00` (`PROC=TRANREPT`) | `EXEC CICS WRITEQ TD QUEUE('JOBS')` | Submits JCL to JES Internal Reader (`INREADER`) | `app/cbl/CORPT00C.cbl` |
| `CORPT00C` | `COMEN01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to menu / missing COMMAREA -> sign-on | `app/cbl/CORPT00C.cbl` |
| `COBIL00C` | `COMEN01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to menu / missing COMMAREA -> sign-on | `app/cbl/COBIL00C.cbl` |
| `COUSR00C` | `COUSR02C` | `EXEC CICS XCTL` | Row selection `'U'` (update user) | `app/cbl/COUSR00C.cbl` |
| `COUSR00C` | `COUSR03C` | `EXEC CICS XCTL` | Row selection `'D'` (delete user) | `app/cbl/COUSR00C.cbl` |
| `COUSR00C` | `COADM01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to admin menu / sign-on | `app/cbl/COUSR00C.cbl` |
| `COUSR01C` | `COADM01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to admin menu / sign-on | `app/cbl/COUSR01C.cbl` |
| `COUSR02C` | `COUSR00C` / `COADM01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to caller / PF12 -> `COADM01C` / sign-on | `app/cbl/COUSR02C.cbl` |
| `COUSR03C` | `COUSR00C` / `COADM01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to caller / PF12 -> `COADM01C` / sign-on | `app/cbl/COUSR03C.cbl` |
| `COPAUS0C` | `COPAUS1C` | `EXEC CICS XCTL` | Row selection `'S'` (view auth detail) | `app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl` |
| `COPAUS0C` | `COMEN01C` / `COSGN00C` | `EXEC CICS XCTL` | PF3 return to main menu / sign-on | `app/app-authorization-ims-db2-mq/cbl/COPAUS0C.cbl` |
| `COPAUS1C` | `COPAUS2C` | `EXEC CICS LINK` | Mark/unmark authorization as fraud in DB2 (`AUTHFRDS`) | `app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl` |
| `COPAUS1C` | `COPAUS0C` | `EXEC CICS XCTL` | PF3 return to authorization summary | `app/app-authorization-ims-db2-mq/cbl/COPAUS1C.cbl` |
| `COPAUA0C` | `MQOPEN`, `MQGET`, `MQPUT1`, `MQCLOSE` | `CALL` (WebSphere MQ API) | Async MQ auth request/reply processor (`CP00`), logs errors via `WRITEQ TD QUEUE('CSSL')` | `app/app-authorization-ims-db2-mq/cbl/COPAUA0C.cbl` |
| `COTRTLIC` | `COTRTUPC` | `EXEC CICS XCTL` | PF10 add transaction type (`LIT-ADDTPGM`) | `app/app-transaction-type-db2/cbl/COTRTLIC.cbl` |
| `COTRTLIC` | `COADM01C` / `CDEMO-FROM-PROGRAM` | `EXEC CICS XCTL` | PF3 return to admin menu or caller | `app/app-transaction-type-db2/cbl/COTRTLIC.cbl` |
| `COTRTLIC` | `DSNTIAC` | `CALL LIT-DSNTIAC` (via `EXEC SQL INCLUDE CSDB2RPY`) | Format DB2 SQLCA error messages in CICS | `app/app-transaction-type-db2/cbl/COTRTLIC.cbl`, `cpy/CSDB2RPY.cpy` |
| `COTRTUPC` | `COTRTLIC` / `COADM01C` | `EXEC CICS XCTL` | PF3 return to caller (`CDEMO-FROM-PROGRAM`) or admin menu | `app/app-transaction-type-db2/cbl/COTRTUPC.cbl` |
| `COACCT01` | `MQOPEN`, `MQGET`, `MQPUT`, `MQCLOSE` | `CALL` (WebSphere MQ API) | MQ-triggered account lookup service (`CDRA`) | `app/app-vsam-mq/cbl/COACCT01.cbl` |
| `CODATE01` | `MQOPEN`, `MQGET`, `MQPUT`, `MQCLOSE` | `CALL` (WebSphere MQ API) | MQ-triggered date service (`CDRD`) | `app/app-vsam-mq/cbl/CODATE01.cbl` |
| `CSUTLDTC` | `CEEDAYS` | `CALL "CEEDAYS"` | IBM Language Environment date validation | `app/cbl/CSUTLDTC.cbl` |
| `CBACT01C` | `COBDATFT` | `CALL 'COBDATFT'` | Assembler date format conversion (`YYYYMMDD` <-> `YYYY-MM-DD`) | `app/cbl/CBACT01C.cbl` |
| `COBDATFT` (ASM) | `COCDATFT` (DSECT) | `COPY COCDATFT` | Parameter area mapping for date formatting | `app/asm/COBDATFT.asm`, `app/maclib/COCDATFT.mac` |
| `COBSWAIT` | `MVSWAIT` | `CALL 'MVSWAIT'` | Batch job delay / sleep step (`WAITSTEP.jcl`) | `app/cbl/COBSWAIT.cbl` |
| `MVSWAIT` (ASM) | `ASMWAIT` -> `STIMER WAIT` | Assembler Macro | MVS interval timer wait (`STIMER WAIT,BINTVL=`) | `app/asm/MVSWAIT.asm`, `app/maclib/ASMWAIT.mac` |
| `CBSTM03A` | `CBSTM03B` | `CALL 'CBSTM03B'` | File I/O subroutine for `TRNXFILE`, `XREFFILE`, `CUSTFILE`, `ACCTFILE` | `app/cbl/CBSTM03A.CBL` |
| `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL` | `CBLTDLI` | `CALL 'CBLTDLI'` | IMS DL/I batch database calls (`GN`, `GNP`, `GU`, `ISRT`) | `app/app-authorization-ims-db2-mq/cbl/` |
| `CBACT01C`..`04C`, `CBCUS01C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03A`, `CBTRN01C`..`03C` | `CEE3ABD` | `CALL 'CEE3ABD'` | IBM Language Environment controlled ABEND on I/O errors | `app/cbl/` |

### 1.2 CICS CSD Resource Definitions (`CARDDEMO.CSD`, `CRDDEMO2.csd`, `CRDDEMOD.csd`, `CRDDEMOM.csd`)

| TransID | Program | Mapset | CSD File | DB2 Plan / Entry | Purpose |
| --- | --- | --- | --- | --- | --- |
| `CC00` | `COSGN00C` | `COSGN00` | `CARDDEMO.CSD` | — | Sign-on Screen |
| `CM00` | `COMEN01C` | `COMEN01` | `CARDDEMO.CSD` | — | Main User Menu |
| `CA00` | `COADM01C` | `COADM01` | `CARDDEMO.CSD` | — | Admin Menu |
| `CAVW` | `COACTVWC` | `COACTVW` | `CARDDEMO.CSD` | — | Account View |
| `CAUP` | `COACTUPC` | `COACTUP` | `CARDDEMO.CSD` | — | Account Update |
| `CCLI` | `COCRDLIC` | `COCRDLI` | `CARDDEMO.CSD` | — | Credit Card List |
| `CCDL` | `COCRDSLC` | `COCRDSL` | `CARDDEMO.CSD` | — | Credit Card Detail View |
| `CCUP` | `COCRDUPC` | `COCRDUP` | `CARDDEMO.CSD` | — | Credit Card Update |
| `CDV1` | `COCRDSEC` *(missing `.cbl`)* | — | `CARDDEMO.CSD` | — | Orphaned developer transaction (no source in `app/cbl/`) |
| `CT00` | `COTRN00C` | `COTRN00` | `CARDDEMO.CSD` | — | Transaction List |
| `CT01` | `COTRN01C` | `COTRN01` | `CARDDEMO.CSD` | — | Transaction Detail View |
| `CT02` | `COTRN02C` | `COTRN02` | `CARDDEMO.CSD` | — | Transaction Add |
| `CR00` | `CORPT00C` | `CORPT00` | `CARDDEMO.CSD` | — | Transaction Report Submission (TDQueue `JOBS` -> `INREADER`) |
| `CB00` | `COBIL00C` | `COBIL00` | `CARDDEMO.CSD` | — | Bill Payment |
| `CU00` | `COUSR00C` | `COUSR00` | `CARDDEMO.CSD` | — | User List (Admin) |
| `CU01` | `COUSR01C` | `COUSR01` | `CARDDEMO.CSD` | — | User Add (Admin) |
| `CU02` | `COUSR02C` | `COUSR02` | `CARDDEMO.CSD` | — | User Update (Admin) |
| `CU03` | `COUSR03C` | `COUSR03` | `CARDDEMO.CSD` | — | User Delete (Admin) |
| `CP00` | `COPAUA0C` | — | `CRDDEMO2.csd` | — | Pending Auth MQ Processor (IMS DL/I + VSAM + MQ) |
| `CPVS` | `COPAUS0C` | `COPAU00` | `CRDDEMO2.csd` | — | Pending Auth Summary View (IMS + VSAM) |
| `CPVD` | `COPAUS1C` | `COPAU01` | `CRDDEMO2.csd` | `AWS01PLN` (`CPVDTRAN`) | Pending Auth Detail View; `LINK`s to `COPAUS2C` (DB2) |
| *(LINKed)* | `COPAUS2C` | — | `CRDDEMO2.csd` | `AWS01PLN` (under `CPVD`) | Fraud Flag DB2 Update (`CARDDEMO.AUTHFRDS`) |
| `CTLI` | `COTRTLIC` | `COTRTLI` | `CRDDEMOD.csd` | `CARDDEMO` (`CTLITRAN`) | Transaction Type List/Update (DB2) |
| `CTTU` | `COTRTUPC` | `COTRTUP` | `CRDDEMOD.csd` | `CARDDEMO` (`CTTUTRAN`) | Transaction Type Maintenance (DB2) |
| `CDRA` | `COACCT01` | — | `CRDDEMOM.csd` | — | MQ Account Inquiry Service (VSAM `ACCTDAT` + MQ) |
| `CDRD` | `CODATE01` | — | `CRDDEMOM.csd` | — | MQ Date Service (MQ) |

*Note: `CARDDEMO.CSD` also defines 8 CICS `FILE` entries (`ACCTDAT`, `CARDAIX`, `CARDDAT`, `CCXREF`, `CUSTDAT`, `CXACAIX`, `TRANSACT`, `USRSEC`), `LIBRARY(CARDDLIB)` -> `AWS.M2.CARDDEMO.LOADLIB`, and `TDQUEUE(JOBS)` -> `DDNAME(INREADER)`.*

### 1.3 Online CICS & Cross-Sub-App Call Graph (Mermaid)

```mermaid
flowchart TD
    %% Core Entry
    COSGN00C["COSGN00C (CC00)<br/>Sign-On"]
    COMEN01C["COMEN01C (CM00)<br/>Main Menu"]
    COADM01C["COADM01C (CA00)<br/>Admin Menu"]

    COSGN00C -->|XCTL User| COMEN01C
    COSGN00C -->|XCTL Admin| COADM01C
    COMEN01C -.->|XCTL PF3| COSGN00C
    COADM01C -.->|XCTL PF3| COSGN00C

    %% User Screens
    subgraph CoreOnline["Core CardDemo Online (app/cbl/)"]
        COACTVWC["COACTVWC (CAVW)<br/>Account View"]
        COACTUPC["COACTUPC (CAUP)<br/>Account Update"]
        COCRDLIC["COCRDLIC (CCLI)<br/>Card List"]
        COCRDSLC["COCRDSLC (CCDL)<br/>Card Detail"]
        COCRDUPC["COCRDUPC (CCUP)<br/>Card Update"]
        COTRN00C["COTRN00C (CT00)<br/>Tran List"]
        COTRN01C["COTRN01C (CT01)<br/>Tran Detail"]
        COTRN02C["COTRN02C (CT02)<br/>Tran Add"]
        CORPT00C["CORPT00C (CR00)<br/>Tran Report"]
        COBIL00C["COBIL00C (CB00)<br/>Bill Payment"]
        CSUTLDTC["CSUTLDTC<br/>Date Validator"]
        CEEDAYS(["CEEDAYS (LE)"])
    end

    COMEN01C -->|XCTL Opt 1| COACTVWC
    COMEN01C -->|XCTL Opt 2| COACTUPC
    COMEN01C -->|XCTL Opt 3| COCRDLIC
    COMEN01C -->|XCTL Opt 4| COCRDSLC
    COMEN01C -->|XCTL Opt 5| COCRDUPC
    COMEN01C -->|XCTL Opt 6| COTRN00C
    COMEN01C -->|XCTL Opt 7| COTRN01C
    COMEN01C -->|XCTL Opt 8| COTRN02C
    COMEN01C -->|XCTL Opt 9| CORPT00C
    COMEN01C -->|XCTL Opt 10| COBIL00C

    COCRDLIC -->|XCTL 'S'| COCRDSLC
    COCRDLIC -->|XCTL 'U'| COCRDUPC
    COTRN00C -->|XCTL 'S'| COTRN01C
    COTRN01C -.->|XCTL PF5| COTRN00C

    COACTUPC -->|CALL via CSUTLDPY| CSUTLDTC
    COTRN02C -->|CALL| CSUTLDTC
    CORPT00C -->|CALL| CSUTLDTC
    CSUTLDTC -->|CALL| CEEDAYS
    CORPT00C ==>|WRITEQ TD 'JOBS'<br/>JES INTRDR| TRNRPT00[("JCL: TRNRPT00<br/>PROC=TRANREPT")]

    %% Admin Screens
    subgraph AdminOnline["Admin Security (app/cbl/)"]
        COUSR00C["COUSR00C (CU00)<br/>User List"]
        COUSR01C["COUSR01C (CU01)<br/>User Add"]
        COUSR02C["COUSR02C (CU02)<br/>User Update"]
        COUSR03C["COUSR03C (CU03)<br/>User Delete"]
    end

    COADM01C -->|XCTL Opt 1| COUSR00C
    COADM01C -->|XCTL Opt 2| COUSR01C
    COADM01C -->|XCTL Opt 3| COUSR02C
    COADM01C -->|XCTL Opt 4| COUSR03C
    COUSR00C -->|XCTL 'U'| COUSR02C
    COUSR00C -->|XCTL 'D'| COUSR03C

    %% Auth IMS/DB2/MQ Sub-app
    subgraph AuthSubApp["Authorization Sub-App (IMS/DB2/MQ)"]
        COPAUS0C["COPAUS0C (CPVS)<br/>Auth Summary"]
        COPAUS1C["COPAUS1C (CPVD)<br/>Auth Detail"]
        COPAUS2C["COPAUS2C<br/>Fraud DB2 Update"]
        COPAUA0C["COPAUA0C (CP00)<br/>MQ Auth Processor"]
    end

    COMEN01C -->|XCTL Opt 11| COPAUS0C
    COPAUS0C -->|XCTL 'S'| COPAUS1C
    COPAUS1C -.->|XCTL PF3| COPAUS0C
    COPAUS1C ==>|CICS LINK| COPAUS2C
    COPAUA0C -->|CALL| MQAPI(["MQOPEN/GET/PUT1/CLOSE"])

    %% Tran Type DB2 Sub-app
    subgraph TranTypeSubApp["Transaction Type Sub-App (DB2)"]
        COTRTLIC["COTRTLIC (CTLI)<br/>Tran Type List"]
        COTRTUPC["COTRTUPC (CTTU)<br/>Tran Type Maint"]
        DSNTIAC(["DSNTIAC (DB2)"])
    end

    COADM01C -->|XCTL Opt 5| COTRTLIC
    COADM01C -->|XCTL Opt 6| COTRTUPC
    COTRTLIC -->|XCTL PF10| COTRTUPC
    COTRTUPC -.->|XCTL PF3| COTRTLIC
    COTRTLIC -->|CALL via CSDB2RPY| DSNTIAC

    %% VSAM-MQ Sub-app
    subgraph VsamMqSubApp["VSAM-MQ Sub-App"]
        COACCT01["COACCT01 (CDRA)<br/>Account Inquiry"]
        CODATE01["CODATE01 (CDRD)<br/>Date Service"]
    end

    COACCT01 -->|CALL| MQAPI
    CODATE01 -->|CALL| MQAPI
```

### 1.4 Batch & Assembler Call Graph (Mermaid)

```mermaid
flowchart LR
    subgraph BatchCOBOL["Batch COBOL Programs"]
        CBACT01C["CBACT01C<br/>(READACCT)"]
        CBSTM03A["CBSTM03A<br/>(CREASTMT)"]
        CBSTM03B["CBSTM03B<br/>(I/O Subprogram)"]
        COBSWAIT["COBSWAIT<br/>(WAITSTEP)"]
        BatchOthers["CBACT02C/03C/04C, CBCUS01C,<br/>CBTRN01C/02C/03C,<br/>CBEXPORT, CBIMPORT"]
        IMSUtils["PAUDBUNL, PAUDBLOD,<br/>DBUNLDGS"]
    end

    subgraph ASM["Assembler & Macros (app/asm/, app/maclib/)"]
        COBDATFT["COBDATFT.asm<br/>Date Formatter"]
        COCDATFT["COCDATFT.mac<br/>(DSECT)"]
        MVSWAIT["MVSWAIT.asm<br/>Wait Routine"]
        ASMWAIT["ASMWAIT.mac<br/>(STIMER WAIT)"]
    end

    subgraph SysAPIs["System / Middleware APIs"]
        CEE3ABD(["CEE3ABD (LE Abend)"])
        CBLTDLI(["CBLTDLI (IMS DL/I)"])
    end

    CBACT01C -->|CALL| COBDATFT
    COBDATFT -->|COPY| COCDATFT
    CBSTM03A -->|CALL| CBSTM03B
    COBSWAIT -->|CALL| MVSWAIT
    MVSWAIT -->|MACRO| ASMWAIT

    CBACT01C -->|CALL| CEE3ABD
    CBSTM03A -->|CALL| CEE3ABD
    BatchOthers -->|CALL| CEE3ABD
    IMSUtils -->|CALL| CBLTDLI
```

---

## 2. Dataset Lineage

### 2.1 VSAM Datasets (KSDS, AIX/PATH, ESDS, RRDS)

| Dataset Name | Type | CICS File | Created / Deleted By (JCL) | Written / Updated By | Read By |
| --- | --- | --- | --- | --- | --- |
| `AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS` | KSDS | `ACCTDAT` | `ACCTFILE` (IDCAMS DEL/DEF) | `ACCTFILE` (REPRO), `POSTTRAN` (`CBTRN02C` I-O), `INTCALC` (`CBACT04C` I-O), `COACTUPC`, `COBIL00C` | `READACCT` (`CBACT01C`), `CREASTMT` (`CBSTM03B`), `CBEXPORT`, `CBTRN01C`, `COACTVWC`, `COPAUA0C`, `COPAUS0C`, `COACCT01` |
| `AWS.M2.CARDDEMO.CARDDATA.VSAM.KSDS` | KSDS | `CARDDAT` | `CARDFILE` (IDCAMS DEL/DEF) | `CARDFILE` (REPRO), `COCRDUPC` | `READCARD` (`CBACT02C`), `CBEXPORT`, `CBTRN01C`, `COCRDLIC`, `COCRDSLC` |
| `AWS.M2.CARDDEMO.CARDDATA.VSAM.AIX` / `.PATH` | AIX / PATH | `CARDAIX` | `CARDFILE` (DEL/DEF AIX, PATH, BLDINDEX) | Maintained via base `CARDDATA` upgrade set | `COCRDSLC` |
| `AWS.M2.CARDDEMO.CARDXREF.VSAM.KSDS` | KSDS | `CCXREF` | `XREFFILE` (IDCAMS DEL/DEF) | `XREFFILE` (REPRO) | `READXREF` (`CBACT03C`), `POSTTRAN` (`CBTRN02C`), `INTCALC` (`CBACT04C`), `TRANREPT` (`CBTRN03C`), `CREASTMT` (`CBSTM03B`), `CBEXPORT`, `CBTRN01C`, `COTRN02C`, `COPAUA0C` |
| `AWS.M2.CARDDEMO.CARDXREF.VSAM.AIX` / `.PATH` | AIX / PATH | `CXACAIX` | `XREFFILE` (DEL/DEF AIX, PATH, BLDINDEX) | Maintained via base `CARDXREF` upgrade set | `INTCALC` (`CBACT04C` via `XREFFIL1`), `COACTVWC`, `COACTUPC`, `COBIL00C`, `COTRN02C`, `COPAUS0C` |
| `AWS.M2.CARDDEMO.CUSTDATA.VSAM.KSDS` | KSDS | `CUSTDAT` | `CUSTFILE` (IDCAMS DEL/DEF) | `CUSTFILE` (REPRO), `COACTUPC` | `READCUST` (`CBCUS01C`), `CREASTMT` (`CBSTM03B`), `CBEXPORT`, `CBTRN01C`, `COACTVWC`, `COPAUA0C`, `COPAUS0C` |
| `AWS.M2.CARDDEMO.TRANSACT.VSAM.KSDS` | KSDS | `TRANSACT` | `TRANFILE`, `TRANBKP` (IDCAMS DEL/DEF) | `TRANFILE` (REPRO), `POSTTRAN` (`CBTRN02C` OUTPUT), `COMBTRAN` (REPRO), `COBIL00C`, `COTRN02C` | `TRANBKP` (`REPROC`), `TRANREPT` (`REPROC`), `CREASTMT` (`SORT`), `CBEXPORT`, `CBTRN01C`, `COTRN00C`, `COTRN01C` |
| `AWS.M2.CARDDEMO.TRANSACT.VSAM.AIX` / `.PATH` | AIX / PATH | — | `TRANFILE` (DEL/DEF/BLDINDEX), `TRANBKP` (DEL), `TRANIDX` (DEF/BLDINDEX) | Rebuilt by `TRANFILE` / `TRANIDX` | Secondary access path on `TRANSACT` |
| `AWS.M2.CARDDEMO.TCATBALF.VSAM.KSDS` | KSDS | — | `TCATBALF` (IDCAMS DEL/DEF) | `TCATBALF` (REPRO), `POSTTRAN` (`CBTRN02C` I-O) | `INTCALC` (`CBACT04C`), `PRTCATBL` (`REPROC`) |
| `AWS.M2.CARDDEMO.DISCGRP.VSAM.KSDS` | KSDS | — | `DISCGRP` (IDCAMS DEL/DEF) | `DISCGRP` (REPRO) | `INTCALC` (`CBACT04C`) |
| `AWS.M2.CARDDEMO.TRANTYPE.VSAM.KSDS` | KSDS | — | `TRANTYPE` (IDCAMS DEL/DEF) | `TRANTYPE` (REPRO) | `TRANREPT` (`CBTRN03C`) |
| `AWS.M2.CARDDEMO.TRANCATG.VSAM.KSDS` | KSDS | — | `TRANCATG` (IDCAMS DEL/DEF) | `TRANCATG` (REPRO) | `TRANREPT` (`CBTRN03C`) |
| `AWS.M2.CARDDEMO.USRSEC.VSAM.KSDS` | KSDS | `USRSEC` | `DUSRSECJ` (IDCAMS DEL/DEF) | `DUSRSECJ` (REPRO), `COUSR01C`, `COUSR02C`, `COUSR03C` | `COSGN00C`, `COUSR00C`, `COUSR02C`, `COUSR03C` |
| `AWS.M2.CARDDEMO.USRSEC.VSAM.ESDS` / `.RRDS` | ESDS / RRDS | — | `ESDSRRDS` (IDCAMS DEL/DEF) | `ESDSRRDS` (REPRO from `ESDSRRDS.PS`) | Standalone sample VSAM structures |
| `AWS.M2.CARDDEMO.TRXFL.VSAM.KSDS` | KSDS | — | `CREASTMT` (`DELDEF01` DEL/DEF) | `CREASTMT` (`STEP020` REPRO from `TRXFL.SEQ`) | `CREASTMT` (`STEP040` `CBSTM03A` -> `CBSTM03B`) |
| `AWS.M2.CARDDEMO.EXPORT.DATA` | KSDS | — | `CBEXPORT` (`STEP01` DEL/DEF) | `CBEXPORT` (`STEP02` `CBEXPORT`) | `CBIMPORT` (`STEP01` `CBIMPORT`) |
| `AWS.CUSTDATA.CLUSTER` / `AWS.CCDA.CUSTDATA.CLUSTER` | KSDS | — | `DEFCUST` (IDCAMS DEL/DEF) | — | Legacy sample customer cluster definition |

### 2.2 Generation Data Groups (GDGs)

| GDG Base Name | Defined By | Written By (`+1`) | Read By (`0` or `+1`) |
| --- | --- | --- | --- |
| `AWS.M2.CARDDEMO.DALYREJS` | `DALYREJS.jcl` | `POSTTRAN` (`CBTRN02C` rejected daily txns) | — (exception report archive) |
| `AWS.M2.CARDDEMO.TRANSACT.BKUP` | `DEFGDGB.jcl` | `TRANBKP` (`REPROC`), `TRANREPT` (`REPROC`), `PROC=TRANREPT` | `COMBTRAN` (`STEP05R` reads `(0)`), `TRANREPT` (`STEP05R` reads `(+1)`) |
| `AWS.M2.CARDDEMO.TRANSACT.DALY` | `DEFGDGB.jcl` | `TRANREPT` / `PROC=TRANREPT` (`SORT` filtered by date) | `TRANREPT` / `PROC=TRANREPT` (`CBTRN03C` reads `(+1)`) |
| `AWS.M2.CARDDEMO.TRANREPT` | `DEFGDGB.jcl`, `REPTFILE.jcl` | `TRANREPT` / `PROC=TRANREPT` (`CBTRN03C`) | — (formatted transaction report) |
| `AWS.M2.CARDDEMO.TCATBALF.BKUP` | `DEFGDGB.jcl` | `PRTCATBL` (`STEP05R` `REPROC`) | `PRTCATBL` (`STEP10R` `SORT` reads `(+1)`) |
| `AWS.M2.CARDDEMO.SYSTRAN` | `DEFGDGB.jcl` | `INTCALC` (`CBACT04C` interest transactions) | `COMBTRAN` (`STEP05R` `SORTIN` reads `(0)`) |
| `AWS.M2.CARDDEMO.TRANSACT.COMBINED` | `DEFGDGB.jcl` | `COMBTRAN` (`STEP05R` `SORT` merge of `BKUP(0)` + `SYSTRAN(0)`) | `COMBTRAN` (`STEP10` `REPRO` reads `(+1)`) |
| `AWS.M2.CARDDEMO.TRANTYPE.BKUP` | `DEFGDGD.jcl` | `DEFGDGD` (`STEP20`), `TRANEXTR` (`STEP10`) | — (backup of `TRANTYPE.PS`) |
| `AWS.M2.CARDDEMO.TRANCATG.PS.BKUP` | `DEFGDGD.jcl` | `DEFGDGD` (`STEP40`), `TRANEXTR` (`STEP20`) | — (backup of `TRANCATG.PS`) |
| `AWS.M2.CARDDEMO.DISCGRP.BKUP` | `DEFGDGD.jcl` | `DEFGDGD` (`STEP60`) | — (backup of `DISCGRP.PS`) |

### 2.3 QSAM / Sequential Datasets (PS)

| Dataset Name | Created / Deleted By | Written By | Read By |
| --- | --- | --- | --- |
| `AWS.M2.CARDDEMO.ACCTDATA.PS` | Seed data (`app/data/EBCDIC/`) | External / seed | `ACCTFILE` (REPRO -> KSDS) |
| `AWS.M2.CARDDEMO.CARDDATA.PS` | Seed data | External / seed | `CARDFILE` (REPRO -> KSDS) |
| `AWS.M2.CARDDEMO.CARDXREF.PS` | Seed data | External / seed | `XREFFILE` (REPRO -> KSDS) |
| `AWS.M2.CARDDEMO.CUSTDATA.PS` | Seed data | External / seed | `CUSTFILE` (REPRO -> KSDS) |
| `AWS.M2.CARDDEMO.DALYTRAN.PS` | Seed / daily feed | External / daily feed | `POSTTRAN` (`CBTRN02C`), `CBTRN01C` |
| `AWS.M2.CARDDEMO.DALYTRAN.PS.INIT` | Seed data | External / seed | `TRANFILE` (REPRO -> `TRANSACT.VSAM.KSDS`) |
| `AWS.M2.CARDDEMO.DISCGRP.PS` | Seed data | External / seed | `DISCGRP` (REPRO -> KSDS), `DEFGDGD` (`STEP60`) |
| `AWS.M2.CARDDEMO.TCATBALF.PS` | Seed data | External / seed | `TCATBALF` (REPRO -> KSDS) |
| `AWS.M2.CARDDEMO.TRANTYPE.PS` | `TRANEXTR` (`STEP30` DEL, `STEP40` NEW) | `TRANEXTR` (`DSNTIAUL` from DB2) | `TRANTYPE` (REPRO -> KSDS), `DEFGDGD`, `TRANEXTR` (`STEP10`) |
| `AWS.M2.CARDDEMO.TRANCATG.PS` | `TRANEXTR` (`STEP30` DEL, `STEP50` NEW) | `TRANEXTR` (`DSNTIAUL` from DB2) | `TRANCATG` (REPRO -> KSDS), `DEFGDGD`, `TRANEXTR` (`STEP20`) |
| `AWS.M2.CARDDEMO.USRSEC.PS` | `DUSRSECJ` (`PREDEL`, `STEP01`) | `DUSRSECJ` (`IEBGENER` instream) | `DUSRSECJ` (`STEP03` REPRO -> KSDS) |
| `AWS.M2.CARDDEMO.ESDSRRDS.PS` | `ESDSRRDS` (`PREDEL`, `STEP01`) | `ESDSRRDS` (`IEBGENER` instream) | `ESDSRRDS` (`STEP03`, `STEP05` REPRO) |
| `AWS.M2.CARDDEMO.DATEPARM` | Control file | Manual / `CORPT00C` inline override | `TRANREPT` / `PROC=TRANREPT` (`CBTRN03C`) |
| `AWS.M2.CARDDEMO.ACCTDATA.{PSCOMP,ARRYPS,VBPS}` | `READACCT` (`PREDEL`, `STEP05`) | `READACCT` (`CBACT01C`) | — (fixed/array/variable-length extracts) |
| `AWS.M2.CARDDEMO.TCATBALF.REPT` | `PRTCATBL` (`DELDEF`, `STEP10R`) | `PRTCATBL` (`SORT`) | — (category balance report) |
| `AWS.M2.CARDDEMO.TRXFL.SEQ` | `CREASTMT` (`DELDEF01`, `STEP010`) | `CREASTMT` (`SORT` from `TRANSACT.KSDS`) | `CREASTMT` (`STEP020` REPRO -> `TRXFL.VSAM.KSDS`) |
| `AWS.M2.CARDDEMO.STATEMNT.PS` | `CREASTMT` (`STEP030` DEL, `STEP040` NEW) | `CREASTMT` (`CBSTM03A`) | `TXT2PDF1` (`IKJEFT1B` `%TXT2PDF`) |
| `AWS.M2.CARDDEMO.STATEMNT.HTML` | `CREASTMT` (`STEP030` DEL, `STEP040` NEW) | `CREASTMT` (`CBSTM03A`) | — (HTML statements) |
| `AWS.M2.CARDDEMO.STATEMNT.PS.PDF` | `TXT2PDF1` | `TXT2PDF1` (`%TXT2PDF`) | — (PDF statements) |
| `AWS.M2.CARDDEMO.{CUSTDATA,ACCTDATA,CARDXREF,TRANSACT}.IMPORT`, `IMPORT.ERRORS` | `CBIMPORT` (`STEP01`) | `CBIMPORT` (`CBIMPORT`) | — (normalized import extracts) |
| `AWS.M2.CARDDEMO.IMSDATA.DBPAUTP0` | `DBPAUTP0` (`STEPDEL`, `UNLOAD`) | `DBPAUTP0` (`DFSURGU0`) | IMS unload backup (`app/.../data/EBCDIC/`) |
| `AWS.M2.CARDDEMO.PAUTDB.{ROOT,CHILD}.FILEO` | `UNLDPADB` (`STEP0`, `STEP01`) | `UNLDPADB` (`PAUDBUNL`) | `LOADPADB` (`PAUDBLOD`) |
| `AWS.M2.CARDDEMO.PAUTDB.{ROOT,CHILD}.GSAM` | Pre-allocated (`OLD,KEEP,KEEP`) | `UNLDGSAM` (`DBUNLDGS` via GSAM PCBs) | — (GSAM unload files) |
| `AWS.M2.CARDEMO.FTP.TEST`, `.BKUP`, `.BKUP.INTRDR` | Utility test files | `INTRDRJ1`, `INTRDRJ2` (`REPRO`) | `FTPJCL` (`PUT`), `INTRDRJ1`, `INTRDRJ2` |

### 2.4 DB2 Tables, IMS Databases, and WebSphere MQ Queues

| Store Type | Resource Name | Created / Defined By | Written / Updated By | Read By |
| --- | --- | --- | --- | --- |
| **DB2 Table** | `CARDDEMO.AUTHFRDS` (PK: `CARD_NUM, AUTH_TS`) | `AUTHFRDS.ddl` / `XAUTHFRD.ddl` | `COPAUS2C` (`INSERT`, `UPDATE`) | — |
| **DB2 Table** | `CARDDEMO.TRANSACTION_TYPE` (PK: `TR_TYPE`) | `CREADB21.jcl` (`DB2CREAT.ctl`, `DB2LTTYP.ctl`) | `MNTTRDB2` (`COBTUPDT` `INSERT`/`UPDATE`/`DELETE`), `COTRTLIC` (`UPDATE`/`DELETE`), `COTRTUPC` (`INSERT`/`UPDATE`/`DELETE`) | `COTRTLIC`, `COTRTUPC`, `TRANEXTR` (`DSNTIAUL` -> `TRANTYPE.PS`) |
| **DB2 Table** | `CARDDEMO.TRANSACTION_TYPE_CATEGORY` (FK -> `TRANSACTION_TYPE`) | `CREADB21.jcl` (`DB2CREAT.ctl`, `DB2LTCAT.ctl`) | `CREADB21.jcl` (`DB2LTCAT.ctl`) | `TRANEXTR` (`DSNTIAUL` -> `TRANCATG.PS`) |
| **IMS HIDAM DB** | `DBPAUTP0` (`DDPAUTP0` -> `OEM.IMS.IMSP.PAUTHDB`, Index `DBPAUTX0` -> `OEM.IMS.IMSP.PAUTHDBX`); Segments: Root `PAUTSUM0`, Child `PAUTDTL1` | `DBPAUTP0.dbd`, `DBPAUTX0.dbd`; PSBs: `PSBPAUTB`, `PSBPAUTL`, `PAUTBUNL`, `DLIGSAMP` | `COPAUA0C` (`ISRT`/`REPL`), `COPAUS1C` (`REPL` `PAUTDTL1`), `CBPAUP0J` (`CBPAUP0C` `DLET`), `LOADPADB` (`PAUDBLOD` `ISRT`) | `COPAUA0C`, `COPAUS0C`, `COPAUS1C`, `CBPAUP0C`, `DBPAUTP0` (`DFSURGU0`), `UNLDPADB` (`PAUDBUNL`), `UNLDGSAM` (`DBUNLDGS`) |
| **IMS GSAM DBs** | `PASFLDBD` (`PASFILOP`), `PADFLDBD` (`PADFILOP`) | `PASFLDBD.DBD`, `PADFLDBD.DBD`, `DLIGSAMP.PSB` | `UNLDGSAM` (`DBUNLDGS` `ISRT`) | — |
| **WebSphere MQ** | Auth Request / Reply queues (configured via CICS/MQ init) | MQ queue manager config | `COPAUA0C` (`MQPUT1` reply) | `COPAUA0C` (`MQGET` request) |
| **WebSphere MQ** | Account & Date Request / Reply queues | MQ queue manager config | `COACCT01`, `CODATE01` (`MQPUT`) | `COACCT01`, `CODATE01` (`MQGET`) |

### 2.5 Notable Discrepancies & Modernization Findings

- **`CBIMPORT.jcl` missing `CARDOUT` DD**: `CBIMPORT.cbl` declares `SELECT CARD-OUTPUT ASSIGN TO CARDOUT` and opens it for output, but `app/jcl/CBIMPORT.jcl` only allocates `CUSTOUT`, `ACCTOUT`, `XREFOUT`, `TRNXOUT`, and `ERROUT`.
- **Orphaned CICS CSD entry**: `CARDDEMO.CSD` defines `TRANSACTION(CDV1)` -> `PROGRAM(COCRDSEC)`, which has no COBOL source in `app/cbl/`.
- **Unreferenced batch program**: `CBTRN01C.cbl` (daily transaction verification reading `DALYTRAN`, `CUSTFILE`, `XREFFILE`, `CARDFILE`, `ACCTFILE`, `TRANFILE`) has no corresponding JCL job in `app/jcl/`.
- **Legacy CSD job**: `app/jcl/CBADMCDJ.jcl` (`DFHCSDUP`) defines older prototype mapset/program names (`COACT00C`, `COACTDEC`, `COTSTP1S`..`4S`) that do not match the current `CARDDEMO.CSD`.
- **Script & Scheduler gaps**:
  - `scripts/run_full_batch.sh` skips `TRANCATG.jcl` (jumps from Job 9 `TRANTYPE.jcl` to Job 11 `DUSRSECJ.jcl`).
  - `CardDemo.controlm` `MONTHLY-InterestCalculation` runs `INTCALC` -> `COMBTRAN` without running `TRANBKP` (to refresh `TRANSACT.BKUP(0)`) or `TRANIDX` (to rebuild `TRANSACT.VSAM.AIX`), unlike `scripts/run_interest_calc.sh`.
  - `CardDemo.ca7` Stream 2 (`CLOSEFIL1`/`CLOSEFIL2`) triggers `CLOSEFIL` again after `TRANCATG`/`TCATBALF` without an intervening `OPENFIL`.

---

## 3. End-to-End Batch Pipeline Flow

### 3.1 Orchestration Comparison (`CardDemo.ca7`, `CardDemo.controlm`, `scripts/run_*.sh`)

| Pipeline / Cycle | CA-7 (`CardDemo.ca7`) | Control-M (`CardDemo.controlm`) | Shell Scripts (`scripts/run_*.sh`) |
| --- | --- | --- | --- |
| **Daily Posting & Auth Purge** | Stream 1 (`SCHID=030`): `CLOSEFIL` -> `CBPAUP0J` -> `POSTTRAN` -> `WAITSTEP` -> `OPENFIL` | — *(not in Control-M export)* | `run_posting.sh`: `CLOSEFIL` -> `ACCTFILE` -> `TCATBALF` -> `TRANBKP` -> `POSTTRAN` -> `TRANIDX` -> `OPENFIL` |
| **Daily Transaction Backup** | — | `DAILY-TransactionBackup` (`DAYS=ALL`, `TIMETO=23:00`): `CLOSEFIL` -> `TRANBKP` -> `WAITSTEP` -> `OPENFIL` | Embedded inside `run_full_batch.sh` & `run_interest_calc.sh` |
| **Weekly DB2 Tran Type & Disclosure Refresh** | Stream 2 (`SCHID=030/031/032`): `CLOSEFIL` -> `TRANTYPE` -> `WAITSTEP` -> parallel (`CLOSEFIL1`->`TRANCATG`->`WAITSTEP`, `CLOSEFIL2`->`TCATBALF`->`WAITSTEP`) -> `CLOSEFIL` -> `READACCT` -> `READCARD` -> `READCUST` -> `READXREF` -> `WAITSTEP` -> `OPENFIL` | `WEEKLY-TransactionTypesDBRefresh` (`DAYS=SA`): `MNTTRDB2` -> parallel SMART folders: (1) `CLOSEFIL` -> `DISCGRP` -> `WAITSTEP` -> `OPENFIL`; (2) `TRANEXTR` | Data refresh block in `run_full_batch.sh` (`ACCTFILE`, `CARDFILE`, `XREFFILE`, `CUSTFILE`, `TRANBKP`, `DISCGRP`, `TCATBALF`, `TRANTYPE`, `DUSRSECJ`) |
| **Monthly Interest Calculation** | — | `MONTHLY-InterestCalculation`: `CLOSEFIL` -> `INTCALC` -> `COMBTRAN` -> `WAITSTEP` -> `OPENFIL` | `run_interest_calc.sh`: `CLOSEFIL` -> `INTCALC` -> `TRANBKP` -> `COMBTRAN` -> `TRANIDX` -> `OPENFIL` |
| **Statement Generation & Reports** | Stream 3 (`SCHID=030` -> `031`): `CLOSEFIL` -> `CREASTMT` -> `TXT2PDF1` -> `WAITSTEP` -> `OPENFIL` -> `CLOSEFIL` -> `PRTCATBL` -> `WAITSTEP` -> `OPENFIL` | — | — |
| **Full End-to-End Batch** | Composed across Streams 1-3 | Composed across Daily/Weekly/Monthly folders | `run_full_batch.sh`: `CLOSEFIL` -> 9 refresh jobs -> `POSTTRAN` -> `INTCALC` -> `TRANBKP` -> `COMBTRAN` -> `TRANIDX` -> `OPENFIL` |
| **On-Demand Transaction Report** | Triggered online by `CORPT00C` (`TDQUEUE JOBS`) -> `TRNRPT00` (`PROC=TRANREPT`) | — | Standalone `app/jcl/TRANREPT.jcl` |

### 3.2 End-to-End Batch Pipeline Diagram (Mermaid)

```mermaid
flowchart TD
    %% CICS File Control Pattern
    subgraph DailyCycle["1. Daily Cycle (CA-7 Stream 1 / Control-M Daily / run_posting.sh)"]
        D_CLOSE["CLOSEFIL<br/>(SDSF CEMT CLO)"]
        D_PURGE["CBPAUP0J<br/>(CBPAUP0C: IMS Auth Purge)"]
        D_POST["POSTTRAN<br/>(CBTRN02C: Post Daily Txns)"]
        D_BKP["TRANBKP<br/>(REPROC + DEL/DEF KSDS)"]
        D_IDX["TRANIDX<br/>(Rebuild TRANSACT AIX)"]
        D_WAIT["WAITSTEP<br/>(COBSWAIT -> MVSWAIT)"]
        D_OPEN["OPENFIL<br/>(SDSF CEMT OPE)"]

        D_CLOSE --> D_PURGE --> D_POST --> D_WAIT --> D_OPEN
        D_CLOSE -.->|Control-M Daily| D_BKP -.-> D_WAIT
        D_POST -.->|run_posting.sh| D_IDX -.-> D_OPEN
    end

    %% Key Daily Datasets
    DALYTRAN[("DALYTRAN.PS")] --> D_POST
    D_POST --> DALYREJS[("DALYREJS(+1)")]
    D_POST <--> ACCTKSDS[("ACCTDATA.KSDS")]
    D_POST <--> TCATKSDS[("TCATBALF.KSDS")]
    D_POST --> TRANKSDS[("TRANSACT.KSDS")]
    TRANKSDS --> D_BKP --> TRANBKUP[("TRANSACT.BKUP(+1)")]

    %% Monthly Interest Cycle
    subgraph MonthlyCycle["2. Monthly Interest Cycle (Control-M Monthly / run_interest_calc.sh)"]
        M_CLOSE["CLOSEFIL"]
        M_INT["INTCALC<br/>(CBACT04C: Interest Calc)"]
        M_BKP["TRANBKP<br/>(run_interest_calc.sh)"]
        M_COMB["COMBTRAN<br/>(SORT Merge + REPRO)"]
        M_IDX["TRANIDX<br/>(run_interest_calc.sh)"]
        M_WAIT["WAITSTEP"]
        M_OPEN["OPENFIL"]

        M_CLOSE --> M_INT --> M_BKP --> M_COMB --> M_IDX --> M_WAIT --> M_OPEN
    end

    TCATKSDS --> M_INT
    ACCTKSDS <--> M_INT
    M_INT --> SYSTRAN[("SYSTRAN(+1)")]
    SYSTRAN --> M_COMB
    TRANBKUP --> M_COMB
    M_COMB --> TRANCOMB[("TRANSACT.COMBINED(+1)")] --> M_COMB
    M_COMB --> TRANKSDS

    %% Statement & Reporting Cycle
    subgraph StmtCycle["3. Statements & Category Report (CA-7 Stream 3 & Online CORPT00C)"]
        S_CLOSE1["CLOSEFIL (SCHID 030)"]
        S_STMT["CREASTMT<br/>(SORT + REPRO + CBSTM03A/B)"]
        S_PDF["TXT2PDF1<br/>(IKJEFT1B %TXT2PDF)"]
        S_OPEN1["WAITSTEP -> OPENFIL"]
        S_CLOSE2["CLOSEFIL (SCHID 031)"]
        S_PRTCAT["PRTCATBL<br/>(REPROC + SORT)"]
        S_OPEN2["WAITSTEP -> OPENFIL"]

        S_CLOSE1 --> S_STMT --> S_PDF --> S_OPEN1 --> S_CLOSE2 --> S_PRTCAT --> S_OPEN2
    end

    TRANKSDS --> S_STMT
    ACCTKSDS --> S_STMT
    S_STMT --> STMTPS[("STATEMNT.PS & .HTML")] --> S_PDF --> STMTPDF[("STATEMNT.PS.PDF")]
    TCATKSDS --> S_PRTCAT --> TCATREPT[("TCATBALF.REPT")]

    %% Online-to-Batch Transaction Report
    CORPT00C["CORPT00C (CICS CR00)"] ==>|TDQUEUE JOBS| TRANREPT["TRNRPT00 / TRANREPT.jcl<br/>(REPROC -> SORT -> CBTRN03C)"]
    TRANKSDS --> TRANREPT --> TRANREPT_GDG[("TRANREPT(+1)")]

    %% Weekly Reference & DB2 Sync
    subgraph WeeklyCycle["4. Weekly Reference & DB2 Sync (Control-M Weekly / CA-7 Stream 2)"]
        W_MNT["MNTTRDB2<br/>(COBTUPDT -> DB2)"]
        W_EXTR["TRANEXTR<br/>(DSNTIAUL DB2 Unload)"]
        W_DISC["CLOSEFIL -> DISCGRP -> WAITSTEP -> OPENFIL"]
        W_LOAD["TRANTYPE / TRANCATG / TCATBALF<br/>(IDCAMS REPRO -> VSAM)"]
        W_READ["READACCT -> READCARD -> READCUST -> READXREF"]

        W_MNT --> W_EXTR --> W_LOAD --> W_READ
        W_MNT --> W_DISC
    end

    W_EXTR --> TTPS[("TRANTYPE.PS & TRANCATG.PS")] --> W_LOAD
```

### 3.3 Standalone & Utility Batch Flows

- **Initial Environment Provisioning**: `DEFGDGB` + `DEFGDGD` + `DALYREJS` + `REPTFILE` (GDGs) -> `ACCTFILE`, `CARDFILE`, `XREFFILE`, `CUSTFILE`, `TRANFILE`, `DISCGRP`, `TCATBALF`, `TRANTYPE`, `TRANCATG`, `DUSRSECJ` (VSAM KSDS/AIX loads) -> `CREADB21` (DB2 schema & seed data).
- **Data Migration (Export / Import)**: `CBEXPORT` (reads 5 VSAM KSDS files -> writes `AWS.M2.CARDDEMO.EXPORT.DATA`) -> `CBIMPORT` (reads `EXPORT.DATA` -> splits into normalized `*.IMPORT` sequential files + `IMPORT.ERRORS`).
- **IMS Authorization DB Maintenance**: `UNLDPADB` (`PAUDBUNL` -> `ROOT.FILEO`/`CHILD.FILEO`) <-> `LOADPADB` (`PAUDBLOD`), `UNLDGSAM` (`DBUNLDGS` -> `*.GSAM`), and `DBPAUTP0` (IBM `DFSURGU0` HD Unload -> `IMSDATA.DBPAUTP0`).
- **JES Internal Reader & FTP Samples**: `INTRDRJ1` (`REPRO` + `IEBGENER` -> `INTRDR` submits `INTRDRJ2`), `FTPJCL` (`PUT AWS.M2.CARDEMO.FTP.TEST`), `ESDSRRDS` (ESDS/RRDS demo).
