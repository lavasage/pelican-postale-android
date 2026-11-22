package fr.postale.pelican;

import android.graphics.Canvas;
import android.view.View;
import java.util.Locale;

final class RoadView extends View {
    final RideInk accents=new RideInk();final SwipeInput input; final PostOffice host;final PrintShop art;final Ride ride;boolean alive=true;long previous;double carry;String clock="",meter="",load="";int lastMeter=-1,lastMinute=-1,lastFish=-1,lastCombo=-1;
    int lastStamps=-1,lastMiles;float stampPopUntil;String stampFrom="",stampLabel="";String pop="";float popTime;
    RoadView(PostOffice host,Ride ride){super(host);this.host=host;this.art=host.art;this.ride=ride;input=new SwipeInput(ride);setContentDescription("骑行路面");}
    void cancelGestures(){input.cancel();}
    @Override public boolean onTouchEvent(android.view.MotionEvent event){
        int action=event.getActionMasked(),slot=event.getActionIndex();
        float threshold=18*getResources().getDisplayMetrics().density;
        if(action==0||action==5)input.down(event.getPointerId(slot),event.getX(slot),event.getY(slot),getWidth(),event.getEventTime());
        else if(action==2||action==1||action==6){
            for(int index=0;index<event.getPointerCount();index++)input.move(event.getPointerId(index),event.getX(index),event.getY(index),threshold);
            if(action!=2)input.up(event.getPointerId(slot));
        }else if(action==3)input.cancel();
        return true;
    }
    @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);if(!alive)return;input.advance(android.os.SystemClock.uptimeMillis());long now=System.nanoTime();if(previous!=0)carry+=Math.min(.10,(now-previous)*1e-9);previous=now;
        while(carry>=1.0/60&&ride.phase==Ride.RIDING){ride.tick(1f/60);carry-=1.0/60;}
        if(ride.events!=0){int bits=ride.events;accents.note(ride,bits);host.feedback(bits);ride.events=0;String word=(bits&Ride.PERFECT)!=0?"精准接鱼！":(bits&Ride.WINDRING)!=0?"借风！":(bits&Ride.SPRING)!=0?"腾空！":(bits&Ride.CRACK)!=0?"叮铃开路！":null;if(word!=null){pop=word;popTime=ride.seconds;}}
        canvas.save();float scale=getHeight()/360f;float width=getWidth()/scale;canvas.scale(scale,scale);float anchor=width*.225f;float base=259+ride.road(ride.pos);
        art.vista(canvas,width,ride.region,ride.pos,ride.seconds,ride.hour(),ride.weather);art.road(canvas,width,ride,ride.pos,anchor,ride.region);
        for(Ride.Mark mark:ride.marks){float left=(float)(mark.pos-ride.pos)+anchor;if(left< -45||left>width+45)continue;float ground=259+ride.road(mark.pos)-mark.height;if(mark.kind<=1||mark.kind==Ride.HEART||mark.kind==Ride.RING)ground+=(float)Math.sin(ride.seconds*3+mark.pos)*2;art.prop(canvas,mark.kind,left,ground);}
        float tilt=ride.grounded()?(float)Math.toDegrees(Math.atan(ride.slope())):Math.max(-12,Math.min(11,-ride.vertical*.037f));int pose=ride.crouched()?1:ride.glide?3:!ride.grounded()?2:0;
        art.courier(canvas,anchor,base-ride.height,Ride.RIDER_SCALE,pose,(int)(ride.pos/14),tilt,ride.invulnerable>0&&(int)(ride.seconds*10)%2==0?140:255,ride.look,ride.bike);
        art.gull(canvas,anchor-38,base-ride.height*.49f-91+(float)Math.sin(ride.seconds*2)*5,ride.seconds*6);
        accents.draw(canvas,art,ride,anchor,base);
        art.weather(canvas,width,ride.seconds,ride.weather);art.grain(canvas,width,360);
        int minutes=(int)(ride.hour()*60);if(minutes!=lastMinute){clock=String.format(Locale.ROOT,"%02d:%02d  ·  %s",minutes/60,minutes%60,Atlas.WEATHER[ride.weather]);lastMinute=minutes;}
        int meters=(int)ride.meters()/10;if(meters!=lastMeter){meter=PrintShop.km(ride.meters());lastMeter=meters;}if(ride.fish!=lastFish||ride.combo!=lastCombo){load=ride.fish+(ride.combo>1?"    ×"+ride.combo:"");lastFish=ride.fish;lastCombo=ride.combo;}
        canvas.save();canvas.translate(host.cutLeft/scale,host.cutTop/scale);
        art.box(canvas,9,8,179,49,PrintShop.PAPER);
        art.box(canvas,9,8,13,49,PrintShop.RED);
        art.text(canvas,meter,19,30,20,PrintShop.INK,PrintShop.SERIF);
        art.text(canvas,clock,104,27,10,PrintShop.INK,PrintShop.CAPS);
        art.text(canvas,ride.fever>0?"全开":"鲜度",20,43,9,PrintShop.INK,PrintShop.SANS);
        art.box(canvas,45,37,88,41,PrintShop.PALE);art.box(canvas,45,37,45+(ride.fever>0?ride.fever/5:ride.fresh/100)*43,41,PrintShop.SEA);
        if(ride.mode==Ride.TOUR){float progress=(float)Math.min(1,ride.meters()/Atlas.GOAL[ride.region]);art.line(canvas,96,39,167,39,1,PrintShop.SEA);art.dot(canvas,96+71*progress,39,3,PrintShop.RED);}
        if(ride.mode!=Ride.ROAM){
            int total=ride.stamps();
            if(total!=lastStamps){
                if(lastStamps>=0&&total>lastStamps){stampPopUntil=ride.seconds+2.5f;stampFrom=(ride.mileageStamps()>lastMiles?"里程":"鱼获")+"盖戳  +"+(total-lastStamps);host.feedback(Ride.STAMP);}
                lastStamps=total;lastMiles=ride.mileageStamps();stampLabel="×"+total;
            }
            art.box(canvas,183,8,264,49,PrintShop.PAPER);art.stamp(canvas,200,28,13,"07");art.text(canvas,stampLabel,221,34,17,PrintShop.INK,PrintShop.SERIF);
            if(total<30){art.box(canvas,218,39,256,41,PrintShop.PALE);art.box(canvas,218,39,218+(float)(ride.meters()%230)/230*38,41,PrintShop.RED);
                art.box(canvas,218,43,256,45,PrintShop.PALE);art.box(canvas,218,43,218+(ride.earned%24)/24f*38,45,PrintShop.SEA);}
            if(ride.seconds<stampPopUntil){art.box(canvas,183,51,267,69,PrintShop.RED);art.text(canvas,stampFrom,188,64,11,PrintShop.PAPER,PrintShop.CAPS);}
        }
        canvas.restore();canvas.save();canvas.translate(-host.cutRight/scale,host.cutTop/scale);
        art.box(canvas,width-265,9,width-66,39,PrintShop.INK);
        art.prop(canvas,Ride.FISH,width-248,24);art.text(canvas,load,width-230,29,12,PrintShop.PAPER,PrintShop.CAPS);
        for(int index=0;index<(ride.mode==Ride.ROAM?1:3+ride.levels[21]);index++){
            if(ride.mode==Ride.ROAM)art.text(canvas,"∞ 漫游",width-120,29,12,PrintShop.GOLD,PrintShop.CAPS);
            else art.heart(canvas,width-81-(2+ride.levels[21]-index)*20,18,index<ride.hearts);
        }
        if(ride.damageFlash>0&&ride.mode!=Ride.ROAM){art.box(canvas,width-224,42,width-66,65,PrintShop.RED);art.text(canvas,"碰撞  −1 ♥",width-210,59,14,PrintShop.PAPER,PrintShop.CAPS);}else if(ride.encounterUntil>ride.seconds){
            float left=width-223;canvas.save();canvas.translate(left,50);
            art.box(canvas,0,0,156,38,PrintShop.PAPER);art.box(canvas,0,0,4,38,PrintShop.RED);
            art.text(canvas,ride.encounterTitle,10,16,13,PrintShop.RED,PrintShop.CAPS);
            art.text(canvas,ride.encounterDetail,10,31,10,PrintShop.INK,PrintShop.SANS);canvas.restore();
        }else if(ride.coachClock>0){
            float size=Math.min(11,(width-40)/Math.max(1,ride.note.length()));art.box(canvas,10,54,22+ride.note.length()*size,73,PrintShop.PAPER);art.text(canvas,ride.note,16,68,size,PrintShop.INK,PrintShop.SANS);
        }
        canvas.restore();
        if(ride.seconds<8){art.box(canvas,12,319,254,344,PrintShop.INK);art.text(canvas,"↑ 跳跃     ↓ 低头     → 响铃破障",22,336,13,PrintShop.PAPER,PrintShop.CAPS);}
        float age=ride.seconds-popTime;if(age<.65f&&!pop.isEmpty()){float top=Math.max(100,base-ride.height-77-age*18);art.box(canvas,anchor-2,top-13,anchor+pop.length()*12+5,top+4,PrintShop.PAPER);art.text(canvas,pop,anchor+1,top,12,PrintShop.RED,PrintShop.CAPS);}
        canvas.restore();if(ride.phase!=Ride.RIDING){alive=false;post(()->host.arrived(this));}else {host.pulse();postInvalidateOnAnimation();}
    }
}
