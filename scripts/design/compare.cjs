'use strict';
// Compares prototypes with the app itself: each picture the app's tests drew (app/build/screens, see docs/testing.md) against
// the same screen here, given the same data, light and dark. Lists where they differ, in dp.
//
//   node scripts/design/compare.cjs [--app DIR] [chat words-used ...]       areas (design/compare/<area>.cjs) or pictures; default all
//
// An area's file lists every picture the app has of it:
//   { app: 'words-used', board: 'WordsScreen',
//     query: 'state=empty',                        tweaks of the board
//     data: (LZ) => { LZ.words.list = [...]; },    runs in the page once the sample data is loaded: the app test's own data
//     after: async (page) => { ... },              opens the menu, types the text
//     css: '...', bars: true,                      bars: the app's picture has the top bar and tabs too
//     ignore: [{ box: [x, y, w, h], why: '...' }] }        what a web page can't show
//   { app: 'recovery', skip: 'why there is no prototype of it' }
// A picture that no case names fails. Sheets (app, prototype, what differs) go to design/.runtime/compare.
const { spawnSync } = require('node:child_process');
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require('playwright');
const { serve, open, inspect, ROOT } = require('./check.cjs');

const CASES = path.join(ROOT, 'design/compare');
const OUT = path.join(ROOT, 'design/.runtime/compare');
const BARE = '.app-bar, .app-tabs { display: none !important; } *, *::before, *::after { caret-color: transparent !important; }';

const heightOf = (picture) => { const file = fs.openSync(picture, 'r'); const head = Buffer.alloc(24); fs.readSync(file, head, 0, 24, 0); fs.closeSync(file); return head.readUInt32BE(20) / 3; };

/** The board's tweaks set as [query] says: "state=empty&open=2". A canvas keeps what a tweak is set to as its default, too. */
const tweak = (html, query) => html.replace(/data-props='([^']*)'/, (_, json) => {
  const props = JSON.parse(json);
  for (const [name, value] of new URLSearchParams(query)) (props[name] ??= { editor: 'text' }).default = /^(true|false|[-\d.]+|[[{].*)$/s.test(value) ? JSON.parse(value) : value;
  return `data-props='${JSON.stringify(props).replaceAll("'", '&#39;')}'`;
});

/** Draws one case; returns the problems the page had. */
const draw = async (browser, origin, it, dark, app) => {
  const height = heightOf(path.join(app, `${it.app}-${dark ? 'dark' : 'light'}.png`));
  const inject = `<style>${it.bars ? '*{caret-color:transparent!important}' : BARE}${it.css ?? ''}</style>${it.data ? `<script>(${it.data})(window.LZ);</script>` : ''}</head>`;
  const { page, context, problems } = await open(browser, origin, `${it.board}${it.query ? `?${it.query}` : ''}`, {
    dark, scale: 3, height, change: (html) => tweak(html, it.query).replace('</head>', () => inject),
  });
  try {
    page.setDefaultTimeout(4000);
    await page.setViewportSize({ width: 360, height });
    await it.after?.(page);
    await page.waitForTimeout(it.after ? 600 : 100);
    problems.push(...(await inspect(page)));
    await page.screenshot({ path: path.join(OUT, `${it.app}-${dark ? 'dark' : 'light'}-web.png`), clip: { x: 0, y: 0, width: 360, height } });
  } catch (error) {
    problems.push(error.message.split('\n').slice(0, 2).join(' '));
  }
  await context.close();
  return problems;
};

(async () => {
  const args = process.argv.slice(2);
  const at = args.indexOf('--app');
  const app = at < 0 ? path.join(ROOT, 'app/build/screens') : path.resolve(args.splice(at, 2)[1]);
  const areas = fs.readdirSync(CASES).filter((name) => name.endsWith('.cjs')).map((name) => name.replace('.cjs', ''));
  const cases = areas.flatMap((area) => require(path.join(CASES, `${area}.cjs`)).map((it) => ({ ...it, area })));
  const wanted = cases.filter((it) => !args.length || args.includes(it.area) || args.includes(it.app));
  let failed = false;
  if (!args.length) {
    const named = new Set(cases.map((it) => it.app));
    for (const file of fs.readdirSync(app).filter((name) => name.endsWith('-light.png'))) {
      if (!named.has(file.replace('-light.png', ''))) { console.log(`NOT COMPARED ${file.replace('-light.png', '')}`); failed = true; }
    }
  }
  fs.mkdirSync(OUT, { recursive: true });
  const { server, origin } = await serve();
  const browser = await chromium.launch({ args: ['--font-render-hinting=none'] });
  const queue = wanted.filter((it) => !it.skip).flatMap((it) => [{ it, dark: false }, { it, dark: true }]);
  const drawn = [];
  await Promise.all([0, 1, 2, 3].map(async () => {
    for (let next = queue.shift(); next; next = queue.shift()) {
      const problems = await draw(browser, origin, next.it, next.dark, app);
      const name = `${next.it.app}-${next.dark ? 'dark' : 'light'}`;
      for (const problem of new Set(problems)) { console.log(`FAIL ${name}: ${problem}`); failed = true; }
      drawn.push({ name, ignore: (next.it.ignore ?? []).map((area) => area.box) });
    }
  }));
  await browser.close();
  server.close();
  const list = path.join(OUT, `list-${process.pid}.json`);
  fs.writeFileSync(list, JSON.stringify(drawn.filter((it) => fs.existsSync(path.join(OUT, `${it.name}-web.png`)))));
  const diff = spawnSync('python3', [path.join(__dirname, 'diff.py'), '--list', list, app, OUT], { stdio: ['ignore', 'inherit', 'inherit'] });
  fs.unlinkSync(list);
  for (const it of wanted.filter((one) => one.skip)) console.log(`skip ${it.app}: ${it.skip}`);
  process.exit(failed || diff.status ? 1 : 0);
})();
