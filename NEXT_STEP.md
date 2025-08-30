# CURRENT STEP

## Step name
Step 6 — End-to-end MVP: create → edit section → export (in-memory repos)

## Why
Prove the full MVVM chain works without Room/Networking: View → ViewModel → UseCases → InMemory repos → back to UI. This locks our baseline before adding persistence, templates preview UI, and import.

## Acceptance
- [ ] App builds without errors
- [ ] Editor opens with “No CV loaded” state
- [ ] Tapping **Create CV** shows sections (Summary, Experience, Education, Skills)
- [ ] Adding/removing a skill updates UI instantly
- [ ] Tapping **Export** triggers a snackbar with bytes size (PDF placeholder)
- [ ] `scripts/status.sh` shows ◐/✔ for DI, VM, Editor, Repos, Exporters

## Notes / Diff summary
- No code changes required in this step (we only verify wiring)
- Next step will add: Template preview click area improvement (clickable ListItem) and a file-save flow.
