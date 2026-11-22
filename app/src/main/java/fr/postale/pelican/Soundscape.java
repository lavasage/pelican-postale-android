package fr.postale.pelican;

import android.content.Context;
import android.media.*;

final class Soundscape {
    final float[] gain={.24f,.34f,.24f,.56f};final int[] streams=new int[15];
    void gain(int track,int percent){
        float value=percent/100f;if(gain[track]==value)return;gain[track]=value;
        if(track==0&&score!=null)score.setVolume(value,value);
        if(track==1&&ambient!=0)pool.setVolume(ambient,value,value);
        if(track==2&&chain!=0)pool.setVolume(chain,value,value);
        if(track==3)for(int stream:streams)if(stream!=0)pool.setVolume(stream,value,value);
    }
    void audition(int track){
        if(gain[track]<=0)return;
        if(track==1||track==2)pool.play(track==1?beds[0]:chainSound,gain[track],gain[track],1,0,1);
        else if(track==3)cue(Ride.BELL);
    }
    final Context context;final SoundPool pool;final int[] effects=new int[15],beds=new int[4];final long[] last=new long[15];MediaPlayer score;int musicId,ambient,ambientKey=-1,chain,chainSound;
    Soundscape(Context context){this.context=context;pool=new SoundPool.Builder().setMaxStreams(10).setAudioAttributes(new AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_GAME).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()).build();int[] ids={R.raw.catchfish,R.raw.bump,R.raw.bell,R.raw.lift,R.raw.perfect,R.raw.windring,R.raw.springball,R.raw.landing,R.raw.splash,R.raw.wing,R.raw.crack,R.raw.healing,R.raw.postbell,R.raw.stamp,R.raw.page};for(int index=0;index<ids.length;index++)effects[index]=pool.load(context,ids[index],1);int[] backgrounds={R.raw.surf,R.raw.square,R.raw.breeze,R.raw.rainbed};for(int index=0;index<4;index++)beds[index]=pool.load(context,backgrounds[index],1);chainSound=pool.load(context,R.raw.ratchet,1);}
    void cue(int bits){long now=android.os.SystemClock.uptimeMillis();for(int index=0;index<effects.length;index++)if((bits&(1<<index))!=0&&now-last[index]>85){streams[index]=pool.play(effects[index],gain[3],gain[3],2,0,1);last[index]=now;}}
    void bed(int key,boolean rolling,float rate){if(key!=ambientKey||ambient==0){if(ambient!=0)pool.stop(ambient);ambient=key<0?0:pool.play(beds[key],gain[1],gain[1],1,-1,1);ambientKey=key;}
        if(rolling){if(chain==0)chain=pool.play(chainSound,gain[2],gain[2],1,-1,rate);else pool.setRate(chain,rate);}else if(chain!=0){pool.stop(chain);chain=0;}}
    void music(int id){if(id==musicId)return;stop();if(id!=0){score=MediaPlayer.create(context,id);if(score!=null){musicId=id;score.setLooping(true);score.setVolume(gain[0],gain[0]);score.start();}}}
    void stop(){if(score!=null){score.release();score=null;}musicId=0;}
    void quiet(){stop();bed(-1,false,1);pool.autoPause();}
    void close(){quiet();pool.release();}
}
