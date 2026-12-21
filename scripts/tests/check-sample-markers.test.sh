#!/usr/bin/env bash
# Tests scripts/check-sample-markers.sh against temp fixtures (optivem/greeter#180).
# Usage: scripts/tests/check-sample-markers.test.sh
set -euo pipefail

here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
check="$here/../check-sample-markers.sh"
work="$(mktemp -d)"
trap 'rm -rf "$work"' EXIT

# Build marker lines from parts, so this file holds no marker lines itself
# (the check scans the whole repo, this file included).
tok="optivem-sample"
B="// $tok:begin"
E="// $tok:end"

failures=0
fail() {
  echo "FAIL: $1"
  failures=$((failures + 1))
}

# fixture <name>: a fresh non-git dir with a valid, empty manifest.
fixture() {
  local dir="$work/$1"
  mkdir -p "$dir"
  printf 'files:\n' > "$dir/sample-manifest.yaml"
  echo "$dir"
}

# expect <name> <dir> <exit code> [<text the output must contain>...]
expect() {
  local name="$1" dir="$2" want="$3" out code
  shift 3
  set +e
  out="$(bash "$check" "$dir" 2>&1)"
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

# Good: every comment style, a manifest file and directory, comments in the manifest.
d="$(fixture good)"
mkdir -p "$d/sample/dir"
touch "$d/sample/one.txt" "$d/sample/dir/two.txt"
printf '# docs\nfiles:\n  # grouped per build unit\n  - sample/one.txt\n  - sample/dir/\n\n' > "$d/sample-manifest.yaml"
printf 'keep\n%s\nsample\n%s\nkeep\n  %s\n  sample\n  %s\n' "$B" "$E" "$B" "$E" > "$d/a.ts"
printf '# %s:begin\nx\n# %s:end\n' "$tok" "$tok" > "$d/b.yml"
printf '<!-- %s:begin -->\nx\n<!-- %s:end -->\n' "$tok" "$tok" > "$d/c.md"
printf -- '-- %s:begin\nx\n-- %s:end\n' "$tok" "$tok" > "$d/d.sql"
printf '    {/* %s:begin */}\nx\n    {/* %s:end */}\n' "$tok" "$tok" > "$d/e.tsx"
printf '/* %s:begin */\n.x {}\n/* %s:end */\n' "$tok" "$tok" > "$d/f.css"
printf 'Docs name it in inline code: `// %s:begin`.\n' "$tok" > "$d/not-a-marker.md"
expect "good fixture passes" "$d" 0 "2 manifest path(s)" "7 marker pair(s) in 6 file(s)"

# Missing manifest path: names the manifest and its line.
d="$(fixture bad-manifest)"
printf 'files:\n  - gone.txt\n' > "$d/sample-manifest.yaml"
expect "missing manifest path fails" "$d" 1 "sample-manifest.yaml:2: path does not exist: gone.txt"

# Malformed manifest line.
d="$(fixture malformed-manifest)"
printf 'files:\nnot a list item\n' > "$d/sample-manifest.yaml"
expect "malformed manifest line fails" "$d" 1 "sample-manifest.yaml:2: not a manifest line"

# Missing manifest.
d="$(fixture no-manifest)"
rm "$d/sample-manifest.yaml"
expect "missing manifest fails" "$d" 1 "sample-manifest.yaml:0: manifest is missing"

# Begin without end.
d="$(fixture unclosed)"
printf 'a\n%s\nb\n' "$B" > "$d/x.ts"
expect "begin without end fails" "$d" 1 "x.ts:2: begin marker without an end marker"

# End without begin.
d="$(fixture unopened)"
printf 'a\nb\n%s\n' "$E" > "$d/x.ts"
expect "end without begin fails" "$d" 1 "x.ts:3: end marker without a begin marker"

# Nested pair.
d="$(fixture nested)"
printf '%s\n%s\nx\n%s\n%s\n' "$B" "$B" "$E" "$E" > "$d/x.ts"
expect "nested begin fails" "$d" 1 "x.ts:2: nested begin marker" "x.ts:5: end marker without a begin marker"

# Near-miss markers: the token used like a marker on a line that is not one.
d="$(fixture near-miss)"
printf 'foo(); %s\nx\n// %s: end\n// %s:start\n<!-- %s:begin\n' "$B" "$tok" "$tok" "$tok" > "$d/x.ts"
expect "near-miss markers fail" "$d" 1 "x.ts:1: looks like a sample marker" "x.ts:3: looks like a sample marker" "x.ts:4: looks like a sample marker" "x.ts:5: looks like a sample marker"

# Manifest paths remove-sample must never delete.
d="$(fixture unsafe-manifest)"
mkdir -p "$d/.git"
printf 'files:\n  - .\n  - ./\n  - .git\n  - sample-manifest.yaml\n' > "$d/sample-manifest.yaml"
expect "unsafe manifest paths fail" "$d" 1 "sample-manifest.yaml:2: path must name a sample file" "sample-manifest.yaml:3: path must name a sample file" "sample-manifest.yaml:4: path must name a sample file" "sample-manifest.yaml:5: path must name a sample file"

# All problems are reported before exiting.
d="$(fixture many)"
printf 'files:\n  - gone.txt\n' > "$d/sample-manifest.yaml"
printf '%s\n' "$B" > "$d/x.ts"
printf '%s\n' "$E" > "$d/y.ts"
expect "every problem is reported" "$d" 1 "sample-manifest.yaml:2:" "x.ts:1:" "y.ts:1:" "3 problem(s) found"

if [ "$failures" -ne 0 ]; then
  echo "check-sample-markers tests: $failures failure(s)"
  exit 1
fi
echo "check-sample-markers tests: all passed"
