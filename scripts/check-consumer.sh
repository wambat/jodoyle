#!/bin/sh
# Exercise the release from outside the repository with an empty Git cache.
set -eu
root=$(cd "$(dirname "$0")/.." && pwd -P)
tag=${1:-v0.1.0}
remote=https://github.com/wambat/jodoyle.git
refs=$(git ls-remote --exit-code "$remote" "refs/tags/$tag" "refs/tags/$tag^{}")
# Annotated tags have a separate entry for the commit they point to.
sha=$(printf '%s\n' "$refs" | awk 'NR == 1 || /\^\{\}$/ {sha=$1} END {print sha}')
work=$(mktemp -d)
work=$(cd "$work" && pwd -P)
trap 'rm -rf "$work"' EXIT
export GITLIBS="$work/gitlibs"
mkdir -p "$work/app/src"
cp "$root/examples/consumer/src/main.jank" "$work/app/src/"
cd "$work/app"

run_consumer() {
  modules=$(clojure -Srepro -Sforce -Spath)
  if [ "$1" = github ]; then
    checkout="$GITLIBS/libs/io.github.wambat/jodoyle/$sha"
    test "$(git -C "$checkout" rev-parse HEAD)" = "$sha"
    case ":$modules:" in
      *":$checkout/src:"*) echo "GitHub checkout verified at $sha" ;;
      *) echo "Missing GitHub checkout on module path" >&2; exit 1 ;;
    esac
  fi
  jank --module-path "$modules" run src/main.jank
}

cp "$root/examples/consumer/deps.edn" deps.edn
run_consumer github

printf '{:paths ["src"] :deps {io.github.wambat/jodoyle {:local/root "%s"}}}\n' "$root" >deps.edn
run_consumer local
