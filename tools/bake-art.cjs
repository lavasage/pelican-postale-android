const fs = require('node:fs');
const path = require('node:path');
const vm = require('node:vm');
const { createCanvas } = require('@napi-rs/canvas');
const source = fs.readFileSync(process.argv[2], 'utf8');
const output = path.resolve(__dirname, '../app/src/main/res/drawable-nodpi');
fs.mkdirSync(output, {recursive:true});
const palette = source.match(/  const C = \{[\s\S]*?\n  \};/)[0];
const art = ['rr','thickLine','drawRiderLocal','drawWheel','drawFender','drawLeg','drawBasket','drawFish','drawCrab','drawBall','drawPuddle','drawBanner','drawRing','drawHeart'].map(name => source.match(new RegExp('  function '+name+'\\([^]*?\\n  }'))[0]).join('\n');
const frames = createCanvas(320*8,280*4);
const ctx = frames.getContext('2d');
const game = { clock:0 }, player = {};
const scope = vm.createContext({ctx,Game:game,Player:player,SCENE:{starPower:0}, TAU:Math.PI*2, groundY:0, unit:1, lerp:(start,end,amount)=>start+(end-start)*amount, nearestCatchPoint:()=>null});
vm.runInContext(palette+'\n'+art,scope);
for(let pose=0;pose<4;pose++) for(let phase=0;phase<8;phase++) {
  game.clock=phase/8; Object.assign(player,{wheelAngle:phase*Math.PI/4,grounded:pose<2,gliding:pose===3,wingBurst:0.5});
  ctx.save();ctx.translate(phase*320+133,pose*280+270);scope.drawRiderLocal(pose===1?1:0);ctx.restore();
}
fs.writeFileSync(path.join(output,'courier.png'),frames.toBuffer('image/png'));
// Keep the moving bird and its front wing separate so a garment sits behind the feathers.
const riderSource=source.match(/  function drawRiderLocal\([^]*?\n  }/)[0];
const body=riderSource.replace(/\/\/ Wheels\.[^]*?\/\/ Tail feathers\./,"// Tail feathers.")
    .replace(/\/\/ Handlebar and bell\.[^]*?\/\/ Wing\./,"// Wing.");
for(const [name,definition] of [
  ["rider_body",body.slice(0,body.indexOf("// Wing."))+"}"],
  ["rider_wing",riderSource.slice(0,riderSource.indexOf("// Far leg"))+
    riderSource.slice(riderSource.indexOf("// Wing."))]
]){
  const layer=createCanvas(320*8,280*4);scope.ctx=layer.getContext("2d");vm.runInContext(definition,scope);
  for(let pose=0;pose<4;pose++)for(let phase=0;phase<8;phase++){
    game.clock=phase/8;Object.assign(player,{wheelAngle:phase*Math.PI/4,grounded:pose<2,gliding:pose===3,wingBurst:.5});
    scope.ctx.save();scope.ctx.translate(phase*320+133,pose*280+270);scope.drawRiderLocal(pose===1?1:0);scope.ctx.restore();
  }
  fs.writeFileSync(path.join(output,name+".png"),layer.toBuffer("image/png"));
}
const icons=createCanvas(240*4,240*2);scope.ctx=icons.getContext('2d');
['drawFish','drawFish','drawCrab','drawBall','drawPuddle','drawBanner','drawRing','drawHeart'].forEach((name,index)=>{
  const brush=scope.ctx;brush.save();brush.translate(index%4*240+120,Math.floor(index/4)*240+(index===5?222:120));
  scope[name]({x:0,phase:0,yOff:0,rot:0,gold:index===1});brush.restore();
});
fs.writeFileSync(path.join(output,'roadside.png'),icons.toBuffer('image/png'));
const icon=createCanvas(192,192), brush=icon.getContext('2d');
brush.fillStyle='#244d54';brush.fillRect(0,0,192,192);brush.fillStyle='#eab24b';brush.beginPath();brush.arc(96,96,79,0,Math.PI*2);brush.fill();
brush.drawImage(frames,0,0,320,280,-12,8,215,184);fs.writeFileSync(path.join(output,'postmark.png'),icon.toBuffer('image/png'));
