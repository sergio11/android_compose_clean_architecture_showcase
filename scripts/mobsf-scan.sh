#!/bin/sh
# Scans an APK with MobSF and fails when a high-severity finding is not allowlisted.
#
# Usage: mobsf-scan.sh <apk> [report-dir]
# Env:   MOBSF_URL (default http://mobsf:8000), MOBSF_API_KEY (required),
#        MOBSF_ALLOWLIST (default config/mobsf/allowlist.txt),
#        MOBSF_FAIL_ON (high|warning|any, default high), MOBSF_TIMEOUT (default 1800).
set -eu

APK_PATH="${1:?usage: mobsf-scan.sh <apk> [report-dir]}"
REPORT_DIR="${2:-build/reports/mobsf}"
MOBSF_URL="${MOBSF_URL:-http://mobsf:8000}"
MOBSF_FAIL_ON="${MOBSF_FAIL_ON:-high}"
MOBSF_TIMEOUT="${MOBSF_TIMEOUT:-1800}"
ALLOWLIST="${MOBSF_ALLOWLIST:-config/mobsf/allowlist.txt}"
API_KEY="${MOBSF_API_KEY:?MOBSF_API_KEY is required}"

if [ ! -f "$APK_PATH" ]; then
    echo "mobsf-scan: APK not found: $APK_PATH" >&2
    exit 2
fi

mkdir -p "$REPORT_DIR"

api() {
    # api <method> <path> [extra curl args...]
    method="$1"
    path="$2"
    shift 2
    curl -fsS --max-time "$MOBSF_TIMEOUT" -X "$method" \
        -H "X-Mobsf-Api-Key: ${API_KEY}" \
        "${MOBSF_URL}${path}" "$@"
}

echo "Waiting for MobSF at ${MOBSF_URL} ..."
attempt=0
while [ "$attempt" -lt 60 ]; do
    if curl -fsS --max-time 5 "${MOBSF_URL}/login/" >/dev/null 2>&1; then
        break
    fi
    attempt=$((attempt + 1))
    sleep 5
done
if [ "$attempt" -ge 60 ]; then
    echo "mobsf-scan: MobSF did not become ready at ${MOBSF_URL}" >&2
    exit 2
fi

echo "Uploading $(basename "$APK_PATH") ..."
upload=$(api POST /api/v1/upload -F "file=@${APK_PATH}")
scan_hash=$(printf '%s' "$upload" | python3 -c 'import json,sys; print(json.load(sys.stdin).get("hash", ""))')
if [ -z "$scan_hash" ]; then
    echo "mobsf-scan: upload failed: $upload" >&2
    exit 2
fi
echo "Scan hash: ${scan_hash}"

echo "Running the static analysis (this takes a couple of minutes) ..."
api POST /api/v1/scan -d "hash=${scan_hash}&scan_type=apk" >/dev/null

echo "Downloading the report ..."
api POST /api/v1/report_json -d "hash=${scan_hash}" -o "${REPORT_DIR}/mobsf-report.json"
if [ ! -s "${REPORT_DIR}/mobsf-report.json" ]; then
    echo "mobsf-scan: MobSF returned an empty JSON report" >&2
    exit 2
fi
api POST /api/v1/download_pdf -d "hash=${scan_hash}" -o "${REPORT_DIR}/mobsf-report.pdf" || \
    echo "mobsf-scan: PDF report unavailable, the JSON and HTML reports are enough." >&2

python3 "$(dirname "$0")/mobsf-report.py" \
    --report "${REPORT_DIR}/mobsf-report.json" \
    --output-dir "${REPORT_DIR}" \
    --allowlist "$ALLOWLIST" \
    --fail-on "$MOBSF_FAIL_ON"
