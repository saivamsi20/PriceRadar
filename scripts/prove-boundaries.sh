#!/usr/bin/env bash
# US-T001 [NEG] proof against the real modules. Makes temporary edits and removes them.
set -uo pipefail
cd "$(dirname "$0")/.."
price=price/src/main/java/com/priceradar/price/domain/TmpSecret.java
alert=alert/src/main/java/com/priceradar/alert/application/TmpImporter.java
backup=$(mktemp)
log=$(mktemp)
cp price/pom.xml "$backup"
cleanup() { rm -f "$price" "$alert"; cp "$backup" price/pom.xml; rm -f "$backup" "$log"; }
trap cleanup EXIT

expect_failure() {
  if ./mvnw -B verify >"$log" 2>&1; then echo "FAIL: build passed ($1)"; exit 1; fi
  if ! grep -q "$2" "$log"; then echo "FAIL: '$2' not named ($1)"; tail -40 "$log"; exit 1; fi
  echo "OK: $1"; grep -m3 "$2" "$log"
}

printf 'package com.priceradar.price.domain;\n\npublic class TmpSecret {}\n' >"$price"
printf 'package com.priceradar.alert.application;\n\nimport com.priceradar.price.domain.TmpSecret;\n\npublic class TmpImporter {\n    TmpSecret secret;\n}\n' >"$alert"
expect_failure "alert imports a price internal" "TmpImporter"
rm -f "$price" "$alert"

sed -i.bak 's#<dependencies>#<dependencies><dependency><groupId>com.priceradar</groupId><artifactId>alert</artifactId></dependency>#' price/pom.xml
rm -f price/pom.xml.bak
expect_failure "price depends on alert" "cyclic reference"
