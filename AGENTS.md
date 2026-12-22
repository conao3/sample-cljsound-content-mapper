# Development

- Use English for code, comments, and documentation.
- Keep the sample minimal. Its purpose is to show the 3 additions an existing
  ClojureScript project needs: `tsconfig.json`, `cljsound-content-mapper/`, and
  the `cljsound` binary.
- `src/` must pass `tsc`, `clj-kondo`, and `shadow-cljs` without warnings.
- `examples/broken.cljs` must keep its 4 deliberate bugs, and `clj-kondo` and
  `shadow-cljs` must accept it. When you edit it, update the expected errors in
  `scripts/check-broken.mjs` and the output in `README.md`.
- `cljsound-content-mapper/` is a copy of `npm/cljsound-content-mapper/` in
  [conao3/rust-cljsound](https://github.com/conao3/rust-cljsound). Update it
  together with the `rust-cljsound` revision in `flake.nix`.
- Keep the `shadow-cljs` versions in `package.json` and `deps.edn` equal.
- After changing `uses:` in a workflow, run `gh actions-lock --no-interactive`.
- Run `nix develop --command make check build-cljs` and `nix build` before
  landing a change.
