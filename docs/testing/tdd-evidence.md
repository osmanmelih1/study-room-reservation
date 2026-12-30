| Card | Member | Red commit | Green commit | What the red test showed |
|---|---|---|---|---|
| SRR-14..17 | Osman | 974f422 (first of 13 pairs) | e9a1ef0 | Domain, service and repository built in red/green pairs |
| SRR-18 | Osman | 7bd3730 | 2e5d6ab | Overlapping booking was not mapped to 409 |
| SRR-19 | İkranur | 434b2df | 7fa0d84 | Cancelling an unknown id did not throw |
| SRR-23 | Hayrunisa | 626ecb4 | ae71410 | Bookings outside opening hours were accepted |
| SRR-24 | Sema Nur | 86de817 | d8a70a3 | A 121-minute booking was accepted |
| SRR-27 | İkranur | 2829119 | 10c5730 | `ReservationStatus` (with `CANCELLED`) did not exist yet, so the updated tests did not compile |
| SRR-33 | İkranur | f50acb9 | a095351 | Sunday booking returned 500 instead of 400 |
| SRR-34 | Osman | e63de2d | 3c81c5d | 10 simultaneous bookings: expected 1 but was 10 |
| SRR-39 | Hayrunisa | 03f84f8 | 0eb483a | DELETE /api/reservations/{id} returned 404 |
| SRR-42 | Osman | 726506b | e32d5f5 | /actuator/health returned 404 |
| SRR-58 | Hayrunisa | 4b725d7 | ae7dfd0 | Lab booking outside Mon-Fri 09:00-18:00 or on weekend allowed instead of returning 400 |

### SRR-52 (Cancellation Rules)
| Step / Commit | Scope | Expected / Observed Result |
|---|---|---|
| RED (`a4d017d`) | `CancellationRulesTest` | All 5 tests failed with `404` due to `extractId()` picking `"101"` from `"A101"`/`"S101"` instead of the JSON `id` field |
| GREEN (`ade478a`) | `ReservationService`, `ReservationController`, `App`, `srs.md`, `change-log.md` | Same 5 tests still returned `404` until `extractId()` was fixed; 40/45 other tests passed |
| Fix (`41d5d25`) | `CancellationRulesTest` | Fixed `extractId()` with Jackson `JsonNode`; 45/45 tests passed |
| Follow-up (`f2e775c`, `f6f3628`, `21e94d6`) | `index.html`, `CancellationRulesTest`, `srs.md`, `tdd-evidence.md` | Added default-role and missing/blank `X-Student-Id` (`403`) tests, `srs.md` `SR-11` -> `Implemented`, UI headers, and honest TDD audit; 47/47 tests passed |

**Honest Audit Note (No History Rewrite):** Initial failures in `a4d017d` and `ade478a` were caused by the `extractId` test bug (`"101"`), not by the missing rules. Against pre-feature code with the corrected test, 3 rule tests fail as intended (`expected 403/409, got 204`).