#!/usr/bin/env bash
# Fails when template.yaml disagrees with the folders.
# Usage: check-template-manifest.sh [manifest] [repo-root]
#
# Only single-line flow lists ("key: [a, b]") are supported in the manifest;
# block-style lists are reported as a missing key.
# system/multitier/{dotnet,java,typescript} are ignored: only the
# backend-<lang> and frontend-<lang> folders define multitier roles.
set -uo pipefail
root="${2:-$(cd "$(dirname "$0")/.." && pwd)}"
manifest="${1:-$root/template.yaml}"
fail=0

if [ ! -f "$manifest" ]; then
  echo "ERROR manifest not found: $manifest" >&2
  exit 1
fi

# value of a flow list "key: [a, b]" -> sorted words (non-empty or error)
list() {
  local line out
  line=$(grep -E "^[[:space:]]*$1:[[:space:]]*\[" "$manifest" | head -n1) || true
  [ -n "$line" ] || { echo "manifest: missing '$1' flow list in $manifest" >&2; return 1; }
  out=$(echo "$line" | sed -E 's/^[^[]*\[//; s/\].*$//; s/[, ]+/\n/g' | sed '/^$/d' | sort)
  [ -n "$out" ] || { echo "manifest: '$1' list is empty" >&2; return 1; }
  echo "$out"
}
# sorted subfolders of $1; sed expr $2 selects/captures names
dirs() {
  local d
  for d in "$root/$1"/*/; do
    [ -d "$d" ] || continue
    basename "$d"
  done | sed -nE "$2" | sort
}

check() { # label manifest-key folder-dir sed-expr
  local exp act
  exp=$(list "$2") || { fail=1; return; }
  act=$(dirs "$3" "$4")
  if [ -z "$act" ]; then
    echo "ERROR $1: no matching folders under $3" >&2; fail=1; return
  fi
  if [ "$exp" != "$act" ]; then
    echo "MISMATCH $1: manifest=[$(echo $exp)] folders=[$(echo $act)]" >&2
    fail=1
  fi
}

check "monolith languages" languages system/monolith 's/^(.+)$/\1/p'
check "multitier backend" backend system/multitier 's/^backend-(.+)$/\1/p'
check "multitier frontend" frontend system/multitier 's/^frontend-(.+)$/\1/p'
check "test-languages" test-languages system-test 's/^(.+)$/\1/p'

[ "$fail" -eq 0 ] && echo "template.yaml matches the folders"
exit "$fail"
