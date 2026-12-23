# Linguize

## Design and code

The app is the truth. `design/` holds a prototype of every screen, shown on a claude.ai canvas. The steps are in
[design/RUNBOOK.md](design/RUNBOOK.md). Do only as much of them as the change needs:

- **Bug fix:** fix it in the app. If a screen then looks or reads differently, change its prototype in the same branch and
  compare only that screen. If not, leave the prototypes alone.
- **New feature or redesign:** design it on the canvas first, and build it once the owner agrees. A new screen always needs
  a prototype.
- **Wording, colours, sizes or motion changed:** run `python3 scripts/design/generate.py`, then
  `python3 scripts/design/check_boards.py`. Both take about a second, and CI fails without them.
- **Canvas:** update it when the owner asks or is about to look at it, not after every fix.
- **Comparing every screen** (about 10 minutes): once, before a branch that changes screens goes to `main`, which releases it.
