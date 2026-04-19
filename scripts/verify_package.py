import json
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]

required = [
    "README.md",
    "BUILD_STATUS.md",
    "ARCHITECTURE.md",
    "TECH_STACK_DECISIONS.md",
    "MVP_PLAN.md",
    "AGENTS.md",
    "ANTIGRAVITY_START_HERE.md",
    "agents/ANTIGRAVITY_AGENT.md",
    "prompts/ANTIGRAVITY_KICKOFF_PROMPT.md",
    "app/src/main/AndroidManifest.xml",
    "app/src/main/java/com/harrowhaus/smartcam/MainActivity.kt",
    "app/src/main/java/com/harrowhaus/smartcam/nativebridge/NativeBridge.kt",
    "app/src/main/cpp/burst_pipeline.cpp",
    "native_tests/test_burst_pipeline.cpp",
]

missing = [item for item in required if not (ROOT / item).exists()]
if missing:
    raise SystemExit(f"Missing files: {missing}")

for json_name in ["STRUCTURE.json", "tasks.json"]:
    json.loads((ROOT / json_name).read_text(encoding="utf-8"))

print("Package structure OK")
