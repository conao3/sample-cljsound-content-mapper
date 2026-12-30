<p align="center"><img src="docs/assets/banner.png" alt="sample-cljsound-content-mapper: Type-check ClojureScript Reagent props and npm interop with tsc" width="880"></p>
<p align="center"><strong>Type-check ClojureScript Reagent props and npm interop with tsc</strong></p>
<p align="center"><a href="https://github.com/conao3/sample-cljsound-content-mapper/actions/workflows/ci.yml"><img src="https://github.com/conao3/sample-cljsound-content-mapper/actions/workflows/ci.yml/badge.svg?branch=master" alt="CI"></a> <a href="LICENSE"><img src="https://img.shields.io/github/license/conao3/sample-cljsound-content-mapper" alt="License: Apache-2.0"></a> <a href="https://github.com/conao3/sample-cljsound-content-mapper/stargazers"><img src="https://img.shields.io/github/stars/conao3/sample-cljsound-content-mapper?style=flat" alt="GitHub stars"></a></p>
<p align="center"><a href="#quick-start">Quick start</a> | <a href="#concrete-diagnostics">Diagnostics</a> | <a href="#capabilities">Capabilities</a> | <a href="#license">License</a></p>
<h1>sample-cljsound-content-mapper</h1>

ClojureScript compiles JavaScript and Reagent component interop without checking npm package `.d.ts` definitions, so misspelled props, mismatched attribute types, and invalid React component calls surface only at runtime. This sample project pairs TypeScript 7.1 (`tsc --runExternalCode`) with `cljsound content-mapper` so `tsc` checks `.cljs` files directly against the type declarations installed in `node_modules`.

![Inline TypeScript and clojure-lsp diagnostics on a ClojureScript file in Emacs](docs/emacs-diagnostics.png)

## Quick Start

Enter the Nix development shell and run the broken-example check to watch `tsc` flag four deliberate React Aria Components errors in `examples/broken.cljs`:

```bash
git clone https://github.com/conao3/sample-cljsound-content-mapper.git
cd sample-cljsound-content-mapper
nix develop --command make demo-broken
```

`src/app/view.cljs` serves as the valid baseline and type-checks cleanly with zero errors.

## Concrete Diagnostics

Running `make demo-broken` maps `examples/broken.cljs` through `cljsound content-mapper` into TypeScript 7.1 and reports React Aria Components type mismatches directly on the original ClojureScript lines:

```text
examples/broken.cljs:12:5 - error TS2322: Type 'number' is not assignable to type 'boolean | undefined'.
examples/broken.cljs:18:5 - error TS2322: Type '"invalid"' is not assignable to type ...
examples/broken.cljs:24:5 - error TS2741: Property '...' is missing in type ...
examples/broken.cljs:31:5 - error TS2353: Object literal may only specify known properties ...
```

## Capabilities

- **Existing `.d.ts` validation**: Checks Reagent and npm interop in `.cljs` source files against the `.d.ts` files already present in `node_modules` via `tsc --runExternalCode`.
- **Suppression directives**: Supports inline ClojureScript comments `; @cljsound-ts-ignore` and `; @cljsound-ts-expect-error` for targeted overrides and negative tests.
- **LSP integration**: Works in editors alongside `clojure-lsp` by running `tsc --lsp --stdio` with initialization options:

```json
{"runExternalCode": true}
```

## License

Copyright conao3. Licensed under the [Apache License 2.0](LICENSE).
