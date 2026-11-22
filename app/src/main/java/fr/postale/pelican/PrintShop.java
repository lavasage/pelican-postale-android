package fr.postale.pelican;

import android.content.Context;
import android.graphics.*;
import java.util.Locale;
import java.util.Random;

final class PrintShop {
    static final int PAPER=0xfff7eedb, INK=0xff244d54, SEA=0xff28797a, RED=0xffa74632, GOLD=0xffeab24b, PALE=0xffe6d6b6;
    static final Typeface SERIF=Typeface.create("serif",Typeface.BOLD_ITALIC), SANS=Typeface.create("sans-serif",0), CAPS=Typeface.create("sans-serif-medium",0);
    final LightingColorFilter[] evening=new LightingColorFilter[33];
    final Bitmap horizons,rider,wing,bicycles,wardrobe,items,tile,cover,stock; final android.util.LruCache<Integer,Bitmap> leaves=new android.util.LruCache<>(2); final Paint pen=new Paint(3);final Path shape=new Path();final Rect src=new Rect();final RectF dest=new RectF();final BitmapShader paper;
    int outfit,currentBike;final android.content.res.Resources resources;
    PrintShop(Context context){resources=context.getResources();horizons=BitmapFactory.decodeResource(resources,R.drawable.horizons);
        for(int step=0;step<evening.length;step++){float amount=step/32f;evening[step]=new LightingColorFilter(mix(0xffffffff,0xff485d84,amount),mix(0xff000000,0xff0d1824,amount));}
        stock=BitmapFactory.decodeResource(resources,R.drawable.counter_stock);cover=BitmapFactory.decodeResource(resources,R.drawable.cover_plate);rider=BitmapFactory.decodeResource(resources,R.drawable.rider_body);wing=BitmapFactory.decodeResource(resources,R.drawable.rider_wing);bicycles=BitmapFactory.decodeResource(resources,R.drawable.bicycles);wardrobe=BitmapFactory.decodeResource(resources,R.drawable.wardrobe);items=BitmapFactory.decodeResource(context.getResources(),R.drawable.roadside);
        int[] dots=new int[96*96];Random noise=new Random(1987);for(int index=0;index<dots.length;index++){int light=noise.nextInt(20);dots[index]=(light<<24)|(index%2==0?0x725638:0xffffff);}tile=Bitmap.createBitmap(dots,96,96,Bitmap.Config.ARGB_8888);paper=new BitmapShader(tile,Shader.TileMode.REPEAT,Shader.TileMode.REPEAT);}
    void color(int ink){pen.setShader(null);pen.setStyle(Paint.Style.FILL);pen.setColor(ink);}
    void box(Canvas canvas,float left,float top,float right,float bottom,int ink){color(ink);canvas.drawRect(left,top,right,bottom,pen);}
    void dot(Canvas canvas,float left,float top,float radius,int ink){color(ink);canvas.drawCircle(left,top,radius,pen);}
    void heart(Canvas canvas,float left,float top,boolean full){
        canvas.save();canvas.translate(left,top);
        box(canvas,-7,-1,7,14,full?PAPER:0xffc8c1ad);
        for(int edge=-4;edge<=4;edge+=4){dot(canvas,edge,-1,.8f,INK);dot(canvas,edge,14,.8f,INK);}
        dot(canvas,-7,6.5f,1,INK);dot(canvas,7,6.5f,1,INK);
        shape.rewind();shape.moveTo(0,4.3f);
        shape.cubicTo(-3.8f,-.2f,-7.2f,5.5f,0,10.6f);shape.cubicTo(7.2f,5.5f,3.8f,-.2f,0,4.3f);shape.close();
        color(full?RED:0xff6b726c);if(!full){pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(.85f);}
        canvas.drawPath(shape,pen);pen.setStyle(Paint.Style.FILL);canvas.restore();
    }
    void line(Canvas canvas,float left,float top,float right,float bottom,float weight,int ink){color(ink);pen.setStrokeWidth(weight);canvas.drawLine(left,top,right,bottom,pen);}
    void text(Canvas canvas,String words,float left,float base,float size,int ink,Typeface face){color(ink);pen.setTextAlign(Paint.Align.LEFT);pen.setTypeface(face);pen.setTextSize(size);canvas.drawText(words,left,base,pen);}
    void tri(Canvas canvas,float left,float top,float mid,float tip,float right,float bottom,int ink){shape.rewind();shape.moveTo(left,top);shape.lineTo(mid,tip);shape.lineTo(right,bottom);shape.close();color(ink);canvas.drawPath(shape,pen);}
    static int mix(int start,int end,float amount){return Color.rgb((int)(Color.red(start)+(Color.red(end)-Color.red(start))*amount),(int)(Color.green(start)+(Color.green(end)-Color.green(start))*amount),(int)(Color.blue(start)+(Color.blue(end)-Color.blue(start))*amount));}
    static float night(float hour){return Math.max(0,Math.min(1,Math.abs(hour-12)/4.5f-1.24f));}
    void grain(Canvas canvas,float width,float height){color(-1);pen.setShader(paper);canvas.drawRect(0,0,width,height,pen);pen.setShader(null);}
    private void model(Canvas canvas,int bike,int frame){
        int col=frame&7;src.set(col*256,bike*180,col*256+256,bike*180+180);
        dest.set(-128,-174,128,6);color(-1);canvas.drawBitmap(bicycles,src,dest,pen);
    }
    void bicycle(Canvas canvas,float x,float ground,float size,int bike){canvas.save();canvas.translate(x,ground);canvas.scale(size,size);model(canvas,bike,0);canvas.restore();}
    void birdLayer(Canvas canvas,Bitmap bitmap,int pose,int frame){
        int col=frame&7;src.set(col*320,pose*280,col*320+320,pose*280+280);dest.set(-133,-270,187,10);
        color(-1);canvas.drawBitmap(bitmap,src,dest,pen);
    }
    void courier(Canvas canvas,float x,float y,float size,int pose,int frame,float tilt,int alpha){courier(canvas,x,y,size,pose,frame,tilt,alpha,outfit,currentBike);}
    void courier(Canvas canvas,float x,float y,float size,int pose,int frame,float tilt,int alpha,int look,int bike){
        canvas.save();canvas.translate(x,y);canvas.rotate(tilt);canvas.scale(size,size);
        if(alpha<255)canvas.saveLayerAlpha(-142,-282,199,16,alpha);
        model(canvas,bike,frame);birdLayer(canvas,rider,pose,frame);
        int coat=Outfitters.worn(look,0),acc=Outfitters.worn(look,1),trim=Outfitters.worn(look,2);
        if(coat>=0)wear(canvas,coat==0?0:coat==1?1:coat==8?3:5,pose);
        if(acc==9)wear(canvas,4,pose);
        birdLayer(canvas,wing,pose,frame);
        if(acc==2||acc==13)wear(canvas,acc==2?2:6,pose);
        if(trim==3){line(canvas,-59,-67,-83,-152,3,INK);tri(canvas,-83,-151,-116,-147,-79,-131,SEA);line(canvas,-83,-145,-100,-144,2,PAPER);}
        if(trim==4){for(int petal=0;petal<5;petal++)dot(canvas,66+(float)Math.cos(petal*1.257)*8,-138+(float)Math.sin(petal*1.257)*8,6,GOLD);dot(canvas,66,-138,5,RED);}
        if(alpha<255)canvas.restore();canvas.restore();
    }
    private void wear(Canvas canvas,int pattern,int pose){
        int row=pose==1?280:0;src.set(pattern*256,row,pattern*256+256,row+280);dest.set(-125,-270,131,10);
        color(-1);canvas.drawBitmap(wardrobe,src,dest,pen);
    }
    void regionalProp(Canvas c,int kind,float x,float y){
        c.save();c.translate(x,y);
        if(kind==Ride.CRATE||kind==Ride.CART){
            boolean cart=kind==Ride.CART;
            if(cart){for(int side=-1;side<=1;side+=2){dot(c,side*13,-5,5,INK);dot(c,side*13,-5,2,GOLD);}line(c,14,-13,28,-24,2.5f,INK);}
            int base=cart?-8:0;
            for(int i=0;i<5;i++){dot(c,-14+i*7,base-16-(i%2)*3,5.2f,0xffba7433);dot(c,-15+i*7,base-17-(i%2)*3,4,GOLD);}
            box(c,-21,base-15,21,base,INK);box(c,-19,base-13,19,base-2,0xffbd8752);
            line(c,-18,base-8,18,base-8,1,INK);line(c,-16,base-2,16,base-13,2.5f,0xfff3c77d);
        }else if(kind==Ride.AWNING||kind==Ride.ICICLES){
            boolean frost=kind==Ride.ICICLES;line(c,-26,0,-26,-79,2.5f,0xff756f60);line(c,26,0,26,-79,2.5f,0xff756f60);
            for(int i=0;i<6;i++){int left=-31+i*10,shade=frost?(i%2==0?0xffa9c6cd:0xffd7e3dd):(i%2==0?RED:PAPER);
                box(c,left,-77,left+10,-65,shade);if(frost)tri(c,left,-65,left+4,-50-i%3*3,left+9,-65,shade);else dot(c,left+5,-65,5,shade);}
            line(c,-32,-78,30,-78,2.5f,INK);
        }else if(kind==Ride.DRIFT){
            tri(c,-28,0,-6,-23,10,0,0xffabc2c9);tri(c,-17,0,4,-27,27,0,0xff88a4ad);
            tri(c,-11,-9,4,-27,16,-13,0xfff9f1d9);line(c,-27,0,26,0,1.5f,SEA);
        }else{
            color(0xffa5c6cb);c.drawOval(-27,-4,27,2,pen);line(c,-17,-1,-2,-2,1,PAPER);line(c,4,0,18,-2,1,PAPER);
        }
        c.restore();
    }
    void prop(Canvas canvas,int kind,float left,float ground){if(kind>=Ride.CRATE){regionalProp(canvas,kind,left,ground);return;}float scale=kind==5?.33f:kind<=1?.62f:kind==6?.67f:.48f;int col=kind%4,row=kind/4;src.set(col*240,row*240,col*240+240,row*240+240);float origin=kind==5?222:120;dest.set(left-120*scale,ground-origin*scale,left+120*scale,ground+(240-origin)*scale);color(-1);canvas.drawBitmap(items,src,dest,pen);}
    void vista(Canvas canvas,float width,int region,double offset,float time,float hour,int weather){
        float dark=night(hour),warm=Math.max(0,1-Math.min(Math.abs(hour-6),Math.abs(hour-18))/3);
        int sky=mix(mix(region==2?0xffbad8dd:0xffa6d8ce,0xffefb994,warm),0xff243952,dark);
        box(canvas,0,0,width,360,sky);
        float dayArc=Math.max(0,Math.min(1,(hour-5.5f)/13)),moonArc=((hour+6)%24)/12;
        if(dark<.98f){float sunX=width*(.08f+.84f*dayArc),sunY=142-101*(float)Math.sin(dayArc*Math.PI);
            dot(canvas,sunX,sunY,28,mix(0xffffcd73,sky,dark));}
        if(dark>.04f&&moonArc<=1){float moonX=width*(.1f+.8f*moonArc),moonY=135-94*(float)Math.sin(moonArc*Math.PI);
            dot(canvas,moonX,moonY,17,mix(sky,0xfff2e8c9,dark));dot(canvas,moonX+7,moonY-5,14,sky);}
        if(dark>.1f){int star=Color.argb((int)(dark*210),255,240,200);for(int index=1;index<=36;index++)dot(canvas,(index*137)%width,12+(index*31)%105,index%4==0?1.5f:.8f,star);}
        for(int index=0;index<5;index++){float left=(float)((index*237+53-offset*.045+time*1.3)%(width+180));if(left< -120)left+=width+180;int tint=mix(0xfff2e4c9,0xff53647b,dark);box(canvas,left,52+index%3*19,left+53,55+index%3*19,tint);box(canvas,left+15,49+index%3*19,left+78,52+index%3*19,tint);}
        int h=horizons.getHeight()/3;src.set(0,region*h,horizons.getWidth(),(region+1)*h);
        float span=1160,base=291,tall=span*h/horizons.getWidth();
        double shift=offset*.22+(region==0?590:region==1?580:240);
        int first=(int)Math.floor(shift/span);float x=(float)(first*span-shift);
        color(-1);pen.setColorFilter(evening[Math.round(dark*32)]);
        for(int i=first;x<width;i++,x+=span){
            canvas.save();canvas.translate(x,0);if((i&1)!=0){canvas.translate(span,0);canvas.scale(-1,1);}
            dest.set(0,base-tall,span+.35f,base);canvas.drawBitmap(horizons,src,dest,pen);canvas.restore();
        }
        pen.setColorFilter(null);
    }
    void road(Canvas canvas,float width,Ride ride,double pos,float anchor,int region){shape.rewind();shape.moveTo(-10,365);for(int left=-10;left<=width+12;left+=8)shape.lineTo(left,259+(ride==null?0:ride.road(pos+left-anchor)));shape.lineTo(width+14,365);shape.close();color(region==2?0xffd3d9d1:region==1?0xffd6ad80:0xffe2bf8e);canvas.drawPath(shape,pen);
        for(int index=-1;index<width/42+2;index++){float left=(float)(index*42-pos%42);float ground=259+(ride==null?0:ride.road(pos+left-anchor));line(canvas,left,ground+11,left+26,ground+12,1.2f,0xffb3987a);line(canvas,left+6,ground+20,left+15,ground+20,1,0xffb3987a);} }
    void gull(Canvas canvas,float left,float top,float phase){float flap=(float)Math.sin(phase)*3;shape.rewind();shape.moveTo(left-12,top-2-flap);shape.quadTo(left-5,top-4,left,top+2);shape.quadTo(left+5,top-5,left+13,top-3-flap);color(INK);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(2);canvas.drawPath(shape,pen);pen.setStyle(Paint.Style.FILL);}
    void weather(Canvas canvas,float width,float time,int weather){if(weather==2){box(canvas,0,105,width,242,0x55e2e3d8);box(canvas,0,242,width,271,0x25e2e3d8);return;}if(weather==0)return;for(int index=0;index<45;index++){float left=(index*71+time*(weather==1?52:24))%(width+20)-10,top=(index*43+time*(weather==1?155:weather==4?18:28))%315;if(weather==3)dot(canvas,left,top,1.6f,0xbaffffff);else line(canvas,left,top,left+(weather==1?-4:14),top+(weather==1?9:-2),1,0x88ffffff);}}
    void stamp(Canvas canvas,float left,float top,float radius,String code){canvas.save();canvas.rotate(-11,left,top);color(RED);pen.setStyle(Paint.Style.STROKE);pen.setStrokeWidth(1.8f);canvas.drawCircle(left,top,radius,pen);pen.setStrokeWidth(.8f);canvas.drawCircle(left,top,radius-4,pen);text(canvas,"POSTE",left-radius*.53f,top-radius*.24f,radius*.34f,RED,CAPS);text(canvas,code,left-radius*.55f,top+radius*.42f,radius*.7f,RED,SERIF);canvas.restore();}
    static String km(double meters){return String.format(Locale.ROOT,"%.2f km",meters/1000);}
    Bitmap printPlate(int id){Bitmap value=leaves.get(id);if(value==null){value=BitmapFactory.decodeResource(resources,id);leaves.put(id,value);}return value;}
    void folio(Canvas canvas,float width,float height,String page){
        int id;
        switch(page){case "shop":case "garage":id=R.drawable.folio_garage;break;case "journal":id=R.drawable.folio_journal;break;case "gull":id=R.drawable.folio_gull;break;case "settings":id=R.drawable.folio_settings;break;case "pause":id=R.drawable.folio_pause;break;default:id=R.drawable.folio_map;}
        Bitmap leaf=leaves.get(id);if(leaf==null){leaf=BitmapFactory.decodeResource(resources,id);leaves.put(id,leaf);}
        canvas.drawColor(0xffe4d6ba);float scale=Math.min(width/leaf.getWidth(),height/leaf.getHeight());
        float left=(width-leaf.getWidth()*scale)/2,top=(height-leaf.getHeight()*scale)/2;
        dest.set(left,top,width-left,height-top);color(-1);canvas.drawBitmap(leaf,null,dest,pen);
    }
}
