# Requirements Review 01 — SRS v1.0 Independent Inspection (`SRR-31`)

- **Review ID:** REV-01
- **Reviewed Artifact:** `docs/requirements/srs.md` (Version 1.0, dated 2026-12-08)
- **Date:** 2026-12-12
- **Independent Reviewer (Role-Player):** Azra Özbilgin (Independent Peer Reviewer — external to Group 25 and not involved in SRS authoring; read `docs/requirements/srs.md` v1.0 and provided written findings on 2026-12-12)
- **SRS Author / Facilitator:** Hayrunisa Öztürk (Requirements Lead) / İkranur Kara (Review Coordinator, Group 25)
- **Review Method:** Checklist-based static inspection against Sommerville's 7 requirement quality criteria (*validity, consistency, completeness, realism, verifiability, comprehensibility, traceability*)

---

## 1. Review Criteria Summary

| Quality Criterion | Assessment | Review Notes |
| :--- | :--- | :--- |
| **Validity** | **Pass** | User and system requirements align with `Interview-01` (`SRR-8`), `Survey-01` (`SRR-9`), and institutional library/lab rules. |
| **Consistency** | **Minor Issue (`ISS-01`, `ISS-02`)** | Section 5 implementation note lags behind the HTTP 400 mapping (`SRR-33`), and `SR-06` duplicates Sunday closure rules already covered by `SR-04` and `SR-05`. |
| **Completeness** | **Minor Issue (`ISS-03`)** | `A-03` and `SR-11`–`SR-13` mention simulated `studentId` and role context without specifying the exact HTTP headers/parameters used at the REST boundary. |
| **Realism** | **Pass** | Scope and constraints are realistic for a 6-week Spring Boot + H2 MVP; deferred items (`RC-06` weekly quota) are properly excluded. |
| **Verifiability** | **Minor Issue (`ISS-04`)** | `NFR-01` specifies a 50-concurrent-request latency target without naming the load-generation harness, and `NFR-04` depends on JaCoCo (`SRR-32`) which is not yet configured in `pom.xml`. |
| **Comprehensibility** | **Pass** | Clear glossary, unambiguous `"shall"` statements, and structured tables make requirements easy to follow for developers and testers. |
| **Traceability** | **Pass** | Every requirement maps back to interview/survey sources (`RC-01`–`RC-06`) and forward to verification methods and Jira tasks. |

---

## 2. Issues Found and Decisions Taken

| Issue ID | Location in `srs.md` | Criterion | Issue Description (Reviewer Finding) | Decision & Action Taken | Status |
| :--- | :--- | :--- | :--- | :--- | :--- |
| **ISS-01** | Section 5 (*Implementation Alignment Note*) | Consistency | Section 5 states that mapping `IllegalArgumentException` to `HTTP 400 Bad Request` is still an unimplemented follow-up task, which conflicts with the updated controller implementation (`SRR-33` / PR #33). | **Accepted.** Updated Section 5 in `srs.md` to reflect that `ReservationController` maps `IllegalArgumentException` to `HTTP 400 Bad Request` (`SRR-33`, PR #33) and logged under `CR-3` in `change-log.md`. | Resolved in SRS v1.1 |
| **ISS-02** | Section 6.2 (`SR-04`, `SR-05`, `SR-06`) | Consistency / Non-Redundancy | Defining `SR-06` (Sunday rejection) as a standalone requirement creates redundancy because `SR-04` (study room opening hours: Mon–Fri `08:30–22:00`, Sat `09:00–18:00`) and `SR-05` (lab opening hours: Mon–Fri `09:00–18:00`, closed weekends) already govern valid operating days. | **Accepted.** Clarified explicit Sunday closure inside `SR-04` and `SR-05`, retained `SR-06` as an explicit cross-cutting guardrail cross-referencing `SR-04`/`SR-05` to preserve existing ID traceability (`SRR-23`), and recorded in `CR-3`. | Resolved in SRS v1.1 |
| **ISS-03** | Section 5 (`A-03`), Section 6.2 (`SR-11`, `SR-12`, `SR-13`) | Completeness | Under simulated authentication (`A-03`), the specification does not define which HTTP headers or parameters carry the caller's `studentId` and role (`STUDENT` vs. `ADMIN`), risking inconsistent assumptions across endpoints. | **Accepted (Planned for Implementation).** Standardized simulated caller context via `X-Student-Id` and `X-User-Role` (`STUDENT` / `ADMIN`) request headers in `A-03` (`srs.md`) and marked as **Planned** in `CR-3` (`change-log.md`) until controller auth/role enforcement is implemented. | Planned (`CR-3`) |
| **ISS-04** | Section 6.3 (`NFR-01`, `NFR-04`) | Verifiability | `NFR-01` references a MockMvc timed test without specifying how 50 concurrent requests are simulated, and `NFR-04` relies on JaCoCo coverage (`SRR-32`) which is not yet integrated into the CI build. | **Accepted.** Updated `NFR-01` verification method in `srs.md` to specify a multi-threaded JUnit 5 `ExecutorService` + `MockMvc` latency benchmark ($p_{95} \le 300\text{ ms}$) and noted `NFR-04` JaCoCo gate activation upon `SRR-32` merge in `CR-3`. | Resolved in SRS v1.1 |

---

## 3. Reviewer Sign-Off

- **Overall Verdict:** **Approved with Minor Revisions (Implemented in SRS v1.1 & `CR-3`)**
- **Reviewer:** Azra Özbilgin (confirmed independent review of `docs/requirements/srs.md` v1.0 on 2026-12-12)
- **Summary Comment:** *"The SRS v1 provides a solid, well-traced baseline. Resolving the implementation alignment note, clarifying the planned simulated authentication headers (`X-Student-Id`, `X-User-Role`), removing ambiguity around Sunday closure overlap, and tightening the NFR verification methods make the specification ready for baseline sign-off."*