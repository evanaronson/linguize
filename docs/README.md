# Documentation

Start with the [project README](../README.md) for installation, local builds, and releases.

| Document | Use it for |
|---|---|
| [Architecture](architecture.md) | Package ownership, dependency direction, repository navigation, and how to extend the app |
| [Shared components](components.md) | What screens are built from, the named colours, sizes and alphas, and how to add a component |
| [Testing](testing.md) | Running the regressions, composing Compose UI tests on their own frame clock, and drawing screens to compare |
| [Bonanza behavior contracts](bonanza-contracts.md) | Preservation tests, opt-in known-defect contracts, and the baseline for cleanup |
| [Words query-to-export review](words-query-export-review.md) | Scoped architecture review, repeated work, and boundaries for the next cleanup |
| [Chat cleanup review](chat-cleanup-review.md) | Full-path review, implemented reductions, and preserved save/navigation contracts |
| [History today](history.md) | What is recorded, decision meanings, reuse, replay, storage, and evidence limits |
| [Accessibility shortcut reliability](accessibility-spec.md) | Current lookup and replacement contracts, plus the handset evidence behind them |
| [Information hierarchy](information-hierarchy/spec.md) | Everything you can see in the app and where it lives: every screen, part, text, button, message and state |
| [Copy style](copy-style.md) | English wording for screens, toasts, platform labels, and screen readers |
| [Localization](localization.md) | Android resource conventions and locale-aware display |
| [Checker repair](checker-repair-plan.md) | Implemented edit construction, atomicity, rejection and input contracts |
| [Scoring and writing preferences](scoring-v1.md) | Ratings, per-language profiles and shared inline clarification |
| [Evaluating checks](../eval/README.md) | Curated cases, running the model eval, and interpreting its results |

The [October 2026 History design](archive/history-design-2026-10.md) is an archive.
It preserves migration and design rationale; it does not define current behavior.

The shipped [prompt](../app/src/main/assets/check_prompt.md) and
[answer schema](../app/src/main/assets/check_schema.json) live with the Android app.
The eval reads those same assets. [Brand sources and SVGs](../brand/) are design
deliverables; Android uses the vector drawables in
[app/src/main/res/drawable/](../app/src/main/res/drawable/).
