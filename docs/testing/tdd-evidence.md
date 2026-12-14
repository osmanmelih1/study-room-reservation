| Card | Member | Red commit | Green commit | What the red test showed |
|---|---|---|---|---|
| SRR-14..17 | Osman | 974f422 (first of 13 pairs) | e9a1ef0 | Domain, service and repository built in red/green pairs |
| SRR-18 | Osman | 7bd3730 | 2e5d6ab | Overlapping booking was not mapped to 409 |
| SRR-19 | İkranur | 434b2df | 7fa0d84 | Cancelling an unknown id did not throw |
| SRR-23 | Hayrunisa | 626ecb4 | ae71410 | Bookings outside opening hours were accepted |
| SRR-24 | Sema Nur | 86de817 | d8a70a3 | A 121-minute booking was accepted |
| SRR-27 | İkranur | 2829119 | 10c5730 | Cancel deleted the row instead of setting CANCELLED |
| SRR-33 | İkranur | f50acb9 | a095351 | Sunday booking returned 500 instead of 400 |
| SRR-34 | Osman | e63de2d | 3c81c5d | 10 simultaneous bookings: expected 1 but was 10 |
| SRR-39 | Hayrunisa | 03f84f8 | 0eb483a | DELETE /api/reservations/{id} returned 404 |
| SRR-42 | Osman | 726506b | e32d5f5 | /actuator/health returned 404 |