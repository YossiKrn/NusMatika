package id.nusmatika.feature.balapkarung;

/** Deterministic vector/typing timeline. The view supplies foreground-only time. */
public final class JkwTutorialMotion {
    public static final int DIVIDE=1,MULTIPLY=2;
    private JkwTutorialMotion(){}
    public static final class Frame {
        public final float divideLine,multiplyLine,divideArrow,multiplyArrow,calculationAlpha,pulse;
        /** Gerak kecil tiap panah, dan warna tombol: 0 abu-abu, 1 siap ditekan. */
        public final float dividePulse,multiplyPulse,button;
        public final int visibleChars,activeOperation;
        public final boolean ready;
        private Frame(float dl,float ml,float da,float ma,float ca,float p,float dp,float mp,float b,int chars,int operation,boolean done){
            divideLine=dl;multiplyLine=ml;divideArrow=da;multiplyArrow=ma;calculationAlpha=ca;pulse=p;dividePulse=dp;multiplyPulse=mp;button=b;
            visibleChars=chars;activeOperation=operation;ready=done;
        }
    }
    public static Frame at(int step,long elapsedMillis,boolean reduced,String text){return at(step,elapsedMillis,reduced,text,null);}
    /** Halaman berikutnya melanjutkan panah dan tombol dari keadaan terakhir halaman sebelumnya. */
    public static Frame at(int step,long elapsedMillis,boolean reduced,String text,Frame previous){
        String copy=text==null?"":text;
        int page=Math.max(0,Math.min(4,step)),operation=page==1||page==2?MULTIPLY:DIVIDE;
        boolean intro=page<2;
        long time=reduced?1000000L:Math.max(0,elapsedMillis),delay=intro?1050:previous==null?260:520;
        int count=copy.codePointCount(0,copy.length());
        int visible=reduced?count:(int)Math.min(count,Math.max(0,time-delay)/34);
        int chars=copy.offsetByCodePoints(0,visible);
        long textEnd=delay+count*34L;
        float reveal=ease(time,200,700),arrow=ease(time,intro?800:650,intro?400:600);
        float dl=page==0?reveal:1,ml=page==0?0:page==1?reveal:1;
        float rest=ease(time,0,400);
        float da=operation==DIVIDE?mix(previous==null?0:previous.divideArrow,1,arrow)
                :mix(previous==null?.38f:previous.divideArrow,.38f,rest);
        float ma=operation==MULTIPLY?mix(previous==null?0:previous.multiplyArrow,1,arrow)
                :page==0?0:mix(previous==null?.38f:previous.multiplyArrow,.38f,rest);
        float calculation=intro?0:ease(time,textEnd+180,280);
        float pulse=reduced?0:(float)((1-Math.cos(Math.max(0,time-1400)%1800/1800.0*Math.PI*2))*.5);
        float settle=1-ease(time,0,260);
        float dp=(operation==DIVIDE?pulse:0)+(previous==null?0:previous.dividePulse*settle);
        float mp=(operation==MULTIPLY?pulse:0)+(previous==null?0:previous.multiplyPulse*settle);
        long readyAt=textEnd+(intro?300:600);
        float button=Math.max(ease(time,readyAt,200),previous==null?0:1-ease(time,0,180));
        return new Frame(dl,ml,da,ma,calculation,pulse,dp,mp,button,chars,operation,reduced||time>=readyAt);
    }
    /** Pergantian halaman: teks lama pergi, segitiga bergeser, lalu teks baru datang. */
    static float leave(long time){return 1-ease(time,0,160);}
    static float enter(long time){return ease(time,170,240);}
    static float move(long time){return ease(time,60,440);}
    /** Cerita menunggu ujung segitiga turun dari tempatnya. */
    static float story(long time,boolean moved){return ease(time,moved?400:170,240);}
    static float mix(float from,float to,float amount){return from+(to-from)*amount;}
    private static float ease(long time,long start,long duration){
        if(time<=start)return 0;if(time>=start+duration)return 1;
        float t=(time-start)/(float)duration;return t*t*(3-2*t);
    }
}
