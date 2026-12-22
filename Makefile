.PHONY: check
check: node_modules/.modules.yaml
	nix fmt -- --ci
	pnpm exec tsc --runExternalCode --noEmit
	node scripts/check-broken.mjs
	clj-kondo --lint src

.PHONY: build-cljs
build-cljs: node_modules/.modules.yaml
	pnpm exec shadow-cljs compile app

.PHONY: demo-broken
demo-broken: node_modules/.modules.yaml
	pnpm exec tsc -p tsconfig.broken.json --runExternalCode --noEmit

node_modules/.modules.yaml: package.json pnpm-lock.yaml pnpm-workspace.yaml
	pnpm install --frozen-lockfile
	touch $@
