#!/usr/bin/env python3
"""Turns a MobSF JSON report into an HTML report and a CI verdict.

MobSF groups findings in three places: the application-security checks
(`appsec`), the manifest analysis and the code analysis. This script flattens
them into one severity-ranked table, applies the allowlist and exits non-zero
when a finding at or above the configured level is not allowlisted.
"""

from __future__ import annotations

import argparse
import html
import json
import sys
from pathlib import Path

SEVERITY_ORDER = {"critical": 0, "high": 1, "medium": 2, "low": 3, "info": 4}
SEVERITY_LABEL = {
    "critical": "Critical",
    "high": "High",
    "medium": "Medium",
    "low": "Low",
    "info": "Info",
}
APP_SECTION = {
    "high": "high",
    "warning": "medium",
    "info": "info",
    "hotspot": "medium",
}
MANIFEST_SECTION = {
    "high": "high",
    "warning": "medium",
    "info": "info",
}
CODE_SECTION = {
    "high": "high",
    "warning": "medium",
    "info": "low",
}
FAIL_LEVELS = {"high": 1, "warning": 2, "any": 4}


def load_allowlist(path: Path) -> list[str]:
    if not path.is_file():
        return []
    entries = []
    for raw in path.read_text(encoding="utf-8").splitlines():
        line = raw.strip()
        if line and not line.startswith("#"):
            entries.append(line.lower())
    return entries


def is_allowed(title: str, allowlist: list[str]) -> bool:
    lowered = title.lower()
    return any(entry in lowered for entry in allowlist)


def add(findings: dict[tuple[str, str], dict], severity: str, source: str, title: str, detail: str) -> None:
    title = (title or "Untitled finding").strip()
    detail = (detail or "").strip().replace("\n", " ")
    if len(detail) > 400:
        detail = detail[:397] + "..."
    key = (severity, title.lower())
    if key in findings:
        findings[key]["count"] += 1
        return
    findings[key] = {
        "severity": severity,
        "source": source,
        "title": title,
        "detail": detail,
        "count": 1,
    }


def collect(report: dict) -> dict[tuple[str, str], dict]:
    findings: dict[tuple[str, str], dict] = {}

    appsec = report.get("appsec") or {}
    for key, severity in APP_SECTION.items():
        for item in appsec.get(key) or []:
            add(findings, severity, "App security", item.get("title", ""), item.get("description", ""))

    manifest = (report.get("manifest_analysis") or {}).get("manifest_findings") or []
    for item in manifest:
        severity = MANIFEST_SECTION.get(str(item.get("severity", "")).lower())
        if severity:
            add(findings, severity, "Manifest", item.get("title", ""), item.get("description", ""))

    code = (report.get("code_analysis") or {}).get("findings") or {}
    for rule_id, rule in code.items():
        metadata = rule.get("metadata") or {}
        severity = CODE_SECTION.get(str(metadata.get("severity", "")).lower())
        if not severity:
            continue
        files = rule.get("files") or {}
        # MobSF maps {file_path: "line,line"} (4.6+) instead of a list of objects.
        if isinstance(files, dict):
            paths = list(files)
        else:
            paths = [item.get("file_path", "") for item in files]
        add(
            findings,
            severity,
            "Code",
            metadata.get("description") or rule_id,
            f"{len(paths)} file(s); first: {paths[0] if paths else ''}",
        )

    # MobSF lists raw regex hits: most of them are constants inside bundled
    # libraries (RFC GUIDs, hashes), so they are reported but never blocking.
    for secret in report.get("secrets") or []:
        add(findings, "medium", "Secrets", "Hardcoded secret candidate", str(secret))

    return findings


# The report is published by htmlpublisher, whose Content-Security-Policy is
# `style-src 'self'`: an inline <style> block is blocked and the page renders
# unstyled, so the rules live in a sibling file instead.
STYLESHEET = """body { font-family: -apple-system, Segoe UI, Roboto, sans-serif; margin: 24px; color: #1f2328; }
h1 { font-size: 22px; margin-bottom: 4px; }
.meta { color: #57606a; font-size: 13px; margin-bottom: 16px; }
.verdict { display: inline-block; padding: 4px 10px; border-radius: 6px; font-weight: 700; font-size: 13px; }
.verdict.pass { background: #dafbe1; color: #116329; }
.verdict.fail { background: #ffebe9; color: #a40e26; }
.counts { display: flex; gap: 12px; margin: 16px 0; flex-wrap: wrap; }
.count { border: 1px solid #d0d7de; border-radius: 8px; padding: 8px 14px; min-width: 90px; }
.count strong { display: block; font-size: 20px; }
table { border-collapse: collapse; width: 100%; font-size: 13px; }
th, td { border: 1px solid #d0d7de; padding: 8px; text-align: left; vertical-align: top; }
th { background: #f6f8fa; }
.badge { padding: 2px 8px; border-radius: 10px; font-size: 11px; font-weight: 700; color: #fff; }
.badge.critical { background: #6e1010; }
.badge.high { background: #cf222e; }
.badge.medium { background: #bf8700; }
.badge.low { background: #0969da; }
.badge.info { background: #6e7781; }
.empty { color: #57606a; text-align: center; }
footer { margin-top: 24px; color: #57606a; font-size: 12px; }
"""


def render_html(meta: dict, rows: list[dict], allowlisted: list[dict], fail_on: str, failed: bool) -> str:
    counts = {level: sum(1 for r in rows if r["severity"] == level) for level in SEVERITY_ORDER}

    def row_html(row: dict) -> str:
        badge = row["severity"]
        allowed = " (allowlisted)" if row["allowlisted"] else ""
        return (
            "<tr>"
            f'<td><span class="badge {badge}">{SEVERITY_LABEL[badge]}</span></td>'
            f"<td>{html.escape(row['source'])}</td>"
            f"<td>{html.escape(row['title'])}{allowed}</td>"
            f"<td>{row['count']}</td>"
            f"<td>{html.escape(row['detail'])}</td>"
            "</tr>"
        )

    findings_html = "\n".join(row_html(row) for row in rows) or (
        '<tr><td colspan="5" class="empty">No findings were reported.</td></tr>'
    )
    allowed_html = ""
    if allowlisted:
        items = "\n".join(
            f"<li>{html.escape(r['title'])} <span class=\"badge {r['severity']}\">{SEVERITY_LABEL[r['severity']]}</span></li>"
            for r in allowlisted
        )
        allowed_html = f"<h2>Allowlisted findings</h2><ul>{items}</ul>"

    verdict = "FAILED" if failed else "PASSED"
    verdict_class = "fail" if failed else "pass"

    return f"""<!doctype html>
<html lang="en">
<head>
<meta charset="utf-8">
<title>MobSF security report</title>
<link rel="stylesheet" href="report.css">
</head>
<body>
<h1>MobSF security report</h1>
<div class="meta">
  {html.escape(meta.get("app_name", "unknown app"))} &middot;
  {html.escape(meta.get("package_name", ""))} &middot;
  version {html.escape(str(meta.get("version_name", "n/a")))} &middot;
  sha256 {html.escape(meta.get("sha256", "n/a"))}
</div>
<div class="verdict {verdict_class}">{verdict}</div>
<div class="counts">
  <div class="count"><strong>{counts['critical']}</strong>Critical</div>
  <div class="count"><strong>{counts['high']}</strong>High</div>
  <div class="count"><strong>{counts['medium']}</strong>Medium</div>
  <div class="count"><strong>{counts['low']}</strong>Low</div>
  <div class="count"><strong>{counts['info']}</strong>Info</div>
</div>
<p>The build fails on <strong>{html.escape(fail_on)}</strong> findings that are not in
<code>config/mobsf/allowlist.txt</code>. Every row below comes from the static analysis
of the APK produced by this build.</p>
<table>
  <thead>
    <tr><th>Severity</th><th>Source</th><th>Finding</th><th>Hits</th><th>Detail</th></tr>
  </thead>
  <tbody>
{findings_html}
  </tbody>
</table>
{allowed_html}
<footer>Generated by scripts/mobsf-report.py from the MobSF JSON report.</footer>
</body>
</html>
"""


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--report", required=True, type=Path)
    parser.add_argument("--output-dir", required=True, type=Path)
    parser.add_argument("--allowlist", type=Path, default=Path("config/mobsf/allowlist.txt"))
    parser.add_argument("--fail-on", default="high", choices=sorted(FAIL_LEVELS))
    args = parser.parse_args()

    try:
        report = json.loads(args.report.read_text(encoding="utf-8-sig"))
    except (OSError, json.JSONDecodeError) as exc:
        print(f"mobsf-report: cannot read the MobSF JSON report: {exc}", file=sys.stderr)
        return 2
    if not isinstance(report, dict) or not report:
        print("mobsf-report: the MobSF JSON report is empty", file=sys.stderr)
        return 2
    allowlist = load_allowlist(args.allowlist)
    findings = collect(report)

    rows = []
    for finding in findings.values():
        finding["allowlisted"] = is_allowed(finding["title"], allowlist)
        rows.append(finding)
    rows.sort(key=lambda r: (SEVERITY_ORDER[r["severity"]], r["title"].lower()))

    threshold = FAIL_LEVELS[args.fail_on]
    blocking = [
        row
        for row in rows
        if not row["allowlisted"] and SEVERITY_ORDER[row["severity"]] <= threshold
    ]
    allowlisted = [row for row in rows if row["allowlisted"]]
    failed = bool(blocking)

    meta = {key: report.get(key, "") for key in ("app_name", "package_name", "version_name", "sha256")}
    args.output_dir.mkdir(parents=True, exist_ok=True)
    (args.output_dir / "index.html").write_text(
        render_html(meta, rows, allowlisted, args.fail_on, failed), encoding="utf-8"
    )
    (args.output_dir / "report.css").write_text(STYLESHEET, encoding="utf-8")

    counts = {level: sum(1 for r in rows if r["severity"] == level) for level in SEVERITY_ORDER}
    summary = [
        f"MobSF scan of {meta.get('app_name') or 'the APK'}",
        "  critical={critical} high={high} medium={medium} low={low} info={info}".format(**counts),
        f"  allowlisted: {len(allowlisted)}",
        f"  threshold: {args.fail_on}",
    ]
    summary.extend(
        f"  BLOCKING [{row['severity']}] {row['title']} ({row['source']})" for row in blocking
    )
    summary.append("Verdict: " + ("FAILED" if failed else "PASSED"))
    text = "\n".join(summary)
    (args.output_dir / "summary.txt").write_text(text + "\n", encoding="utf-8")
    print(text)

    return 1 if failed else 0


if __name__ == "__main__":
    sys.exit(main())
