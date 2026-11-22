package fr.postale.pelican;

import android.graphics.Canvas;
import android.graphics.Paint;
import static fr.postale.pelican.PrintShop.*;

/** Short hand-drawn accents, anchored to the contact point in the scrolling world. */
final class RideInk {
    private static final int COUNT=10;
    private final int[] type=new int[COUNT];
    private final float[] born=new float[COUNT],altitude=new float[COUNT];
    private final double[] position=new double[COUNT];
    private int next;

    void note(Ride ride,int events){
        int fish=events&(Ride.PERFECT|Ride.CATCH);
        if(fish!=0)add(ride,fish, Ride.BILL_X, ride.height+(ride.crouched()?Ride.BILL_LOW:Ride.BILL_UP));
        if((events&Ride.BUMP)!=0)add(ride,Ride.BUMP,14,ride.height+22);
        if((events&Ride.CRACK)!=0)add(ride,Ride.CRACK,18,ride.height+15);
        if((events&(Ride.LAND|Ride.SPRING))!=0)add(ride,Ride.LAND,0,ride.height+2);
        if((events&(Ride.LIFT|Ride.WING))!=0)add(ride,Ride.LIFT,-6,ride.height+20);
        if((events&(Ride.BELL|Ride.WINDRING))!=0)add(ride,Ride.WINDRING,10,ride.height+38);
    }
    private void add(Ride ride,int kind,float dx,float y){
        int i=next;next=(next+1)%COUNT;
        type[i]=kind;born[i]=ride.seconds;position[i]=ride.pos+dx;altitude[i]=y;
    }
    void draw(Canvas c,PrintShop a,Ride ride,float anchor,float base){
        if(ride.fever>0){
            float progress=ride.seconds*3;
            for(int i=0;i<5;i++){
                float beat=progress+i*.53f;beat-=(float)Math.floor(beat);
                float x=anchor-20-beat*60,y=base-ride.height-12-i*6;
                a.line(c,x,y,x-7-16*(1-beat),y+1,1.4f,fade(GOLD,1-beat));
            }
            for(Ride.Mark fish:ride.marks){
                float dx=(float)(fish.pos-ride.pos);
                if(!fish.attracted||dx<0||dx>190)continue;
                float x=anchor+dx,y=259+ride.road(fish.pos)-fish.height;
                float mx=anchor+Ride.BILL_X,my=base-ride.height-(ride.crouched()?Ride.BILL_LOW:Ride.BILL_UP);
                for(int i=1;i<4;i++){float t=i*.18f;a.dot(c,x+(mx-x)*t,y+(my-y)*t-3*(float)Math.sin(t*Math.PI),1.7f-i*.28f,fade(GOLD,1-t));}
            }
        }
        for(int i=0;i<COUNT;i++){
            int kind=type[i];if(kind==0)continue;
            float t=(ride.seconds-born[i])/.48f;if(t>=1){type[i]=0;continue;}
            float x=anchor+(float)(position[i]-ride.pos),y=259+ride.road(position[i])-altitude[i];
            if((kind&(Ride.PERFECT|Ride.CATCH))!=0){
                int tint=fade((kind&Ride.PERFECT)!=0?GOLD:PAPER,1-t);
                for(int ray=0;ray<4;ray++){double angle=ray*Math.PI/2+.4;float d=5+12*t;
                    float px=x+(float)Math.cos(angle)*d,py=y+(float)Math.sin(angle)*d-7*t;
                    a.line(c,px-2,py,px+2,py,1.5f,tint);a.line(c,px,py-3,px,py+3,1.5f,tint);}
            }else if(kind==Ride.BUMP||kind==Ride.CRACK){
                for(int j=0;j<6;j++){double angle=j*Math.PI/3-.3;float vx=(float)Math.cos(angle),vy=(float)Math.sin(angle);
                    float d=8+19*t;a.line(c,x+vx*d,y+vy*d,x+vx*(d+6),y+vy*(d+6),2.2f,fade(j%2==0?RED:GOLD,1-t));}
            }else if(kind==Ride.WINDRING){
                float r=5+21*t;a.color(fade(SEA,1-t));a.pen.setStyle(Paint.Style.STROKE);a.pen.setStrokeWidth(1.8f);
                c.drawArc(x-r,y-r,x+r,y+r,-72,123,false,a.pen);c.drawArc(x-r,y-r,x+r,y+r,111,109,false,a.pen);a.pen.setStyle(Paint.Style.FILL);
            }else if(kind==Ride.LAND){
                for(int j=0;j<4;j++){float sign=j%2==0?-1:1;
                    a.dot(c,x+sign*(3+(11+j*3)*t),y-2-(4+j)*t,2.1f+2*t,fade(PALE,1-t));}
            }else{
                a.color(fade(PAPER,1-t));c.save();c.rotate(-29+47*t,x,y);c.drawOval(x-7,y-2,x+4,y+2,a.pen);
                a.line(c,x-8,y+1,x+2,y,.8f,fade(INK,1-t));c.restore();
            }
        }
    }
    private static int fade(int rgb,float fraction){return (rgb&0xffffff)|(Math.round(235*fraction)<<24);}
}
