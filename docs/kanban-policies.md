# Kanban Policies
Workflow

Backlog: all identified work items, not yet refined.

Ready: refined, has acceptance criteria, can be started.

In Progress: someone is actively working on it.

Review: pull request opened, waiting for a teammate's review.

Done: reviewed, tests pass, merged into main.

WIP limits

In Progress: max 4 (one item per member), Review: max 3 (raised from 2 on 2026-12-11 22:37 after five WIP breaches in the Review column; see docs/process/flow-metrics.md, section 8).

Reason: limit multitasking and make sure reviews are not delayed.

Definition of Ready

Clear title and description, acceptance criteria written, owner assigned.

Definition of Done

Code and tests written, all tests pass in CI, PR approved by one teammate, merged into main, card moved to Done.

Pull policy

Members pull new work themselves only when they have capacity under WIP limits.

Finishing and reviewing work comes before starting new work.

Review policy

Every PR needs one approving review from a teammate who is not the author. The author merges with "Create a merge commit" after approval and green CI, then moves the card to Done.

Review rotation changes every week (Monday). Week of 2026-12-07 to 2026-12-13: Osman -> Sema Nur -> Hayrunisa -> İkranur -> Osman (author -> reviewer). Previous rotation (2026-12-01 to 2026-12-06): Osman -> İkranur -> Hayrunisa -> Sema Nur -> Osman.

If the rotation reviewer already has 2 open reviews, the review goes to the next person in the rotation.
