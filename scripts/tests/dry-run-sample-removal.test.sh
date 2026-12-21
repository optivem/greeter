#!/usr/bin/env bash
# Tests the delete, strip and grep steps of scripts/dry-run-sample-removal.sh
# against temp fixtures (optivem/greeter#186). The --build step is exercised by
# the sample-removal-dry-run workflow on the real repo.
# Usage: scripts/tests/dry-run-sample-removal.test.sh
set -euo pipefail

here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
dry_run="$here/../dry-run-sample-removal.sh"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

# Build marker lines from parts, so this file holds no marker lines itself
# (check-sample-markers.sh scans the whole repo, this file included).
tok="optivem-sample"

failures=0
fail() {
  echo "FAIL: $1"
  failures=$((failures + 1))
}

# fixture <name>: a non-git tree with a sample file in the manifest, a marked
# region in two comment styles, and the product name, which is allowed.
fixture() {
  local d="$work/$1"
  mkdir -p "$d/src/sample"
  printf 'files:\n  - src/sample/\n  - src/Greet.java\n' > "$d/sample-manifest.yaml"
  printf 'class Greet {}\n' > "$d/src/Greet.java"
  printf 'greet the user, UC-001\n' > "$d/src/sample/notes.md"
  printf 'class MyGreeterApp {\n  // %s:begin\n  void greet() {}\n  // %s:end\n  void keep() {}\n}\n' "$tok" "$tok" > "$d/src/App.java"
  printf '# Readme\n\n<!-- %s:begin -->\nUC-001 Greet User\n<!-- %s:end -->\n\nkept\n' "$tok" "$tok" > "$d/README.md"
  echo "$d"
}

# expect <name> <fixture> <exit code> [<text the output must contain>...]
expect() {
  local name="$1" dir="$2" want="$3" out code
  shift 3
  set +e
  out="$(bash "$dry_run" --keep --root "$dir" "$dir.copy" 2>&1)"
  code=$?
  set -e
  if [ "$code" -ne "$want" ]; then
    fail "$name: exit $code, want $want; output:"$'\n'"$out"
    return
  fi
  local text
  for text in "$@"; do
    if [[ "$out" != *"$text"* ]]; then
      fail "$name: output does not contain '$text'; output:"$'\n'"$out"
    fi
  done
  echo "ok: $name"
}

# Clean: every sample line is in the manifest or marked; the copy is stripped.
d="$(fixture clean)"
expect "clean fixture passes" "$d" 0 "deleted 2 manifest path(s)" "stripped 2 region(s) in 2 file(s)" "no sample reference left"
c="$d.copy"
if [ -e "$c/src/sample" ] || [ -e "$c/src/Greet.java" ]; then
  fail "clean fixture: a manifest path survived the delete"
fi
if [ "$(cat "$c/src/App.java")" != $'class MyGreeterApp {\n  void keep() {}\n}' ]; then
  fail "clean fixture: App.java stripped wrong:"$'\n'"$(cat "$c/src/App.java")"
fi
if [ "$(cat "$c/README.md")" != $'# Readme\n\n\nkept' ]; then
  fail "clean fixture: README.md stripped wrong:"$'\n'"$(cat "$c/README.md")"
fi
if [ ! -f "$d/src/Greet.java" ] || ! grep -q greet "$d/src/App.java"; then
  fail "clean fixture: the dry-run changed the source tree, not only the copy"
fi

# A reference left outside a marked region and the allowed list fails, with file:line.
d="$(fixture leftover)"
printf 'class Util {\n  // calls greet()\n}\n' > "$d/src/Util.java"
expect "leftover reference fails" "$d" 1 "src/Util.java:2:   // calls greet()" "1 sample reference(s) left"

# An unbalanced marker stops the run before anything is deleted.
d="$(fixture unbalanced)"
printf '// %s:begin\nx\n' "$tok" > "$d/src/Open.java"
expect "unbalanced marker fails" "$d" 1 "src/Open.java:1: begin marker without an end marker"

# The destination must be new.
d="$(fixture existing-dest)"
mkdir "$d.copy"
expect "existing destination fails" "$d" 2 "already exists"

if [ "$failures" -ne 0 ]; then
  echo "dry-run-sample-removal tests: $failures failure(s)" >&2
  exit 1
fi
echo "dry-run-sample-removal tests: all passed"
