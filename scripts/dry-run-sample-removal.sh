#!/usr/bin/env bash
# Dry-runs the removal of the greeting sample (UC-001) on a scratch copy of the
# repo (optivem/greeter#186), the way `gh optivem kickoff remove-sample` does it:
# delete every sample-manifest.yaml path, strip every marked region, then prove
# nothing of the sample is left and, with --build, that everything still builds.
#
# Usage: scripts/dry-run-sample-removal.sh [--keep] [--root <dir>]
#                                          [--build all|dotnet|java|typescript]
#                                          [<dest>]
#
#   <dest>         the scratch copy; must not exist yet. Default: a new temp dir.
#   --root <dir>   the tree to copy (default: this repo). A git work tree copies
#                  its tracked and untracked-but-not-ignored files only, so build
#                  outputs and node_modules stay out.
#   --keep         keep <dest> afterwards (it is deleted by default).
#   --build <set>  after the grep, compile and lint every build unit of <set> in
#                  the copy, and list each system-test kit's tests (no stack
#                  needed: the listing proves the runner loads every test).
#
# Steps, each failing fast with exit 1:
#   1. copy, then run scripts/check-sample-markers.sh on the copy;
#   2. delete every manifest path; strip every marked region;
#   3. grep the copy, case-insensitively, for `greet` and `uc-001`; every hit
#      not covered by scripts/dry-run-sample-removal.allow is reported as
#      file:line and fails the run;
#   4. (--build) the builds and test listings, a summary line per unit.
#
# Env: NPM_INSTALL (default "npm ci") is the command that installs a
# TypeScript project's dependencies in the copy.
set -euo pipefail

here="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
# shellcheck source=scripts/sample-markers.lib.sh
source "$here/sample-markers.lib.sh"
allow_file="$here/dry-run-sample-removal.allow"

die() {
  echo "dry-run-sample-removal: error: $1" >&2
  exit "${2:-1}"
}

keep=0
root=""
build=""
dest=""
while [ $# -gt 0 ]; do
  case "$1" in
    --keep) keep=1 ;;
    --root) [ $# -ge 2 ] || die "--root needs a directory" 2; root="$2"; shift ;;
    --build) [ $# -ge 2 ] || die "--build needs all|dotnet|java|typescript" 2; build="$2"; shift ;;
    -h|--help) sed -n '2,29p' "${BASH_SOURCE[0]}"; exit 0 ;;
    -*) die "unknown option '$1'" 2 ;;
    *) [ -z "$dest" ] || die "only one <dest> may be given" 2; dest="$1" ;;
  esac
  shift
done
case "$build" in
  ""|all|dotnet|java|typescript) ;;
  *) die "--build must be all, dotnet, java or typescript, not '$build'" 2 ;;
esac

root="${root:-$(git -C "$here" rev-parse --show-toplevel)}"
[ -d "$root" ] || die "root '$root' is not a directory" 2
root="$(cd "$root" && pwd)"
[ -f "$allow_file" ] || die "allowed list '$allow_file' is missing" 2

if [ -z "$dest" ]; then
  dest="$(mktemp -d)"
  rmdir "$dest"
fi
[ ! -e "$dest" ] || die "destination '$dest' already exists: give a new path" 2
mkdir -p "$dest"
dest="$(cd "$dest" && pwd)"
case "$dest/" in
  "$root"/*) rm -rf "$dest"; die "destination '$dest' is inside the repo '$root': use a scratch dir outside it" 2 ;;
esac
cleanup() {
  if [ "$keep" -eq 1 ]; then
    echo "dry-run-sample-removal: kept the copy at $dest"
  else
    rm -rf "$dest"
  fi
}
trap cleanup EXIT

# --- 1. Copy and check ----------------------------------------------------
echo "== copy $root -> $dest"
(
  cd "$root"
  # A tracked file deleted in the work tree is not copied.
  sample_list_files "$root" | while IFS= read -r -d '' f; do
    if [ -e "$f" ]; then printf '%s\0' "$f"; fi
  done | tar --null -T - -cf -
) | tar -xf - -C "$dest"

echo "== check markers and manifest"
bash "$here/check-sample-markers.sh" "$dest"

# grep_files <grep flags> <ERE>: the NUL-separated copy-relative paths of the
# files that match; grep exit 1 (no file matches) is fine, any other error fails.
grep_files() {
  local out rc=0
  out="$(mktemp)"
  (cd "$dest" && grep -rlIZ "$1" -E -- "$2" .) > "$out" || rc=$?
  if [ "$rc" -gt 1 ]; then
    rm -f "$out"
    die "grep for '$2' in the copy failed (exit $rc)"
  fi
  sed -z 's#^\./##' "$out"
  rm -f "$out"
}

# --- 2. Delete and strip --------------------------------------------------
echo "== delete manifest paths"
deleted=0
while IFS= read -r path; do
  [ -e "$dest/$path" ] || die "manifest path '$path' is missing in the copy"
  rm -rf "${dest:?}/$path"
  deleted=$((deleted + 1))
done < <(sample_manifest_paths "$dest/$sample_manifest")
echo "deleted $deleted manifest path(s)"

echo "== strip marked regions"
# Listed into a file first, so a grep error stops the run (a process
# substitution's exit code is lost).
marked="$dest.marked"
grep_files -s "${sample_token}:(begin|end)" > "$marked"
stripped_files=0
regions=0
while IFS= read -r -d '' rel; do
  # Always an absolute path inside the copy: never the repo's own file.
  file="$dest/$rel"
  tmp="$file.strip-tmp"
  in_region=0
  : > "$tmp"
  while IFS= read -r line || [ -n "$line" ]; do
    text="${line%$'\r'}"
    if [[ "$text" =~ $sample_marker_re ]]; then
      if [[ "$text" =~ ${sample_token}:begin ]]; then
        in_region=1
      else
        in_region=0
        regions=$((regions + 1))
      fi
      continue
    fi
    if [ "$in_region" -eq 0 ]; then
      printf '%s\n' "$line" >> "$tmp"
    fi
  done < "$file"
  # check-sample-markers.sh passed, so every region is closed; stay loud anyway.
  [ "$in_region" -eq 0 ] || die "$rel: region left open after the strip"
  mv "$tmp" "$file"
  stripped_files=$((stripped_files + 1))
done < "$marked"
rm -f "$marked"
echo "stripped $regions region(s) in $stripped_files file(s)"

# --- 3. Grep for leftovers ------------------------------------------------
# Allowed list: "path <glob>  # reason" (a whole file) or "text <ERE>  # reason"
# (a lowercase ERE erased from every line before the check). A rule without a
# reason is an error.
echo "== grep for sample leftovers"
path_globs=()
text_res="$(mktemp)"
trap 'rm -f "$text_res"; cleanup' EXIT
n=0
while IFS= read -r rule || [ -n "$rule" ]; do
  n=$((n + 1))
  rule="${rule%$'\r'}"
  [[ "$rule" =~ ^[[:space:]]*(#.*)?$ ]] && continue
  if ! [[ "$rule" =~ ^(path|text)[[:space:]]+([^[:space:]]+)[[:space:]]+#[[:space:]]*[^[:space:]] ]]; then
    die "$allow_file:$n: expected 'path <glob>  # reason' or 'text <ERE>  # reason': $rule"
  fi
  if [ "${BASH_REMATCH[1]}" = path ]; then
    path_globs+=("${BASH_REMATCH[2]}")
  else
    printf '%s\n' "${BASH_REMATCH[2]}" >> "$text_res"
  fi
done < "$allow_file"

found="$dest.found"
grep_files -i 'greet|uc-001' > "$found"
candidates=()
while IFS= read -r -d '' f; do
  for g in "${path_globs[@]}"; do
    # shellcheck disable=SC2053  # $g is a glob on purpose
    [[ "$f" == $g ]] && continue 2
  done
  candidates+=("$f")
done < "$found"
rm -f "$found"

hits=0
if [ "${#candidates[@]}" -gt 0 ]; then
  report="$(mktemp)"
  (cd "$dest" && awk -v res="$text_res" '
    BEGIN { while ((getline r < res) > 0) pats[++np] = r }
    {
      l = tolower($0)
      for (i = 1; i <= np; i++) gsub(pats[i], "", l)
      if (l ~ /greet|uc-001/) print FILENAME ":" FNR ": " $0
    }' "${candidates[@]}") > "$report"
  hits="$(wc -l < "$report" | tr -d ' ')"
  cat "$report"
  rm -f "$report"
fi
if [ "$hits" -ne 0 ]; then
  echo "dry-run-sample-removal: $hits sample reference(s) left after the strip: mark or list them (CONTRIBUTING.md, \"Sample markers and manifest\"), or allow them with a reason in scripts/dry-run-sample-removal.allow" >&2
  exit 1
fi
echo "no sample reference left"

# --- 4. Build -------------------------------------------------------------
[ -n "$build" ] || { echo "dry-run-sample-removal: ok (no --build)"; exit 0; }

npm_install="${NPM_INSTALL:-npm ci}"
summary=()
run_unit() {
  local unit="$1"
  shift
  echo "== build $unit"
  if (cd "$dest/$unit" && "$@"); then
    summary+=("pass  $unit")
  else
    summary+=("FAIL  $unit")
    printf '%s\n' "${summary[@]}"
    die "build of $unit failed in the stripped copy"
  fi
}

# Each unit command is one && chain: run_unit calls it inside an `if`, where
# `set -e` does not apply, so a failure must reach the return code by itself.
dotnet_system() { dotnet build "$1" && dotnet format "$1" --verify-no-changes; }
dotnet_kit() {
  local out
  dotnet build &&
    out="$(dotnet test --no-build --list-tests)" &&
    echo "$out"
}
gradlew() { sh ./gradlew --no-daemon "$@"; }
java_kit() {
  # Test discovery without a stack: JUnit's dry-run mode reports every test it
  # discovers as skipped without running it; a class that does not load fails.
  local init
  init="$(mktemp)" &&
    printf '%s\n' 'allprojects {' '  tasks.withType(Test).configureEach {' \
      "    systemProperty 'junit.platform.execution.dryRun.enabled', 'true'" '  }' '}' > "$init" &&
    gradlew testClasses &&
    gradlew test --init-script "$init" -x installPlaywright
}
ts_system() { $npm_install && npm run typecheck && npm run lint; }
ts_kit() { $npm_install && npm run typecheck && npm run lint && npx playwright test --list; }

if [ "$build" = all ] || [ "$build" = dotnet ]; then
  run_unit system/monolith/dotnet dotnet_system MyCompany.MyGreeter.Monolith.sln
  run_unit system/multitier/backend-dotnet dotnet_system MyCompany.MyGreeter.Backend.slnx
  run_unit system-test/dotnet dotnet_kit
fi
if [ "$build" = all ] || [ "$build" = java ]; then
  run_unit system/monolith/java gradlew build
  run_unit system/multitier/backend-java gradlew build
  run_unit system-test/java java_kit
fi
if [ "$build" = all ] || [ "$build" = typescript ]; then
  run_unit system/monolith/typescript ts_system
  run_unit system/multitier/backend-typescript ts_system
  run_unit system/multitier/frontend-react ts_system
  run_unit system-test/typescript ts_kit
fi

echo "== summary ($build)"
printf '%s\n' "${summary[@]}"
echo "dry-run-sample-removal: ok"
