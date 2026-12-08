#!/usr/bin/env bash
# Fails when template.yaml disagrees with the folders.
# Usage: check-template-manifest.sh [manifest] [repo-root]
set -euo pipefail
root="${2:-$(cd "$(dirname "$0")/.." && pwd)}"
manifest="${1:-$root/template.yaml}"

# value of a flow list "key: [a, b]" -> sorted words
list() {
  local line
  line=$(grep -E "^[[:space:]]*$1:[[:space:]]*\[" "$manifest" | head -n1 || true)
  [ -n "$line" ] || { echo "manifest: missing '$1' list in $manifest" >&2; return 1; }
  echo "$line" | sed -E 's/^[^[]*\[//; s/\].*$//; s/[, ]+/\n/g' | sed '/^$/d' | sort
}
# sorted subfolders of $1 matching sed expr $2 (prints captured group)
dirs() {
  local d
  for d in "$root/$1"/*/; do
    [ -d "$d" ] || continue
    basename "$d"
  done | sed -nE "$2" | sort
}

fail=0
check() { # label expected actual
  if [ "$2" != "$3" ]; then
    echo "MISMATCH $1: manifest=[$(echo $2)] folders=[$(echo $3)]" >&2
    fail=1
  fi
}

check "monolith languages" "$(list languages)" "$(dirs system/monolith 's/^(.+)$/\1/p')"
check "multitier backend" "$(list backend)" "$(dirs system/multitier 's/^backend-(.+)$/\1/p')"
check "multitier frontend" "$(list frontend)" "$(dirs system/multitier 's/^frontend-(.+)$/\1/p')"
check "test-languages" "$(list test-languages)" "$(dirs system-test 's/^(dotnet|java|typescript)$/\1/p')"

[ "$fail" -eq 0 ] && echo "template.yaml matches the folders"
exit "$fail"
