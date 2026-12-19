# Evidence Index — Study Room Reservation (Group 25)

Last updated: 2026-12-19  
Repository: https://github.com/osmanmelih1/study-room-reservation  
Target release: `v1.0.0` (pending `SRR-55`)

| Rubric Area | Evidence (Files, PRs, Commits, Jira Cards) | Notes |
| :--- | :--- | :--- |
| **Process** | [docs/kanban-policies.md](kanban-policies.md), [docs/process/flow-metrics.md](process/flow-metrics.md), [docs/testing/defect-log.md](testing/defect-log.md), PR #51 (`SRR-51` metrics v3 + review improvement #5), PR #39 (`SRR-43` interim report — pending merge) | Updated on `main` (`034a62d`) |
| **TDD / Testing** | [AcceptanceScenariosTest.java](../src/test/java/com/group25/reservation/AcceptanceScenariosTest.java) (PR #50 / `SRR-48`), [CancellationRulesTest.java](../src/test/java/com/group25/reservation/CancellationRulesTest.java) (PR #49 / `SRR-52`), [docs/testing/tdd-evidence.md](testing/tdd-evidence.md) | Automated MockMvc & unit tests |
| **Requirements + UML** | [docs/requirements/srs.md](requirements/srs.md), [docs/requirements/change-log.md](requirements/change-log.md), [docs/requirements/scenarios.md](requirements/scenarios.md) (PR #49 `b3af32f`, PR #50 `SRR-48`) | Traceability table added for `AC-01`, `AC-05`, `AC-03` |
| **CI** | [.github/workflows/ci.yml](../.github/workflows/ci.yml) (`SRR-37` / PR #30 retry loop for Maven HTTP 429), [docs/testing/defect-log.md](testing/defect-log.md) (`DEF-02`: `Mitigated (retry), recurred; permanent fix deferred`), `main` CI run `#134` (`6c573ed`) | Includes `mvn -B verify` and Docker build/smoke check |
| **Git / Reviews** | PR #49 (`SRR-52`, merged at `b3af32f`), PR #50 (`SRR-48`, reviewed by İkranur, merged), `SRR-DEF-02-maven-429` PR (reviewed by İkranur, merged), PR #51 (`SRR-51`, merged), PR #53 (`SRR-53`, merged) | Review rotation (`21–27 Dec`): Osman ↔ İkranur, Hayrunisa ↔ Sema |
| **Delivery / Ops** | [App.java](../src/main/java/com/group25/reservation/App.java), [ReservationController.java](../src/main/java/com/group25/reservation/ReservationController.java), [ReservationService.java](../src/main/java/com/group25/reservation/ReservationService.java), [index.html](../src/main/resources/static/index.html), Docker build check in [ci.yml](../.github/workflows/ci.yml), `SRR-55` (`v1.0.0` tag — pending) | Ready for final release packaging |
| **Client Acceptance** | [docs/testing/acceptance-01.md](testing/acceptance-01.md) (`SRR-53` acceptance session with Zeynep, `Accepted`), [AcceptanceScenariosTest.java](../src/test/java/com/group25/reservation/AcceptanceScenariosTest.java) (`SRR-48`) | `AC-01`, `AC-05`, `AC-03` verified |
