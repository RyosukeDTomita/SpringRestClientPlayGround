#!/bin/bash
set -e

# 使い方:
#   ./deploy.sh             # Mock起動 + アプリをコンテナでビルド&起動
#   ./deploy.sh --mock-only # Mock(WireMock)だけ起動 (gradle bootRun でローカル開発したいとき)

MOCK_NAME="mockserver"
MOCK_IMAGE="docker.io/wiremock/wiremock:latest"

# --- Mock Server (WireMock) 起動 ---
if podman ps -a --format "{{.Names}}" | grep -q "^${MOCK_NAME}$"; then
    podman rm -f "${MOCK_NAME}"
fi
podman run -d \
    --name "${MOCK_NAME}" \
    -p 1080:8080 \
    -v "$(pwd)/mock/mappings:/home/wiremock/mappings:ro" \
    "${MOCK_IMAGE}"

echo "Waiting for Mock Server..."
until curl -s --max-time 2 http://localhost:1080/__admin/health > /dev/null 2>&1 \
    || curl -s --max-time 2 http://localhost:1080/api/users > /dev/null 2>&1; do
    sleep 1
done
echo "Mock Server is up (http://localhost:1080)"

if [ "$1" = "--mock-only" ]; then
    echo "Mockのみ起動しました。次は: gradle bootRun"
    exit 0
fi

# --- アプリをコンテナでビルド&起動 ---
gradle bootJar
nix build path:.#container
podman load < result
rm -f result   # nix store の GC root を削除して gc で回収可能にする
# --network=host で、コンテナ内の localhost:1080 から WireMock に到達できる
podman run --rm --network=host spring-http-client-study:latest
