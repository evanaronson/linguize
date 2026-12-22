'use strict';
// Compares the web components with Compose's: each text of Components.dc.html must sit within 1 dp of where the app
// draws it (design/components.json, which ComponentShotsTest compares with the app in CI).
//
//   node scripts/design/components.cjs [app/build/components.json]
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require('playwright');
const { serve, open, ROOT } = require('./check.cjs');

(async () => {
  const app = JSON.parse(fs.readFileSync(path.join(ROOT, process.argv[2] ?? 'design/components.json'), 'utf8'));
  const { server, origin } = await serve();
  const browser = await chromium.launch();
  const { page } = await open(browser, origin, 'Components');
  const web = await page.evaluate(() => {
    const found = [];
    const walker = document.createTreeWalker(document.querySelector('.phone'), NodeFilter.SHOW_ELEMENT | NodeFilter.SHOW_TEXT);
    for (let node = walker.nextNode(); node; node = walker.nextNode()) {
      const input = node.nodeName === 'INPUT';
      const text = input ? node.value || node.placeholder : node.nodeType === Node.TEXT_NODE ? node.textContent.trim() : '';
      if (!text) continue;
      const range = document.createRange();
      range.selectNodeContents(node);
      const box = (!input ? range : node.value ? node.closest('.field__box') : node).getBoundingClientRect();
      if (box.height && !node.parentElement.closest('.disclosure:not([data-open="true"]) .disclosure__content')) found.push({ text, left: box.left, middle: box.top + box.height / 2 });
    }
    return found;
  });
  const problems = [];
  // In order: the same text can be there twice.
  let at = 0;
  for (const { text, left, middle } of app) {
    const next = web.findIndex((item, index) => index >= at && item.text === text);
    if (next < 0) {
      problems.push(`"${text}" is missing, or in another place`);
      continue;
    }
    at = next + 1;
    const [x, y] = [web[next].left - left, web[next].middle - middle];
    if (Math.abs(x) > 1 || Math.abs(y) > 1) problems.push(`"${text}" is ${x.toFixed(1)} across and ${y.toFixed(1)} down from the app's`);
  }
  for (const problem of problems) console.log(problem);
  console.log(problems.length ? `${problems.length} of ${app.length} texts differ` : `All ${app.length} texts sit where the app draws them`);
  await browser.close();
  server.close();
  process.exit(problems.length ? 1 : 0);
})();
