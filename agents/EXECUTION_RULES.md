# Execution Rules

## Repo posture
This repo is an implementation scaffold for a computational-photography product, not a general Android sandbox.

## Order of operations
1. Make the shell build-clean.
2. Add capability probing and logging.
3. Add burst abstractions.
4. Add deterministic scoring.
5. Add deterministic alignment baseline.
6. Add deterministic merge baseline.
7. Only then optimize.

## Review gates
Before closing each milestone, produce:
- what was built
- what remains placeholder
- how it was tested
- what failed
- what assumptions were added

## Non-goals until v1 spine exists
- portrait mode
- ML segmentation
- social export polish
- advanced video modes
- super-resolution zoom
- aggressive settings UI
