# Screenshot Integration Guide

Use this when you already have a screenshot and possibly your own UI prompt.

## How to hand it off

Give the builder:
1. the current repo
2. your screenshot
3. your own design notes or prompt
4. the UI kickoff prompt from this package
5. the docs in this package

## Instruction to the builder

Treat the screenshot as:
- visual direction
- hierarchy inspiration
- style reference
- spacing / control / chrome reference

Do **not** treat the screenshot as permission to ignore:
- the repo structure
- the current state model
- the build phase
- missing feature realities
- the consumer-simple product wedge

## Correct use of the screenshot

Good use:
- use it to shape layout
- use it to choose hierarchy
- use it to guide visual restraint
- use it to define the tone of the main camera screen

Bad use:
- blindly replicate impossible states
- expose controls for features not yet supported
- hard-code beautiful screens with fake interactions
- force a complete redesign of product scope

## Practical instruction

If the screenshot implies more polish than the current phase supports, the builder should:
- preserve the structural direction
- simplify the interaction model
- mark placeholders clearly
- avoid lying with the UI
