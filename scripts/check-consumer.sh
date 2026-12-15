#!/bin/sh
# Exercise the release from outside the repository with an empty Git cache.
set -eu
root=$(cd "$(dirname "$0")/.." && pwd -P)
tag=${1:-v0.1.0}
sha=$(git -C "$root" rev-parse --verify "$tag^{commit}")
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
export GITLIBS="$work/gitlibs"
mkdir -p "$work/app/src"
cp "$root/examples/consumer/src/main.jank" "$work/app/src/"
cd "$work/app"

run_consumer() {
  modules=$(clojure -Srepro -Sforce -Spath)
  printf '%s\n' "$modules"
  jank --module-path "$modules" run src/main.jank
}

printf '{:paths ["src"] :deps {jodoyle/jodoyle {:local/root "%s"}}}\n' "$root" >deps.edn
run_consumer
printf '{:paths ["src"] :deps {jodoyle/jodoyle {:git/url "file://%s" :git/tag "%s" :git/sha "%s"}}}\n' "$root" "$tag" "$sha" >deps.edn
run_consumer
