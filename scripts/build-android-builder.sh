#!/usr/bin/env bash
# Builds (and pushes) the Android builder image used by the Jenkins pipeline.
#
# The image is intentionally reproducible: the base image is pinned, the SDK
# packages are explicit and a content hash label lets the pipeline skip a rebuild
# when nothing changed.
set -euo pipefail

CLI="${CONTAINER_CLI:-}"
if [ -z "$CLI" ]; then
    if command -v docker >/dev/null 2>&1 && docker info >/dev/null 2>&1; then
        CLI=docker
    elif command -v podman >/dev/null 2>&1; then
        CLI=podman
    else
        echo "Neither Docker nor Podman is available." >&2
        exit 1
    fi
fi

BASE_IMAGE="${BUILDER_BASE_IMAGE:-mobiledevops/android-sdk-image:36.1.0@sha256:679b9b29374719ec1160515911d674292d5b00bbb47408eb623a5cbbde57ceb2}"
IMAGE="${BUILDER_IMAGE:-localhost:5000/vgdiscovery-android-builder:android-sdk-37}"

TMP_DIR="$(mktemp -d)"
trap 'rm -rf "$TMP_DIR"' EXIT

cat > "$TMP_DIR/Dockerfile" <<DOCKER
FROM ${BASE_IMAGE}
ARG BUILDER_CONTENT_HASH=unknown
LABEL org.vgdiscovery.builder.content="\${BUILDER_CONTENT_HASH}"
RUN mkdir -p /opt/android-sdk-linux/licenses && \\
    echo -e "8933bad161af4178b1185d1a37fbf41ea5269c55\\nd56f5187479451eabf01fb7437e302a4b395292a\\n24333f8a63b6825ea9c55727f394d01d7a3e2231" > /opt/android-sdk-linux/licenses/android-sdk-license && \\
    yes | sdkmanager --sdk_root=/opt/android-sdk-linux "build-tools;37.0.0" && \\
    (yes | sdkmanager --sdk_root=/opt/android-sdk-linux "platforms;android-37.0" || \\
     yes | sdkmanager --sdk_root=/opt/android-sdk-linux "platforms;android-37") && \\
    test -d /opt/android-sdk-linux/platforms/android-37.0
DOCKER

CONTENT_HASH="$("$CLI" run --rm -v "$TMP_DIR":/ctx:ro alpine:3.20 sha256sum /ctx/Dockerfile | cut -c1-16)"

echo "Building ${IMAGE} (base ${BASE_IMAGE}, content ${CONTENT_HASH})..."
"$CLI" build --build-arg BUILDER_CONTENT_HASH="$CONTENT_HASH" -t "$IMAGE" -f "$TMP_DIR/Dockerfile" "$TMP_DIR"

if [ "${PUSH_BUILDER_IMAGE:-0}" = "1" ]; then
    echo "Pushing ${IMAGE}..."
    "$CLI" push "$IMAGE"
fi

echo "Builder image ready: ${IMAGE}"
