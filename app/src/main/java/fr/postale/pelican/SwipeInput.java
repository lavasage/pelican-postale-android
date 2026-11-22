package fr.postale.pelican;

final class SwipeInput {
    private final int[] state=new int[32];
    private final float[] startX=new float[32],startY=new float[32];
    private final long[] since=new long[32];
    private final boolean[] left=new boolean[32];
    private final Ride ride;
    SwipeInput(Ride ride){this.ride=ride;}
    void down(int id,float x,float y,float width,long time){
        if(id<0||id>=state.length)return;
        startX[id]=x;startY[id]=y;left[id]=x<width*.5f;since[id]=time;state[id]=1;
    }
    void move(int id,float x,float y,float threshold){
        if(id<0||id>=state.length||state[id]!=1)return;
        float dx=x-startX[id],dy=y-startY[id];
        if(Math.abs(dy)>=threshold&&Math.abs(dy)>Math.abs(dx)*.9f)fire(id,dy<0?2:3);
        else if(dx>=threshold*1.3f&&dx>Math.abs(dy)*1.3f)fire(id,4);
        else if(dx< -threshold*1.3f)state[id]=5;
    }
    void advance(long time){
        for(int id=0;id<state.length;id++)if(state[id]==1&&time-since[id]>=250)fire(id,left[id]?3:2);
    }
    private void fire(int id,int action){
        state[id]=action;
        if(action==2)ride.jump();
        if(action==3)ride.dip();
        if(action==4)ride.bell();
        sync();
    }
    void up(int id){if(id>=0&&id<state.length){state[id]=0;sync();}}
    private void sync(){
        boolean up=false,down=false;
        for(int value:state){up|=value==2;down|=value==3;}
        ride.jumpHeld=up;ride.duck=down;
    }
    void cancel(){java.util.Arrays.fill(state,0);ride.clearKeys();}
}
