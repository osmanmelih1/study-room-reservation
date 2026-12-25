# Controlled Fault Injection — 120-Minute Maximum Duration Rule (SRR-62)

- **Date:** 2026-12-25
- **Author:** Sema Nur Yağcı
- **Target rule:** SR-04 / Maximum 120-minute reservation duration (`ReservationService.java`, line 24)
- **Command used:** `.\mvnw.cmd -B test -DexcludedGroups=performance`

## 1. Fault Injected (Temporary, NOT Committed)
In `src/main/java/com/group25/reservation/ReservationService.java` (line 24), the constant was temporarily changed to simulate a regression:

```java
// Original
private static final long MAX_DURATION_MINUTES = 120;

// Injected fault (temporary)
private static final long MAX_DURATION_MINUTES = 180;
```

## 2. Observed Failure (RED)
Running the non-performance test suite with the injected fault immediately caught the regression:

- **Failing test:** `com.group25.reservation.ReservationServiceTest.rejectsDurationExceeding120Minutes` (line 141)
- **Summary line:** `Tests run: 54, Failures: 1, Errors: 0, Skipped: 0`
- **Build status:** `BUILD FAILURE` (Total time: 19.145 s, Finished at: 2026-12-25T05:29:48+03:00)
- **Exact error output:**

```text
[ERROR] Failures:
[ERROR]   ReservationServiceTest.rejectsDurationExceeding120Minutes:141 Expected java.lang.IllegalArgumentException to be thrown, but nothing was thrown.
[INFO]
[ERROR] Tests run: 54, Failures: 1, Errors: 0, Skipped: 0
```

## 3. Reversion & Verification (GREEN)
The temporary fault was reverted immediately with:

```powershell
git checkout -- src/main/java/com/group25/reservation/ReservationService.java
```

No production code changes are included in this branch. Re-running `.\mvnw.cmd -B test -DexcludedGroups=performance` confirmed all 54 tests pass again:

- **Summary line:** `Tests run: 54, Failures: 0, Errors: 0, Skipped: 0`
- **Build status:** `BUILD SUCCESS` (Total time: 19.282 s, Finished at: 2026-12-25T05:31:07+03:00)

## 4. Conclusion
The automated test suite reliably detects regressions in the 120-minute maximum reservation duration rule.
