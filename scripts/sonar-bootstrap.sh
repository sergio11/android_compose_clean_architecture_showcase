#!/bin/sh
# Generates the SonarQube analysis token for Jenkins and prints `SONAR_TOKEN=...`.
# Env: SONAR_URL, SONAR_ADMIN_USER/PASSWORD, SONAR_NEW_ADMIN_PASSWORD, SONAR_TOKEN_FILE.
set -eu

SONAR_URL="${SONAR_URL:-}"
if [ -z "$SONAR_URL" ]; then
    if getent hosts sonarqube >/dev/null 2>&1; then
        SONAR_URL="http://sonarqube:9000"
    else
        SONAR_URL="http://localhost:9000"
    fi
fi
SONAR_ADMIN_USER="${SONAR_ADMIN_USER:-admin}"
SONAR_ADMIN_PASSWORD="${SONAR_ADMIN_PASSWORD:-admin}"
TOKEN_NAME="jenkins-$(date +%Y%m%d%H%M%S)"

AUTH=$(printf '%s:%s' "$SONAR_ADMIN_USER" "$SONAR_ADMIN_PASSWORD" | base64 | tr -d '\n')
AUTH_HEADER="Authorization: Basic ${AUTH}"

echo "Waiting for SonarQube at ${SONAR_URL} ..." >&2
attempt=0
while [ "$attempt" -lt 90 ]; do
    status=$(curl -fsS "${SONAR_URL}/api/system/status" 2>/dev/null | sed -n 's/.*"status":"\([^"]*\)".*/\1/p' || true)
    if [ "$status" = "UP" ]; then
        break
    fi
    attempt=$((attempt + 1))
    sleep 10
done
if [ "$status" != "UP" ]; then
    echo "SonarQube did not report status UP within 15 minutes (last: '${status:-no response}')" >&2
    exit 1
fi

if [ -n "${SONAR_NEW_ADMIN_PASSWORD:-}" ]; then
    echo "Rotating the admin password ..." >&2
    curl -fsS -u "${SONAR_ADMIN_USER}:${SONAR_ADMIN_PASSWORD}" \
        -X POST "${SONAR_URL}/api/users/change_password" \
        --data-urlencode "login=${SONAR_ADMIN_USER}" \
        --data-urlencode "previousPassword=${SONAR_ADMIN_PASSWORD}" \
        --data-urlencode "password=${SONAR_NEW_ADMIN_PASSWORD}" >/dev/null || {
            echo "Could not change the admin password. A reused SonarQube volume keeps the old" >&2
            echo "one: pass it as SONAR_ADMIN_PASSWORD, or wipe the volume with 'rake ci:undeploy'." >&2
            exit 1
        }
    SONAR_ADMIN_PASSWORD="${SONAR_NEW_ADMIN_PASSWORD}"
fi

echo "Generating analysis token '${TOKEN_NAME}' ..." >&2
response=$(curl -fsS -u "${SONAR_ADMIN_USER}:${SONAR_ADMIN_PASSWORD}" \
    -X POST "${SONAR_URL}/api/user_tokens/generate" \
    --data-urlencode "name=${TOKEN_NAME}" \
    --data-urlencode "type=GLOBAL_ANALYSIS_TOKEN" 2>/dev/null) || {
        echo "Token generation failed with the supplied credentials. If this instance is new," >&2
        echo "the default password is 'admin'; if it was already initialised, pass the current" >&2
        echo "one via SONAR_ADMIN_PASSWORD (and change it first with" >&2
        echo "/api/users/change_password)." >&2
        exit 1
    }

token=$(printf '%s' "$response" | sed -n 's/.*"token":"\([^"]*\)".*/\1/p')
if [ -z "$token" ]; then
    echo "SonarQube answered without a token: ${response}" >&2
    exit 1
fi

if [ -n "${SONAR_TOKEN_FILE:-}" ]; then
    printf '%s\n' "$token" > "$SONAR_TOKEN_FILE"
    echo "Token written to ${SONAR_TOKEN_FILE}" >&2
else
    printf 'SONAR_TOKEN=%s\n' "$token"
fi
