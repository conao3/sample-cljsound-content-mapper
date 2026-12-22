import { spawnSync } from "node:child_process";

const file = "examples/broken.cljs";
const expected = [
  { line: 8, code: "TS2339", name: "'target'" },
  { line: 11, code: "TS2322", name: "onPres:" },
  { line: 12, code: "TS2551", name: "'isPresed'" },
  { line: 16, code: "TS2551", name: "'selectedTxt'" },
];

const result = spawnSync(
  "pnpm",
  ["exec", "tsc", "-p", "tsconfig.broken.json", "--runExternalCode", "--noEmit", "--pretty", "false"],
  { encoding: "utf8" },
);
if (result.error) throw result.error;

const output = result.stdout + result.stderr;
const actual = [...output.matchAll(/^(\S+)\((\d+),\d+\): error (TS\d+): (.*)$/gm)].map(
  ([, path, line, code, message]) => ({ path, line: Number(line), code, message }),
);
const matches =
  result.status !== 0 &&
  actual.length === expected.length &&
  expected.every(
    ({ line, code, name }, i) =>
      actual[i].path === file &&
      actual[i].line === line &&
      actual[i].code === code &&
      actual[i].message.includes(name),
  );

if (!matches) {
  console.error(`Expected ${expected.length} errors in ${file}:`);
  for (const { line, code, name } of expected) console.error(`  line ${line}: ${code} ${name}`);
  console.error(`tsc exited with ${result.status}:\n${output}`);
  process.exit(1);
}
console.log(`${file}: found the ${expected.length} expected errors`);
