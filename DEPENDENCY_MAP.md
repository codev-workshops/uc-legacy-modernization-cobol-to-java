# DEPENDENCY_MAP.md — CardDemo Call Graph & Data Lineage

## 1. Program call graph

### 1.1 Static CALLs (COBOL `CALL 'pgm'`)

```
CBSTM03A ──CALL──▶ CBSTM03B          (×13 — file I/O subroutine)
CBSTM03A ──CALL──▶ CEE3ABD           (LE abend)
CORPT00C ──CALL──▶ CSUTLDTC          (×2 — LE date utility)
COTRN02C ──CALL──▶ CSUTLDTC          (×2)
CBACT01C ──CALL──▶ COBDATFT          (assembler date formatter)
COBSWAIT ──CALL──▶ MVSWAIT           (assembler STIMER wait)
DBUNLDGS ──CALL──▶ CBLTDLI           (×4 — DL/I calls)
PAUDBLOD ──CALL──▶ CBLTDLI           (×3)
PAUDBUNL ──CALL──▶ CBLTDLI           (×3)
COPAUA0C ──CALL──▶ MQOPEN/MQGET/MQPUT1/MQCLOSE
COACCT01 ──CALL──▶ MQOPEN/MQGET/MQPUT/MQCLOSE
CODATE01 ──CALL──▶ MQOPEN/MQGET/MQPUT/MQCLOSE
COTRTLIC ──CALL──▶ MENU              (dynamic — resolves via variable)
All CBATCH pgms ──CALL──▶ CEE3ABD    (LE abend on fatal error)
```

Shared leaf utilities (highest fan-in): **CSUTLDTC**, **CBSTM03B**,
**COBDATFT**, **MVSWAIT**, **CBLTDLI**, plus LE `CEE3ABD`.

### 1.2 CICS navigation graph (`EXEC CICS XCTL` — screen flow)

All CICS programs share `CARDDEMO-COMMAREA` (COCOM01Y) which carries
`CDEMO-TO-PROGRAM` — the dynamic return/next target — so most XCTLs are
data-driven via the menu tables COMEN02Y / COADM02Y.

```
                 ┌──────────┐
   CICS entry ──▶│ COSGN00C │  (signon; reads USRSEC)
                 └────┬─────┘
          user 'U'    │    admin 'A'
        ┌─────────────┴─────────────┐
        ▼                           ▼
  ┌───────────┐               ┌───────────┐
  │ COMEN01C  │               │ COADM01C  │
  │ main menu │               │ admin menu│
  └─────┬─────┘               └─────┬─────┘
        │ XCTL per COMEN02Y         │ XCTL per COADM02Y
        ▼                           ▼
 COACTVWC  Acct view           COUSR00C  User list
 COACTUPC  Acct update         COUSR01C  User add
 COCRDLIC  Card list ──XCTL──▶ COUSR02C  User update
 COCRDSLC  Card view           COUSR03C  User delete
 COCRDUPC  Card update         COTRTLIC  Tran-type list (Db2)
 COTRN00C  Tran list           COTRTUPC  Tran-type maint (Db2)
 COTRN01C  Tran view
 COTRN02C  Tran add (CALL CSUTLDTC)
 CORPT00C  Tran reports (CALL CSUTLDTC; submits job via TDQ JOBS→INTRDR)
 COBIL00C  Bill pay
 COPAUS0C  Pending-auth view ──▶ COPAUS1C detail ──▶ COPAUS2C mark fraud

COCRDLIC also XCTLs to COCRDSLC (view) / COCRDUPC (update) for the
selected card row; every screen XCTLs back to its menu via
CDEMO-TO-PROGRAM.
```

### 1.3 Online → batch bridge

```
CORPT00C ──WRITEQ TDQ 'JOBS'──▶ CICS extra-partition TDQ ──▶ INTRDR
                                submits JCL "TRNRPT00" (EXEC PROC=TRANREPT)
                                    └─▶ app/proc/TRANREPT.prc
                                         REPROC → SORT → CBTRN03C
```

---

## 2. Dataset lineage

### 2.1 VSAM master files (CICS file-id → DSN)

| CICS file | DSN | Org | Written by | Read by |
|---|---|---|---|---|
| ACCTDAT | `AWS.M2.CARDDEMO.ACCTDATA.VSAM.KSDS` | KSDS | ACCTFILE.jcl (REPRO); CBTRN02C (upd bal); COACTUPC, COBIL00C, COTRN02C (rewrite); CBEXPORT (read) | COACTVWC, COACTUPC, COBIL00C, COTRN02C, CBACT01C/04C, CBTRN01C/02C, CBSTM03B, COPAUA0C/S0C, COACCT01 |
| CARDDAT | `...CARDDATA.VSAM.KSDS` (+AIX/PATH) | KSDS | CARDFILE.jcl; COCRDUPC (rewrite); CBEXPORT (read) | COCRDLIC, COCRDSLC, COCRDUPC, COACTVWC, CBACT02C, CBTRN01C, COPAUA0C/S0C |
| CUSTDAT | `...CUSTDATA.VSAM.KSDS` | KSDS | CUSTFILE.jcl; COACTUPC (rewrite); CBEXPORT (read) | COACTVWC, COACTUPC, CBCUS01C, CBTRN01C, CBSTM03B, COPAUA0C/S0C |
| CCXREF | `...CARDXREF.VSAM.KSDS` (+AIX CXACAIX) | KSDS | XREFFILE.jcl; CBEXPORT (read) | COACTVWC, COBIL00C, COTRN02C, CBACT03C/04C, CBTRN01C/02C, CBTRN03C (CARDXREF), CBSTM03B, COPAUS0C |
| TRANSACT | `...TRANSACT.VSAM.KSDS` (+AIX) | KSDS | TRANFILE.jcl; CBTRN02C; COMBTRAN (REPRO); online: COTRN02C, COBIL00C write | COTRN00C/01C, CORPT00C, CBTRN03C, CREASTMT SORT, TRANBKP, CBEXPORT, COPAUA0C/S0C/S1C/S2C, COTRTLIC/UPC, COACCT01/CODATE01 |
| USRSEC | `...USRSEC.VSAM.KSDS` | KSDS | DUSRSECJ.jcl; COUSR00C/01C/02C/03C (admin CRUD) | COSGN00C, COMEN01C, COADM01C, COUSR00-03C |
| TCATBALF | `...TCATBALF.VSAM.KSDS` | KSDS | TCATBALF.jcl; CBTRN02C (update) | CBACT04C, CBTRN02C |
| DISCGRP | `...DISCGRP.VSAM.KSDS` | KSDS | DISCGRP.jcl | CBACT04C |
| TRANTYPE | `...TRANTYPE.VSAM.KSDS` | KSDS | TRANTYPE.jcl | CBTRN03C, COTRTLIC, COTRTUPC |
| TRANCATG | `...TRANCATG.VSAM.KSDS` | KSDS | TRANCATG.jcl | CBTRN03C |
| TRXFL | `...TRXFL.VSAM.KSDS` | KSDS | CREASTMT STEP020 (REPRO of sorted TRANSACT) | CBSTM03B (statement reads) |

### 2.2 Sequential / GDG datasets

| Dataset | Producer | Consumer | Notes |
|---|---|---|---|
| `*.DALYTRAN.PS` | upstream feed | CBTRN01C, CBTRN02C | daily transaction input (RECLN 350, CVTRA06Y) |
| `*.DALYREJS(+n)` | CBTRN02C | manual review | rejected daily records; GDG base defined by DALYREJS.jcl |
| `*.SYSTRAN(+n)` | CBACT04C | COMBTRAN SORT | system-generated interest transactions |
| `*.TRANSACT.BKUP(+n)` | TRANBKP (REPRO), TRANREPT STEP05R | COMBTRAN SORT | backup of TRANSACT before merge/report |
| `*.TRANSACT.COMBINED(+n)` | COMBTRAN SORT | COMBTRAN STEP10 REPRO → TRANSACT.KSDS | BKUP + SYSTRAN merged |
| `*.TRANSACT.DALY(+n)` | TRANREPT SORT | CBTRN03C (TRANFILE DD) | sorted subset for report |
| `*.TRANREPT(+n)` | CBTRN03C | distribution | daily transaction report GDG |
| `*.TRXFL.SEQ` / `*.TRXFL.VSAM.KSDS` | CREASTMT SORT/REPRO | CBSTM03B | card-sorted transactions |
| `*.STATEMNT.PS` + `*.STATEMNT.HTML` | CBSTM03A | TXT2PDF1 (HTML→PDF) | customer statements |
| `*.EXPORT.DATA` | CBEXPORT | CBIMPORT | 500-byte multi-type export (CVEXPORT) |
| `*.CUSTDATA/ACCTDATA/CARDXREF/TRANSACT.IMPORT` + `*.IMPORT.ERRORS` | CBIMPORT | downstream reload | split normalized records |
| `*.ACCTDATA.PSCOMP / .ARRYPS / .VBPS` | CBACT01C | — | demo of COMP/array/VB outputs |
| `*.DATEPARM` | ops | CBTRN03C | report date-range parms |
| `*.USRSEC.PS`, `*.ESDSRRDS.PS` | seed data | DUSRSECJ, ESDSRRDS | user security loads |
| `*.IMSDATA.DBPAUTP0` | DBPAUTP0 (DFSURGU0) | — | IMS DB unload |
| `*.PAUTDB.ROOT/CHILD.FILEO` | PAUDBUNL | PAUDBLOD | IMS unload→reload pair |
| `*.PAUTDB.ROOT/CHILD.GSAM` | DBUNLDGS | — | GSAM unload |
| `*.TRANTYPE.BKUP(+n)`, `*.TRANCATG.PS.BKUP(+n)`, `*.TRANTYPE.PS` | TRANEXTR (IEBGENER) | Db2 REFRESH path | weekly table extracts |
| `*.TRANTYPE/TRANCATG/TCATBALF/DISCGRP.PS` | seed ASCII→EBCDIC | corresponding *FILE.jcl REPRO | reference-data loads |

### 2.3 Non-VSAM stores

| Store | Access | Programs |
|---|---|---|
| IMS `DBPAUTP0` (PAUTB root=PASFL? summary + child detail; DBPAUTX0 index) | EXEC DLI / CBLTDLI (GU,GN,GHU,ISRT,DLET,REPL) | COPAUA0C, COPAUS0C, COPAUS1C, CBPAUP0C, DBUNLDGS, PAUDBLOD, PAUDBUNL |
| Db2 `CARDDEMO.AUTHFRDS` | EXEC SQL INSERT/UPDATE | COPAUS2C |
| Db2 `CARDDEMO.TRANSACTION_TYPE` | EXEC SQL SELECT/INSERT/UPDATE/DELETE | COTRTLIC, COTRTUPC, COBTUPDT |
| Db2 `SYSIBM.SYSDUMMY1` | priming query | via CSDB2RPY (COTRTLIC, COTRTUPC) |
| MQ queues (auth request/reply; acct/date services) | MQOPEN/GET/PUT/PUT1/CLOSE | COPAUA0C, COACCT01, CODATE01 |
| TDQ `JOBS` (extra-partition → INTRDR) | WRITEQ TD | CORPT00C |

---

## 3. End-to-end batch pipeline

### 3.1 Canonical nightly flow (from `scripts/run_full_batch.sh` + JCL)

```
                      ┌────────────────────────────────────────────┐
                      │  DATA REFRESH (optional full-rebuild leg)  │
                      └────────────────────────────────────────────┘
CLOSEFIL (SDSF: CEMT CLOSE TRANSACT,CCXREF,ACCTDAT,CXACAIX,USRSEC)
   │
   ├─▶ ACCTFILE ── IDCAMS delete/define/REPRO  ACCTDATA.PS → ACCTDATA.KSDS
   ├─▶ CARDFILE ── close→delete/define/REPRO + AIX/PATH→open  CARDDATA.PS → CARDDATA.KSDS
   ├─▶ XREFFILE ── delete/define/REPRO + AIX  CARDXREF.PS → CARDXREF.KSDS
   ├─▶ CUSTFILE ── close→delete/define/REPRO→open  CUSTDATA.PS → CUSTDATA.KSDS
   ├─▶ TRANFILE/TRANBKP ── DALYTRAN.PS.INIT → TRANSACT.KSDS (+AIX)
   ├─▶ DISCGRP / TCATBALF / TRANTYPE / TRANCATG ── PS→KSDS loads
   └─▶ DUSRSECJ ── USRSEC.PS → USRSEC.KSDS
   │
                      ┌────────────────────────────────────────────┐
                      │  CORE PROCESSING                           │
                      └────────────────────────────────────────────┘
   ▼
POSTTRAN ── CBTRN02C: DALYTRAN.PS ──validate via CCXREF/ACCTDAT──▶
            TRANSACT (append) · ACCTDATA + TCATBALF (balances) · DALYREJS(+1)
   ▼
INTCALC ── CBACT04C: TCATBALF + DISCGRP (rates) + XREF/ACCTFILE ──▶ SYSTRAN(+1)
   ▼
TRANBKP ── REPROC: TRANSACT.KSDS ──▶ TRANSACT.BKUP(+1)
   ▼
COMBTRAN ── SORT: TRANSACT.BKUP(0) + SYSTRAN(0) ──▶ TRANSACT.COMBINED(+1)
            ── IDCAMS REPRO ──▶ TRANSACT.KSDS
   ▼
TRANIDX ── IDCAMS define AIX + PATH on TRANSACT
   ▼
OPENFIL (SDSF: CEMT OPEN files) ──► online day resumes
   │
                      ┌────────────────────────────────────────────┐
                      │  VERIFY / REPORT / STATEMENTS              │
                      └────────────────────────────────────────────┘
   ▼
READACCT (CBACT01C) · READCARD (CBACT02C) · READCUST (CBCUS01C) ·
READXREF (CBACT03C)        — file-print verification reports
   ▼
CREASTMT ── SORT TRANSACT→TRXFL.SEQ → REPRO→TRXFL.VSAM →
            CBSTM03A (calls CBSTM03B) → STATEMNT.PS + STATEMNT.HTML
   ▼
TXT2PDF1 ── IKJEFT1B converts statement HTML → PDF
   │
TRANREPT (on-demand, submitted online by CORPT00C):
   REPROC TRANSACT→BKUP(+1) → SORT→DALY(+1) → CBTRN03C → TRANREPT(+1)
```

### 3.2 CA-7 production schedule (`CardDemo.ca7`)

```
CLOSEFIL → CBPAUP0J (purge expired IMS auths) → POSTTRAN → WAITSTEP →
OPENFIL → TRANTYPE → WAITSTEP → ┬ CLOSEFIL1 → TRANCATG
                                └ CLOSEFIL2 → TCATBALF →
TRANCATG → WAITSTEP → CLOSEFIL → READACCT → READCARD → READCUST →
READXREF → WAITSTEP → OPENFIL → CREASTMT → TXT2PDF1
```

### 3.3 Control-M (`CardDemo.controlm`)

- **DAILY-TransactionBackup**: CLOSEFIL → TRANBKP → WAITSTEP → OPENFIL
- **WEEKLY-TransactionTypesDBRefresh**: MNTTRDB2 (COBTUPDT) → TRANEXTR
- **WEEKLY-DisclosureGroupsRefresh**: CLOSEFIL → DISCGRP → WAITSTEP → OPENFIL

### 3.4 Migration-critical couplings

1. **GDG semantics** — SYSTRAN/DALYREJS/TRANREPT/BKUP/COMBINED generations
   are the inter-job handoff; the Java target must model "generation"
   (e.g., dated object keys or run-id partition).
2. **File-open/close windows** — CLOSEFIL/OPENFIL bracket VSAM mutation;
   a DB-backed target removes this CICS file contention entirely.
3. **Single-writer chain** — TRANSACT is written by TRANFILE load →
   CBTRN02C append → COMBTRAN REPRO rewrite; also appended online by
   COTRN02C/COBIL00C. Consolidating writes is the key integrity seam.
4. **XREF as linchpin** — every online lookup and batch join routes
   through CARDXREF/CXACAIX; it should become a proper foreign-key
   relationship in the relational model.
5. **CORPT00C→INTRDR** — the only online→batch coupling; replace with a
   direct async report API/job.
