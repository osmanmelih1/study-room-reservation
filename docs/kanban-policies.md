# Kanban Policies
Workflow

Backlog: all identified work items, not yet refined.

Ready: refined, has acceptance criteria, its dependencies are merged, can be started. New work is pulled only from Ready.

In Progress: someone is actively working on it.

Review: pull request opened, waiting for a teammate's review.

Done: reviewed, tests pass, merged into main.

WIP limits

In Progress: max 4 (one item per member), Review: max 3 (raised from 2 on 2026-12-11 22:37 after five WIP breaches in the Review column; see docs/process/flow-metrics.md, section 8).

Reason: limit multitasking and make sure reviews are not delayed.

Definition of Ready

Clear title and description (goal, what to do, depends on, Definition of Done, how to test), owner assigned, and every card it depends on is merged into main. Only then may the card move from Backlog to Ready.

Definition of Done

Code and tests written, all tests pass in CI, PR approved by one teammate, merged into main, card moved to Done.

Pull policy

Members pull new work themselves only when they have capacity under WIP limits.

Finishing and reviewing work comes before starting new work.

New work is pulled only from the Ready column, never directly from Backlog.

Review policy

Every PR needs one approving review from a teammate who is not the author. The author merges with "Create a merge commit" after approval and green CI, then moves the card to Done.

Review rotation changes every week (Monday). Week of 2026-12-21 to 2026-12-27: Osman <-> İkranur, Hayrunisa <-> Sema Nur. Previous rotations: 2026-12-14 to 2026-12-20 (agreed in the team chat on 2026-12-13): Osman -> Hayrunisa, Hayrunisa -> Osman, İkranur -> Sema Nur, Sema Nur -> İkranur (author -> reviewer; pairs that had not reviewed each other yet); 2026-12-07 to 2026-12-13: Osman -> Sema Nur -> Hayrunisa -> İkranur -> Osman; 2026-12-01 to 2026-12-06: Osman -> İkranur -> Hayrunisa -> Sema Nur -> Osman.

If the rotation reviewer already has 2 open reviews, the review goes to the next person in the rotation.

If a reviewer requests changes, the author moves the card back from Review to In Progress. After the fixes are pushed, the author moves the card back to Review and requests a re-review. When the PR is approved, the author merges it on the same day and moves the card to Done, so approved work does not wait in the Review column.

Review checklist

Before approving a PR, the reviewer:
1. runs the tests locally or checks that the CI build-and-test check is green on the latest commit;
2. opens every changed file in "Files changed", not only the description;
3. for a TDD card, checks out the RED commit and confirms that the new test fails for the expected reason;
4. if the UI changed, opens the page and tries the changed action.
The approval comment says which of these steps were done.

Policy changes

2026-12-13: process improvement #4 (SRR-50), agreed by all four members in the team chat. Added the Ready-column rule (dependencies merged before Ready, pull only from Ready) and the changes-requested rule (card back to In Progress, merge on the day of approval). Reason: in week 2, 10 of 16 cards skipped the Review column and approved PRs waited for their authors to merge (see docs/process/flow-metrics.md). The effect is measured in flow metrics v3 (SRR-51).

2026-12-17: process improvement #5 (SRR-51), agreed by all four members in the team chat. Added the review checklist and the rule that a card goes back to Review after the fixes are pushed. Reason: in week 3, PRs #44, #49 and #50 were approved with problems that were found only afterwards, and SRR-48 stayed in In Progress after its fixes (see docs/process/flow-metrics.md, sections 5 and 6). The effect is measured in the final report (SRR-55).
