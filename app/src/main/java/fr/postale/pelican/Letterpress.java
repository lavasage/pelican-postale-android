package fr.postale.pelican;

import android.graphics.*;
import android.graphics.drawable.Drawable;
import static fr.postale.pelican.PrintShop.*;

final class Letterpress extends Drawable {
    static final int TICKET=0, PAPER_TAB=1, FOLIO=2, MEDAL=3;
    final int kind,ink;final PrintShop art;final float density;
    Letterpress(int kind,int ink,PrintShop art,float density){this.kind=kind;this.ink=ink;this.art=art;this.density=density;}
    @Override public void draw(Canvas canvas){
        Rect bounds=getBounds();canvas.save();canvas.translate(bounds.left,bounds.top);canvas.scale(density,density);
        float width=bounds.width()/density,height=bounds.height()/density;
        if(kind==MEDAL){
            float radius=Math.min(width,height)*.485f,left=width/2,top=height/2;
            art.dot(canvas,left,top,radius,INK);art.dot(canvas,left,top,radius-1.5f,PALE);
            art.dot(canvas,left,top,radius-3,ink);
            for(int index=0;index<8;index++){canvas.save();canvas.rotate(index*45,left,top);art.line(canvas,left,top-radius+4,left,top-radius+6,1,GOLD);canvas.restore();}
        }else if(kind==FOLIO){
            art.box(canvas,0,0,width,height,PAPER);art.grain(canvas,width,height);
            art.line(canvas,5,0,5,height,1,PALE);art.line(canvas,8,0,8,height,.7f,PALE);
            for(int edge=15;edge<width;edge+=24)art.line(canvas,edge,0,edge-4,5,3,(edge/24)%2==0?RED:SEA);
        }else if(kind==TICKET){
            art.shape.rewind();art.shape.moveTo(5,1);art.shape.lineTo(width-8,1);art.shape.lineTo(width-1,height*.5f);art.shape.lineTo(width-8,height-1);art.shape.lineTo(5,height-1);art.shape.lineTo(1,height-5);art.shape.lineTo(1,5);art.shape.close();art.color(ink);canvas.drawPath(art.shape,art.pen);
            for(int top=6;top<height-3;top+=6)art.line(canvas,10,top,10,top+3,.8f,GOLD);
        }else if(kind==PAPER_TAB){
            art.box(canvas,0,0,width,height,0xfff5ead3);art.grain(canvas,width,height);for(int start=11;start<width-5;start+=7)art.line(canvas,start,height-3,start+3,height-3,.8f,0xffb3a88a);
            art.line(canvas,width-11,height/2-3,width-8,height/2,1.1f,RED);art.line(canvas,width-8,height/2,width-11,height/2+3,1.1f,RED);
        }else{
            art.box(canvas,0,0,width,height,PAPER);
        }
        canvas.restore();
    }
    @Override public void setAlpha(int alpha){}
    @Override public void setColorFilter(ColorFilter filter){}
    @Override public int getOpacity(){return PixelFormat.TRANSLUCENT;}
}
