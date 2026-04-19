# Git Setup

Use these exact commands if you want a clean repo start with your preferred identity.

## Initialize repo
```bash
git init
git config user.name "Donald"
git config user.email "Donald@Harrow.Haus"
git add .
git commit -m "Initial SmartCam cowork handoff package"
```

## Add remote later
```bash
git remote add origin <YOUR_REMOTE_URL>
git branch -M main
git push -u origin main
```

## Suggested branch names
- `feat/burst-manager`
- `feat/frame-scoring`
- `feat/alignment-baseline`
- `feat/merge-v1`
- `feat/tone-color-v1`
- `feat/capability-profiles`
```
