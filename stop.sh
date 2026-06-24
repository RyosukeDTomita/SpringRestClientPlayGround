#!/bin/bash
# アプリと Mock(WireMock) を停止する
APP=$(podman ps -q --filter ancestor=spring-http-client-study:latest)
if [ -n "$APP" ]; then
    podman stop "$APP"
fi
podman rm -f mockserver
