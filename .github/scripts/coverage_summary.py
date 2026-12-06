#!/usr/bin/env python3
"""
Turns coverage reports into Markdown tables for the GitHub Actions run page.

  coverage_summary.py jacoco <jacoco.csv> <min-branch-ratio>
  coverage_summary.py vitest <coverage-summary.json>

Output is appended to $GITHUB_STEP_SUMMARY (or printed if that is not set).
This script only *displays* coverage. Pass/fail is decided by the JaCoCo
`check` goal configured in backend/pom.xml.
"""
import csv
import json
import os
import sys


def bar(pct: float) -> str:
    filled = round(pct / 10)
    return "🟩" * filled + "⬜" * (10 - filled)


def icon(pct: float, minimum: float) -> str:
    return "✅" if pct >= minimum else "❌"


def pct(covered: int, missed: int) -> float:
    total = covered + missed
    return 100.0 if total == 0 else 100.0 * covered / total


def jacoco(csv_path: str, min_ratio: float) -> str:
    rows = list(csv.DictReader(open(csv_path)))
    tot = {k: 0 for k in ("im", "ic", "bm", "bc", "lm", "lc")}
    classes = []
    for r in rows:
        im, ic = int(r["INSTRUCTION_MISSED"]), int(r["INSTRUCTION_COVERED"])
        bm, bc = int(r["BRANCH_MISSED"]), int(r["BRANCH_COVERED"])
        lm, lc = int(r["LINE_MISSED"]), int(r["LINE_COVERED"])
        for k, v in zip(tot, (im, ic, bm, bc, lm, lc)):
            tot[k] += v
        classes.append((f'{r["PACKAGE"].split(".")[-1]}.{r["CLASS"]}', pct(bc, bm), bm + bc, pct(lc, lm)))

    minimum = min_ratio * 100
    branch = pct(tot["bc"], tot["bm"])
    out = [
        "## 📈 Backend coverage (JaCoCo)",
        "",
        f"**Gate:** branch coverage ≥ **{minimum:.0f}%** → "
        + (f"✅ **PASS** ({branch:.1f}%)" if branch >= minimum else f"❌ **FAIL** ({branch:.1f}%)"),
        "",
        "| Metric | Coverage | |",
        "|---|---:|---|",
        f"| Branches (gated) | {branch:.1f}% {icon(branch, minimum)} | {bar(branch)} |",
        f'| Lines | {pct(tot["lc"], tot["lm"]):.1f}% | {bar(pct(tot["lc"], tot["lm"]))} |',
        f'| Instructions | {pct(tot["ic"], tot["im"]):.1f}% | {bar(pct(tot["ic"], tot["im"]))} |',
        "",
        "<details><summary>Classes with the lowest branch coverage (where to add tests)</summary>",
        "",
        "| Class | Branch % | Branches | Line % |",
        "|---|---:|---:|---:|",
    ]
    worst = sorted((c for c in classes if c[2] > 0), key=lambda c: c[1])[:10]
    for name, b, n, l in worst:
        out.append(f"| `{name}` | {b:.0f}% {icon(b, minimum)} | {n} | {l:.0f}% |")
    out += ["", "</details>", "", "Full HTML report: download the **backend-coverage-report** artifact.", ""]
    return "\n".join(out)


def vitest(json_path: str) -> str:
    data = json.load(open(json_path))
    t = data["total"]
    out = [
        "## 📈 Frontend coverage (Vitest / v8)",
        "",
        "| Metric | Coverage | |",
        "|---|---:|---|",
    ]
    for key in ("statements", "branches", "functions", "lines"):
        p = float(t[key]["pct"])
        out.append(f"| {key.capitalize()} | {p:.1f}% | {bar(p)} |")
    out += [
        "",
        "<details><summary>Per-file coverage</summary>",
        "",
        "| File | Lines % | Branches % |",
        "|---|---:|---:|",
    ]
    for path, m in sorted(data.items()):
        if path == "total":
            continue
        short = path.split("/src/", 1)[-1]
        out.append(f'| `src/{short}` | {m["lines"]["pct"]}% | {m["branches"]["pct"]}% |')
    out += ["", "</details>", "", "Full HTML report: download the **frontend-coverage-report** artifact.", ""]
    return "\n".join(out)


def main() -> None:
    kind = sys.argv[1]
    try:
        md = jacoco(sys.argv[2], float(sys.argv[3])) if kind == "jacoco" else vitest(sys.argv[2])
    except FileNotFoundError as e:
        md = f"⚠️ Coverage report not found: `{e.filename}` (did the tests run?)\n"
    target = os.environ.get("GITHUB_STEP_SUMMARY")
    if target:
        with open(target, "a") as f:
            f.write(md + "\n")
    else:
        print(md)


if __name__ == "__main__":
    main()
