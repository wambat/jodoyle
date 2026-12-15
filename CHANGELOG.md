# JODoyle releases

## 0.1.0

- First standalone Jank release, derived from [O’Doyle Rules](https://github.com/oakes/odoyle-rules/tree/0b1d825).
- Import `jodoyle.core` and use `jodoyle/jodoyle` as the dependency name. Replace earlier imports of `odoyle.rules`. Existing aliases and rule forms can stay the same.
- Includes the Jank rule parser, persistent sessions, indexed Rete matching and the shared Clojure test suite.
- Tested with Jank 0.1-alpha and Clojure JVM 1.11.1. Spec instrumentation is available only on the Clojure side.

Versions follow SemVer. Each release has a Git tag named `vMAJOR.MINOR.PATCH`.
