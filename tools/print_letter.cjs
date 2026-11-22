// Render the HTML edition's frames and exercise offline playback on desktop and mobile layouts.
const { chromium } = require('playwright');
const fs = require('node:fs');
const path = require('node:path');
const { pathToFileURL } = require('node:url');
const assert = require('node:assert/strict');

const root = path.resolve(__dirname, '..');
const output = path.join(root, 'build', 'qa', 'web-letter');
const url = pathToFileURL(path.join(root, 'dist', 'Pelican-Letter.html')).href;
async function main() {
  fs.mkdirSync(output,{recursive:true});
  const browser = await chromium.launch({executablePath: process.argv[2], headless: true});
  try {
    const context = await browser.newContext({viewport:{width:1280,height:720},deviceScaleFactor:1,offline:true});
    const page = await context.newPage();
    const errors = [], external = [];
    page.on('pageerror', e => errors.push(String(e)));
    page.on('request', req => {if(/^https?:/.test(req.url()))external.push(req.url());});
    await page.goto(url+'?capture=1');
    const scenes = await page.locator('select option').count();
    const timeline=await page.evaluate(()=>JSON.parse(document.querySelector('#edition').textContent).shots);
    assert.equal(scenes,timeline.length);
    assert.equal(timeline[scenes-1].end,144.6);
    assert.deepEqual(timeline.filter(s=>s.kind==='dispatch').map(s=>s.at),['01:42:04','01:42:04','01:42:04','01:42:07']);
    for(let i=0;i<scenes;i++){
      const size = await page.evaluate(index => window.printShot(index),i);
      assert.deepEqual(size,{width:1280,height:720});
      const overflow=await page.locator('.lines p').evaluateAll(nodes=>nodes.some(n=>n.scrollWidth>n.clientWidth+1));
      assert.equal(overflow,false,'Clipped text on shot '+i);
      assert.equal(await page.locator('.art').evaluate(n=>n.scrollHeight>n.clientHeight+1||n.scrollWidth>n.clientWidth+1),false,'Art overflow on shot '+i);
      if(timeline[i].kind==='dispatch')assert.equal(await page.locator('.wire').count(),timeline[i].count);
      await page.locator('.film').screenshot({path:path.join(output,'plate-'+String(i).padStart(2,'0')+'.png')});
    }
    await page.goto(url);
    await page.waitForFunction(()=>document.querySelector('video').readyState>=2);
    const duration=await page.locator('video').evaluate(v=>v.duration);
    assert.ok(Math.abs(duration-144.6)<.05);
    await page.getByRole('button',{name:'播放回信'}).click();
    await page.waitForFunction(()=>document.querySelector('video').currentTime>.25);
    await page.getByRole('button',{name:'暂停',exact:true}).click();
    await page.getByRole('button',{name:'静音',exact:true}).click();
    assert.equal(await page.locator('video').evaluate(v=>v.paused&&v.muted),true);
    await page.locator('select').selectOption({label:'地区手账'});
    await page.waitForFunction(()=>!document.querySelector('video').seeking&&document.querySelectorAll('.wire').length===4);
    await page.locator('.player').screenshot({path:path.join(output,'desktop.png')});
    await page.setViewportSize({width:390,height:844});
    await page.locator('select').selectOption({label:'鱼获'});
    await page.waitForFunction(()=>!document.querySelector('video').seeking&&document.querySelector('.balance')?.textContent==='2,866');
    assert.equal(await page.evaluate(()=>document.documentElement.scrollWidth<=innerWidth),true);
    await page.screenshot({path:path.join(output,'portrait.png')});
    await page.setViewportSize({width:844,height:390});
    await page.locator('select').selectOption({label:'实录'});
    await page.waitForFunction(()=>!document.querySelector('video').seeking&&document.querySelector('.art').hidden);
    await page.screenshot({path:path.join(output,'landscape.png')});
    await page.locator('.seek').evaluate(n=>{
      n.value=Number(n.max)-.25;n.dispatchEvent(new Event('input'));
    });
    await page.locator('.toggle').click();
    await page.waitForFunction(()=>document.querySelector('video').ended);
    await page.getByRole('button',{name:'重播',exact:true}).click();
    await page.waitForFunction(()=>{const v=document.querySelector('video');return !v.paused&&v.currentTime>.05&&v.currentTime<3;});
    assert.deepEqual(errors,[]);assert.deepEqual(external,[]);
    fs.writeFileSync(path.join(output,'browser-check.json'),JSON.stringify({scenes,duration,externalRequests:external,errors,offlinePlayback:true,portrait:true,landscape:true,replay:true},null,2));
    console.log('Verified browser plates, offline playback, seeking, mute, replay and mobile layouts.');
  } finally {await browser.close();}
}
main().catch(e=>{console.error(e);process.exitCode=1;});
