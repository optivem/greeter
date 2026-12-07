#!/usr/bin/env bash
# Runs SonarScanner analysis on the multitier .NET backend.
#
# Local helper that pushes a SonarCloud analysis using your personal token.
# CI runs the same analysis (auto-retried in CI via optivem/actions) from multitier-dotnet-acceptance-stage.yml;
# this script is for manual runs.
# Get token: https://sonarcloud.io/account/security
#
# Usage: ./run-sonar.sh [TOKEN]
#        SONAR_TOKEN=<t> ./run-sonar.sh

set -euo pipefail

# Disable MSYS2 path conversion on Git Bash for Windows; otherwise `/k:`,
# `/o:`, `/d:` flags below get mangled to `k:`, `o:`, `d:`. No-op elsewhere.
export MSYS2_ARG_CONV_EXCL='*'

TOKEN="${1:-${SONAR_TOKEN:-}}"
if [[ -z "$TOKEN" ]]; then
  echo "ERROR: Sonar token required. Set SONAR_TOKEN env var or pass as first arg." >&2
  echo "Get token: https://sonarcloud.io/account/security" >&2
  exit 1
fi

echo "Running SonarScanner for multitier .NET backend..."

if ! install_err=$(dotnet tool install --global dotnet-sonarscanner 2>&1); then
  if [[ "$install_err" == *"already installed"* ]]; then
    :  # expected — tool present from a prior run
  else
    echo "⚠️  dotnet-sonarscanner install failed (continuing): $install_err" >&2
  fi
fi

dotnet sonarscanner begin \
    /k:"optivem_greeter-multitier-backend-dotnet" \
    /n:"greeter-multitier-backend-dotnet" \
    /o:"optivem" \
    /d:sonar.host.url="https://sonarcloud.io" \
    /d:sonar.token="$TOKEN"

dotnet build MyCompany.MyGreeter.Backend.slnx --no-incremental

dotnet sonarscanner end /d:sonar.token="$TOKEN"

echo "Sonar analysis complete."
