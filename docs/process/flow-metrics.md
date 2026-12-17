# Kanban Flow Metrics v3

- **Jira:** SRR-51 (v3), SRR-38 (v2), SRR-30 (v1) · **Owner:** Osman Melih Karadağ
- **Data source:** Jira status history of project SRR (read 2026-12-17 18:00 TR) and merge commits on `main`. All times Europe/Istanbul.
- **Period of v3 (week 3):** 2026-12-12 16:00 (end of v2) to 2026-12-17 18:00. Week-2 data (v2) is kept in Appendix B, week-1 data (v1) in Appendix A.
- Definitions are unchanged from v2 (Appendix B1). WIP limits: In Progress 4, Review 3 (since 2026-12-11 22:37).

## 1. Cycle time of cards finished in week 3

| Card | Type | Start → Done | Cycle time | Time in Review | PR | Note |
|---|---|---|---|---|---|---|
| SRR-38 | Metrics | 12-12 15:47 → 12-12 16:29 | 0.7 h | 0 h | #36 | Review full, done from In Progress |
| SRR-31 | Review doc | 12-12 15:46 → 12-12 16:38 | 0.9 h | 0.9 h | #35 | Card was in Backlog while PR #35 was worked on since 15:19, so real cycle time is longer |
| SRR-42 | Ops (TDD) | 12-12 16:03 → 12-12 16:46 | 0.7 h | 0 h | #37 | Review full, done from In Progress |
| SRR-39 | Code (TDD) | 12-12 16:16 → 12-12 16:59 | 0.7 h | 0.7 h | #38 | Backlog → Review: In Progress skipped, WIP breach (§3) |
| SRR-40 | Doc | 12-12 15:07 → 12-13 16:29 | 25.4 h | 0 h | #34 | Three rounds of changes requested while the card stayed In Progress |
| SRR-50 | Policy | 12-13 14:52 → 12-13 23:21 | 8.5 h | 8.5 h | #40 | |
| SRR-44 | NFR test | 12-13 16:30 → 12-13 23:23 | 6.9 h | 0 h | #41 | Review full at start (SRR-24, 26, 50), done from In Progress |
| SRR-26 | Doc | 12-10 04:40 → 12-14 13:57 | 105.3 h | 105.3 h | #28 | Approved 12-12, merged 12-14 13:56 (about 46 h after approval) |
| SRR-46 | Integration tests | 12-13 23:26 → 12-14 15:03 | 15.6 h | 15.5 h | #42 | |
| SRR-24 | Code (TDD) | 12-10 04:08 → 12-14 22:45 | 114.6 h | 105.5 h | #27 | Three rounds of changes requested; moved back to In Progress 12-14 13:57 (rule no. 4) |
| SRR-32 | Coverage / evidence | 12-14 14:43 → 12-14 23:14 | 8.5 h | 0 h | #43 | Review had free slots but was skipped |
| SRR-54 | Doc | 12-14 23:20 → 12-14 23:38 | 0.3 h | 0 h | #44 (+#45) | PR merged 8 min after it was opened; a follow-up PR #45 fixed wrong dates (§6) |
| SRR-45 | Tests + refactor | 12-15 18:38 → 12-15 19:15 | 0.6 h | 0.3 h | #47 | CI failed once (Maven Central 429, §6), re-run green |
| SRR-49 | Ops | 12-15 18:10 → 12-15 19:18 | 1.1 h | 0.7 h | #46 | |
| SRR-47 | Code (TDD) | 12-15 19:36 → 12-15 22:54 | 3.3 h | 2.9 h | #48 | |
| SRR-52 | Code (TDD, rule change) | 12-15 22:54 → 12-16 22:32 | 23.6 h | 19.9 h | #49 | Changes requested twice; card stayed in Review (rule no. 4 not applied) |
| SRR-48 | Acceptance tests | 12-17 01:57 → 12-17 17:48 | 15.9 h | 0.2 h | #50 | Back to In Progress 12 min after changes were requested (rule no. 4), then Done from In Progress |

**Summary:** 17 cards finished. **Median cycle time 6.9 h** (n = 17), down from 23.5 h in week 2 and 10.7 h in week 1. For the 12 cards that both started and finished in week 3 the median is **5.1 h**. The two long cards (SRR-24, SRR-26) were carried over from week 2 and waited mostly for their author, not for a reviewer.

## 2. Throughput

| Day | Cards to Done | Cards |
|---|---|---|
| Sat 12-12 (from 16:00) | 4 | SRR-38, 31, 42, 39 |
| Sun 12-13 | 3 | SRR-40, 50, 44 |
| Mon 12-14 | 5 | SRR-26, 46, 24, 32, 54 |
| Tue 12-15 | 3 | SRR-45, 49, 47 |
| Wed 12-16 | 1 | SRR-52 |
| Thu 12-17 (until 18:00) | 1 | SRR-48 |

Total: **17 cards in 5.1 days (≈ 3.3 per day)**, the same rate as week 2, but with no day at zero. The drop on 12-16/12-17 is expected: the planned development cards are finished and the remaining cards are reports (SRR-43, SRR-51), the acceptance session (SRR-53, planned 12-22) and the final package (SRR-55).

## 3. WIP over time and WIP breaches

- **In Progress** (limit 4): maximum 3 cards during the whole week, never full.
- **Review** (limit 3): maximum 3 cards except one breach:

| # | From → to | Duration | Cards in Review | How it ended |
|---|---|---|---|---|
| 6 | 12-12 16:16 → 16:38 | 22 min | 4: SRR-24, 26, 31, 39 | SRR-39 moved from Backlog directly to Review; ended when SRR-31 was merged |

(At 12-12 15:51 SRR-38 was put into a full Review column and taken back after 4 seconds; not counted.)

**One breach in 5.1 days (week 2: four).** After 12-13 14:00 the Review column never held more than 3 cards, and from 12-14 15:03 it held at most 1. The bottleneck of weeks 1–2 (full Review column, finished PRs waiting for a slot) is gone.

## 4. Work item age (open cards, 2026-12-17 18:00)

| Card | Status | Started | Age | Note |
|---|---|---|---|---|
| SRR-43 | In Progress (draft PR #39) | 12-12 16:49 | 121 h | Interim report; it collects the results of the whole week and is finished on 12-19 by plan. Its age is by design, but it occupies an In Progress slot all week. |
| SRR-51 | In Progress | 12-17 18:02 | 0 h | This document |
| SRR-53 | Ready | – | – | Acceptance session planned 12-22 with a real participant |
| SRR-55 | Backlog | – | – | Final package, 12-21 to 12-23 |

## 5. Effect of process improvements no. 3 and no. 4 (before / after)

Improvement no. 3 (Review limit 2 → 3, 2026-12-11 22:37) and no. 4 (Ready column and changes-requested rule, agreed by all four members on 2026-12-13 about 14:40, in `docs/kanban-policies.md` since PR #40, 2026-12-13 23:21).

| Measure | Week 2 (before) | Week 3 (after) |
|---|---|---|
| Review WIP breaches | 4 | 1 (on 12-12, before no. 4) |
| Median cycle time | 23.5 h | 6.9 h (5.1 h for cards started in week 3) |
| Cards pulled from Backlog without Ready | Common before the rule, e.g. SRR-20, 26, 39 (Backlog → Review) and SRR-31, 38, 40, 42, 43 (Backlog → In Progress) | **0 of 11** started after 12-13 14:40 (SRR-32, 44, 45, 46, 47, 48, 49, 50, 51, 52, 54) |
| PR merged on the day of its approval | not measured | **12 of 13** PRs approved after the rule (#27, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49, 50); exception #28 (approved 12-12, merged 12-14) |
| Changes requested → card back to In Progress | not a rule | **2 of 3**: SRR-24 (12-14 13:57), SRR-48 (12 min after the request); not done for SRR-52 (stayed 20 h in Review) |
| Cards that skipped Review | 10 of 16 | 6 of 17 (SRR-38, 42, 40, 44 because Review was full or became full; SRR-32 and SRR-54 although Review had free slots) |

**Result:** both improvements had the intended effect. The Ready rule was followed by every card after it was agreed, the Review column is no longer a queue, and merges happen on the day of approval, so cards no longer occupy Review while they wait for their author.

**Gap found:** after a card goes back to In Progress (rule no. 4), the policy does not say that it must return to Review when the fixes are pushed. SRR-24 and SRR-48 were moved from In Progress straight to Done, so their second review is not visible on the board.

## 6. New bottleneck: review quality, not review speed

With the waiting time gone, the problem moved to the quality of reviews. Four PRs were approved by the assigned reviewer although they had real problems, which were found later by another team member:

| PR | Card | Problem | How it was found |
|---|---|---|---|
| #44 | SRR-54 | Approved and merged 8 min after opening; SRS version history had dates that did not match git (v1.0, v1.1), SR-03/SR-08 marked Implemented without tests | Second review after merge; fixed in follow-up PR #45 |
| #49 | SRR-52 | Approved while the web page's Cancel button sent no headers (every UI cancel returned 403) and the team table in `tdd-evidence.md` had been deleted | Second reviewer ran the page code and the full diff; fixed in 3 more commits before merge |
| #49 | SRR-52 | The red commit failed for the wrong reason (test helper read `101` from `A101` as the id, all tests 404) | Second reviewer ran the red and green commits separately; documented honestly in `tdd-evidence.md` instead of rewriting history |
| #50 | SRR-48 | The "red" commit expected HTTP 202 on purpose, so it was not a real TDD cycle | Second reviewer read the red commit; documented in the PR, SRR-48 not listed as TDD evidence |

Two further quality problems came from tooling, not from the review: files written through PowerShell with backtick escapes contained control characters (`coverage.md` in #43, `tdd-evidence.md` in #49); both were fixed before merge.

**Other blocker:** DEF-02 (Maven Central HTTP 429 while `mvnw` downloads Maven inside `docker build`) happened again on 2026-12-15 in PR #47, three of three build retries failed; a manual re-run was green. Second occurrence after PR #29 (12-10).

## 7. Policy deviations found in the week-3 data

| Card | Deviation | Lesson |
|---|---|---|
| SRR-39 | Backlog → Review; In Progress and Ready skipped; Review over the limit for 22 min | Happened before rule no. 4; none after |
| SRR-31 | PR worked on while the card was in Backlog | Same |
| SRR-24 | Moved to Done and back to Review within 4 s on 12-12 16:59 | Check the card before moving |
| SRR-26 | Approved 12-12, merged 12-14 | Rule no. 4 (merge on the day of approval) came after the approval |
| SRR-52 | Changes requested twice, card stayed in Review | Apply rule no. 4 also for follow-up review rounds |
| SRR-24, SRR-48 | In Progress → Done after the second review | Add to the policy: back to Review when the fixes are pushed |
| SRR-32, SRR-54 | Review skipped although Review had free slots | Move to Review when the PR is opened |

## 8. Process improvements (before / after)

| # | Date | Before | After | Effect (measured in this document) |
|---|---|---|---|---|
| 1 | 2026-12-06 | 1 approval only, no CI check | 1 approval + green `build-and-test`, stale approvals dismissed | Still working: approvals of #49 and #50 were reset by new commits, so the final version was reviewed again |
| 2 | 2026-12-06 | No review rule | Review-first rule | Replaced by no. 4 |
| 3 | 2026-12-11 | Review limit 2 | Review limit 3 | 1 breach in week 3 (4 in week 2) |
| 4 | 2026-12-13 | Work pulled from Backlog; cards waited in Review for their author | Ready column, pull only from Ready, changes requested → In Progress, merge on the day of approval | 0 cards pulled without Ready, 12 of 13 PRs merged on approval day, median cycle time 6.9 h (§5) |

**Proposed next action (improvement no. 5, to be agreed in the team chat):** a short review checklist in `docs/kanban-policies.md`: the reviewer (1) runs the tests locally or checks the CI log, (2) opens every changed file, including documents, (3) for a TDD PR runs the red commit and checks that it fails for the reason the test describes, and (4) for UI changes opens the page. Plus the policy gap from §5: a card goes back to Review when the fixes for requested changes are pushed. Effect to be checked in the final report (number of follow-up fixes after approval).

## 9. Week 1 vs week 2 vs week 3

| Metric | Week 1 (v1) | Week 2 (v2) | Week 3 (v3) |
|---|---|---|---|
| Cards finished | 15 in 7 days (2.1/day) | 16 in 4.9 days (3.3/day) | 17 in 5.1 days (3.3/day) |
| Median cycle time | 10.7 h (n = 13) | 23.5 h (n = 16) | 6.9 h (n = 17) |
| Review WIP breaches | 1 | 4 | 1 |
| Cards that skipped Review | 1 | 10 | 6 |
| Longest time in Review | 63.4 h (SRR-7) | 93.0 h (SRR-23) | 105.5 h (SRR-24, carried over from week 2) / 19.9 h for cards started in week 3 |
| Main bottleneck | Review speed | Review capacity and one reviewer | Review quality |

---

# Appendix B: Week 2 data (v2, 2026-12-07 19:00 to 2026-12-12 16:00)

### B1. Definitions

| Metric | Definition used in this project |
|---|---|
| WIP | Number of cards in *In Progress* and *Review* at a point in time. Limits: In Progress 4; Review 2 until 2026-12-11 22:37, **3 since then** (see §8, improvement #3). |
| Cycle time | From the moment a card first enters **In Progress** (or Review, if it skipped In Progress) until it enters **Done** (Done = PR merged). |
| Throughput | Number of cards that entered **Done** per day. |
| Work item age | For an unfinished card: time since it first entered In Progress (or Review). |
| WIP breach | A moment when a column holds more cards than its limit. |
| Hidden review wait | Time a finished pull request waited for review or merge while its card was **not** in Review (from the last commit of the PR to the merge). |

### B2. Cycle time of cards finished in week 2

| Card | Type | Start → Done | Cycle time | Time in Review column | Note |
|---|---|---|---|---|---|
| SRR-18 | Code (TDD) | 12-06 13:58 → 12-07 23:52 | 33.9 h | 25.9 h | PR #16 |
| SRR-28 | Doc | 12-06 22:03 → 12-08 00:05 | 26.0 h | 0 h | PR #18 waited 25.9 h while the card stayed In Progress (Review full) |
| SRR-30 | Doc | 12-07 19:16 → 12-08 01:48 | 6.5 h | 0 h | PR #19 |
| SRR-21 | UML | 12-07 23:39 → 12-08 21:46 | 22.1 h | 22.0 h | Merged 12:53, card moved to Done 8.9 h later |
| SRR-22 | UML | 12-07 23:48 → 12-08 23:10 | 23.4 h | 1.5 h | Moved back to In Progress after a WIP breach (§4) |
| SRR-27 | Code (TDD) | 12-08 00:10 → 12-08 21:46 | 21.6 h | 0 h | Merged 12:53, card moved to Done 8.9 h later |
| SRR-25 | Doc (SRS) | 12-08 00:26 → 12-08 13:04 | 12.6 h | 0 h | PR #23 |
| SRR-34 | Code (TDD) | 12-08 23:43 → 12-09 01:09 | 1.4 h | 0 h | PR #25 |
| SRR-29 | Doc | 12-08 12:56 → 12-10 12:59 | 48.1 h | 37.3 h | PR #24 |
| SRR-23 | Code (TDD) | 12-06 16:20 → 12-10 13:18 | 93.0 h | 93.0 h | PR #17, entered Review from Ready |
| SRR-35 | Ops | 12-09 13:50 → 12-10 13:20 | 23.5 h | 0 h | PR #26 waited 23.4 h while the card stayed In Progress |
| SRR-41 | Doc | 12-11 22:38 → 12-12 14:55 | 16.3 h | 0 h | PR #31 |
| SRR-33 | Code (TDD) | 12-10 03:16 → 12-12 15:25 | 60.2 h | 0 h | First commit only on 12-12 14:51 (waited for SRR-23, then idle); red → green → merge took 32 min |
| SRR-36 | Doc | 12-10 13:44 → 12-12 15:25 | 49.7 h | 16.8 h | PR #29 waited 33 h In Progress before it could enter Review |
| SRR-20 | Code | 12-11 22:19 → 12-12 15:28 | 17.2 h | 0.3 h | Work was done while the card was in Backlog (§7) |
| SRR-37 | CI | 12-10 14:16 → 12-12 15:38 | 49.4 h | 0 h | PR #30 waited 49.3 h while the card stayed In Progress |

**Summary:** 16 cards finished. **Median cycle time 23.5 h** (n = 16), up from 10.7 h in week 1. Cards that were worked on in one sitting and reviewed at once (SRR-34, SRR-30) took 1–7 h. Every card above 40 h spent most of its time as a finished pull request waiting for a reviewer or for a free Review slot, or (SRR-33) waiting before work started.

### B3. Throughput

| Day | Cards to Done | Cards |
|---|---|---|
| Mon 12-07 (from 19:00) | 1 | SRR-18 |
| Tue 12-08 | 6 | SRR-28, 30, 25, 21, 27, 22 |
| Wed 12-09 | 1 | SRR-34 |
| Thu 12-10 | 3 | SRR-29, 23, 35 |
| Fri 12-11 | 0 | – |
| Sat 12-12 (until 16:00) | 5 | SRR-41, 33, 36, 20, 37 |

Total: **16 cards in 4.9 days (≈ 3.3 per day)**, week 1: 15 cards in 7 days (≈ 2.1 per day). Throughput comes in bursts on the days the team does reviews and merges together (12-08, 12-12). On 12-11 no card was finished although four pull requests (#27, #28, #29, #30) were open.

### B4. WIP over time and WIP breaches

Review column (limit 2 until 2026-12-11 22:37, then 3):

| # | From → to | Duration | Cards in Review | How it ended |
|---|---|---|---|---|
| 1 | 12-06 16:20 → 21:56 | 5.6 h | 3: SRR-9, 10, 23 | PR #15 and #14 reviewed and merged (already in v1) |
| 2 | 12-07 23:47 → 23:52 | 5 min | 3: SRR-18, 21, 23 | PR #16 merged |
| 3 | 12-07 23:56 → 12-08 00:01 | 5 min | 3: SRR-21, 22, 23 | SRR-22 moved back to In Progress after a reminder |
| 4 | 12-10 04:29 → 13:18 | 8.8 h | 3, then **4**: SRR-23, 24, 26, 29 | PR #24 and #17 merged |
| 5 | 12-11 22:19 → 22:38 | 19 min | 3: SRR-20, 24, 26 | SRR-20 moved back to In Progress; limit raised to 3 at 22:37 |

**Five Review breaches in six days (1 in v1, 4 new); none since the limit was raised** (12-11 22:37 → 12-12 16:00, maximum 3 cards in Review).

In Progress never went above its limit of 4. It reached 4/4 four times (12-08 00:26, 12-08 12:56, 12-11 22:38, 12-12 15:07). On 12-12 15:07 the board was full (In Progress 4/4: SRR-20, 33, 37, 40; Review 3/3: SRR-24, 26, 36) although three of the four In Progress cards were finished pull requests waiting for a review. Nobody could pull new work (SRR-38 had to wait) until reviews were done.

### B5. Work item age (open cards, 2026-12-12 16:00)

| Card | Status | Started | Age | Waiting for |
|---|---|---|---|---|
| SRR-24 | Review (PR #27) | 12-10 04:08 | 59.9 h | The author: changes requested twice (12-10, 12-11) |
| SRR-26 | Review (PR #28) | 12-10 04:40 | 59.3 h | The author: approved on 12-12, not merged yet |
| SRR-40 | In Progress (PR #34) | 12-12 15:07 | 0.9 h | The author: changes requested |
| SRR-31 | Backlog (PR #35 open since 12-12 15:19) | – | – | The author: changes requested; card not moved (§7) |

Both cards in Review are no longer waiting for a reviewer but for their author. They still use two of the three Review slots.

### B6. Bottleneck analysis

**The bottleneck is still Review, but its cause changed during the week.**

1. **Hidden review queue (12-07 to 12-11).** With a Review limit of 2, finished pull requests often could not enter Review, so their cards stayed In Progress and were moved straight to Done after the merge. 10 of the 16 cards finished in week 2 skipped the Review column. Their waiting time is not visible on the board:

| Card | PR | Last commit → merge | Card while waiting |
|---|---|---|---|
| SRR-28 | #18 | 25.9 h | In Progress |
| SRR-27 | #22 | 12.6 h | In Progress |
| SRR-30 | #19 | 6.5 h | In Progress |
| SRR-34 | #25 | 1.4 h | In Progress |
| SRR-35 | #26 | 23.4 h | In Progress |
| SRR-36 | #29 | 33 h (then 16.8 h in Review) | In Progress |
| SRR-37 | #30 | 49.3 h | In Progress |
| SRR-41 | #31 | 16.3 h (after the last fix) | In Progress |
| SRR-20 | #32 | 17.2 h | In Progress |
| SRR-33 | #33 | 0.4 h | In Progress |

2. **Reviews queued on one person.** By the weekly rotation, Sema Nur was the reviewer of four PRs in a row (#17 and #24, then #29 and #30). The team chose to wait for her instead of moving the reviews. PR #17 waited 93 h, PR #24 48 h and PR #29/#30 about 49 h. On 12-12 the reviews of #29 and #30 were moved to Hayrunisa and both were merged within hours. One review (PR #30, "changes requested" for lines that the PR had already removed) was dismissed after a second reviewer approved.
3. **Waiting for the author (12-11 on).** After the limit change, Review is full again, but with cards waiting for their authors (SRR-24 changes requested, SRR-26 approved but not merged), not for reviewers.

**Other blocker:** the first CI run of PR #29 failed because Maven Central answered 429 (too many requests) while the Maven Wrapper downloaded Maven inside `docker build`. A re-run was green; SRR-37 added a retry so a transient failure does not block a review.

### B7. Policy deviations found in the week-2 data

| Card | Deviation | Lesson |
|---|---|---|
| 10 cards (§6) | In Progress → Done; Review column skipped while the PR was in review on GitHub | Caused by the Review limit of 2; see improvement #3 |
| SRR-21, SRR-27 | Merged at 12-08 12:53, moved to Done 8.9 h later | Move the card in the same minute as the merge |
| SRR-20, SRR-26 | Backlog → Review; In Progress skipped, work was done while the card was in Backlog | Start time unknown; move the card when work starts |
| SRR-23 | Ready → Review (already in v1) | Same lesson |
| SRR-33 | In Progress for 2 days before the first commit (waited for SRR-23, then idle) | Pull a card only when it can be worked on now |
| SRR-31 | PR #35 opened while the card is still in Backlog | Card must mirror the PR state |
| SRR-22, SRR-20 | Moved to Review over the limit, then moved back | Check the column count before moving a card |

### B8. Process improvements (before / after)

| # | Date | Before | After | Evidence | Effect |
|---|---|---|---|---|---|
| 1 | 2026-12-06 23:07 | `main` required 1 approval only; approvals stayed valid after new commits; CI not required | 1 approval + passing `build-and-test` check required; stale approvals dismissed | Branch protection settings (screenshot 12-06), PR #14 history | Since then every merge had a green CI run; approvals were reset after new commits (for example PR #17 was approved again after the merge-conflict fix), so the reviewer checked the final version |
| 2 | 2026-12-06 | Reviews done when someone had time | Review-first rule; review age tracked here | v1 §5 | **Not met:** target "no card waits more than 24 h in Review" was missed by SRR-18 (25.9 h), SRR-29 (37.3 h), SRR-23 (93.0 h) and by five hidden waits over 24 h (§6) |
| 3 | 2026-12-11 22:37 | Review WIP limit 2 | **Review WIP limit 3** (changed in Jira by Osman, agreed by the whole team in the team chat) | Breaches #1–#5 in §4; 10 cards skipping Review (§6) | First 17 h: no breach, SRR-36 entered Review normally. Too early to judge: to be measured again in the interim report (SRR-43) |

**Proposed next action (not yet agreed by the team):** a card whose PR gets *changes requested* goes back to In Progress, and the author merges on the same day as the approval. This keeps Review slots for work that waits for a reviewer (SRR-24 and SRR-26 in §5). The team decides in the chat; if accepted, it will be added to `docs/kanban-policies.md`.

### B9. Week 1 vs week 2

| Metric | Week 1 (v1) | Week 2 (v2) |
|---|---|---|
| Cards finished | 15 in 7 days (2.1/day) | 16 in 4.9 days (3.3/day) |
| Median cycle time | 10.7 h (n = 13) | 23.5 h (n = 16) |
| Review WIP breaches | 1 | 4 (+0 after the limit change) |
| Cards that skipped Review | 1 (SRR-8) | 10 |
| Longest time in Review | 63.4 h (SRR-7) | 93.0 h (SRR-23) |

More cards were finished, but each card took longer because more work was in the system at the same time and reviews did not keep up. The data supports the limit change (#3) and the proposed rule above.

---

# Appendix A: Week 1 data (v1, 2026-12-01 to 2026-12-07)

### A2. Cycle time of finished cards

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

### A3. Throughput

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

### A4. Work item age (open cards, 2026-12-07 19:00)

| Card | Status | Started | Age |
|---|---|---|---|
| SRR-23 | Review (PR #17) | 12-06 16:20 | 26.7 h |
| SRR-18 | Review (PR #16) | 12-06 13:58 | 29.0 h (21 h in Review) |
| SRR-28 | In Progress, PR #18 open, waiting for a Review slot | 12-06 22:03 | 21.0 h |

All three are finished work waiting for a reviewer.

### A5. Bottleneck and action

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

### A6. Policy deviations found in the data

| Card | Deviation | Lesson |
|---|---|---|
| SRR-6, SRR-19 | Moved to Done before the PR was merged, then back to Review | Rule since 12-04: Done only after merge |
| SRR-8 | In Progress → Done directly; Review state skipped (PR #11 was reviewed on GitHub) | Board must mirror the PR state |
| SRR-23 | Ready → Review; In Progress skipped | Move the card to In Progress when work starts, otherwise cycle time cannot be measured |

### A7. Process improvements (before / after)

| # | Date | Before | After | Evidence |
|---|---|---|---|---|
| 1 | 2026-12-06 | `main` required 1 approval only; an approval stayed valid after new commits (PR #14 was approved before the survey results were added); CI was not required | `main` requires 1 approval + passing `build-and-test` check; approvals are dismissed when new commits are pushed | GitHub branch protection settings (screenshot 12-06 23:07), PR #14 history |
| 2 | 2026-12-06 | Reviews were done when someone had time; Review column breached its limit | Review-first rule; review age tracked in this file | Section 5; to be confirmed in v2 |
