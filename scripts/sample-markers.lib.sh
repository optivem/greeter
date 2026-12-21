# Shared by scripts/check-sample-markers.sh and scripts/dry-run-sample-removal.sh
# (optivem/greeter#186): one definition of the sample marker syntax and of the
# files a scan covers, so the check and the dry-run strip cannot drift apart.
# The syntax is documented in CONTRIBUTING.md ("Sample markers and manifest").
# Source it; it defines variables and functions only.

sample_manifest="sample-manifest.yaml"
sample_token="optivem-sample"
# A marker line: leading whitespace, the comment opener, the token, the
# closer that belongs to that opener (none for //, # and --), nothing else.
# `/* */` is CSS (optivem/greeter#186), `{/* */}` TSX/JSX markup.
sample_mk="[[:space:]]*${sample_token}:(begin|end)[[:space:]]*"
sample_marker_re="^[[:space:]]*((//|#|--)${sample_mk}|<!--${sample_mk}-->|/\*${sample_mk}\*/|\{/\*${sample_mk}\*/\})[[:space:]]*$"

# sample_list_files <root>: NUL-separated paths relative to <root>, run from
# inside <root>. In a git work tree whose top is <root>: tracked and
# untracked-but-not-ignored files (so build outputs and node_modules are left
# out); every file under <root> otherwise (test fixtures, scratch copies).
sample_list_files() {
  local root="$1" top
  top="$(git rev-parse --show-toplevel 2>/dev/null || true)"
  if [ -n "$top" ] && [ "$(cd "$top" && pwd)" = "$root" ]; then
    git ls-files -z --cached --others --exclude-standard
  else
    find . -type f -not -path './.git/*' -print0 | sed -z 's#^\./##'
  fi
}

# sample_manifest_paths <manifest>: the manifest's paths, one per line, a
# trailing slash removed. Assumes a manifest that check-sample-markers.sh
# accepted (run it first): no validation here.
sample_manifest_paths() {
  local line in_files=0
  while IFS= read -r line || [ -n "$line" ]; do
    line="${line%$'\r'}"
    if [ "$line" = "files:" ]; then
      in_files=1
      continue
    fi
    if [ "$in_files" -eq 1 ] && [[ "$line" =~ ^[[:space:]]+-[[:space:]]+([^[:space:]](.*[^[:space:]])?)[[:space:]]*$ ]]; then
      echo "${BASH_REMATCH[1]%/}"
    fi
  done < "$1"
}
