#!/usr/bin/env bash
# Re-copies greeter's cloud setup files from optivem/shop (the source of truth).
# Deletes greeter's copies of the listed paths, then copies them as-is from shop.
#
# Usage:
#   scripts/sync-cloud-setup-from-shop.sh [path-to-shop-checkout]
#
# Without an argument, shop's main branch is cloned (shallow) into a temp dir
# with `gh repo clone`. With an argument, that local checkout is used as-is
# (tracked files in its working tree).
set -euo pipefail

# The file list lives here only. Directories are copied recursively.
SYNC_PATHS=(
  setup-gcp.sh
  teardown-gcp.sh
  setup-custom-domains.sh
  teardown-everything.sh
  terraform
  .github/actions/cloud-settings
)
# greeter-specific files that are never deleted nor overwritten (bash glob patterns).
KEEP_PATHS=(
  terraform/README.md
  # greeter's own Terraform resources (shop's terraform/README.md -> Extension points)
  'terraform/*.local.tf'
  # Extension points (shop's terraform/README.md -> Extension points): shop never ships these.
  # The hooks sit outside SYNC_PATHS, so the sync never touches them; listed so they are not added there by mistake.
  setup-gcp.local.sh
  teardown-gcp.local.sh
)

die() { echo "ERROR: $*" >&2; exit 1; }

GREETER="$(git -C "$(dirname "${BASH_SOURCE[0]}")" rev-parse --show-toplevel)" \
  || die "cannot resolve greeter repo root"

TMP=""
cleanup() { if [[ -n "$TMP" ]]; then rm -rf "$TMP"; fi; }
trap cleanup EXIT

if [[ $# -ge 1 ]]; then
  SHOP="$1"
  [[ -d "$SHOP" ]] || die "shop checkout not found: $SHOP"
  git -C "$SHOP" rev-parse --show-toplevel >/dev/null 2>&1 || die "not a git checkout: $SHOP"
  SHOP="$(git -C "$SHOP" rev-parse --show-toplevel)"
else
  TMP="$(mktemp -d)"
  gh repo clone optivem/shop "$TMP/shop" -- --depth 1 --branch main \
    || die "could not clone optivem/shop main (check gh auth and network)"
  SHOP="$TMP/shop"
fi

is_kept() {
  local p k
  p="$1"
  # $k unquoted: a glob pattern match
  # shellcheck disable=SC2053
  for k in "${KEEP_PATHS[@]}"; do [[ "$p" == $k ]] && return 0; done
  return 1
}

# Resolve the shop file list (tracked files only) before deleting anything.
FILES=()
while IFS= read -r -d '' f; do
  # *.local.tf is greeter's own by convention: shop shipping one would be skipped silently, so stop instead
  [[ "$f" == terraform/*.local.tf ]] && die "shop ships $f, but terraform/*.local.tf files are greeter's own (Extension points): rename it in shop"
  is_kept "$f" || FILES+=("$f")
done < <(git -C "$SHOP" ls-files -z -- "${SYNC_PATHS[@]}")

for p in "${SYNC_PATHS[@]}"; do
  git -C "$SHOP" ls-files --error-unmatch -- "$p" >/dev/null 2>&1 \
    || die "path missing in shop: $p"
  [[ -f "$SHOP/$p" || -d "$SHOP/$p" ]] || die "path missing in shop working tree: $p"
done
[[ ${#FILES[@]} -gt 0 ]] || die "no files resolved from shop"

# Delete greeter's tracked copies (except the kept ones). Only git-tracked files
# are removed: untracked or ignored local files (terraform.tfvars, *.tfstate,
# .terraform/) are never touched, since they can't be recovered from git.
while IFS= read -r -d '' f; do
  is_kept "$f" && continue
  rm -f "$GREETER/$f" || die "could not delete: $f"
done < <(git -C "$GREETER" ls-files -z -- "${SYNC_PATHS[@]}")
for p in "${SYNC_PATHS[@]}"; do
  if [[ -d "$GREETER/$p" ]]; then
    find "$GREETER/$p" -depth -type d -empty -delete
  fi
done

# Copy and match shop's executable bits.
for f in "${FILES[@]}"; do
  mkdir -p "$GREETER/$(dirname "$f")"
  cp "$SHOP/$f" "$GREETER/$f" || die "copy failed: $f"
  mode="$(git -C "$SHOP" ls-files -s -- "$f" | cut -d' ' -f1)"
  if [[ "$mode" == "100755" ]]; then
    chmod +x "$GREETER/$f"
    flag="+x"
  else
    chmod -x "$GREETER/$f"
    flag="-x"
  fi
  if git -C "$GREETER" ls-files --error-unmatch -- "$f" >/dev/null 2>&1; then
    git -C "$GREETER" update-index --chmod="$flag" -- "$f"
  fi
done

echo "Synced ${#FILES[@]} files from shop ($SHOP) into $GREETER"
