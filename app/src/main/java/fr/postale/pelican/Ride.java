package fr.postale.pelican;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Random;

final class Ride implements Serializable {
    private static final long serialVersionUID=1L;
    static final int TOUR=0, ENDLESS=1, ROAM=2, RIDING=0, LEGACY_STATION=1, DONE=2;
    static final float RIDER_SCALE=.27f, BILL_X=110*RIDER_SCALE, BILL_UP=210*RIDER_SCALE, BILL_LOW=87*RIDER_SCALE;
    static final int FISH=0,GOLD=1,CRAB=2,BALL=3,PUDDLE=4,FLAG=5,RING=6,HEART=7;
    static final int CRATE=8,AWNING=9,CART=10,DRIFT=11,ICICLES=12,ICE=13;
    static boolean overhead(int kind){return kind==FLAG||kind==AWNING||kind==ICICLES;}
    static final int CATCH=1, BUMP=2, BELL=4, LIFT=8, PERFECT=16, WINDRING=32, SPRING=64, LAND=128, SPLASH=256, WING=512, CRACK=1024, HEAL=2048, POST=4096, STAMP=8192, PAGE=16384;
    static final class Mark implements Serializable {
        private static final long serialVersionUID=1L;
        final int kind; double pos; float height;boolean passed,attracted;
        Mark(int kind,double pos,float height){this.kind=kind;this.pos=pos;this.height=height;}
    }
    final int mode,region,bike,daily,weatherChoice,day; final long seed;int catches,breaks;
    final Random random; final int[] levels=new int[24];
    final ArrayList<Mark> marks=new ArrayList<>();
    double pos, nextPattern=440, nextStation=115;
    float seconds,speed=175,height,vertical,dash,cooldown,invulnerable,boost,fresh=75,glideClock,perfectWindow,jumpBuffer,grace,coachClock,slip;
    int phase,weather,hearts=3,fish,earned,perfect,hits,jumps,rings,combo,bestCombo,stops,landings,flags,events,lastLine=-1;
    boolean jumpHeld,duck,glide,doubleUsed,risky,delivered,assisted,echoBell;
    String note="小鸥：上滑跳过沙蟹，下滑躲开彩旗。";
    Ride(int mode,int region,int bike,int weatherChoice,int daily,long seed,boolean assist){
        this.mode=mode;this.region=region;this.bike=bike;this.weatherChoice=weatherChoice;this.seed=seed;this.day=daily;this.daily=Math.floorMod(daily,3);assisted=assist&&mode==TOUR;
        random=new Random(seed);weather=weatherChoice<0?(region==2?3:0):weatherChoice;coachClock=5;
    }
    double meters(){return pos/16.0;}
    int mileageStamps(){return mode==ROAM?0:Math.min(30,(int)meters()/230);}
    int fishStamps(){return mode==ROAM?0:Math.min(30-mileageStamps(),earned/24);}
    int deliveryStamps(){return delivered&&mode==TOUR?Math.min(8,30-mileageStamps()-fishStamps()):0;}
    int stamps(){return mileageStamps()+fishStamps()+deliveryStamps();}
    float road(double x){double amp=(region==0?4:region==1?14:23)*(risky?1.3:1);return (float)(amp*Math.sin(x/187)+amp*.42*Math.sin(x/79));}
    float slope(){return (road(pos+4)-road(pos-4))/8;}
    float departureHour;boolean localDeparture;
    void startClock(java.time.LocalTime now){departureHour=CruiseClock.hour(now);localDeparture=true;}
    float hour(){return (float)(((localDeparture?departureHour:7)+seconds*(localDeparture?1.0/60:.094))%24);}
    float wind(){return (float)(Math.sin(seconds*.087+region)*(weather==4?35:region==2?16:6)+(daily==0?9:0));}
    boolean grounded(){return height<=.01f&&vertical<=0;}
    void clearKeys(){duck=false;jumpHeld=false;jumpBuffer=0;duckLatch=0;}
    boolean crouched(){return duck||duckLatch>0;}
    void dip(){duckLatch=.58f;}
    void jump(){duckLatch=0;if(phase!=RIDING || jumpHeld)return;jumpHeld=true;if(grounded()||grace>0){lift();}else if(!doubleUsed && levels[2]>0){lift();doubleUsed=true;}else jumpBuffer=.13f;}
    private void lift(){vertical=bike==1?325:305;height=Math.max(.1f,height);grace=0;jumpBuffer=0;jumps++;events|=LIFT;}
    void bell(){if(phase!=RIDING||cooldown>0)return;dash=.49f+.14f*levels[13];cooldown=5.4f-.4f*wheelKit-.8f*levels[12]-(echoBell?levels[16]:0);echoBell=false;events|=BELL;}
    String encounterTitle="",encounterDetail="";
    float encounterUntil,fever,duckLatch,damageFlash;int look,wheelKit;
    void encounter(){
        int kind=random.nextInt(6);
        if(stops==0)kind=0;
        stops++;
        nextStation=meters()+195+random.nextInt(156);
        if(kind<=2){
            int count=0,chosen=-1;
            for(int index=0;index<levels.length;index++){
                if(Atlas.compatible(index,levels)&&random.nextInt(++count)==0)chosen=index;
            }
            if(chosen>=0){
                levels[chosen]++;
                if(chosen==21)hearts++;
                encounterTitle="邮袋掉落 · "+Atlas.PERK[chosen];
                encounterDetail=Atlas.EFFECT[chosen];events|=POST;
            }else kind=3;
        }
        if(kind==3){
            int refill=Math.min(3+levels[21]-hearts,1+levels[22]);
            hearts+=refill;fresh=Math.min(100,fresh+25+levels[22]*10);
            encounterTitle="沿途补给";encounterDetail=refill>0?"体力 +"+refill+"，鱼篓也加了冰":"鱼篓加冰，鲜度回升";events|=HEAL;
        }else if(kind==4){
            risky=!risky;encounterTitle=risky?"山径来信":"重逢海岸";
            encounterDetail=risky?"进入捷径，每次接鱼多得一条":"回到缓坡，恢复巡航速度";events|=POST;
        }else if(kind==5){
            boost=Math.max(5,boost);cooldown=0;encounterTitle="顺风捎信";encounterDetail="顺风加速五秒，车铃已就绪";events|=WINDRING;
        }
        encounterUntil=seconds+4;
    }
    boolean resumeCompatible(){
        if(mode<TOUR||mode>ROAM||phase==DONE)return false;
        if(phase==LEGACY_STATION){phase=RIDING;nextStation=meters()+120;}
        if(phase!=RIDING)return false;
        clearKeys();return true;
    }
    void say(int line,String message){if(coachClock>0||line==lastLine)return;lastLine=line;note="小鸥："+message;coachClock=5;}
    void credit(int amount){fish+=amount;earned+=amount;}
    void tick(float dt){
        if(phase!=RIDING)return;
        damageFlash=Math.max(0,damageFlash-dt);duckLatch=Math.max(0,duckLatch-dt);fever=Math.max(0,fever-dt);activateFresh();seconds+=dt;coachClock=Math.max(0,coachClock-dt);invulnerable=Math.max(0,invulnerable-dt);cooldown=Math.max(0,cooldown-dt);boost=Math.max(0,boost-dt);slip=Math.max(0,slip-dt);perfectWindow=Math.max(0,perfectWindow-dt);
        if(dash>0 && (dash=Math.max(0,dash-dt))==0 && levels[15]>0)boost=1;
        if(weatherChoice<0){int epoch=(int)(seconds/42);if(epoch>0)weather=Math.floorMod((int)(seed%19)+epoch*7+region,5);}
        float limit=(mode==ENDLESS?Math.min(55,(float)meters()/115):region*7)+(risky?14:0);
        float target=174+limit+(bike==3?24:bike==1?-7:0)+wind()+slope()*95+(fever>0?108:boost>0?22:0)+(slip>0?32:0);
        speed+=(target-speed)*Math.min(1,dt*(dash>0?12:2.5f));float oldSlope=slope();pos+=speed*dt;
        boolean onGround=grounded();if(onGround&&region==2&&oldSlope<0&&slope()>=0&&speed>205){height=.15f;vertical=35;grace=.105f;}
        if(!grounded()){
            grace=Math.max(0,grace-dt);boolean wasGliding=glide;glide=jumpHeld&&!crouched()&&vertical<15&&height>5;if(glide&&!wasGliding)events|=WING;
            float gravity=glide?190:crouched()?1330:655;vertical-=gravity*dt;
            if(glide){vertical=Math.max(vertical,-76+levels[0]*13+wind()*.23f);glideClock+=dt;if(levels[5]>0&&glideClock>=2){credit(1);glideClock=0;}}else glideClock=0;
            height+=(vertical+speed*slope())*dt;
            if(height<=0){if(vertical< -55)events|=weather==1?SPLASH:LAND;height=vertical=0;doubleUsed=false;glide=false;if(crouched()){perfectWindow=.16f;if(levels[23]>0)boost=1.1f;}
                if(crouched()&&Math.abs(oldSlope)>.045f){landings++;if(levels[20]>0)credit(2);}
                if((weather==1||weather==3)&&bike!=2)slip=Math.max(0,.85f-.35f*levels[19]);if(jumpBuffer>0)lift();}
        }else glide=false;
        jumpBuffer=Math.max(0,jumpBuffer-dt);fresh=Math.max(0,fresh-dt*(daily==1?.38f:.6f)/(1+.45f*levels[6]));
        while(nextPattern<pos+1150)pattern();
        for(int index=marks.size()-1;index>=0;index--){Mark mark=marks.get(index);double ahead=mark.pos-pos;
            if(ahead< -60){marks.remove(index);if(mark.kind<=GOLD)combo=0;continue;}
            if(mark.passed)continue;
            if(fever>0&&mark.kind<=GOLD&&ahead> -16&&ahead<166&&Math.abs(mark.height-height-BILL_UP)<116){
                float mouth=height+(crouched()?BILL_LOW:BILL_UP)+road(mark.pos)-road(pos);
                mark.pos+=(pos+BILL_X-mark.pos)*Math.min(1,dt*9);mark.height+=(mouth-mark.height)*Math.min(1,dt*11);
                mark.attracted=true;ahead=mark.pos-pos;
            }
            if(ahead>48){if(assisted&&ahead>200&&ahead<220){if(mark.kind==FLAG)say(6,"前面旗子低，按住左侧过街。");else if(mark.kind==BALL)say(7,"从上面落到沙滩球上，能弹得更高。");}continue;}
            float localHeight=height+road(mark.pos)-road(pos);
            if(mark.kind<=GOLD){float mouth=localHeight+(crouched()?BILL_LOW:BILL_UP);float delta=Math.abs(mouth-mark.height);
                if(Math.abs(ahead-BILL_X)<19+levels[8]*5 && delta<14+levels[8]*4){boolean clean=!mark.attracted&&(delta<6||perfectWindow>0);catches++;
                    int reward=(mark.kind==GOLD?3:1)+(clean?1+levels[7]:0)+(risky?1:0)+(hour()>=19&&fresh>64?1:0);
                    if(fresh<20)reward=Math.max(1,reward-1);credit(reward);combo++;bestCombo=Math.max(combo,bestCombo);if(levels[10]>0&&combo%5==0)credit(3);
                    if(clean && ++perfect%10==0 && levels[11]>0)hearts=Math.min(3+levels[21],hearts+1);
                    if(fever<=0&&!mark.attracted)fresh=Math.min(100,fresh+(clean?12:7));events|=clean?PERFECT:CATCH;marks.remove(index);}continue;}
            if(Math.abs(ahead)>(mark.kind==PUDDLE?29:mark.kind==FLAG?23:20))continue;
            if(mark.kind==RING){if(Math.abs(localHeight+37-mark.height)<26){rings++;boost=1.3f+.7f*levels[1];if(levels[3]>0)doubleUsed=false;fresh=Math.min(100,fresh+10*levels[4]);cooldown=0;echoBell=true;events|=WINDRING;marks.remove(index);}continue;}
            if(mark.kind==HEART){if(Math.abs(localHeight+42-mark.height)<29){hearts=Math.min(3+levels[21],hearts+1);events|=HEAL;marks.remove(index);}continue;}
            if(mark.kind==ICE){if(localHeight<6){slip=bike==2?.35f:Math.max(.5f,1.8f-.45f*levels[19]);say(18,"冰面会滑，提前一点起跳。");}mark.passed=true;continue;}
            if(dash>0&&!overhead(mark.kind)&&mark.kind!=PUDDLE&&localHeight<40){breaks++;if(levels[14]>0)credit(2*levels[14]);fresh=Math.min(100,fresh+8*levels[17]);events|=CRACK;marks.remove(index);continue;}
            if(mark.kind==BALL && localHeight>=9 && localHeight<40 && vertical<=0){height=Math.max(2,height);vertical=360+35*levels[18];events|=SPRING;doubleUsed=false;mark.passed=true;continue;}
            boolean hit=overhead(mark.kind)?localHeight<64 && (localHeight>6||!crouched()):localHeight<(mark.kind==PUDDLE?7:mark.kind==CART?28:mark.kind==DRIFT?24:mark.kind==CRATE?21:16);
            if(hit&&invulnerable<=0){damageFlash=.75f;hits++;combo=0;fresh=Math.max(0,fresh-13);invulnerable=bike==3?.85f:1.1f;events|=mark.kind==PUDDLE?(BUMP|SPLASH):BUMP;
                if(overhead(mark.kind))flags++;if(mode!=ROAM && --hearts<=0){phase=DONE;clearKeys();break;}
                say(overhead(mark.kind)?1:2,overhead(mark.kind)?"上方有遮挡，记得提前低头。":"别急，下次可以跳过，也可以撞铃破障。");}
            if(hit||ahead<=-16)mark.passed=true;
        }
        activateFresh();if(phase!=RIDING)return;
        if(mode==TOUR && meters()>=Atlas.GOAL[region]){delivered=true;phase=DONE;clearKeys();}
        else if((mode==TOUR||mode==ENDLESS) && meters()>=nextStation)encounter();
        else if(combo>=5)say(3,"你接鱼的节奏，连浪花都跟上了。");else if(hour()>20)say(4,"你看，远处的灯塔还亮着。");else if(weather==4)say(5,"风来了，试着让它托住翅膀。");
    }
    private void activateFresh(){
        if(fever<=0&&fresh>=100){fresh=22;fever=5;events|=WINDRING;encounterTitle="鲜度全开";encounterDetail="顺风加速，附近的鱼会被吸入鱼篓";encounterUntil=seconds+4;}
    }
    private void pattern(){double start=nextPattern;int type=start==440?0:random.nextInt(6);int obstacle=type==0||type==5?CRAB:type==1?FLAG:type==2?BALL:type==3?PUDDLE:RING;

        if(region==1)obstacle=type==1||type==4?AWNING:type==2||type==5?CART:CRATE;
        if(region==2)obstacle=type==1||type==4?ICICLES:type==2||type==3?ICE:DRIFT;
        marks.add(new Mark(obstacle,start,obstacle==RING?91:0));

        for(int index=0;index<3;index++){float high=overhead(obstacle)?26:obstacle==RING?99:obstacle==BALL?88+index*7:78+(index==1?12:0);
            marks.add(new Mark(random.nextFloat()<.055f+.045f*levels[9]+(daily==2?.055f:0)?GOLD:FISH,start-34+index*36,high));}
        if(type%2==0)marks.add(new Mark(FISH,start-95,BILL_UP));if(region==0&&type==2)marks.add(new Mark(RING,start+119,118));if(random.nextFloat()<(assisted?.12f:.045f))marks.add(new Mark(HEART,start+158,48));
        float spacingSpeed=(mode==ENDLESS)?210:speed;nextPattern+=Math.max(355,spacingSpeed*1.9)+(risky?0:48)+random.nextInt(105)+(assisted?50:0);
    }
    String style(){return rings>=4&&rings>perfect/2?"海风诗人":perfect>=5?"银鳞鉴赏家":hits==0&&meters()>=150?"稳稳的邮差":jumps>=9?"追风骑手":"海岸漫游者";}
}
