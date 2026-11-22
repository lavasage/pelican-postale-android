package fr.postale.pelican;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;
import java.time.LocalTime;
import static fr.postale.pelican.PrintShop.*;

final class CruiseView extends View {
    final PrintShop art;
    final int first;
    final RectF window;
    final RectF plate=new RectF(0,0,MailCover.WIDTH,MailCover.HEIGHT);
    final android.graphics.Rect cut=new android.graphics.Rect();
    void piece(Canvas c,int x,int y,int right,int bottom,float left,float width){
        cut.set(x,y,right,bottom);plate.set(left,y,left+width,bottom);
        c.drawBitmap(art.cover,cut,plate,art.pen);
    }
    void band(Canvas c,int y,int bottom,int seam,float extra){
        piece(c,0,y,seam,bottom,0,seam);
        for(float filled=0;filled<extra;filled+=72){
            float length=Math.min(72,extra-filled);
            piece(c,seam-72,y,seam-72+Math.max(1,Math.round(length)),bottom,seam+filled,length);
        }
        piece(c,seam,y,1200,bottom,seam+extra,1200-seam);
    }
    long lastFrame,lastWall=Long.MIN_VALUE;
    float elapsed,hour;
    boolean running;
    String timeLabel="";

    CruiseView(Context context,PrintShop art,int first,RectF window){
        super(context);this.art=art;this.first=first;this.window=window;
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }
    void animateScene(boolean enabled){running=enabled;lastFrame=0;lastWall=Long.MIN_VALUE;if(enabled)invalidate();}
    private void landscape(Canvas canvas,float width,int region){
        double offset=elapsed*56;
        art.vista(canvas,width,region,offset,elapsed,hour,0);
        art.road(canvas,width,null,offset,0,region);
        if(region==2)art.weather(canvas,width,elapsed,3);
    }
    @Override protected void onDraw(Canvas canvas){
        long now=SystemClock.uptimeMillis(),wall=System.currentTimeMillis()/1000;
        if(lastFrame!=0&&running)elapsed+=Math.min(100,now-lastFrame)/1000f;
        lastFrame=now;
        if(wall!=lastWall){
            LocalTime time=LocalTime.now();
            hour=CruiseClock.hour(time);
            timeLabel=java.time.format.DateTimeFormatter.ofPattern("HH:mm").format(time);
            lastWall=wall;
        }
        float factor=MailCover.scale(getWidth(),getHeight());
        float extra=Math.max(0,getWidth()/factor-MailCover.WIDTH);
        canvas.drawColor(0xfff3e9d3);art.grain(canvas,getWidth(),getHeight());canvas.save();
        canvas.translate(0,(getHeight()-MailCover.HEIGHT*factor)/2);canvas.scale(factor,factor);
        art.color(-1);band(canvas,0,606,450,extra);band(canvas,606,641,292,extra);band(canvas,641,664,450,extra);
        canvas.save();canvas.clipRect(window.left,window.top,window.right+extra,window.bottom);canvas.translate(window.left,window.top);
        float unit=window.height()/298f,width=(window.width()+extra)/unit;
        canvas.scale(unit,unit);
        int region=CruiseClock.region(elapsed,first),fade=CruiseClock.transition(elapsed);
        landscape(canvas,width,region);
        if(fade>0){
            int layer=canvas.saveLayerAlpha(0,0,width,360,fade);
            landscape(canvas,width,(region+1)%3);canvas.restoreToCount(layer);
        }
        float center=width*.48f+(float)Math.sin(elapsed*.28)*11;
        art.courier(canvas,center,259,.41f,0,(int)(elapsed*9),0,255);
        art.gull(canvas,center+48,172+(float)Math.sin(elapsed*1.6)*5,elapsed*5);
        art.grain(canvas,width,298);canvas.restore();
        int shown=fade>127?(region+1)%3:region;
        art.text(canvas,Atlas.PLACE[shown],42,586,33,INK,SERIF);
        art.text(canvas,Atlas.REGION[shown]+"   ·   "+timeLabel,502+extra,583,19,INK,CAPS);
        art.text(canvas,Atlas.REGION[first],772+extra,276,32,INK,SERIF);
        canvas.restore();
        if(running&&isShown())postInvalidateDelayed(33);
    }
}
