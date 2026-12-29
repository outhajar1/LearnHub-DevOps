import { test, expect } from '@playwright/test';
import { randomUUID } from 'node:crypto';

test.use({channel:'chrome',viewport:{width:1440,height:900}});
test('category CRUD survives a page reload', async ({page}) => {
  const name = 'Browser ' + randomUUID();
  await page.goto(process.env.LEARNHUB_URL || 'http://127.0.0.1:5174', {waitUntil:'domcontentloaded'});
  const categories = page.locator('nav').getByText('Categories');
  await categories.click();
  await page.getByRole('button',{name:'Add category'}).first().click();
  const input = page.getByPlaceholder('e.g. Development');
  await input.fill(name);
  await page.locator('form.modal button[type=submit]').click();
  const card = page.locator('article').filter({hasText:name});
  await card.getByTitle('Edit').click();
  await input.fill(name + ' edited');
  await page.locator('form.modal button[type=submit]').click();
  await expect(card).toContainText('edited');
  await page.reload({waitUntil:'domcontentloaded'});
  await categories.click();
  await expect(card).toContainText('edited');
  if (process.env.CAPTURE_EVIDENCE) await page.screenshot({ path: '../docs/evidence/category.png', fullPage: true });
  page.once('dialog', dialog => dialog.accept());
  await card.getByTitle('Delete').click();
  await expect(card).toHaveCount(0);
  for (const name of ['My Courses', 'Learners', 'Enrollments', 'Analytics']) {
    await page.locator('nav').getByText(name).click();
    await expect(page.locator('main')).toBeVisible();
  }
});

test('Grafana dashboard and Prometheus target are live', async ({page, request}) => {
  test.setTimeout(60000);
  await expect.poll(async () => {
    const res = await request.get('http://127.0.0.1:9090/api/v1/query', {params:{query:'up{job="learnhub"}'}});
    return (await res.json()).data.result[0]?.value[1];
  }, {timeout:30000}).toBe('1');
  await page.goto('http://127.0.0.1:3001/d/learnhub/learnhub?from=now-10m&to=now&kiosk', {waitUntil:'domcontentloaded'});
  for (const panel of ['API availability', 'Requests per second', 'Heap used (bytes)', 'Active database connections']) {
    await expect(page.getByText(panel, {exact:true}).first()).toBeVisible({timeout:15000});
  }
  if (process.env.CAPTURE_EVIDENCE) {
    await page.locator('canvas').first().waitFor();
    await page.screenshot({path:'../docs/evidence/grafana.png',fullPage:true});
  }
});
