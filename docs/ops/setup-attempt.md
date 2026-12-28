# Independent Setup Attempt — SRR-63

- **Date:** 2026-12-25 (re-verified on 2026-12-27)
- **Tester:** Hayrunisa Öztürk (independent setup check — did not set up Docker originally)
- **Target version:** `v1.0.0` (tag on commit `ba696e8`, merge of PR #60)
- **Machine / Environment:** Windows (PowerShell), Java 25.0.1, Docker not installed
- **Guides followed:** `README.md`, `docs/setup.md`
- **Total duration:** ~10 minutes

## Steps Executed

1. Cloned the repository into a clean folder outside the working directory and checked out the `v1.0.0` tag:
   ```powershell
   cd C:\Users\HAYRUNNİSA\Desktop
   git clone [https://github.com/osmanmelih1/study-room-reservation.git](https://github.com/osmanmelih1/study-room-reservation.git) srr-setup-test
   cd srr-setup-test
   git checkout v1.0.0
