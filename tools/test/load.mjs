// Loads a watch ES5 module (`export default {...}`) into Node without a bundler.
import { readFileSync } from 'node:fs';
import { fileURLToPath } from 'node:url';

export const COMMON = fileURLToPath(new URL('../../watch/entry/src/main/js/MainAbility/common/', import.meta.url));

export function load(name, deps = {}) {
  let src = readFileSync(COMMON + name, 'utf8');
  const names = [];
  src = src.replace(/^import (\w+) from '\.\/([\w.]+)';$/gm, (_, id, file) => { names.push([id, file]); return ''; });
  src = src.replace(/^export default /m, 'return ');
  const args = names.map(([id]) => id);
  const vals = names.map(([, file]) => deps[file] ?? load(file));
  return new Function(...args, src)(...vals);
}
