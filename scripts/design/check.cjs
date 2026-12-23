'use strict';
// Draws prototypes through the canvas's own runtime, as a claude.ai Design canvas does, and fails on what loading can
// show: a script error, a part that failed, a missing file, text wider than the phone.
//
//   node scripts/design/check.cjs [--dark] [--out DIR] [--eval FILE.js] [Name[?route=words] ...]     default: every board
//   node scripts/design/check.cjs --compare design-shot.png Name                  puts the app's screenshot beside it
//
// --out DIR saves a screenshot of each at the app's own scale (3x). --eval runs a script in the page first (for a click).
// DRAFT=NAME also finds the boards of design/drafts/NAME, on top of the app's.
// The runtime is claude.ai's code, not ours: a session reads artifact-type/dc-runtime.js from the canvas with the
// Artifact tool and saves it as design/.runtime/dc-runtime.js (gitignored).
const fs = require('node:fs');
const http = require('node:http');
const path = require('node:path');
const { chromium } = require('playwright');

const ROOT = path.join(__dirname, '../..');
const CANVAS = path.join(ROOT, 'design/canvas');
const DRAFT = process.env.DRAFT && path.join(ROOT, 'design/drafts', process.env.DRAFT);
/** A file of the draft, else of the app's prototypes. */
const fileOf = (name) => (DRAFT && fs.existsSync(path.join(DRAFT, name)) ? path.join(DRAFT, name) : path.join(CANVAS, name));
const RUNTIME = path.join(ROOT, 'design/.runtime/dc-runtime.js');
const TYPES = { '.html': 'text/html; charset=utf-8', '.js': 'text/javascript; charset=utf-8', '.css': 'text/css; charset=utf-8', '.svg': 'image/svg+xml', '.webp': 'image/webp', '.png': 'image/png', '.ttf': 'font/ttf', '.json': 'application/json' };

/** Serves design/canvas with the runtime in place of support.js. */
const serve = () => new Promise((resolve) => {
  if (!fs.existsSync(RUNTIME)) throw new Error('design/.runtime/dc-runtime.js is missing; see the top of this file');
  const server = http.createServer((request, response) => {
    const name = decodeURIComponent(request.url.split('?')[0]).replace(/^\/+/, '');
    const file = name === 'support.js' ? RUNTIME : fileOf(name);
    if (name.includes('..') || !fs.existsSync(file) || fs.statSync(file).isDirectory()) {
      response.statusCode = 404;
      return response.end();
    }
    response.setHeader('content-type', TYPES[path.extname(file)] ?? 'application/octet-stream');
    return response.end(fs.readFileSync(file));
  }).listen(0, () => resolve({ server, origin: `http://localhost:${server.address().port}` }));
});

const boardNames = () => fs.readdirSync(DRAFT || CANVAS).filter((name) => name.endsWith('.dc.html')).map((name) => name.replace('.dc.html', '')).sort();

const sizeOf = (name) => {
  const source = fs.readFileSync(fileOf(`${name}.dc.html`), 'utf8');
  const size = source.match(/"\$preview":\{"width":(\d+),"height":(\d+)\}/);
  return size ? { width: Number(size[1]), height: Number(size[2]) } : { width: 360, height: 800 };
};

/** Opens one board and returns the page with the problems found so far (the list keeps filling). */
const open = async (browser, origin, spec, { dark = false, scale = 1, height, change } = {}) => {
  const [name, query = ''] = spec.split('?');
  const context = await browser.newContext({ viewport: { ...sizeOf(name), ...(height ? { height } : {}) }, deviceScaleFactor: scale, locale: 'en-US', timezoneId: 'UTC' });
  const page = await context.newPage();
  const problems = [];
  if (change) await page.route(`**/${name}.dc.html*`, async (route) => {
    const response = await route.fetch();
    await route.fulfill({ response, body: change(await response.text()) });
  });
  page.on('pageerror', (error) => problems.push(`script error: ${error.message.slice(0, 300)}`));
  page.on('console', (message) => {
    const text = message.text();
    if (text.includes('never resolved') || (message.type() === 'error' && !text.includes('status of 404'))) problems.push(text.slice(0, 300));
  });
  page.on('response', (response) => { if (response.status() === 404 && !/favicon.ico|%7B%7B/.test(response.url())) problems.push(`missing file: ${new URL(response.url()).pathname}`); });
  const search = [query, dark ? 'dark' : ''].filter(Boolean).join('&');
  await page.goto(`${origin}/${name}.dc.html${search ? `?${search}` : ''}`, { waitUntil: 'networkidle' });
  await page.evaluate(() => document.fonts.ready);
  return { page, context, problems, name };
};

/** What the drawn page shows is wrong, now. */
const inspect = (page) => page.evaluate(() => {
  const found = [];
  if (!document.querySelector('#dc-root > *')) found.push('nothing was drawn');
  for (const box of document.querySelectorAll('.sc-logic-error, [data-dc-error]')) found.push(`error box: ${box.textContent.slice(0, 200)}`);
  if (/\{\{|\bundefined\b|\[object Object\]|\bNaN\b/.test(document.body.innerText)) found.push(`unfilled text: ${document.body.innerText.match(/.{0,30}(\{\{|undefined|\[object Object\]|NaN).{0,30}/)?.[0]}`);
  for (const scroller of document.querySelectorAll('.phone, .phone .scroll')) {
    if (scroller.scrollWidth > scroller.clientWidth + 1) found.push(`wider than the screen by ${scroller.scrollWidth - scroller.clientWidth} px: .${scroller.className}`);
  }
  return found;
});

module.exports = { serve, open, inspect, boardNames, CANVAS, ROOT };

if (require.main === module) (async () => {
  const args = process.argv.slice(2);
  const take = (flag) => { const at = args.indexOf(flag); return at < 0 ? undefined : args.splice(at, 2)[1]; };
  const out = take('--out');
  const script = take('--eval');
  const compare = take('--compare');
  const dark = args.includes('--dark');
  const specs = args.filter((arg) => arg !== '--dark');
  const { server, origin } = await serve();
  const browser = await chromium.launch();
  let failed = false;
  for (const spec of specs.length ? specs : boardNames()) {
    const { page, context, problems, name } = await open(browser, origin, spec, { dark, scale: out || compare ? 3 : 1 });
    if (script) console.log((await page.evaluate(fs.readFileSync(script, 'utf8'))) ?? '');
    if (script) await page.waitForTimeout(500);
    problems.push(...(await inspect(page)));
    if (out || compare) {
      const dir = out ?? path.join(ROOT, 'design/.runtime/shots');
      fs.mkdirSync(dir, { recursive: true });
      const file = path.join(dir, `${spec.replace(/[^\w.-]+/g, '_')}${dark ? '-dark' : ''}.png`);
      await page.screenshot({ path: file });
      if (compare) {
        const pair = await context.newPage();
        const image = (from) => `data:image/png;base64,${fs.readFileSync(from).toString('base64')}`;
        await pair.setViewportSize({ width: 760, height: Math.max(800, page.viewportSize().height) });
        await pair.setContent(`<body style="margin:0;display:flex;gap:40px;background:#f0f"><img width="360" src="${image(compare)}"><img width="360" src="${image(file)}">`);
        await pair.screenshot({ path: file.replace('.png', '-beside-app.png') });
        console.log(`     ${file.replace('.png', '-beside-app.png')}  (app left, prototype right)`);
      } else console.log(`     ${file}`);
    }
    console.log(`${problems.length ? 'FAIL' : 'ok  '} ${spec}`);
    for (const problem of new Set(problems)) console.log(`     ${problem}`);
    failed ||= problems.length > 0;
    await context.close();
  }
  await browser.close();
  server.close();
  process.exit(failed ? 1 : 0);
})();
