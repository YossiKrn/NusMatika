package id.nusmatika.core.karakter;

import android.content.Context;
import android.graphics.*;
import java.io.*;

public final class BaraTutor {
    public static final int LISTEN=0, THINK=1, PUZZLED=2, COUNT=3, SAD=4, CHEER=5, SURPRISE=6;
    private final BaraClip[] clips=new BaraClip[7];
    private final Paint ink=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final BaraClip.Pose displayed, origin;
    private int activityMood=-1, target=-1;
    private long activityStart, expressionStart;
    private float markSize, initialMark;
    private boolean transitioning;

    public BaraTutor(Context context){
        String[] names={"simak","pikir","bingung","hitung","sedih","semangat","kaget"};
        for(int i=0;i<names.length;i++)
            try(DataInputStream input=new DataInputStream(new BufferedInputStream(
                    context.getAssets().open("bara_"+names[i]+".bin")))){
                clips[i]=new BaraClip(input);
            }catch(IOException error){throw new IllegalStateException(names[i],error);}
        ink.setTypeface(Typeface.create("sans-serif-rounded",Typeface.BOLD));
        ink.setColor(0xff7950ae);ink.setTextSize(22);
        displayed=clips[LISTEN].newPose();
        origin=clips[LISTEN].newPose();
    }
    public void draw(Canvas c,RectF bounds,long clock,boolean reduced,int mood){
        if(activityMood!=mood){activityMood=mood;activityStart=clock;}
        int expression=mood;
        if(!reduced && (clock-activityStart)/3200%2==1){
            if(mood==THINK)expression=PUZZLED;
            if(mood==COUNT)expression=THINK;
        }
        if(target!=expression){
            transitioning=target>=0 && !reduced;
            if(transitioning)origin.copyFrom(displayed);
            initialMark=markSize;target=expression;expressionStart=clock;
        }
        long age=reduced?0:Math.max(0,clock-expressionStart);
        if(reduced || age>=360)transitioning=false;
        float amount=transitioning?CharacterMotion.ease(age/360f):1f;
        BaraClip clip=clips[target];
        clip.samplePose((int)(age%clip.duration),displayed,origin,amount);
        markSize=CharacterMotion.mix(initialMark,target==PUZZLED?1:0,amount);
        c.save();
        float scale=Math.min(bounds.width(),bounds.height())/151f;
        c.translate(bounds.centerX(),bounds.centerY());c.scale(scale,scale);c.translate(-80,-80);
        clip.drawPose(c,displayed);
        if(markSize>.001f){
            c.scale(markSize,markSize,139,44);
            c.drawText("?",134,48+(float)Math.sin(age*.003)*3,ink);
        }
        c.restore();
    }
}
