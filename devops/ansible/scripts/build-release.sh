#!/usr/bin/env bash
set -euo pipefail

usage() {
  echo "Usage: $0 RELEASE_ID OUTPUT_DIR" >&2
  exit 2
}

[[ $# -eq 2 ]] || usage
release_id=$1
output_dir=$2
[[ $release_id =~ ^[A-Za-z0-9][A-Za-z0-9._-]{0,79}$ ]] || usage
[[ $output_dir = /* ]] || { echo 'OUTPUT_DIR must be absolute' >&2; exit 2; }

repo_root=$(git -C "$(dirname "$0")" rev-parse --show-toplevel)
[[ -z $(git -C "$repo_root" status --porcelain) ]] || {
  echo 'Build from a clean, committed worktree.' >&2
  exit 1
}

for key in VUE_APP_ENV VUE_APP_PUBLIC_PATH VUE_APP_BASE_API VUE_APP_BASE_WSS VITE_APP_ENV VITE_APP_BASE_API VITE_APP_BASE_WSS; do
  [[ -n ${!key:-} ]] || { echo "Missing required build variable: $key" >&2; exit 2; }
done
[[ $VUE_APP_PUBLIC_PATH == /admin/ ]] || {
  echo 'VUE_APP_PUBLIC_PATH must be /admin/ for the existing Nginx site.' >&2
  exit 2
}

for program in git mvn yarn tar sha256sum; do
  command -v "$program" >/dev/null || { echo "Missing build tool: $program" >&2; exit 2; }
done

release_dir="$output_dir/$release_id"
[[ ! -e $release_dir ]] || { echo 'Release directory already exists.' >&2; exit 1; }
mkdir -p "$release_dir"
trap 'status=$?; if (( status != 0 )); then rm -rf -- "$release_dir"; fi' EXIT

cd "$repo_root"
mvn -f echo-2.0/pom.xml -pl ruoyi-admin,ruoyi-api -am clean package
yarn --cwd vue_admin install --frozen-lockfile
yarn --cwd vue_admin lint
yarn --cwd vue_admin build
yarn --cwd vue_h5 install --frozen-lockfile
yarn --cwd vue_h5 build

cp echo-2.0/ruoyi-admin/target/echo2-admin.jar "$release_dir/"
cp echo-2.0/ruoyi-api/target/echo2-api.jar "$release_dir/"
tar -C vue_admin/dist -czf "$release_dir/admin.tar.gz" .
tar -C vue_h5/dist -czf "$release_dir/h5.tar.gz" .
(
  cd "$release_dir"
  sha256sum echo2-admin.jar echo2-api.jar admin.tar.gz h5.tar.gz > SHA256SUMS
)
printf 'release_id=%s\ncommit=%s\nbuilt_at_utc=%s\n' \
  "$release_id" "$(git rev-parse HEAD)" "$(date -u +%Y-%m-%dT%H:%M:%SZ)" > "$release_dir/BUILDINFO"
trap - EXIT
echo "Release bundle ready: $release_dir"
