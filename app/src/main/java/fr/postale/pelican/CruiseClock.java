package fr.postale.pelican;

import java.time.LocalTime;

final class CruiseClock {
    static final float LEG=23, DISSOLVE=1.8f;
    static float hour(LocalTime time){return time.toSecondOfDay()/3600f;}
    static int region(float elapsed,int first){return (first+(int)(elapsed/LEG))%Atlas.REGION.length;}
    static int transition(float elapsed){
        float amount=Math.max(0,(elapsed%LEG-LEG+DISSOLVE)/DISSOLVE);
        return Math.round(255*amount*amount*(3-2*amount));
    }
    private CruiseClock(){}
}
