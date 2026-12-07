# Kanban Flow Metrics v1

- **Jira:** SRR-30 · **Owner:** Osman Melih Karadağ
- **Data source:** Jira status history of project SRR (exported 2026-12-07 19:00 TR). All times Europe/Istanbul.
- **Period:** 2026-12-01 (real project start) to 2026-12-07.

## 1. Definitions

| Metric | Definition used in this project |
|---|---|
| WIP | Number of cards in *In Progress* and *Review* at a point in time. Limits: In Progress 4, Review 2. |
| Cycle time | From the moment a card first enters **In Progress** until it enters **Done** (Done = PR merged, per Definition of Done). |
| Throughput | Number of cards that entered **Done** per day. |
| Work item age | For an unfinished card: time since it first entered In Progress (or Review, if it skipped In Progress). |

## 2. Cycle time of finished cards

| Card | Type | In Progress → Done | Cycle time | Of which waiting in Review |
|---|---|---|---|---|
| SRR-4 | Setup | 12-01 17:46 → 12-01 18:22 | 0.6 h | 0.2 h |
| SRR-5 | CI | 12-01 18:26 → 12-02 14:11 | 19.8 h | 19.7 h |
| SRR-11 | UML | 12-03 01:18 → 12-03 02:00 | 0.7 h | 0.2 h |
| SRR-12 | Doc | 12-02 14:30 → 12-03 01:10 | 10.7 h | 10.3 h |
| SRR-13 | Code | 12-02 14:21 → 12-03 01:28 | 11.1 h | 10.3 h |
| SRR-14 | Code (TDD) | 12-03 12:56 → 12-03 13:39 | 0.7 h | 0.5 h |
| SRR-15 | Code (TDD) | 12-03 13:16 → 12-03 13:39 | 0.4 h | 0.2 h |
| SRR-16 | Code (TDD) | 12-03 13:42 → 12-03 13:55 | 0.2 h | 0.1 h |
| SRR-17 | Code (TDD) | 12-04 12:43 → 12-04 13:42 | 1.0 h | 0.8 h |
| SRR-7 | Doc | ≤12-04 00:41 → 12-06 16:05 | ≥ 63.4 h | 63.4 h |
| SRR-8 | Doc | 12-04 00:43 → 12-06 16:08 | 63.4 h | (moved to Done without Review state, see §6) |
| SRR-9 | Survey | 12-05 00:35 → 12-06 22:00 | 45.4 h | 5.7 h (waited for 17 responses while In Progress) |
| SRR-10 | Doc | 12-05 01:38 → 12-06 21:56 | 44.3 h | 44.2 h |

SRR-6 and SRR-19 are excluded: their history shows a move to Done before review/merge, then back to Review, so their start time is not reliable.

**Summary:** median cycle time 10.7 h (n = 13). Code cards done in one sitting finished in under 1.1 h; documentation cards that waited for a reviewer took 44–63 h. **Most of the cycle time is waiting in Review, not working.**

## 3. Throughput

| Day | Cards to Done | Cards |
|---|---|---|
| Tue 12-01 | 1 | SRR-4 |
| Wed 12-02 | 2 | SRR-5, SRR-6 |
| Thu 12-03 | 6 | SRR-11, 12, 13, 14, 15, 16 |
| Fri 12-04 | 2 | SRR-17, SRR-19 |
| Sat 12-05 | 0 | – |
| Sun 12-06 | 4 | SRR-7, 8, 9, 10 |
| Mon 12-07 (until 19:00) | 0 | – |

Total: 15 cards in 7 days (≈ 2.1 per day). The zero on 12-05 is the day the Review column was full and no review happened.

## 4. Work item age (open cards, 2026-12-07 19:00)

| Card | Status | Started | Age |
|---|---|---|---|
| SRR-23 | Review (PR #17) | 12-06 16:20 | 26.7 h |
| SRR-18 | Review (PR #16) | 12-06 13:58 | 29.0 h (21 h in Review) |
| SRR-28 | In Progress, PR #18 open, waiting for a Review slot | 12-06 22:03 | 21.0 h |

All three are finished work waiting for a reviewer.

## 5. Bottleneck and action

**Observed bottleneck: Review.**
- SRR-7 waited 63 h in Review (PR #10, opened 12-04 00:41, merged 12-06 16:03).
- SRR-10 waited 44 h in Review.
- SRR-8 was finished on 12-04 14:48 but could not enter Review because the column was at its limit (SRR-7 + SRR-10).
- On 12-06 evening the Review column held **3 cards (SRR-9, SRR-10, SRR-23) against a limit of 2: a WIP breach.**

**Actions taken (12-06):**
1. Review-first rule announced in the team chat: before starting a new card, finish the reviews assigned to you (rotation Osman → İkranur → Hayrunisa → Sema Nur → Osman).
2. The breach was cleared the same evening by reviewing and merging PR #15 and PR #14 (Review back to 2: SRR-18, SRR-23).
3. Branch protection on `main` changed (see §7).

**Effect:** to be measured in v2 (target: no card waits more than 24 h in Review).

## 6. Policy deviations found in the data

| Card | Deviation | Lesson |
|---|---|---|
| SRR-6, SRR-19 | Moved to Done before the PR was merged, then back to Review | Rule since 12-04: Done only after merge |
| SRR-8 | In Progress → Done directly; Review state skipped (PR #11 was reviewed on GitHub) | Board must mirror the PR state |
| SRR-23 | Ready → Review; In Progress skipped | Move the card to In Progress when work starts, otherwise cycle time cannot be measured |

## 7. Process improvements (before / after)

| # | Date | Before | After | Evidence |
|---|---|---|---|---|
| 1 | 2026-12-06 | `main` required 1 approval only; an approval stayed valid after new commits (PR #14 was approved before the survey results were added); CI was not required | `main` requires 1 approval + passing `build-and-test` check; approvals are dismissed when new commits are pushed | GitHub branch protection settings (screenshot 12-06 23:07), PR #14 history |
| 2 | 2026-12-06 | Reviews were done when someone had time; Review column breached its limit | Review-first rule; review age tracked in this file | Section 5; to be confirmed in v2 |
