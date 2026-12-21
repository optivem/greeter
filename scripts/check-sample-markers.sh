#!/usr/bin/env bash
# Checks the greeting-sample markers and the sample manifest (optivem/greeter#180).
#
# Usage: scripts/check-sample-markers.sh [repo-root]
#
# Fails (exit 1, one "file:line: reason" per problem, all problems reported)
# when a manifest path does not exist, or a marker pair is unbalanced or nested.
# The syntax is documented in CONTRIBUTING.md ("Sample markers and manifest").
set -euo pipefail

root="${1:-$(git rev-parse --show-toplevel)}"
if [ ! -d "$root" ]; then
  echo "error: repo root '$root' is not a directory" >&2
  exit 2
fi
root="$(cd "$root" && pwd)"
cd "$root"

manifest="sample-manifest.yaml"
token="optivem-sample"
# A marker line: leading whitespace, the comment opener, the token, the
# closer that belongs to that opener (none for //, # and --), nothing else.
mk="[[:space:]]*${token}:(begin|end)[[:space:]]*"
marker_re="^[[:space:]]*((//|#|--)${mk}|<!--${mk}-->|\{/\*${mk}\*/\})[[:space:]]*$"
# Any line that names the token like a marker (`optivem-sample:begin`,
# `optivem-sample: end`, `optivem-sample:start`, ...). A hit that is not a
# marker line is an error, unless the token sits inside inline code (`...`),
# as in the CONTRIBUTING.md table: a near-miss would otherwise be skipped and
# leave the region unstripped.
token_re="${token}[[:space:]]*:[[:space:]]*[[:alpha:]]"
inline_code_re="\`[^\`]*${token}"

problems=0
report() {
  echo "$1"
  problems=$((problems + 1))
}

# --- Manifest -------------------------------------------------------------
manifest_paths=0
if [ ! -f "$manifest" ]; then
  report "$manifest:0: manifest is missing"
else
  in_files=0
  lineno=0
  while IFS= read -r line || [ -n "$line" ]; do
    lineno=$((lineno + 1))
    line="${line%$'\r'}"
    if [[ "$line" =~ ^[[:space:]]*(#.*)?$ ]]; then
      continue
    fi
    if [ "$line" = "files:" ]; then
      in_files=1
      continue
    fi
    if [[ "$line" =~ ^[[:space:]]+-[[:space:]]+([^[:space:]](.*[^[:space:]])?)[[:space:]]*$ ]] && [ "$in_files" -eq 1 ]; then
      path="${BASH_REMATCH[1]}"
      path="${path%/}"
      if [[ "$path" = /* || "$path" = *..* ]]; then
        report "$manifest:$lineno: path must be relative to the repo root and stay inside it: $path"
      elif [[ -z "$path" || "$path" = "." || "$path" = ./* || "$path" = .git || "$path" = .git/* || "$path" = "$manifest" ]]; then
        # remove-sample deletes every manifest path: never the root, .git or the manifest itself.
        report "$manifest:$lineno: path must name a sample file or folder, not the repo root, .git or the manifest: $path"
      elif [ ! -e "$path" ]; then
        report "$manifest:$lineno: path does not exist: $path"
      else
        manifest_paths=$((manifest_paths + 1))
      fi
      continue
    fi
    report "$manifest:$lineno: not a manifest line (expected 'files:', '  - <path>', a comment or a blank line): $line"
  done < "$manifest"
fi

# --- Markers --------------------------------------------------------------
# Tracked and untracked-but-not-ignored files in a git work tree; every file
# under the root otherwise (test fixtures).
list_files() {
  local top
  top="$(git rev-parse --show-toplevel 2>/dev/null || true)"
  if [ -n "$top" ] && [ "$(cd "$top" && pwd)" = "$root" ]; then
    git ls-files -z --cached --others --exclude-standard
  else
    find . -type f -not -path './.git/*' -print0 | sed -z 's#^\./##'
  fi
}

marker_files=0
pairs=0
while IFS= read -r -d '' file; do
  [ -f "$file" ] || continue
  # grep: 0 match, 1 no match, anything else an error that must not pass.
  rc=0
  hits="$(grep -nIE -- "$token_re" "$file")" || rc=$?
  if [ "$rc" -gt 1 ]; then
    report "$file:0: could not read the file (grep exit $rc)"
    continue
  fi
  [ -n "$hits" ] || continue
  matches=""
  while IFS= read -r hit; do
    text="${hit#*:}"
    if [[ "$text" =~ $marker_re ]]; then
      matches+="$hit"$'\n'
    elif ! [[ "$text" =~ $inline_code_re ]]; then
      report "$file:${hit%%:*}: looks like a sample marker but is not one (a marker is alone on its line: see CONTRIBUTING.md)"
    fi
  done <<< "$hits"
  matches="${matches%$'\n'}"
  [ -n "$matches" ] || continue
  marker_files=$((marker_files + 1))
  open_line=0
  while IFS= read -r match; do
    n="${match%%:*}"
    if [[ "$match" =~ ${token}:begin ]]; then
      if [ "$open_line" -ne 0 ]; then
        report "$file:$n: nested begin marker (the pair opened at line $open_line is not closed)"
      else
        open_line="$n"
      fi
    else
      if [ "$open_line" -eq 0 ]; then
        report "$file:$n: end marker without a begin marker"
      else
        open_line=0
        pairs=$((pairs + 1))
      fi
    fi
  done <<< "$matches"
  if [ "$open_line" -ne 0 ]; then
    report "$file:$open_line: begin marker without an end marker"
  fi
done < <(list_files)

if [ "$problems" -ne 0 ]; then
  echo "check-sample-markers: $problems problem(s) found" >&2
  exit 1
fi
echo "check-sample-markers: ok ($manifest_paths manifest path(s), $pairs marker pair(s) in $marker_files file(s))"
