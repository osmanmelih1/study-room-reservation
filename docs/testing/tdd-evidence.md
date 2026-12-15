# TDD Evidence - SRR-52 Cancellation Rules

## Honest Audit Note (No History Rewrite)
- Git history on `SRR-52-cancellation-rules` is preserved as-is (`a4d017d` -> `ade478a` -> `41d5d25`).
- In the initial RED commit (`a4d017d`), all 5 tests in `CancellationRulesTest` failed with `404 Not Found` rather than failing on the missing cancellation rules themselves. The reason was a test helper bug (`extractId`) that matched the first number in the JSON response body (`101` from `"roomName":"A101"` / `"studentId":"S101"`), sending `DELETE` to a non-existent ID.
- Because that `extractId` bug remained in GREEN commit `ade478a`, those same 5 tests still failed with `404` in `ade478a` until commit `41d5d25` switched `extractId` to Jackson `JsonNode` (`node.get("id").asLong()`).
- If the JSON-parsed test is evaluated against the pre-feature code (before SRR-52 cancellation rules), 3 rule tests fail for the intended reason (`expected 403/409, got 204`).

## Commits & Verification
- `a4d017d`: Initial TDD RED commit (`CancellationRulesTest` added; failed due to `extractId` parsing `"101"` as reservation ID -> `404`).
- `ade478a`: Implementation commit (`Clock` bean, `X-Student-Id` / `X-User-Role`, 15-minute window -> `403`, `ADMIN` override, `409` on re-cancel, `srs.md` & `change-log.md`).
- `41d5d25`: Fixed `extractId` in `CancellationRulesTest` using Jackson `ObjectMapper` / `JsonNode`; full test suite passed (`45/45`, excluding `performance`).
- Follow-up commit: Added UI Student ID + Role (`STUDENT`/`ADMIN`) controls and headers in `index.html`, added default-role and missing/blank `X-Student-Id` (`403`) tests in `CancellationRulesTest`, updated `srs.md` `SR-11` status to `Implemented`, and added a note on `ReservationService#cancel(Long id)`.
