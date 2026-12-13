# HOTSPOT_REPORT.md — CardDemo Modernization Priority Analysis

**Method.** Every program scored on five normalized dimensions, weighted:
lines of code (25%) · unique copybooks referenced (15%) · I/O operations —
EXEC CICS + EXEC SQL + EXEC DLI + file verbs (20%) · business-logic
density — IF×1 + EVALUATE×2 count (25%) · inter-program dependencies —
static CALLs + XCTL edges (15%). Nesting depth shown for context.

## Top 10 hotspots

| # | Program | LOC | Copy-books | I/O ops | Logic (IF+2×EVAL) | Max nest | CALLs+XCTL | Score | Why it is hot |
|---|---|---|---|---|---|---|---|---|---|
| 1 | **COACTUPC** | 4,236 | 16 | 19 | 184 | 4 | 1 | **72.7** | Account-update monolith: ~30 validation rules (name/addr/phone/FICO/state-zip via CSLKPCDY), CSSETATY attribute fragments ×30, full customer+account rewrite. Largest + densest logic in the estate. |
| 2 | **COTRTLIC** | 2,098 | 10 | 33 | 119 | 6 | 2 | **52.2** | Tran-type list with Db2 cursors + CICS paging + SQL error handling (CSDB2RPY). Deepest IF/EVALUATE nesting (6) and highest exec-IO count. |
| 3 | **COCRDLIC** | 1,459 | 10 | 18 | 79 | 6 | 3 | **43.7** | Card browse: STARTBR/READNEXT paging, select-table → XCTL COCRDSLC/COCRDUPC; deepest UI logic branching. |
| 4 | **COPAUA0C** | 1,026 | 14 | 20 | 37 | 4 | 4 | **43.3** | Integration hotspot: MQ request/reply + IMS segments + VSAM lookups + CICS in one program. Most middleware APIs per line. |
| 5 | **CBSTM03A** | 924 | 4 | 97 | 25 | 3 | 2 | **40.1** | I/O monster — 97 file verbs: dual-output (text + HTML) statement writer, 13 calls into CBSTM03B. |
| 6 | **COCRDUPC** | 1,560 | 12 | 13 | 90 | 5 | 1 | **39.1** | Card update with second-heaviest field validation after COACTUPC. |
| 7 | **COTRTUPC** | 1,702 | 11 | 20 | 75 | 3 | 1 | **38.4** | Db2 update screen: SQL + BMS + CSSETATY; mirrors COTRTLIC error pattern. |
| 8 | **COPAUS0C** | 1,032 | 14 | 16 | 47 | 4 | 2 | **36.4** | Auth summary screen reading IMS + VSAM enrichment; 14 copybooks = wide data surface. |
| 9 | **COACCT01** | 620 | 9 | 4 | 31 | 7 | 4 | **32.1** | Deepest nesting in estate (7) — MQ request/reply account service with retry/state logic. |
| 10 | **COACTVWC** | 941 | 14 | 15 | 38 | 2 | 1 | **30.7** | Read-only but fans out across 4 VSAM files (ACCTDAT, CXACAIX, CARDDAT, CUSTDAT) + 14 copybooks — prototype for the account aggregate API. |

Honorable mentions: **COUSR00C** (30.7 — browse+delete+synchronous sort logic), **CODATE01** (30.4 — same MQ pattern as COACCT01, depth 7), **COTRN02C** (29.8 — only online writer of TRANSACT, date-edit dependency), **COCRDSLC** (29.0), **CBTRN02C** (23.6 — low complexity score but *highest business criticality*: sole nightly poster).

## Full-estate tail (lowest scores)

COBSWAIT (4.0), CSUTLDTC (1.2), COPAUS2C (4.2), COBTUPDT (4.6), CBSTM03B
(5.7), CBACT02/03C + CBCUS01C (7.9 each — one-file read/print), CBPAUP0C
(8.3), IMS unload/load trio (12–13), CBIMPORT (18.8), CBEXPORT (19.5).

## What drives the scores

- **LOC** — COACTUPC alone is 14% of the estate's 30k lines; top 10 = 68%.
- **Copybook breadth** — COCOM01Y + CSDAT01Y + COTTL01Y are near-universal
  (structural noise); the *differentiator* is entity copybooks pulled in
  (COACTUPC/COACTVWC/COPAUA0C touch customer+account+xref+card at once).
- **I/O** — CBSTM03A's 97 file verbs are dual-format writes, not reads;
  COPAUA0C's exec-IO is the most heterogeneous (MQ+IMS+CICS+VSAM).
- **Logic density** — screen programs dominate: BMS field-validation
  patterns (per-field flag + message + attribute) account for most IFs;
  EVALUATE concentrates in menu dispatch, AID handling, and SQLCODE triage.
- **Dependencies** — most XCTL targets are dynamic (`CDEMO-TO-PROGRAM`),
  so fan-out reads low; the *real* coupling is via COMMAREA, the
  COMEN02Y/COADM02Y menu tables, and shared copybooks.

## Modernization order — recommendation

| Wave | Programs | Rationale |
|---|---|---|
| **0 — Foundation** | Copybooks → Java records/entities (CVACT01Y, CVACT02Y, CVACT03Y, CVCUS01Y, CVTRA01–07Y, CSUSR01Y, CVEXPORT); utilities CSUTLDTC, COBDATFT, CSUTLDPY/WY date edits | Every target depends on these. Convert record layouts + date/lookup rules first, with equivalence tests on the seed data. |
| **1 — Easy wins / risk calibration** | CBACT02C, CBACT03C, CBCUS01C, CBACT01C (read/print); COBSWAIT; COUSR01–03C (single-file CRUD) | Small, isolated, single-file I/O. Establishes patterns: VSAM→repository, file-status→exceptions, LE abend→error handling. |
| **2 — Read-only online** | COACTVWC, COTRN00C, COTRN01C, COCRDSLC, COUSR00C | No writes → safe REST/frontend equivalents; exercises xref/join access patterns (CXACAIX) needed everywhere later. |
| **3 — Core batch pipeline** | CBTRN02C (post), CBACT04C (interest), CBTRN03C (report), COMBTRAN/TRANBKP/COMBINE jobs, CBSTM03A+B (statements), CBEXPORT/CBIMPORT | The revenue-path batch chain. Tackle as *data-flow* (Spring Batch steps), not program-by-program transliteration — the GDG handoffs become job-step contracts. CBTRN02C is moderately complex but business-critical; bring CBTRN01C only as dead-code/parity reference. |
| **4 — Write-path screens** | COTRN02C, COBIL00C, COCRDUPC, COCRDLIC, **COACTUPC** (last) | Online writers of TRANSACT/ACCTDAT/CARDDAT. COACTUPC last — its 30-rule validation block should be re-expressed (bean validation/rules), not line-translated. |
| **5 — Db2 module** | COTRTLIC, COTRTUPC, COBTUPDT | Already relational — maps cleanly to JPA + controller; good pilot for the SQL idiom (cursor→pagination, SQLCODE triage→exceptions). |
| **6 — Authorization module (redesign)** | COPAUA0C, COPAUS0C/1C/2C, CBPAUP0C, PAUDBLOD/UNL, DBUNLDGS | IMS + MQ + Db2 + CICS quad-stack. Don't transliterate — rebuild as an event-driven auth service (MQ semantics port naturally; IMS segments → document/relational model; AUTHFRDS already relational). Highest architecture risk in the estate. |
| **7 — Decommission** | CBTRN01C (unscheduled posting variant), UNUSED1Y copybook, CORPT00C TDQ→INTRDR bridge | Dead or workaround code; replace TDQ job-submission with an async report endpoint. |

## Risks to carry into target design

1. **COACTUPC validation semantics** — 88-level flags + CSSETATY macro
   fragments are easy to mistranslate; needs golden-record tests.
2. **Packed-decimal sign handling** — `S9(10)V99` vs COMP-3 and the
   `+9(10).99` MQ layouts differ subtly; use `BigDecimal` + explicit sign
   conventions end-to-end.
3. **CBSTM03A I/O shape** — text+HTML dual emission is a formatting
   engine; isolate presentation (templates) from data assembly (CBSTM03B
   reads become a query service).
4. **CORPT00C online→batch coupling** — TDQ 'JOBS' JCL-in-data approach
   must be removed, not replicated.
5. **Cleartext secrets** — USRSEC passwords and CUST-SSN/CARD-CVV are
   unprotected; modernize with hashing + masking, not faithful copies.
