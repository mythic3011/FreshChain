import assert from 'node:assert/strict';
import { readFile } from 'node:fs/promises';
import { chromium } from 'playwright';

assert(process.env.FRESHCHAIN_BROWSER_URL, 'Set FRESHCHAIN_BROWSER_URL to the disposable app URL');
const url = new URL(process.env.FRESHCHAIN_BROWSER_URL);
assert(
  ['http:', 'https:'].includes(url.protocol)
    && ['127.0.0.1', 'localhost', '[::1]'].includes(url.hostname)
    && !url.username && !url.password,
  'Use a loopback test stack',
);
const fixturePath = process.env.FRESHCHAIN_BROWSER_CREDENTIALS;
const credentials = fixturePath
  ? await readFile(fixturePath, 'utf8').then(JSON.parse).catch(() => {
    throw new Error('Could not read the fixture credentials JSON file');
  })
  : { username: process.env.FRESHCHAIN_BROWSER_USER, password: process.env.FRESHCHAIN_BROWSER_PASSWORD };
assert(
  typeof credentials?.username === 'string' && credentials.username
    && typeof credentials.password === 'string' && credentials.password,
  'Disposable fixture credentials are required',
);

const browser = await chromium.launch({
  headless: true,
  executablePath: process.env.FRESHCHAIN_BROWSER_EXECUTABLE,
});
try {
  const page = await browser.newPage({
    viewport: { width: 1440, height: 1000 },
    serviceWorkers: 'block',
  });
  page.setDefaultTimeout(15_000);
  await page.route('**/*', (route) =>
    new URL(route.request().url()).origin === url.origin ? route.continue() : route.abort());
  const get = (path) => page.request.get(new URL(path, url).href, { maxRedirects: 0 });
  assert.equal((await get('/api/v1/auth/providers')).status(), 200, 'Auth providers route');
  const reportingPath = '/api/v1/reporting';
  assert.equal((await get(reportingPath)).status(), 401, 'Anonymous reporting access');
  assert.equal((await page.goto(url.href))?.status(), 200, 'SPA entry route');
  await page.getByLabel('Username').fill(credentials.username);
  await page.getByLabel('Password').fill(credentials.password);
  const [login] = await Promise.all([
    page.waitForResponse((response) =>
      new URL(response.url()).pathname === '/api/v1/auth/login'
      && response.request().method() === 'POST'),
    page.getByRole('button', { name: 'Sign In', exact: true }).click(),
  ]);
  assert.equal(login.status(), 200, 'Seeded sign-in');
  const session = await (await get('/api/v1/auth/session')).json();
  assert(session.authenticated && session.user?.role === 'Admin', 'Seeded Admin session');

  const report = await get(reportingPath);
  assert.equal(report.status(), 200, 'Authenticated reporting route');
  const { status, data: { demand } } = await report.json();
  assert.equal(status, 'ready', 'Reporting data state');
  const total = demand.byStatus.reduce((sum, entry) => sum + entry.count, 0);
  assert.equal(total, 20, 'Expected 20 seeded records in the demand chart');

  await page.getByRole('link', { name: 'Reporting', exact: true }).first().click();
  await page.getByRole('link', { name: 'Demand', exact: true }).click();

  const table = page.getByRole('table');
  const rows = table.locator('tbody tr');
  await rows.nth(total - 1).waitFor();
  assert.equal(await rows.count(), total, 'Demand table record count');
  // Wait for every rendered bar to reach a stable, nonzero geometry.
  await page.waitForFunction((expectedBars) => {
    const bars = [...document.querySelectorAll('.recharts-bar-rectangle')];
    if (bars.length !== expectedBars || !bars.length) return false;
    const geometry = bars.map((bar) => {
      const { x, y, width, height } = bar.getBoundingClientRect();
      return [x, y, width, height].map((v) => Math.round(v * 10) / 10).join(',');
    });
    if (geometry.some((g) => g.split(',').slice(2).some((v) => Number(v) <= 0))) return false;
    const signature = geometry.join(';');
    const state = window.__freshchainChartState ??= { signature, since: performance.now() };
    if (state.signature !== signature) {
      state.signature = signature;
      state.since = performance.now();
    }
    return performance.now() - state.since >= 500;
  }, demand.byStatus.length, { timeout: 15_000 });

  const bars = page.locator('.recharts-bar-rectangle path');
  const tooltip = page.locator('.recharts-tooltip-wrapper');
  for (const [index, entry] of demand.byStatus.entries()) {
    await bars.nth(index).hover();
    await tooltip.getByText(entry.status, { exact: true }).waitFor();
    const count = Number(await tooltip.locator('.recharts-tooltip-item-value').innerText());
    assert.equal(count, entry.count, `Displayed count for ${entry.status}`);
  }

  for (const row of await rows.all()) {
    const visible = await row.evaluate((el) => {
      el.scrollIntoView({ block: 'center', inline: 'nearest', behavior: 'instant' });
      const rect = el.getBoundingClientRect();
      if (rect.top < 0 || rect.left < 0 || rect.bottom > innerHeight || rect.right > innerWidth) return false;
      return [...el.querySelectorAll('td')].every((cell) => {
        const { left, right, top, bottom } = cell.getBoundingClientRect();
        const x = (left + right) / 2;
        return [top + 1, bottom - 1].every((y) => cell.contains(document.elementFromPoint(x, y)));
      });
    });
    assert(visible, 'A complete demand row is obscured by fixed navigation or outside the viewport');
  }

  const search = page.getByPlaceholder('Search reservations, shops, fruit, or status...');
  for (const query of ['Orange', 'oRaNgE']) {
    await search.fill('no matching fixture record');
    await table.getByText('No reserve demand records.', { exact: true }).waitFor();
    await search.fill(query);
    await table.getByText('Orange', { exact: true }).waitFor();
    assert.equal(await rows.count(), 1, 'Orange must return exactly one demand record');
  }
  await search.clear();
  await rows.nth(total - 1).waitFor();
  assert.equal(await rows.count(), total, 'Clearing search restores seeded demand');

  console.log('PASS: seeded Admin login, settled demand bars totaling 20, complete rows, Orange returns one');
} catch (error) {
  const message = String(error).split('\n', 1)[0].replaceAll(credentials.password, '[fixture password]')
    .replaceAll(credentials.username, '[fixture username]');
  console.error(message);
  process.exitCode = 1;
} finally {
  await browser.close();
}
