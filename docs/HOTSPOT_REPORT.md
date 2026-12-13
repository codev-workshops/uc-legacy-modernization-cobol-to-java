# CardDemo COBOL Modernization Hotspot Report

**Repository:** `codev-workshops/uc-legacy-modernization-cobol-to-java` (`main`)  
**Scope:** All **44 COBOL programs** across `app/cbl/` (31) and sub-application `cbl/` directories (`app-authorization-ims-db2-mq`: 8, `app-transaction-type-db2`: 3, `app-vsam-mq`: 2).

## 1. Executive Summary

Static analysis of all **44 COBOL programs** (30,175 total lines / **22,904 non-comment, non-blank SLOC**, **73 unique copybooks**, **290 I/O operations**, and **2,534 decision branches**) shows that complexity and modernization risk are heavily concentrated in a small set of CICS online monoliths and multi-datastore integration programs:

- **Dominant Hotspot (`COACTUPC`, Composite 75.1/100):** At **3,368 SLOC** (14.7% of the entire codebase), **18 unique copybooks** (56 total `COPY` directives including 39 `COPY CSSETATY REPLACING` macro expansions), and **389 decision branches**, `COACTUPC` is more than 2x larger than the second-largest program and mutates both `VSAM:ACCTDATA` and `VSAM:CUSTDATA`.
- **DB2 CRUD Complexity (`COTRTLIC` 54.9, `COTRTUPC` 47.0):** The two DB2 Transaction Type CICS screens rank #2 and #6 overall due to heavy branching (178 and 177 branches) and cursor/DML SQL (`COTRTLIC` has 10 executable SQL ops), but have **minimal datastore coupling** (only 2 peer programs), making them strong early-wave candidates.
- **Multi-Middleware Coupling (`COPAUS0C` 53.9, `COPAUA0C` 49.2):** The Authorization subsystem bridges **IMS DB** (`PAUTSUM0`/`PAUTDTL1`), **WebSphere MQ**, **CICS VSAM** (`ACCTDATA`, `CUSTDATA`, `CARDXREF`), and **DB2** (`AUTHFRDS`), producing the highest cross-program data coupling in the portfolio (21–22 dataset peers).
- **Hidden Batch Risk (`CBSTM03A`, `CBACT04C`, `CBTRN02C`):** `CBSTM03A` accounts for **95 of 154** COBOL file I/O statements (hardcoded line-by-line text/HTML writes) and is the **only program using `ALTER` (4 statements)** alongside mainframe control-block addressing; `CBACT04C` and `CBTRN02C` carry core financial posting and interest logic across 17 shared-dataset peers.

| Module | Programs | Total Lines | SLOC | % SLOC | I/O Ops | Branches |
| :--- | ---: | ---: | ---: | ---: | ---: | ---: |
| `core` | 31 | 20,650 | 15,833 | 69.1% | 201 | 1,827 |
| `app-authorization-ims-db2-mq` | 8 | 4,344 | 3,147 | 13.7% | 52 | 281 |
| `app-transaction-type-db2` | 3 | 4,037 | 3,015 | 13.2% | 18 | 371 |
| `app-vsam-mq` | 2 | 1,144 | 909 | 4.0% | 19 | 55 |
| **Total** | **44** | **30,175** | **22,904** | **100.0%** | **290** | **2,534** |

## 2. Measurement Methodology & Composite Hotspot Formula

All metrics were computed deterministically by parsing fixed-format COBOL (columns 7–72, ignoring sequence numbers in columns 1–6 and 73–80):

- **Lines of Code:** `Total Lines` = raw file line count; `SLOC` = non-blank lines excluding column-7 `*`/`/` comments and `*>` inline full-line comments.
- **Copybooks:** Unique `COPY <name>` and `EXEC SQL INCLUDE <name>` references (with total directives noted where programs use `COPY ... REPLACING` or repeated MQ copybooks). System/middleware headers (`DFHAID`, `DFHBMSCA`, `SQLCA`, `CMQ*`) are excluded when computing domain-copybook peer coupling.
- **I/O Operations:** Sum of (a) `PROCEDURE DIVISION` COBOL file verbs (`READ`, `WRITE`, `REWRITE`, `DELETE` outside `EXEC` blocks and string literals), (b) `EXEC CICS` file/TS/TD ops (`READ`, `WRITE`, `REWRITE`, `DELETE`, `STARTBR`, `READNEXT`, `READPREV`, `ENDBR`, `WRITEQ TD`), (c) WebSphere MQ calls (`MQOPEN`, `MQGET`, `MQPUT`, `MQPUT1`, `MQCLOSE`), (d) executable `EXEC SQL` ops (`SELECT`, `INSERT`, `UPDATE`, `DELETE`, `OPEN`, `FETCH`, `CLOSE` — excluding `INCLUDE` and `DECLARE`), and (e) DL/I calls (`EXEC DLI` + `CALL 'CBLTDLI'`).
- **Business Logic Density:** `PROCEDURE DIVISION` `IF`/`EVALUATE` stack tracker honoring `END-IF`, `END-EVALUATE`, and sentence-terminating periods `.`. `Max Depth` = deepest simultaneous `IF`/`EVALUATE` nesting; `Avg Depth` = mean entry depth across all `IF`/`EVALUATE` blocks; `Branches` = `IF + ELSE + WHEN`.
- **Inter-Program Dependencies:** Control-flow `Fan-In` and `Fan-Out` resolve literal `CALL`, `EXEC CICS XCTL`, and `EXEC CICS LINK` targets **plus** variable-based CICS `XCTL`/`LINK` (`CDEMO-TO-PROGRAM`, `CCARD-NEXT-PROG`, `WS-PGM-AUTH-FRAUD`, `LIT-*`) and menu routing tables (`COMEN02Y.cpy`, `COADM02Y.cpy`). `Dataset Peers` counts distinct programs sharing a canonical logical datastore (unifying CICS `FILE`/`DATASET` names with batch `DD` names, e.g., `ACCTDAT` = `ACCTFILE` = `VSAM:ACCTDATA`). `Copybook Peers` counts distinct programs sharing at least one domain copybook.

### Composite Hotspot Score (0–100)

Each dimension is normalized to `0–100` against the portfolio maximum (using `log1p` scaling on I/O so `CBSTM03A`'s 95 repetitive line-writes do not compress multi-store I/O programs) and combined via modernization-risk weights:

```text
Composite = 0.20 * S_SLOC + 0.15 * S_Copybooks + 0.20 * S_IO + 0.25 * S_Logic + 0.20 * S_Deps

S_SLOC      = 100 * (SLOC / 3368)
S_Copybooks = 100 * (UniqueCopybooks / 18)
S_IO        = 100 * (ln(1 + TotalIO) / ln(1 + 95))
S_Logic     = 100 * (0.50 * Branches/389 + 0.30 * MaxDepth/4 + 0.20 * AvgDepth/1.80)
S_Deps      = 100 * (0.45 * (FanIn + FanOut)/24 + 0.35 * DatasetPeers/22 + 0.20 * CopybookPeers/38)
```

## 3. Composite Hotspot Ranking (Top 15)

| Rank | Program | Composite | Size | Copybooks | I/O | Logic | Deps | Wave | Function |
| ---: | :--- | ---: | ---: | ---: | ---: | ---: | ---: | :--- | :--- |
| 1 | **`COACTUPC`** | **75.1** | 100.0 | 100.0 | 45.6 | 86.9 | 46.0 | Wave 3 | Account & Customer Update (CICS CAUP) |
| 2 | **`COTRTLIC`** | **54.9** | 47.4 | 83.3 | 52.5 | 72.2 | 22.0 | Wave 1 | DB2 Transaction Type List/Update/Delete (CICS CTLI) |
| 3 | **`COPAUS0C`** | **53.9** | 23.5 | 77.8 | 50.4 | 59.6 | 62.8 | Wave 4 | Pending Authorization Summary (CICS CPVS) |
| 4 | **`COPAUA0C`** | **49.2** | 22.9 | 77.8 | 62.1 | 44.0 | 47.6 | Wave 4 | Real-Time Card Authorization Decision Engine (CICS/MQ CP00) |
| 5 | **`COCRDLIC`** | **47.1** | 32.5 | 61.1 | 48.1 | 63.5 | 29.7 | Wave 2 | Credit Card List (CICS CCLI) |
| 6 | **`COTRTUPC`** | **47.0** | 36.8 | 88.9 | 35.3 | 61.3 | 19.9 | Wave 1 | DB2 Transaction Type Add/Edit (CICS CTTU) |
| 7 | **`COCRDUPC`** | **44.2** | 35.5 | 72.2 | 30.4 | 57.6 | 28.9 | Wave 2 | Credit Card Update (CICS CCUP) |
| 8 | **`COTRN02C`** | **44.2** | 18.2 | 55.6 | 42.6 | 56.5 | 47.7 | Wave 3 | Transaction Add (CICS CT02) |
| 9 | **`COBIL00C`** | **43.1** | 12.5 | 55.6 | 45.6 | 53.5 | 49.0 | Wave 3 | Bill Payment (CICS CB00) |
| 10 | **`COACTVWC`** | **41.2** | 20.9 | 83.3 | 30.4 | 36.6 | 46.6 | Wave 2 | Account View (CICS CAVW) |
| 11 | **`COTRN00C`** | **39.6** | 15.7 | 44.4 | 35.3 | 59.6 | 39.0 | Wave 2 | Transaction List (CICS CT00) |
| 12 | **`CBSTM03A`** | **38.0** | 23.3 | 22.2 | 100.0 | 32.2 | 9.8 | Wave 3 | Account Statement Generator - Text & HTML (Batch CREASTMT) |
| 13 | **`CBACT04C`** | **37.4** | 16.4 | 27.8 | 45.6 | 54.2 | 36.5 | Wave 3 | Interest Calculation (Batch INTCALC) |
| 14 | **`COPAUS1C`** | **37.1** | 13.7 | 55.6 | 45.6 | 44.5 | 28.9 | Wave 4 | Pending Authorization Details (CICS CPVD) |
| 15 | **`COUSR00C`** | **37.0** | 15.8 | 44.4 | 35.3 | 59.5 | 26.3 | Wave 1 | User List (CICS CU00) |

## 4. Top 10 Program Rankings by Metric Dimension

### 4.1 Top 10 by Lines of Code (Total & Non-Comment/Non-Blank SLOC)

| Rank | Program | Module | Type | Total Lines | SLOC | Comment/Blank | % of Portfolio SLOC |
| ---: | :--- | :--- | :--- | ---: | ---: | ---: | ---: |
| 1 | `COACTUPC` | `core` | CICS Online | 4,236 | **3,368** | 868 | 14.7% |
| 2 | `COTRTLIC` | `app-transaction-type-db2` | CICS Online | 2,098 | **1,597** | 501 | 7.0% |
| 3 | `COTRTUPC` | `app-transaction-type-db2` | CICS Online | 1,702 | **1,241** | 461 | 5.4% |
| 4 | `COCRDUPC` | `core` | CICS Online | 1,560 | **1,194** | 366 | 5.2% |
| 5 | `COCRDLIC` | `core` | CICS Online | 1,459 | **1,093** | 366 | 4.8% |
| 6 | `COPAUS0C` | `app-authorization-ims-db2-mq` | CICS Online | 1,032 | **792** | 240 | 3.5% |
| 7 | `CBSTM03A` | `core` | Batch | 924 | **784** | 140 | 3.4% |
| 8 | `COPAUA0C` | `app-authorization-ims-db2-mq` | CICS Online | 1,026 | **771** | 255 | 3.4% |
| 9 | `COACTVWC` | `core` | CICS Online | 941 | **703** | 238 | 3.1% |
| 10 | `COCRDSLC` | `core` | CICS Online | 887 | **642** | 245 | 2.8% |

**Key observation:** The top 10 programs account for **12,185 SLOC (53.2% of the entire 44-program codebase)**. Nine of the top 10 are CICS online programs; `CBSTM03A` (784 SLOC) is the only batch program in the top 10.

### 4.2 Top 10 by Copybooks Referenced (`COPY` / `EXEC SQL INCLUDE`)

| Rank | Program | Unique | Total Directives | Domain Copybooks | Copybooks Referenced |
| ---: | :--- | ---: | ---: | ---: | :--- |
| 1 | `COACTUPC` | **18** | 56 | 16 | `COACTUP`, `COCOM01Y`, `COTTL01Y`, `CSDAT01Y`, `CSLKPCDY`, `CSMSG01Y`, `CSMSG02Y`, `CSSETATY`, `CSSTRPFY`, `CSUSR01Y`, `CSUTLDPY`, `CSUTLDWY`, `CVACT01Y`, `CVACT03Y`, `CVCRD01Y`, `CVCUS01Y`, `DFHAID`, `DFHBMSCA` |
| 2 | `COTRTUPC` | **16** | 16 | 13 | `COCOM01Y`, `COTRTUP`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CSSETATY`, `CSSTRPFY`, `CSUSR01Y`, `CSUTLDWY`, `CVCRD01Y`, `DCLTRCAT`, `DCLTRTYP`, `DFHAID`, `DFHBMSCA`, `SQLCA` |
| 3 | `COTRTLIC` | **15** | 15 | 12 | `COCOM01Y`, `COTRTLI`, `COTTL01Y`, `CSDAT01Y`, `CSDB2RPY`, `CSDB2RWY`, `CSMSG01Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT02Y`, `CVCRD01Y`, `DCLTRTYP`, `DFHAID`, `DFHBMSCA`, `SQLCA` |
| 4 | `COACTVWC` | **15** | 15 | 13 | `COACTVW`, `COCOM01Y`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT01Y`, `CVACT02Y`, `CVACT03Y`, `CVCRD01Y`, `CVCUS01Y`, `DFHAID`, `DFHBMSCA` |
| 5 | `COPAUA0C` | **14** | 16 | 8 | `CCPAUERY`, `CCPAURLY`, `CCPAURQY`, `CIPAUDTY`, `CIPAUSMY`, `CMQGMOV`, `CMQMDV`, `CMQODV`, `CMQPMOV`, `CMQTML`, `CMQV`, `CVACT01Y`, `CVACT03Y`, `CVCUS01Y` |
| 6 | `COPAUS0C` | **14** | 14 | 12 | `CIPAUDTY`, `CIPAUSMY`, `COCOM01Y`, `COPAU00`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CVACT01Y`, `CVACT02Y`, `CVACT03Y`, `CVCUS01Y`, `DFHAID`, `DFHBMSCA` |
| 7 | `COCRDUPC` | **13** | 13 | 11 | `COCOM01Y`, `COCRDUP`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT02Y`, `CVCRD01Y`, `CVCUS01Y`, `DFHAID`, `DFHBMSCA` |
| 8 | `COCRDSLC` | **13** | 13 | 11 | `COCOM01Y`, `COCRDSL`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSMSG02Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT02Y`, `CVCRD01Y`, `CVCUS01Y`, `DFHAID`, `DFHBMSCA` |
| 9 | `COCRDLIC` | **11** | 11 | 9 | `COCOM01Y`, `COCRDLI`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CSSTRPFY`, `CSUSR01Y`, `CVACT02Y`, `CVCRD01Y`, `DFHAID`, `DFHBMSCA` |
| 10 | `COTRN02C` | **10** | 10 | 8 | `COCOM01Y`, `COTRN02`, `COTTL01Y`, `CSDAT01Y`, `CSMSG01Y`, `CVACT01Y`, `CVACT03Y`, `CVTRA05Y`, `DFHAID`, `DFHBMSCA` |

**Key observation:** `COACTUPC` stands out with **18 unique copybooks and 56 total `COPY` statements** — it invokes `COPY CSSETATY REPLACING ...` 39 times inside `PROCEDURE DIVISION` as a BMS field-attribute macro, plus procedural copybooks `CSSTRPFY` and `CSUTLDPY`. `COPAUA0C` invokes 16 total directives for 14 unique copybooks (duplicating `CMQMDV` and `CMQODV` for request/reply MQ descriptors).

### 4.3 Top 10 by I/O Operations

| Rank | Program | Total I/O | File | CICS | MQ | SQL | DL/I | Primary Datastores |
| ---: | :--- | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| 1 | `CBSTM03A` | **95** | 95 | 0 | 0 | 0 | 0 | `DD:HTMLFILE`, `DD:STMTFILE` |
| 2 | `COPAUA0C` | **16** | 0 | 4 | 4 | 0 | 8 | `CICS-TDQ:CSSL`, `IMS:PAUTDTL1`, `IMS:PAUTSUM0`, `MQ:QUEUES` ... |
| 3 | `COTRTLIC` | **10** | 0 | 0 | 0 | 10 | 0 | `DB2:TRANSACTION_TYPE` |
| 4 | `COACCT01` | **10** | 0 | 1 | 9 | 0 | 0 | `MQ:QUEUES`, `VSAM:ACCTDATA` |
| 5 | `CBEXPORT` | **10** | 10 | 0 | 0 | 0 | 0 | `PS:EXPFILE`, `VSAM:ACCTDATA`, `VSAM:CARDDATA`, `VSAM:CARDXREF` ... |
| 6 | `COPAUS0C` | **9** | 0 | 3 | 0 | 0 | 6 | `IMS:PAUTDTL1`, `IMS:PAUTSUM0`, `VSAM:ACCTDATA`, `VSAM:CARDXREF` ... |
| 7 | `CBTRN02C` | **9** | 9 | 0 | 0 | 0 | 0 | `PS:DALYREJS`, `PS:DALYTRAN`, `VSAM:ACCTDATA`, `VSAM:CARDXREF` ... |
| 8 | `CODATE01` | **9** | 0 | 0 | 9 | 0 | 0 | `MQ:QUEUES` |
| 9 | `COCRDLIC` | **8** | 0 | 8 | 0 | 0 | 0 | `VSAM:CARDDATA` |
| 10 | `COACTUPC` | **7** | 0 | 7 | 0 | 0 | 0 | `VSAM:ACCTDATA`, `VSAM:CARDXREF`, `VSAM:CUSTDATA` |

**Key observation:**
- `CBSTM03A` (95 ops) is an outlier driven entirely by 95 sequential `WRITE` statements formatting plain-text and HTML statement lines (while delegating its VSAM reads to `CBSTM03B` via 13 `CALL`s).
- **`COPAUA0C` (16 ops)** is the true **highest-risk I/O hotspot**, spanning **three distinct transactional middlewares** in a single CICS task: 4 CICS ops (3 VSAM `READ`s + 1 `WRITEQ TD` to `CSSL`), 4 WebSphere MQ calls (`MQOPEN`, `MQGET`, `MQPUT1`, `MQCLOSE`), and 8 `EXEC DLI` calls (`SCHD`, `GU`, `ISRT`, `REPL`, `TERM`).
- Tied at 7 I/O ops behind `COACTUPC` (#10) are `COBIL00C` (7 CICS), `CBACT04C` (7 File), `COPAUS1C` (7 DL/I), and `CBIMPORT` (7 File).

### 4.4 Top 10 by Business Logic Density (Nesting Depth & Branch Count)

| Rank | Program | Logic Score | Branches | IF | ELSE | EVALUATE | WHEN | Max Depth | Avg Depth |
| ---: | :--- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 1 | `COACTUPC` | **86.9** | **389** | 164 | 98 | 10 | 127 | 3 | 1.30 |
| 2 | `COTRTLIC` | **72.2** | **178** | 86 | 29 | 16 | 63 | 4 | 1.74 |
| 3 | `COCRDLIC` | **63.5** | **130** | 59 | 28 | 9 | 43 | 4 | 1.51 |
| 4 | `COTRTUPC` | **61.3** | **177** | 49 | 24 | 13 | 104 | 3 | 1.44 |
| 5 | `COTRN00C` | **59.6** | **88** | 26 | 12 | 8 | 50 | 4 | 1.65 |
| 6 | `COPAUS0C` | **59.6** | **86** | 25 | 15 | 11 | 46 | 4 | 1.67 |
| 7 | `COUSR00C` | **59.5** | **88** | 25 | 11 | 8 | 52 | 4 | 1.64 |
| 8 | `COCRDUPC` | **57.6** | **156** | 72 | 25 | 8 | 59 | 3 | 1.35 |
| 9 | `COTRN02C` | **56.5** | **82** | 14 | 5 | 13 | 63 | 4 | 1.44 |
| 10 | `CBACT04C` | **54.2** | **82** | 43 | 39 | 0 | 0 | 4 | 1.23 |

**Key observation:** `COACTUPC` has more than **2x the branch count (389)** of any other program, driven by exhaustive field-by-field account and customer validation rules. The deepest nesting across the portfolio is **depth 4** (shared by 12 programs, led by `COTRTLIC` at avg depth `1.74` and `COPAUS0C` at `1.67`). Notably, `CBACT04C` (#10) uses zero `EVALUATE` statements — all 82 branches are nested `IF`/`ELSE` blocks implementing interest-tier and disclosure-group calculations.

### 4.5 Top 10 by Inter-Program Dependencies (Control Flow & Shared State)

| Rank | Program | Dep Score | Fan-In | Fan-Out | Call Total | Dataset Peers | Copybook Peers | Direct Outbound Targets |
| ---: | :--- | ---: | ---: | ---: | ---: | ---: | ---: | :--- |
| 1 | `COPAUS0C` | **62.8** | 2 | 3 | 5 | 21 | 38 | `COMEN01C`, `COPAUS1C`, `COSGN00C` |
| 2 | `COMEN01C` | **55.5** | 12 | 12 | 24 | 0 | 20 | `COACTUPC`, `COACTVWC`, `COBIL00C`, `COCRDLIC` (+8 more) |
| 3 | `COBIL00C` | **49.0** | 1 | 2 | 3 | 17 | 31 | `COMEN01C`, `COSGN00C` |
| 4 | `COTRN02C` | **47.7** | 1 | 3 | 4 | 15 | 31 | `COMEN01C`, `COSGN00C`, `CSUTLDTC` |
| 5 | `COPAUA0C` | **47.6** | 0 | 0 | 0 | 22 | 24 | — |
| 6 | `CBEXPORT` | **47.6** | 0 | 0 | 0 | 22 | 24 | — |
| 7 | `CBIMPORT` | **47.6** | 0 | 0 | 0 | 22 | 24 | — |
| 8 | `CBTRN01C` | **47.6** | 0 | 0 | 0 | 22 | 24 | — |
| 9 | `COACTVWC` | **46.6** | 1 | 1 | 2 | 16 | 33 | `COMEN01C` |
| 10 | `COACTUPC` | **46.0** | 1 | 1 | 2 | 16 | 32 | `COMEN01C` |

**Key observation:** Coupling splits into two distinct structural hubs:
- **Control-Flow Hubs:** `COMEN01C` (Fan-In 12, Fan-Out 12 via `COMEN02Y`), `COADM01C` (Fan-In 7, Fan-Out 7 via `COADM02Y`), and `COSGN00C` (Fan-In 12, Fan-Out 2) act as CICS navigation routers. They have almost no I/O (0–1 ops) and can be replaced cleanly by an API Gateway / frontend router once underlying screens migrate.
- **Shared-Data Hubs:** `VSAM:CARDXREF` (shared by **14 programs**), `VSAM:ACCTDATA` (**13 programs**), `VSAM:TRANSACT` (**11 programs**), and `VSAM:CUSTDATA` (**9 programs**) are the true modernization bottleneck — creating implicit coupling between CICS online screens, nightly batch jobs (`CBTRN01C`, `CBTRN02C`, `CBACT04C`, `CBEXPORT`, `CBIMPORT`), and real-time MQ/IMS authorization (`COPAUA0C`, `COPAUS0C`).

#### Shared Logical Datastore Coupling Summary

| Logical Datastore | Programs | Accessing Programs |
| :--- | ---: | :--- |
| `VSAM:CARDXREF` | 14 | `CBACT03C`, `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03B`, `CBTRN01C`, `CBTRN02C`, `CBTRN03C`, `COACTUPC`, `COACTVWC`, `COBIL00C`, `COPAUA0C`, `COPAUS0C`, `COTRN02C` |
| `VSAM:ACCTDATA` | 13 | `CBACT01C`, `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03B`, `CBTRN01C`, `CBTRN02C`, `COACCT01`, `COACTUPC`, `COACTVWC`, `COBIL00C`, `COPAUA0C`, `COPAUS0C` |
| `VSAM:TRANSACT` | 11 | `CBACT04C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03B`, `CBTRN01C`, `CBTRN02C`, `CBTRN03C`, `COBIL00C`, `COTRN00C`, `COTRN01C`, `COTRN02C` |
| `VSAM:CUSTDATA` | 9 | `CBCUS01C`, `CBEXPORT`, `CBIMPORT`, `CBSTM03B`, `CBTRN01C`, `COACTUPC`, `COACTVWC`, `COPAUA0C`, `COPAUS0C` |
| `IMS:PAUTDTL1` | 7 | `CBPAUP0C`, `COPAUA0C`, `COPAUS0C`, `COPAUS1C`, `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL` |
| `IMS:PAUTSUM0` | 7 | `CBPAUP0C`, `COPAUA0C`, `COPAUS0C`, `COPAUS1C`, `DBUNLDGS`, `PAUDBLOD`, `PAUDBUNL` |
| `VSAM:CARDDATA` | 7 | `CBACT02C`, `CBEXPORT`, `CBIMPORT`, `CBTRN01C`, `COCRDLIC`, `COCRDSLC`, `COCRDUPC` |
| `VSAM:USRSEC` | 5 | `COSGN00C`, `COUSR00C`, `COUSR01C`, `COUSR02C`, `COUSR03C` |
| `DB2:TRANSACTION_TYPE` | 3 | `COBTUPDT`, `COTRTLIC`, `COTRTUPC` |
| `MQ:QUEUES` | 3 | `COACCT01`, `CODATE01`, `COPAUA0C` |
| `PS:DALYTRAN` | 2 | `CBTRN01C`, `CBTRN02C` |
| `PS:EXPFILE` | 2 | `CBEXPORT`, `CBIMPORT` |
| `VSAM:TCATBALF` | 2 | `CBACT04C`, `CBTRN02C` |

## 5. Legacy Anti-Patterns & Platform Lock-In Risks

Beyond static size and branching, four platform-specific risks directly impact Java conversion strategy:

1. **Self-Modifying Control Flow (`ALTER` / `GO TO`) & Control-Block Addressing (`CBSTM03A`):** `CBSTM03A` is the only program using **`ALTER` (4 statements)** alongside 14 `GO TO` jumps, 2D arrays, and mainframe TIOT/JFCB control-block addressing. **Recommendation:** Do not mechanically transpile `CBSTM03A` + `CBSTM03B`; rewrite statement generation cleanly in Java (e.g., Spring Batch + template engine).
2. **Structured `GO TO <para>-EXIT` Idiom (`COACTUPC`: 51, `COTRTLIC`: 28, `COTRTUPC`: 23, `COCRDUPC`: 21, `COCRDLIC`: 16):** These are structured early-exit jumps inside `PERFORM ... THRU ...-EXIT` paragraphs. They translate directly to `return` statements inside extracted Java helper methods.
3. **Assembler & LE System Calls:** `CBACT01C` calls Assembler `COBDATFT` (date formatting), `COBSWAIT` calls Assembler `MVSWAIT`, `CSUTLDTC` calls LE `CEEDAYS`, and 11 batch programs call LE `CEE3ABD` (abend handler). All map cleanly to standard `java.time`, `Thread.sleep`/scheduler waits, and Java exception handling.
4. **Procedural Copybooks (`COPY ... REPLACING`):** `COACTUPC` expands `CSSETATY` 39 times in `PROCEDURE DIVISION` and shares `CSSTRPFY`/`CSUTLDPY`. In Java, these collapse into standard DTO validation / UI state mapping rather than duplicated code.

## 6. Recommended Phased Modernization Wave Plan

A **Strangler Fig** migration ordered by **lowest datastore coupling first, progressive complexity validation, and highest business value** minimizes cutover risk while delivering early wins:

| Wave | Focus Area | Programs | SLOC | Included Programs | Risk | Strategic Rationale (Coupling, Complexity & Value) |
| :--- | :--- | ---: | ---: | :--- | :--- | :--- |
| **Wave 0** | Foundation, Utilities & MQ Pilots | 4 | 1,036 | `CSUTLDTC`, `COBSWAIT`, `CODATE01`, `COACCT01` | Very Low | Establishes Java shared domain models, `java.time` date validation, and validates MQ/REST strangler pattern with zero write-risk. |
| **Wave 1** | Admin, Security & DB2 Reference Data | 13 | 5,406 | `COSGN00C`, `COADM01C`, `COUSR00C–03C`, `COBTUPDT`, `COTRTUPC`, `COTRTLIC`, `CBACT01C–03C`, `CBCUS01C` | Low–Med | Isolates `VSAM:USRSEC` (5 programs) into Spring Security/OIDC and migrates DB2 Transaction Types (`COTRTLIC` #2, `COTRTUPC` #6) which have only 2 dataset peers — proving complex CRUD migration without touching core financial VSAM files. |
| **Wave 2** | Credit Card Domain & Read/Reporting Services | 10 | 6,168 | `COCRDLIC`, `COCRDSLC`, `COCRDUPC`, `COACTVWC`, `COTRN00C`, `COTRN01C`, `CORPT00C`, `CBTRN03C`, `CBEXPORT`, `CBIMPORT` | Medium | Delivers high-visibility user features (Card CRUD, Account/Transaction inquiry, reporting) while isolating `VSAM:CARDDATA` (7 programs) and introducing CDC/dual-read sync for core VSAM files. |
| **Wave 3** | Core Financial Ledger, Account Update & Statement Rewrite | 9 | 7,147 | `COACTUPC`, `COTRN02C`, `COBIL00C`, `CBTRN01C`, `CBTRN02C`, `CBACT04C`, `CBSTM03A`, `CBSTM03B`, `COMEN01C` | High | Tackles the #1 hotspot (`COACTUPC`, 3,368 SLOC, 389 branches) by decomposing into Account + Customer services, migrates nightly posting/interest (`CBTRN02C`, `CBACT04C`), rewrites `CBSTM03A` (eliminating `ALTER`), and retires `COMEN01C`. |
| **Wave 4** | IMS/DB2/MQ Real-Time Authorization & Fraud | 8 | 3,147 | `COPAUA0C`, `COPAUS0C`, `COPAUS1C`, `COPAUS2C`, `CBPAUP0C`, `PAUDBLOD`, `PAUDBUNL`, `DBUNLDGS` | High (Tech) | Migrates the 3-middleware authorization subsystem (`COPAUS0C` #3, `COPAUA0C` #4) as a cohesive event-driven microservice (Kafka/SQS + PostgreSQL) once Wave 3 provides authoritative Account/Customer/Card APIs, eliminating IMS DB and MQ triggers cleanly. |

### Why Not Start With the #1 Hotspot (`COACTUPC`)?

- `COACTUPC` sits at the intersection of **16 dataset peers** (`VSAM:ACCTDATA`, `VSAM:CUSTDATA`, `VSAM:CARDXREF`) and **32 copybook peers**. Migrating it before establishing shared relational schemas, dual-write/CDC synchronization, and proven CRUD patterns (validated safely on `COTRTLIC`/`COTRTUPC` in Wave 1 and `COCRDUPC` in Wave 2) would create maximum cutover blast radius.
- Conversely, **Wave 1 (`COTRTLIC` / `COTRTUPC`)** exercises the #2 and #6 most complex programs in the repo while risking **zero** corruption of core financial ledgers (`ACCTDATA`, `TRANSACT`), giving the team real velocity and conversion tooling calibration before Wave 3.

## 7. Complete Verifiable Metrics — All 44 COBOL Programs

Sorted by Composite Hotspot Score (descending).

| # | Program | Module | Type | Lines | SLOC | Cpy | I/O (F/C/M/S/D) | Branches | MaxD | AvgD | FI/FO | DS Peers | Cpy Peers | Score | Wave |
| ---: | :--- | :--- | :--- | ---: | ---: | ---: | :--- | ---: | ---: | ---: | :--- | ---: | ---: | ---: | :--- |
| 1 | `COACTUPC` | `core` | CICS Online | 4236 | 3368 | 18 | 7 (0/7/0/0/0) | 389 | 3 | 1.30 | 1/1 | 16 | 32 | **75.1** | Wave 3 |
| 2 | `COTRTLIC` | `app-transaction-type-db2` | CICS Online | 2098 | 1597 | 15 | 10 (0/0/0/10/0) | 178 | 4 | 1.74 | 1/2 | 2 | 25 | **54.9** | Wave 1 |
| 3 | `COPAUS0C` | `app-authorization-ims-db2-mq` | CICS Online | 1032 | 792 | 14 | 9 (0/3/0/0/6) | 86 | 4 | 1.67 | 2/3 | 21 | 38 | **53.9** | Wave 4 |
| 4 | `COPAUA0C` | `app-authorization-ims-db2-mq` | CICS Online | 1026 | 771 | 14 | 16 (0/4/4/0/8) | 61 | 3 | 1.23 | 0/0 | 22 | 24 | **49.2** | Wave 4 |
| 5 | `COCRDLIC` | `core` | CICS Online | 1459 | 1093 | 11 | 8 (0/8/0/0/0) | 130 | 4 | 1.51 | 1/3 | 6 | 24 | **47.1** | Wave 2 |
| 6 | `COTRTUPC` | `app-transaction-type-db2` | CICS Online | 1702 | 1241 | 16 | 4 (0/0/0/4/0) | 177 | 3 | 1.44 | 2/1 | 2 | 21 | **47.0** | Wave 1 |
| 7 | `COCRDUPC` | `core` | CICS Online | 1560 | 1194 | 13 | 3 (0/3/0/0/0) | 156 | 3 | 1.35 | 2/1 | 6 | 26 | **44.2** | Wave 2 |
| 8 | `COTRN02C` | `core` | CICS Online | 783 | 614 | 10 | 6 (0/6/0/0/0) | 82 | 4 | 1.44 | 1/3 | 15 | 31 | **44.2** | Wave 3 |
| 9 | `COBIL00C` | `core` | CICS Online | 572 | 420 | 10 | 7 (0/7/0/0/0) | 46 | 4 | 1.58 | 1/2 | 17 | 31 | **43.1** | Wave 3 |
| 10 | `COACTVWC` | `core` | CICS Online | 941 | 703 | 15 | 3 (0/3/0/0/0) | 53 | 2 | 1.33 | 1/1 | 16 | 33 | **41.2** | Wave 2 |
| 11 | `COTRN00C` | `core` | CICS Online | 699 | 529 | 8 | 4 (0/4/0/0/0) | 88 | 4 | 1.65 | 2/3 | 10 | 26 | **39.6** | Wave 2 |
| 12 | `CBSTM03A` | `core` | Batch | 924 | 784 | 4 | 95 (95/0/0/0/0) | 43 | 2 | 1.05 | 0/1 | 0 | 15 | **38.0** | Wave 3 |
| 13 | `CBACT04C` | `core` | Batch | 652 | 552 | 5 | 7 (7/0/0/0/0) | 82 | 4 | 1.23 | 0/0 | 17 | 18 | **37.4** | Wave 3 |
| 14 | `COPAUS1C` | `app-authorization-ims-db2-mq` | CICS Online | 604 | 461 | 10 | 7 (0/0/0/0/7) | 49 | 3 | 1.41 | 1/2 | 6 | 26 | **37.1** | Wave 4 |
| 15 | `COUSR00C` | `core` | CICS Online | 695 | 531 | 8 | 4 (0/4/0/0/0) | 88 | 4 | 1.64 | 1/4 | 4 | 20 | **37.0** | Wave 1 |
| 16 | `CBTRN02C` | `core` | Batch | 731 | 619 | 5 | 9 (9/0/0/0/0) | 93 | 3 | 1.10 | 0/0 | 17 | 18 | **36.9** | Wave 3 |
| 17 | `CBTRN03C` | `core` | Batch | 649 | 545 | 5 | 6 (6/0/0/0/0) | 77 | 4 | 1.23 | 0/0 | 15 | 16 | **35.8** | Wave 2 |
| 18 | `COCRDSLC` | `core` | CICS Online | 887 | 642 | 13 | 2 (0/2/0/0/0) | 62 | 2 | 1.32 | 2/1 | 6 | 26 | **34.6** | Wave 2 |
| 19 | `CBTRN01C` | `core` | Batch | 494 | 415 | 6 | 3 (3/0/0/0/0) | 63 | 3 | 1.18 | 0/0 | 22 | 24 | **34.0** | Wave 3 |
| 20 | `COACCT01` | `app-vsam-mq` | CICS Online | 620 | 500 | 7 | 10 (0/1/9/0/0) | 30 | 2 | 1.12 | 0/0 | 13 | 13 | **32.6** | Wave 0 |
| 21 | `CBEXPORT` | `core` | Batch | 582 | 396 | 6 | 10 (10/0/0/0/0) | 16 | 1 | 1.00 | 0/0 | 22 | 24 | **32.6** | Wave 2 |
| 22 | `COTRN01C` | `core` | CICS Online | 330 | 231 | 8 | 1 (0/1/0/0/0) | 20 | 4 | 1.80 | 2/3 | 10 | 26 | **32.0** | Wave 2 |
| 23 | `COUSR02C` | `core` | CICS Online | 414 | 303 | 8 | 2 (0/2/0/0/0) | 37 | 4 | 1.72 | 2/2 | 4 | 20 | **31.6** | Wave 1 |
| 24 | `CBIMPORT` | `core` | Batch | 487 | 337 | 6 | 7 (7/0/0/0/0) | 20 | 1 | 1.00 | 0/0 | 22 | 24 | **30.9** | Wave 2 |
| 25 | `COMEN01C` | `core` | CICS Online | 308 | 213 | 9 | 0 (0/0/0/0/0) | 29 | 3 | 1.60 | 12/12 | 0 | 20 | **30.9** | Wave 3 |
| 26 | `COUSR03C` | `core` | CICS Online | 359 | 251 | 8 | 2 (0/2/0/0/0) | 27 | 4 | 1.62 | 2/2 | 4 | 20 | **30.7** | Wave 1 |
| 27 | `COSGN00C` | `core` | CICS Online | 260 | 172 | 8 | 1 (0/1/0/0/0) | 16 | 3 | 1.57 | 12/2 | 4 | 20 | **29.9** | Wave 1 |
| 28 | `CORPT00C` | `core` | CICS Online | 649 | 498 | 8 | 1 (0/1/0/0/0) | 44 | 3 | 1.80 | 1/3 | 0 | 26 | **28.9** | Wave 2 |
| 29 | `COADM01C` | `core` | CICS Online | 288 | 189 | 9 | 0 (0/0/0/0/0) | 22 | 3 | 1.50 | 7/7 | 0 | 20 | **26.5** | Wave 1 |
| 30 | `CODATE01` | `app-vsam-mq` | CICS Online | 524 | 409 | 6 | 9 (0/0/9/0/0) | 25 | 2 | 1.07 | 0/0 | 2 | 0 | **25.7** | Wave 0 |
| 31 | `COUSR01C` | `core` | CICS Online | 299 | 198 | 8 | 1 (0/1/0/0/0) | 20 | 3 | 1.43 | 1/2 | 4 | 20 | **25.6** | Wave 1 |
| 32 | `CBACT01C` | `core` | Batch | 430 | 358 | 2 | 5 (5/0/0/0/0) | 37 | 2 | 1.14 | 0/0 | 12 | 13 | **24.9** | Wave 1 |
| 33 | `PAUDBLOD` | `app-authorization-ims-db2-mq` | Batch | 369 | 251 | 4 | 5 (2/0/0/0/3) | 25 | 2 | 1.24 | 0/0 | 6 | 7 | **23.3** | Wave 4 |
| 34 | `DBUNLDGS` | `app-authorization-ims-db2-mq` | Batch | 366 | 198 | 6 | 4 (0/0/0/0/4) | 9 | 2 | 1.11 | 0/0 | 6 | 7 | **23.0** | Wave 4 |
| 35 | `CBPAUP0C` | `app-authorization-ims-db2-mq` | Batch | 386 | 266 | 2 | 5 (0/0/0/0/5) | 30 | 2 | 1.11 | 0/0 | 6 | 7 | **21.5** | Wave 4 |
| 36 | `PAUDBUNL` | `app-authorization-ims-db2-mq` | Batch | 317 | 207 | 4 | 4 (2/0/0/0/2) | 15 | 2 | 1.09 | 0/0 | 6 | 7 | **21.5** | Wave 4 |
| 37 | `CBSTM03B` | `core` | Subroutine/Util | 230 | 162 | 0 | 4 (4/0/0/0/0) | 17 | 1 | 1.00 | 1/0 | 18 | 0 | **19.3** | Wave 3 |
| 38 | `CBACT03C` | `core` | Batch | 178 | 130 | 1 | 1 (1/0/0/0/0) | 20 | 2 | 1.27 | 0/0 | 13 | 13 | **18.1** | Wave 1 |
| 39 | `COPAUS2C` | `app-authorization-ims-db2-mq` | CICS Online | 244 | 201 | 3 | 2 (0/0/0/2/0) | 6 | 2 | 1.33 | 1/0 | 0 | 7 | **17.3** | Wave 4 |
| 40 | `CBCUS01C` | `core` | Batch | 178 | 130 | 1 | 1 (1/0/0/0/0) | 20 | 2 | 1.27 | 0/0 | 8 | 9 | **16.1** | Wave 1 |
| 41 | `COBTUPDT` | `app-transaction-type-db2` | Batch | 237 | 177 | 2 | 4 (1/0/0/3/0) | 16 | 1 | 1.00 | 0/0 | 2 | 2 | **15.8** | Wave 1 |
| 42 | `CBACT02C` | `core` | Batch | 178 | 129 | 1 | 1 (1/0/0/0/0) | 20 | 2 | 1.27 | 0/0 | 6 | 9 | **15.4** | Wave 1 |
| 43 | `CSUTLDTC` | `core` | Subroutine/Util | 157 | 114 | 0 | 0 (0/0/0/0/0) | 10 | 1 | 1.00 | 2/0 | 0 | 0 | **6.4** | Wave 0 |
| 44 | `COBSWAIT` | `core` | Subroutine/Util | 41 | 13 | 0 | 0 (0/0/0/0/0) | 0 | 0 | 0.00 | 0/0 | 0 | 0 | **0.1** | Wave 0 |

*I/O breakdown legend: `F` = COBOL File (`READ/WRITE/REWRITE/DELETE`), `C` = `EXEC CICS` file/TS/TD, `M` = WebSphere MQ calls, `S` = executable `EXEC SQL`, `D` = DL/I (`EXEC DLI` + `CBLTDLI`).*
