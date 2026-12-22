'use strict';
// Clicks through the whole prototype as a person would, and says what is broken: a screen nothing leads to, a control that
// does nothing, a script error. A session's check, not CI's: it needs the runtime (see check.cjs).
//
//   node scripts/design/crawl.cjs [--seconds 170] [--only settings] [--new-user] [route ...]     default: lab_chat and phone:home
//
// From each route it opens Main.dc.html afresh, clicks one control, and looks. What a click opens in place (a menu, a
// dialog, a row's actions) is clicked in turn, and a text field is typed in once, for what that turns on. --only keeps to
// the routes whose kind starts with it, for one area. Skipped as meant to do nothing: the chosen radio, the open tab, and the home bar when home.
const fs = require('node:fs');
const path = require('node:path');
const { chromium } = require('playwright');
const { serve, open, inspect, CANVAS } = require('./check.cjs');

const PAGES = 3;
/** Routes looked at for one kind of screen: a second word shows little a first didn't. Settings' choices are all looked at. */
const ROUTES_PER_KIND = 2;
const CONTROLS_PER_SCREEN = 60;
/** Items of one list tried, by the template they were drawn from. */
const ITEMS_PER_LIST = 2;
const CLICKS_DEEP = 3;

const args = process.argv.slice(2);
const take = (flag) => { const at = args.indexOf(flag); return at < 0 ? undefined : args.splice(at, 2)[1]; };
const seconds = Number(take('--seconds') ?? 170);
const only = take('--only') ?? '';
/** The app as it is just after installing: no key, and every page empty. Some screens can't be reached yet. */
const newUser = args.includes('--new-user') && Boolean(args.splice(args.indexOf('--new-user'), 1));
const starts = args.length ? args : ['lab_chat', 'phone:home'];

const kinds = [...fs.readFileSync(path.join(CANVAS, 'Main.dc.html'), 'utf8').matchAll(/<sc-if value="\{\{(\w+)\}\}"[^>]*><dc-import/g)].map((match) => match[1]);
/** The screen of Main.dc.html a route opens: the same rule as its renderVals. */
const kindOf = (route) => {
  const page = route.startsWith('scoped:') ? route.split(':').slice(2).join(':') : route;
  const [name, ...rest] = page.split(':');
  return { settings: rest.length ? 'settings_choice' : 'settings', appvoice: rest.length ? 'appvoice_rule' : 'appvoice', phone: `phone_${rest[0]}`, lab_notes_current: 'lab_notes_note' }[name] ?? name;
};

/** In the page: every control that can be used now, each with a key that finds it again after a reload. */
const readControls = () => {
  const seen = {};
  const found = [];
  // Behind a dialog or an open menu nothing can be used.
  const covered = [...document.querySelectorAll('.device :is(.scrim, .menu-catcher, [aria-modal="true"])')].some((node) => node.checkVisibility());
  const onTop = (node, box) => {
    const hit = document.elementFromPoint(box.x + box.width / 2, box.y + box.height / 2);
    return Boolean(hit) && (node.contains(hit) || hit.contains(node));
  };
  for (const node of document.querySelectorAll('.device :is(button, a[href], input, textarea, [role="button"], [role="menuitem"], [role="option"], [role="link"], [role="tab"])')) {
    const box = node.getBoundingClientRect();
    if (!box.width || !box.height || node.disabled || node.getAttribute('aria-disabled') === 'true' || node.tabIndex < -1) continue;
    if (!node.checkVisibility({ visibilityProperty: true, opacityProperty: true })) continue;
    if (covered && !onTop(node, box)) continue;
    if (node.getAttribute('role') === 'radio' && node.getAttribute('aria-checked') === 'true') continue;
    if (node.getAttribute('aria-current') === 'page') continue;
    if (node.closest('.device__home') && LZ.nav.route === 'phone:home') continue;
    const types = node.matches('input, textarea');
    const label = (node.getAttribute('aria-label') || (types ? node.placeholder || node.labels?.[0]?.innerText : node.innerText) || node.className || node.tagName).replace(/\s+/g, ' ').trim().slice(0, 70);
    // The tabs and the home bar are the same on every screen, so once is enough.
    const shared = Boolean(node.closest('.app-tabs, .device__home'));
    const template = `${node.dataset.dcTpl ?? ''}.${node.className}`;
    const name = `${types ? 'type in ' : ''}${label}`;
    const nth = (seen[name] = (seen[name] ?? 0) + 1);
    found.push({ node, name: nth > 1 ? `${name} (${nth})` : name, template, shared, types });
  }
  return found;
};
const controlsIn = (page) => page.evaluate(`(${readControls})().map(({ node, ...rest }) => rest)`);
/** Looked for a little while: a screen may still be drawing. */
const findControl = async (page, name) => (await page.waitForFunction(`(${readControls})().find((it) => it.name === ${JSON.stringify(name)})?.node`,
  null, { polling: 100, timeout: 2000 }).catch(() => null))?.asElement();

/** What a person could see change: the page, what is typed in it, what has the focus, and where the app is. */
const readScene = () => JSON.stringify([LZ.nav.stack, document.querySelector('.device').outerHTML,
  [...document.querySelectorAll('.device :is(input, textarea)')].map((node) => node.value), [...document.querySelectorAll('.device .scroll')].map((node) => node.scrollTop)]);

const main = async () => {
  const until = Date.now() + seconds * 1000;
  const { server, origin } = await serve();
  const browser = await chromium.launch();
  const routes = new Map();
  const tried = new Set();
  const dead = new Set();
  const errors = new Map();
  // New screens first, then controls on them, then what those opened.
  const queues = [[], [], [], []];
  let busy = 0;
  let clicks = 0;

  const reach = (route, from) => {
    if (!route || routes.has(route)) return;
    const kind = kindOf(route);
    const same = [...routes.values()].filter((it) => it.kind === kind && it.opened).length;
    const opened = kind.startsWith(only) && (kind === 'settings_choice' || same < ROUTES_PER_KIND);
    routes.set(route, { kind, from, opened });
    if (opened) queues[0].push({ route, steps: [] });
  };
  const fail = (where, problems) => { for (const problem of problems) if (!errors.has(problem)) errors.set(problem, where); };

  const worker = async () => {
    const { page, context, problems } = await open(browser, origin, 'Main?route=lab_chat');
    // A link out of the app opens a tab of its own; nothing outside is fetched.
    let leftTheApp = false;
    await context.route((url) => url.origin !== origin && url.protocol.startsWith('http'), (request) => request.abort());
    context.on('page', (tab) => { leftTheApp = true; tab.close().catch(() => undefined); });
    page.on('download', () => { leftTheApp = true; });
    page.setDefaultTimeout(4000);

    const settled = async (atMost = 1200) => {
      let last = null;
      for (const end = Date.now() + atMost; Date.now() < end;) {
        const now = await page.evaluate(readScene);
        if (now === last) return now;
        last = now;
        await page.waitForTimeout(60);
      }
      return last;
    };

    const look = async ({ route, steps }) => {
      const where = [route, ...steps].join(' › ');
      problems.length = 0;
      await page.goto(`${origin}/${newUser ? 'FirstRun' : 'Main'}.dc.html?route=${encodeURIComponent(route)}`, { waitUntil: 'load' });
      const drawn = await page.waitForFunction(() => document.querySelector('.device .phone .sc-host > *, .device .phone .phone'), null, { polling: 50 }).catch(() => null);
      if (!drawn) return fail(where, [...problems, 'nothing was drawn']);
      let before = await settled();
      let known = steps.length ? new Set((await controlsIn(page)).map(({ name }) => name)) : new Set();
      for (const [index, step] of steps.entries()) {
        const control = await findControl(page, step);
        if (!control) return fail(where, [`"${step}" was gone when looked for again`]);
        if (index === steps.length - 1) {
          known = new Set((await controlsIn(page)).map(({ name }) => name));
          before = await settled();
        }
        leftTheApp = false;
        clicks += 1;
        try {
          if (step.startsWith('type in ')) await control.fill('Hola');
          else await control.click();
        } catch (error) {
          // Scrolling to it was enough to change it, as for a list that loads more at its end.
          if (/not attached/.test(error.message)) continue;
          return fail(where, [`"${step}" can't be clicked: ${/intercepts pointer events/.test(error.message) ? 'something covers it' : error.message.split('\n')[0]}`]);
        }
        if (index < steps.length - 1) await settled();
      }
      if (steps.length) {
        const changed = await page.waitForFunction(`(${readScene})() !== ${JSON.stringify(before)}`, null, { polling: 50, timeout: 700 }).then(() => true, () => false);
        if (!changed && !leftTheApp) dead.add(where);
        await settled();
      }
      fail(where, [...problems, ...(await inspect(page))]);

      const now = await page.evaluate(() => LZ.nav.route);
      if (steps.length && now !== route) return reach(now, where);
      if (steps.length >= CLICKS_DEEP) return undefined;
      const kind = kindOf(route) === 'settings_choice' ? route : kindOf(route);
      const perList = {};
      const fresh = (await controlsIn(page)).filter(({ name, template, shared }) => {
        if (known.has(name)) return false;
        const key = shared ? name : `${kind} ${name}`;
        if (tried.has(key) || (perList[template] = (perList[template] ?? 0) + 1) > ITEMS_PER_LIST) return false;
        tried.add(key);
        return true;
      });
      for (const { name } of fresh.slice(0, CONTROLS_PER_SCREEN)) queues[Math.min(steps.length + 1, 3)].push({ route, steps: [...steps, name] });
      return undefined;
    };

    while (Date.now() < until) {
      const task = queues.find((queue) => queue.length)?.shift();
      if (!task) {
        if (!busy) break;
        await new Promise((resolve) => setTimeout(resolve, 50));
        continue;
      }
      busy += 1;
      await look(task).catch((error) => fail([task.route, ...task.steps].join(' › '), [`the crawl stopped here: ${error.message.split('\n')[0]}`]));
      busy -= 1;
    }
    await context.close();
  };

  const began = Date.now();
  for (const route of starts) reach(route, 'the start');
  await Promise.all(Array.from({ length: PAGES }, worker));
  await browser.close();
  server.close();

  const left = queues.flat().map(({ route, steps }) => [route, ...steps].join(' › '));
  const reached = new Set([...routes.values()].map(({ kind }) => kind));
  const missed = newUser ? [] : kinds.filter((kind) => !reached.has(kind) && kind.startsWith(only));
  console.log(`${clicks} clicks in ${Math.round((Date.now() - began) / 1000)} s, ${routes.size} routes, ${reached.size} of ${kinds.length} kinds of screen${left.length ? `; out of time with ${left.length} left to try` : ''}`);
  for (const kind of kinds.filter((it) => reached.has(it))) console.log(`     ${kind}: ${[...routes].filter(([, it]) => it.kind === kind).map(([route]) => route).slice(0, 4).join(', ')}`);
  const list = (title, lines) => { console.log(`\n${title}: ${lines.length || 'none'}`); for (const line of lines) console.log(`     ${line}`); };
  list('Screens never reached', missed);
  list('Controls that did nothing', [...dead].sort());
  if (left.length) list('Not tried, for want of time (--seconds)', left);
  list('Errors', [...errors].map(([problem, where]) => `${where}\n         ${problem}`));
  process.exit(missed.length || dead.size || errors.size ? 1 : 0);
};

main();
