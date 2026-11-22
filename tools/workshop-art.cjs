// Artwork is authored in the same saddle coordinates as the prototype's rider.
const {createCanvas,Path2D}=require('@napi-rs/canvas');
const fs=require('node:fs'),path=require('node:path');
const out=path.resolve(__dirname,'../app/src/main/res/drawable-nodpi');
const ink='#293e40', cream='#fff1cf', red='#ac453a', teal='#367975', gold='#eab85b';
let c;
function pathInk(d,fill,stroke=ink,w=2){
  const p=new Path2D(d);if(fill){c.fillStyle=fill;c.fill(p);}
  if(stroke){c.lineWidth=w;c.strokeStyle=stroke;c.lineJoin='round';c.lineCap='round';c.stroke(p);}
}
function oval(x,y,rx,ry,fill,stroke=ink,w=2){
  c.beginPath();c.ellipse(x,y,rx,ry,0,0,Math.PI*2);if(fill){c.fillStyle=fill;c.fill();}
  if(stroke){c.strokeStyle=stroke;c.lineWidth=w;c.stroke();}
}
function line(x,y,u,v,color,width){pathInk('M'+x+' '+y+' L'+u+' '+v,null,color,width);}
const bikes=createCanvas(256*8,180*4);c=bikes.getContext('2d');
for(let model=0;model<4;model++)for(let frame=0;frame<8;frame++){
  c.save();c.translate(256*frame+128,180*model+174);
  const color=[red,'#d19322','#406654','#4b5876'][model],rx=[-57,-62,-63,-65][model],fx=[56,63,62,64][model];
  for(const x of [rx,fx]){
    const radius=model===1&&x===rx?34:42;
    oval(x,-radius,radius-3,radius-3,model===3&&x===rx?'#596375':cream,ink,model===2?8:5);
    oval(x,-radius,radius-8,radius-8,null,model===3?'#c9a366':'#9e9c88',1.4);
    for(let j=0;j<(model===3&&x===rx?5:16);j++){
      let a=Math.PI*2*j/(model===3&&x===rx?5:16)+frame*Math.PI/64;
      line(x,-radius,x+Math.cos(a)*(radius-6),-radius+Math.sin(a)*(radius-6),model===3?'#b7b4ac':'#90948b',model===3?2:1.3);
    }
    if(model===2)for(let j=0;j<24;j++){let a=j*Math.PI/12;line(x+39*Math.cos(a),-42+39*Math.sin(a),x+42*Math.cos(a+.03),-42+42*Math.sin(a+.03),ink,3.4);}
    oval(x,-radius,3.6,3.6,gold);
  }
  const framePaths=[
    'M-57 -42 L-21 -119 L0 -48 L-57 -42 M-9 -77 Q14 -74 41 -116 M0 -48 L42 -116 L56 -42',
    'M-62 -34 L-22 -106 L0 -48 L-62 -34 M-22 -106 L44 -122 L0 -48 M44 -122 L63 -42',
    'M-63 -42 L-27 -103 L0 -49 L-63 -42 M-27 -103 L40 -119 L0 -49 M40 -119 L62 -42',
    'M-65 -42 L-22 -118 L0 -49 L-65 -42 M-22 -118 Q9 -127 45 -122 L0 -49 M45 -122 L64 -42'
  ];
  pathInk(framePaths[model],null,ink,model===2?9:6);pathInk(framePaths[model],null,color,model===2?6:3.8);
  line(-20,-109,-23,-127,ink,3);pathInk('M-37 -128 Q-39 -137 -25 -134 L-9 -130 Q-6 -125 -18 -124 Z','#764d3c');
  pathInk('M-56 -45 Q-24 -56 0 -57 Q15 -55 10 -45 L-53 -37 Z',model===0?'#cc8e66':null,'#746b56',1.6);
  oval(0,-48,8,8,gold);line(0,-48,10*Math.cos(frame*Math.PI/4),-48+10*Math.sin(frame*Math.PI/4),ink,3);
  if(model===0){
    pathInk('M-103 -49 Q-94 -99 -55 -92 M18 -74 Q62 -107 97 -63',null,'#b07e55',4);
    pathInk('M43 -116 Q49 -147 64 -146 L71 -139',null,ink,4);
    pathInk('M49 -139 L98 -139 L90 -113 L58 -113 Z','#be8a55');
    for(let x=55;x<93;x+=7)line(x,-137,x-2,-115,'#785837',1.4);
    for(let y=-133;y<=-118;y+=5)line(55,y,92,y,'#edc585',1.8);
    pathInk('M58 -140 l-2 -13 20 -4 4 17 Z',cream);pathInk('M60 -152 l9 7 7 -10',null,red,1.4);
  }else if(model===1){
    pathInk('M44 -120 L54 -132 Q79 -144 77 -126 Q76 -117 68 -122',null,ink,4);
    pathInk('M-32 -102 L-8 -108 L-2 -92 L-25 -85 Z','#e5af35');oval(-17,-96,5,4,'#f8d766',null);
    pathInk('M2 -105 l18 -4 -14 21 Z',cream,'#ad761c',1.5);
  }else if(model===2){
    pathInk('M-106 -91 L-43 -91 M-98 -91 L-63 -43 L-47 -91',null,ink,3);
    pathInk('M-95 -87 L-62 -87 L-59 -55 L-71 -49 L-94 -55 Z','#a16b42');
    pathInk('M-96 -86 L-63 -86 L-66 -73 L-94 -72 Z','#bd8950');line(-82,-85,-81,-56,'#e8c190',4);
    pathInk('M34 -110 L47 -82',null,cream,4);pathInk('M41 -117 L35 -137 L62 -144',null,ink,5);
    pathInk('M-86 -91 Q-94 -102 -85 -106 L-56 -106 Q-48 -96 -57 -91 Z','#909b77');
    line(-78,-104,-78,-92,ink,2);line(-65,-105,-65,-92,ink,2);
  }else{
    pathInk('M-18 -115 Q12 -128 45 -121 L6 -76 Z','#414c6a');pathInk('M-1 -111 l29 -6 -18 12 9 -1 -22 17 10 -16 Z',gold,null);
    pathInk('M42 -120 L44 -137 L75 -137 Q84 -130 74 -123',null,ink,4);
    pathInk('M56 -141 L68 -143 L72 -133 L56 -134 Z','#d6aa63');oval(71,-138,3,5,cream);
  }
  c.restore();
}
fs.writeFileSync(path.join(out,'bicycles.webp'),bikes.toBuffer('image/webp',92));
