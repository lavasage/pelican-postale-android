package fr.postale.pelican;

import java.io.*;
import java.util.Arrays;

public final class RideCheck {
    private static final float DT=1f/60;
    private static void check(boolean result,String label){if(!result)throw new AssertionError(label);}
    private static Ride clean(int mode){Ride ride=new Ride(mode,0,0,0,0,71,true);ride.nextPattern=1e12;return ride;}
    private static void tick(Ride ride,int count){for(int step=0;step<count;step++)ride.tick(DT);}
    private static void obstacle(Ride ride,int kind,float high){ride.marks.clear();ride.marks.add(new Ride.Mark(kind,ride.pos+3,high));ride.events=0;ride.tick(DT);}
    private static Ride copy(Ride ride)throws Exception{ByteArrayOutputStream bytes=new ByteArrayOutputStream();try(ObjectOutputStream writer=new ObjectOutputStream(bytes)){writer.writeObject(ride);}try(ObjectInputStream reader=new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))){return (Ride)reader.readObject();}}
    public static void main(String[] args)throws Exception{
        int look=Outfitters.equip(0,0,0);look=Outfitters.equip(look,1,2);look=Outfitters.equip(look,2,3);
        check(Outfitters.worn(look,0)==0&&Outfitters.worn(look,1)==2&&Outfitters.worn(look,2)==3,"independent wardrobe slots");
        check(Outfitters.worn(Outfitters.equip(look,1,-1),1)==-1&&Outfitters.STOCK[7].cost(2)==450,"unequip and upgrade price");
        Ride provision=clean(0);Outfitters.provision(provision,look,6,3);check(provision.fresh==95&&provision.wheelKit==3&&copy(provision).look==look,"travel loadout");provision.bell();check(provision.cooldown<4.3,"wheel upgrade");
        Ride sport=clean(1);Outfitters.provision(sport,look,5,3);check(sport.invulnerable==0&&sport.wheelKit==0&&sport.look==look,"ranked mode cosmetic only");
        Ride time=clean(0);time.startClock(java.time.LocalTime.of(23,59));check(Math.abs(time.hour()-23.98333f)<.001,"local departure");time.seconds=61;check(Math.abs(time.hour()-1)<.01,"midnight rollover");check(copy(time).hour()==time.hour(),"saved daylight");
        Ride jump=clean(0);jump.jump();tick(jump,33);check(jump.height>50&&jump.glide,"jump + glide");jump.duck=true;tick(jump,50);check(jump.grounded()&&!jump.glide,"fast drop");jump.clearKeys();jump.levels[2]=1;jump.jump();tick(jump,12);jump.jumpHeld=false;jump.jump();check(jump.doubleUsed&&jump.jumps==3,"double jump");
        Ride flags=clean(0);flags.duck=true;obstacle(flags,Ride.FLAG,0);check(flags.hits==0,"duck clears flag");flags.duck=false;obstacle(flags,Ride.FLAG,0);check(flags.hits==1&&flags.hearts==2,"flag contact");obstacle(flags,Ride.CRAB,0);check(flags.hearts==2,"hit immunity");
        Ride bounce=clean(0);bounce.height=18;bounce.vertical=-60;obstacle(bounce,Ride.BALL,0);check(bounce.vertical>300&&(bounce.events&Ride.SPRING)!=0,"ball tone and rebound");Ride crash=clean(0);obstacle(crash,Ride.BALL,0);check(crash.hearts==2,"no free bounce on ground");
        Ride bell=clean(0);bell.bell();obstacle(bell,Ride.CRAB,0);check(bell.hits==0&&(bell.events&Ride.CRACK)!=0,"bell breaks crab");bell.bell();check((bell.events&Ride.BELL)==0,"cooldown");obstacle(bell,Ride.RING,37);check(bell.cooldown==0&&bell.rings==1&&(bell.events&Ride.WINDRING)!=0,"wind ring refresh");
        Ride fish=clean(0);fish.duck=true;fish.marks.add(new Ride.Mark(Ride.FISH,25,26));tick(fish,1);check(fish.perfect==1&&fish.fish==2&&(fish.events&Ride.PERFECT)!=0,"scoop and sound");fish.events=0;fish.marks.add(new Ride.Mark(Ride.FISH,fish.pos+26,36));tick(fish,1);check((fish.events&Ride.CATCH)!=0&&fish.perfect==1,"normal catch sound");
        Ride gesture=clean(0);SwipeInput input=new SwipeInput(gesture);input.down(4,90,100,300,0);input.move(4,91,66,18);check(gesture.jumps==1&&gesture.jumpHeld,"swipe up");input.down(1,30,80,300,50);input.advance(305);check(gesture.duck&&gesture.jumpHeld,"independent holds");input.up(1);check(!gesture.duck&&gesture.jumpHeld,"independent release");input.cancel();check(!gesture.crouched()&&!gesture.jumpHeld,"cancel");
        input.down(1,20,50,300,310);input.move(1,20,85,18);input.up(1);check(gesture.crouched(),"down swipe survives release");tick(gesture,40);check(!gesture.crouched(),"dip expires");
        Ride fever=clean(0);fever.fresh=100;fever.marks.add(new Ride.Mark(Ride.GOLD,147,99));tick(fever,35);check(fever.fever>4&&fever.fish>0&&fever.speed>220&&fever.perfect==0,"fish magnet and speed");obstacle(fever,Ride.CRAB,0);check(fever.hearts==2,"overdrive not invincibility");tick(fever,320);check(fever.fever==0&&fever.fresh<80,"overdrive ends");
        for(int mode=0;mode<2;mode++){Ride impacts=clean(mode);for(int kind:new int[]{Ride.CRAB,Ride.PUDDLE,Ride.FLAG}){obstacle(impacts,kind,0);tick(impacts,72);}check(impacts.hits==3&&impacts.hearts==0&&impacts.phase==Ride.DONE,"three distinct hits settle ride");}
        Ride late=clean(0);late.height=23;late.vertical=-180;late.marks.add(new Ride.Mark(Ride.CRAB,late.pos+20,0));tick(late,6);check(late.hits==1,"descending onto obstacle still collides");
        Ride post=clean(0);post.jumpHeld=true;post.duck=true;post.fish=9;post.nextStation=0;post.tick(DT);
        check(post.phase==Ride.RIDING&&post.duck&&post.jumpHeld&&post.pos>0&&post.stops==1&&post.fish==9,"non-blocking encounter");
        Ride saved=copy(post);tick(post,600);tick(saved,600);check(post.pos==saved.pos&&Arrays.equals(post.levels,saved.levels)&&post.nextStation==saved.nextStation,"deterministic restore");
        boolean[] seen=new boolean[24];boolean supply=false,wind=false,fork=false;for(int seed=0;seed<80;seed++){Ride pool=new Ride(0,1,0,-1,0,seed,false);for(int pass=0;pass<120;pass++){pool.encounter();for(int index=0;index<24;index++){seen[index]|=pool.levels[index]>0;check(pool.levels[index]<=Atlas.CAP[index],"stack cap");}check(pool.levels[12]*pool.levels[13]==0&&pool.phase==Ride.RIDING,"mutual exclusion");supply|=pool.encounterTitle.equals("沿途补给");wind|=pool.boost>=5;fork|=pool.risky;}}for(boolean found:seen)check(found,"missing perk");check(supply&&wind&&fork,"event variety");
        Ride legacy=clean(0);legacy.phase=Ride.LEGACY_STATION;check(legacy.resumeCompatible()&&legacy.phase==Ride.RIDING,"old station resume");check(!clean(3).resumeCompatible(),"retired run");
        Ride end=clean(0);for(int hit=0;hit<3;hit++){end.invulnerable=0;obstacle(end,Ride.CRAB,0);}check(end.phase==Ride.DONE&&!end.delivered,"damage settlement");
        for(int region=0;region<3;region++){Ride travel=new Ride(0,region,0,-1,17,41,false);for(int step=0;step<80000&&travel.phase!=Ride.DONE;step++){travel.invulnerable=2;travel.tick(DT);check(travel.phase==Ride.RIDING||travel.phase==Ride.DONE,"no forced stop");}check(travel.delivered&&travel.stops>=5,"chapter completion "+region);}
        Ride roam=new Ride(2,2,2,-1,17,11,true);int weatherMask=0;for(int step=0;step<108000;step++){roam.tick(DT);weatherMask|=1<<roam.weather;check(roam.marks.size()<40&&roam.phase==Ride.RIDING&&roam.hearts==3,"30-minute roam");}check(Integer.bitCount(weatherMask)==5&&roam.hits>0,"roam weather and immunity");
        check(CruiseClock.hour(java.time.LocalTime.MIDNIGHT)==0&&CruiseClock.hour(java.time.LocalTime.NOON)==12,"device-local clock");check(CruiseClock.region(23,2)==0&&CruiseClock.transition(22.8f)>200,"cruise transitions");
        Ride stamps=clean(Ride.TOUR);stamps.pos=230*16;stamps.earned=24;stamps.delivered=true;
        check(stamps.mileageStamps()==1&&stamps.fishStamps()==1&&stamps.deliveryStamps()==8&&stamps.stamps()==10,"itemized postage");
        stamps.earned=2400;check(stamps.stamps()==30,"postage cap");check(roam.stamps()==0,"roaming carries no postage");
        for(int chapter=0;chapter<3;chapter++){int count=0;for(int i=0;i<Outfitters.STOCK.length;i++)if(Outfitters.chapter(i)==chapter)count++;check(count==(chapter==0?9:5),"regional inventory");}
        for(int kind:new int[]{Ride.CRATE,Ride.CART,Ride.AWNING,Ride.DRIFT,Ride.ICICLES}){Ride contact=clean(0);obstacle(contact,kind,0);check(contact.hearts==2,"regional hazard "+kind);}
        Ride ice=clean(0);obstacle(ice,Ride.ICE,0);check(ice.slip>0&&ice.hearts==3,"ice slides");
        Ride endless=new Ride(1,1,0,-1,2026,123,true);check(!endless.assisted,"fixed endless rules");System.out.println("PASS: actions, event cues, collisions, events, migration, cruise clock, persistence, 3 uninterrupted deliveries and 108000 free-ride simulation ticks");
    }
}
