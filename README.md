# sample-cljsound-content-mapper

Type-check the npm and Reagent interop in your ClojureScript with `tsc`, against the `.d.ts` files you already have in `node_modules`.

![Inline TypeScript and clojure-lsp diagnostics on a ClojureScript file in Emacs](docs/emacs-diagnostics.png)

## The problem

[examples/broken.cljs](examples/broken.cljs) contains 4 bugs in its [React Aria Components](https://react-spectrum.adobe.com/react-aria/) calls:

```clojure
[:> TextField {:on-change (fn [e] (js/console.log (.-target e)))}] ; on-change receives a string
[:> Button {:on-pres #(js/console.log "hi")} "Greet"] ; should be :on-press
[:> Button {:class-name (fn [^js state] (if (.-isPresed state) "a" "b"))} "Styled"] ; .-isPressed
[:> SelectValue {:className "x"} (fn [^js state] (.-selectedTxt state))] ; .-selectedText
```

`clj-kondo` and `shadow-cljs` report no warnings for this file. Neither tool reads the TypeScript declarations that describe these components.

## One command

With [Nix](https://nixos.org/) and flakes enabled:

```sh
git clone https://github.com/conao3/sample-cljsound-content-mapper
cd sample-cljsound-content-mapper
nix develop --command make demo-broken
```

The command exits non-zero because it finds the bugs. It doesn't start a JVM.

### Before

```text
$ clj-kondo --lint examples/broken.cljs
linting took 20ms, errors: 0, warnings: 0

$ pnpm exec shadow-cljs compile broken
[:broken] Compiling ...
[:broken] Build completed. (1388 files, 1387 compiled, 0 warnings, 43.20s)
```

### After

TypeScript 7.1 runs [`cljsound content-mapper`](https://github.com/conao3/rust-cljsound/blob/master/docs/content-mapper.md), which presents each `.cljs` file to the compiler as TSX and maps the errors back to the original positions:

```text
$ pnpm exec tsc -p tsconfig.broken.json --runExternalCode --noEmit
examples/broken.cljs(8,57): error TS2339: Property 'target' does not exist on type 'string'.
examples/broken.cljs(11,16): error TS2322: Type '{ onPres: () => any; children: string; }' is not assignable to type 'IntrinsicAttributes & ButtonProps & RefAttributes<HTMLButtonElement>'.
  Property 'onPres' does not exist on type 'IntrinsicAttributes & ButtonProps & RefAttributes<HTMLButtonElement>'. Did you mean 'onPress'?
examples/broken.cljs(12,51): error TS2551: Property 'isPresed' does not exist on type 'ButtonRenderProps & { defaultClassName: string | undefined; }'. Did you mean 'isPressed'?
examples/broken.cljs(16,26): error TS2551: Property 'selectedTxt' does not exist on type 'SelectValueRenderProps<unknown> & { defaultChildren: ReactNode; }'. Did you mean 'selectedText'?
```

[src/app/view.cljs](src/app/view.cljs) is a working Reagent app that passes all 3 tools.

## Add it to an existing ClojureScript project

1. **Install `cljsound`** (`v0.5.0` or later) on `PATH` (or set `CLJSOUND_CLI`):

   ```sh
   cargo install cljsound --locked
   ```

   Prebuilt binaries are also available on [GitHub Releases](https://github.com/conao3/rust-cljsound/releases), and this repository pins it in [flake.nix](flake.nix).

2. **Install the dev dependencies** (TypeScript 7.1+, `@types/react`, and `cljsound-content-mapper`):

   ```sh
   pnpm add -D typescript @types/react cljsound-content-mapper
   ```

3. **Add `tsconfig.json`**: copy [tsconfig.json](tsconfig.json) and point `include` at your sources:

   ```json
   "contentMappers": [{ "package": "cljsound-content-mapper", "options": { "jsGlobals": true } }],
   "include": ["src/**/*.cljs"]
   ```

Run the check:

```sh
pnpm exec tsc --runExternalCode --noEmit
```

TypeScript refuses to start a content mapper without `--runExternalCode`, because the mapper is a program from your workspace.

`jsGlobals` also checks `js/...` references against the DOM types. Keep `skipLibCheck` on: with `exactOptionalPropertyTypes`, the declarations in `react-aria-components` 1.23.0 have errors of their own.

### Suppress an error

Put `; @cljsound-ts-ignore` on the line before a form to ignore its errors. [src/app/view.cljs](src/app/view.cljs) does this for a global that TypeScript has no type for. `; @cljsound-ts-expect-error` does the same and fails when there is nothing left to suppress.

### Editor support

`tsc --lsp --stdio` serves hover, go to definition, and diagnostics for `.cljs` files. Pass `{"runExternalCode": true}` as the client's `initializationOptions`.

## Development

```sh
nix develop --command make check        # formatting, types, the 4 expected errors, clj-kondo
nix develop --command make build-cljs   # compile src/ with shadow-cljs
```

Licensed under [Apache-2.0](LICENSE).
