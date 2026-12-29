package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.GameAudio;

import id.nusmatika.core.karakter.BaraTutor;
import id.nusmatika.core.karakter.CharacterMotion;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.LessonProgressFill;
import id.nusmatika.core.ui.MainButton;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Bitmap;
import android.graphics.Paint;
import android.graphics.Color;
import android.graphics.DashPathEffect;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;
import java.util.Collections;
import java.util.Locale;

/** The race uses simulation seconds, never the learner's time spent answering. */
public final class BalapKarungView extends View {
    public interface Host {
        void onSessionChanged();void onExit();void onSoundToggle();
        void onTutorialReady(boolean startRace);
        void onRequestInput(boolean working);
        boolean isSoundEnabled();boolean isReducedMotion();void playTap(boolean correct);
    }
    private final BalapKarungSession session;
    private final Host host;
    private final BaraTutor bara;
    private final DakonArtwork art;
    private final LessonProgressFill progressFill = new LessonProgressFill();
    private final JkwTriangleArtwork triangle;
    private static final RectF INTRO_TRIANGLE=new RectF(16,142,344,558),EXAMPLE_TRIANGLE=new RectF(16,200,344,558);
    private static final RectF INLINE_TRIANGLE=new RectF(252,48,344,148);
    private static final int TRIANGLE=207;
    private long tick=SystemClock.uptimeMillis(), animationMillis, afterRaceMillis;
    private double seconds;
    private boolean playing,running=true;
    private long tutorialMillis;
    /** Jeda singkat agar ketukan ganda di Periksa tidak ikut menekan Lanjut. */
    private static final long NEXT_DELAY=600;
    private long solvedAt;
    private boolean tutorialReadyAnnounced;
    /** Halaman tutorial sekarang, dan halaman yang baru saja ditinggalkan. */
    private TutorialPage page,leaving;
    private final RectF triangleBounds=new RectF();
    private int selected=2,pressed=-1,accessibilityFocus=-1,hovered=-1,keyboardFocus=203;
    private static final int ACTION=200,EXIT=201,SOUND=202,PLAY=203,REPLAY=204;
    private static final float FIELD_TOP=212,FIELD_HEIGHT=320,FIRST_GROUND=270,LANE_HEIGHT=80;
    private final DashPathEffect startDashes=new DashPathEffect(new float[]{4,5},0);

    public BalapKarungView(Context context,BalapKarungSession session,BaraTutor bara,Host host){
        super(context);this.session=session;this.bara=bara;this.host=host;art=new DakonArtwork(context);triangle=new JkwTriangleArtwork(context);
        keyboardFocus=session.isTriangleTutorial()?ACTION:session.getStage()==0?PLAY:ACTION;
        setBackgroundColor(Color.WHITE);setFocusable(true);setFocusableInTouchMode(true);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }
    private float scale(){return getWidth()/360f;}
    private float actionY(){return Math.max(668,getHeight()/Math.max(.01f,scale())-72);}
    private boolean guided(){return session.getStage()==BalapKarungSession.NIROKKE;}
    private boolean correct(){return session.getFeedback()==BalapKarungSession.Feedback.CORRECT;}
    private double heroDuration(){return guided()?session.getQuestion().seconds:12;}
    private double duration(){return guided()?session.getQuestion().seconds*2.0:12;}
    public void setRunning(boolean active){
        updateClock();running=active;tick=SystemClock.uptimeMillis();
        if(active&&guided()&&correct()&&seconds<heroDuration())playing=true;
        if(active)invalidate();
    }
    public void onEdited(){if(guided()&&!correct()){playing=false;seconds=0;afterRaceMillis=0;}invalidate();}
    public void focusAction(){keyboardFocus=ACTION;invalidate();}
    private void resetRace(){playing=false;seconds=0;afterRaceMillis=0;selected=2;tick=SystemClock.uptimeMillis();accessibilityFocus=-1;
        tutorialMillis=0;tutorialReadyAnnounced=false;leaving=null;
        keyboardFocus=session.isTriangleTutorial()?ACTION:session.getStage()==0?PLAY:ACTION;}
    private JkwTutorialMotion.Frame tutorialFrame(){return JkwTutorialMotion.at(session.getTriangleStep(),tutorialMillis,host.isReducedMotion(),session.triangleInstruction(),leaving==null?null:leaving.last);}
    private static final class TutorialPage {
        int step;String counter,title,story,instruction,calculation;
        BalapKarungSession.Quantity hidden;RectF bounds;
        JkwTutorialMotion.Frame last;
    }
    private TutorialPage tutorialPage(){
        if(page!=null&&page.step==session.getTriangleStep())return page;
        boolean intro=session.isTriangleLineIntro();
        page=new TutorialPage();page.step=session.getTriangleStep();
        page.counter=intro?"Garis "+(page.step+1)+"/2":"Contoh "+(session.getTriangleExampleIndex()+1)+"/3";
        page.title=session.triangleTitle();page.story=intro?"":session.getTriangleExample().story;
        page.instruction=session.triangleInstruction();page.calculation=session.triangleCalculation();
        page.hidden=session.triangleQuestionQuantity();page.bounds=intro?INTRO_TRIANGLE:EXAMPLE_TRIANGLE;
        return page;
    }
    /** Waktu sejak halaman berganti; tanpa animasi pergantian dianggap sudah selesai. */
    private long turnMillis(){return host.isReducedMotion()?1000000L:tutorialMillis;}
    private void updateClock(){
        updateClock(SystemClock.uptimeMillis());
    }
    private void updateClock(long frameTime){
        long now=Math.max(tick,frameTime);
        if(running){
            long delta=Math.max(0,now-tick);
            animationMillis+=delta;
            tutorialMillis+=delta;
            if(playing){seconds=Math.min(duration(),seconds+delta/1000.0);if(seconds>=duration())playing=false;}
            else if(seconds>=duration())afterRaceMillis=Math.min(3000L,afterRaceMillis+delta);
        }
        tick=now;
    }
    private void playSolvedRace(){
        seconds=0;afterRaceMillis=0;tick=SystemClock.uptimeMillis();selected=2;
        if(host.isReducedMotion()){seconds=heroDuration();playing=false;}else playing=true;
    }
    private boolean actionEnabled(){
        int stage=session.getStage();
        if(session.isTriangleTutorial())return tutorialFrame().ready;
        if(session.getLevel()==BalapKarungSession.NITENI && stage==BalapKarungSession.NITENI)
            return seconds>=duration();
        if(stage==BalapKarungSession.NITENI||stage==BalapKarungSession.COMPLETE)return true;
        if(correct())return true;
        return session.canSubmit();
    }
    private String actionLabel(){
        int stage=session.getStage();
        if(stage==BalapKarungSession.COMPLETE)return session.getLevel()>=0?"Kembali ke jalur":"Main lagi";
        if(session.getLevel()==BalapKarungSession.NITENI && stage==BalapKarungSession.NITENI)
            return session.tutorialStep(true).button;
        if(stage==BalapKarungSession.NITENI)return "Selesai";
        if(correct())return "Lanjut";
        return "Periksa";
    }
    private String number(double value){
        if(Math.abs(value-Math.rint(value))<.00001)return Integer.toString((int)Math.rint(value));
        return String.format(Locale.ROOT,"%.1f",value).replace('.',',');
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);if(getWidth()==0)return;
        updateClock(getDrawingTime());c.save();c.scale(scale(),scale());
        int stage=session.getStage();
        boolean reduced=host.isReducedMotion();
        drawHeader(c,reduced);
        if(session.isTriangleTutorial())drawTutorial(c);
        else if(leaving!=null&&JkwTutorialMotion.leave(turnMillis())>0)drawLeavingTutorial(c);
        else drawStage(c,stage,reduced);
        if(session.getLevel()==BalapKarungSession.NITENI && stage==BalapKarungSession.NITENI
                && !session.isTriangleTutorial() && !tutorialReadyAnnounced && !playing){
            // Tunggu lintasan terlihat. Jeda di tengah lomba bukan akhir balapan.
            if(seconds==0 && turnMillis()>=420)announceTutorial(true);
            else if(seconds>=duration() && (reduced || afterRaceMillis>=1100))announceTutorial(false);
        }
        float ready=session.isTriangleTutorial()?tutorialFrame().button:actionEnabled()?1:0;
        float y=actionY(),press=pressed==ACTION&&actionEnabled()?MainButton.LIP-1:0;
        MainButton.draw(c,art.paint,16,y,328,MainButton.HEIGHT,ready,press);
        art.text(c,actionLabel(),180,y+31.5f+press,MainButton.TEXT,MainButton.WEIGHT,MainButton.ink(ready),true);
        if(accessibilityFocus>0){art.stroke(DakonArtwork.BLUE,2);c.drawRoundRect(bounds(accessibilityFocus),6,6,art.paint);}
        c.restore();
        if(running&&isShown()&&(!reduced||playing))postInvalidateOnAnimation();
    }
    private int fade(Canvas c,float top,float bottom,float alpha){
        return alpha<1?c.saveLayerAlpha(new RectF(0,top,360,bottom),Math.round(255*alpha)):c.save();
    }
    private void drawStage(Canvas c,int stage,boolean reduced){
        int layer=leaving==null?c.save():fade(c,56,actionY()-2,JkwTutorialMotion.enter(turnMillis()));
        int namedStage=session.isLevelComplete()?session.getLevel():stage;
        String stageName=namedStage==0?"Niteni":namedStage==1?"Nirokke":namedStage==2?"Nambahi":"Balap Karung";
        if(stage==1||stage==2)stageName+=" · "+(session.getIndex()+1)+"/3";
        GameStyle.small(c,art,stageName,16,76,228);
        String title=stage==0?"Kenali balap karung":stage==2?"Caramu sendiri":stage==3?"Selesai!":
                session.getQuestion().unknown==BalapKarungSession.Quantity.DISTANCE?"Cari jarak":session.getQuestion().unknown==BalapKarungSession.Quantity.SPEED?"Cari kecepatan":"Cari waktu";
        GameStyle.title(c,art,title,16,112,228);
        if(stage==1||stage==2)triangle.drawCompact(c,INLINE_TRIANGLE,session.triangleQuestionQuantity());
        if(stage==3){
            bara.draw(c,new RectF(74,190,286,450),animationMillis,reduced,BaraTutor.CHEER);
            if(session.isLevelComplete()){
                art.text(c,"Level "+(session.getLevel()+1)+" selesai",180,487,22,850,DakonArtwork.INK,true);
                art.text(c,stageName+" tuntas!",180,521,17,800,0xFF3C8A00,true);
                art.text(c,session.getLevel()<2?"Tahap berikutnya terbuka di jalur.":"Semua tahap Balap Karung tuntas.",180,557,14,700,0xFF777777,true);
            }
        }else{
            CharacterMotion.Cue cue=correct()?CharacterMotion.Cue.CORRECT
                    :session.getFeedback()==BalapKarungSession.Feedback.INCORRECT?CharacterMotion.Cue.RETRY
                    :CharacterMotion.Cue.IDLE;
            int mood=correct()?(stage==2?BaraTutor.SURPRISE:BaraTutor.CHEER)
                    :cue==CharacterMotion.Cue.RETRY?BaraTutor.PUZZLED
                    :stage==2?BaraTutor.COUNT:BaraTutor.LISTEN;
            bara.draw(c,new RectF(19,126,161,198),animationMillis,reduced,mood);
            if(stage==0){
                art.text(c,BalapKarungSession.racerName(selected),174,146,17,GameStyle.BOLD,DakonArtwork.INK,false);
                art.text(c,number(Math.min(seconds,BalapKarungSession.raceFinishSeconds(selected)))+" detik",174,176,21,850,DakonArtwork.INK,false);
            }else if(stage==1){
                String formula=session.getQuestion().formula();
                art.text(c,formula,157,160,12.5f,GameStyle.BOLD,GameStyle.MUTED,false);
                art.text(c,session.getQuestion().calculation()+" = ?",157,182,21,850,DakonArtwork.INK,false);
            }
            if(stage<2){drawTrack(c,reduced);drawData(c);}
            if(stage==0){
                String start=session.getLevel()==BalapKarungSession.NITENI ? session.tutorialStep(false).button : "Mulai";
                smallButton(c,PLAY,16,610,156,48,playing?"Jeda":seconds>=duration()?"Mulai lagi":start);
                smallButton(c,REPLAY,188,610,156,48,"Ulangi");
            }else if(stage==1){
                drawAnswerBox(c);
                message(c,147,188,21);
            }else{
                drawStory(c,session.getQuestion().story,16,235,328);
                GameStyle.label(c,art,"Caramu menghitung",16,337);
                GameStyle.field(c,art,16,352,328,182,GameStyle.LINE);
                GameStyle.label(c,art,"Jawaban",16,583);drawAnswerBox(c);
                message(c,147,155,34);
            }
        }
        c.restoreToCount(layer);
    }
    /** Pesan benar atau salah di samping Bara. */
    private void message(Canvas c,float x,float y,float height){
        String text=correct()?"Benar!":session.wrongPartMessage();
        if(!text.isEmpty())GameStyle.message(c,art,Collections.singletonList(text),x,y,344-x,height,correct());
    }
    private void drawTutorial(Canvas c){
        JkwTutorialMotion.Frame frame=tutorialFrame();
        TutorialPage now=tutorialPage(),old=leaving==null?now:leaving;
        long time=turnMillis();
        float move=leaving==null?1:JkwTutorialMotion.move(time);
        triangleBounds.set(now.bounds);
        if(move<1){
            triangleBounds.top=JkwTutorialMotion.mix(old.bounds.top,now.bounds.top,move);
            triangleBounds.bottom=JkwTutorialMotion.mix(old.bounds.bottom,now.bounds.bottom,move);
        }
        triangle.drawAnimated(c,triangleBounds,old.hidden,now.hidden,move,frame);
        art.text(c,"Niteni · ",16,76,GameStyle.SMALL,GameStyle.BOLD,GameStyle.MUTED,false);
        float leave=leaving==null?0:JkwTutorialMotion.leave(time);
        if(leave>0)drawTutorialText(c,old,leave,leave,Integer.MAX_VALUE,leave);
        else drawTutorialText(c,now,leaving==null?1:JkwTutorialMotion.enter(time),
                leaving==null?1:JkwTutorialMotion.story(time,old.bounds!=now.bounds),frame.visibleChars,frame.calculationAlpha);
        if(frame.ready&&!tutorialReadyAnnounced){
            // Lintasan disiapkan selagi contoh terakhir dibaca, agar perpindahannya tidak tersendat.
            if(session.getTriangleExampleIndex()==2)post(this::prepareTrack);
            announceTutorial(false);
            sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
        }
    }
    private void announceTutorial(boolean startRace){
        tutorialReadyAnnounced=true;
        postDelayed(()->{
            if(tutorialReadyAnnounced && isAttachedToWindow())host.onTutorialReady(startRace);
        },session.isTriangleTutorial()?1300:0);
    }

    // Letak tombol Android mengikuti ukuran tombol yang digambar di kanvas.
    Rect tutorialBounds(boolean startRace){
        RectF box=bounds(startRace?PLAY:ACTION);
        float s=scale();
        return new Rect(Math.round(box.left*s),Math.round(box.top*s),
                Math.round(box.right*s),Math.round(box.bottom*s));
    }
    void followTutorial(boolean startRace){ activate(startRace?PLAY:ACTION,true); }
    private void drawTutorialText(Canvas c,TutorialPage text,float heading,float story,int visible,float calculation){
        if(heading>0){
            int layer=fade(c,60,124,heading);
            art.text(c,"Niteni · ",-1000,76,GameStyle.SMALL,GameStyle.BOLD,GameStyle.MUTED,false);
            art.text(c,text.counter,16+art.paint.measureText("Niteni · "),76,GameStyle.SMALL,GameStyle.BOLD,GameStyle.MUTED,false);
            GameStyle.title(c,art,text.title,16,112,328);
            c.restoreToCount(layer);
        }
        if(story>0&&!text.story.isEmpty()){
            int layer=fade(c,132,204,story);wrapped(c,text.story,16,151,328,GameStyle.WRITING,22,GameStyle.REGULAR);c.restoreToCount(layer);
        }
        if(visible==Integer.MAX_VALUE){
            int layer=fade(c,560,610,heading);typed(c,text.instruction,visible,16,580,GameStyle.WRITING,22,GameStyle.REGULAR);c.restoreToCount(layer);
        }else typed(c,text.instruction,visible,16,580,GameStyle.WRITING,22,GameStyle.REGULAR);
        if(calculation>0&&!text.calculation.isEmpty()){
            int layer=fade(c,608,662,calculation);typed(c,text.calculation,text.calculation.length(),16,628,15,22,850);c.restoreToCount(layer);
        }
    }
    /** Contoh terakhir memudar seluruhnya sebelum lintasan balap muncul. */
    private void drawLeavingTutorial(Canvas c){
        float alpha=JkwTutorialMotion.leave(turnMillis());
        int layer=fade(c,56,actionY()-2,alpha);
        triangle.drawAnimated(c,leaving.bounds,leaving.hidden,leaving.hidden,1,leaving.last);
        art.text(c,"Niteni · ",16,76,GameStyle.SMALL,GameStyle.BOLD,GameStyle.MUTED,false);
        drawTutorialText(c,leaving,1,1,leaving.instruction.length(),1);
        c.restoreToCount(layer);
    }
    private void typed(Canvas c,String text,int visible,float x,float baseline,float size,float spacing,int weight){
        int remaining=visible;
        // Explicit full-message line breaks keep the layout fixed while letters appear.
        for(String line:text.split("\\n",-1)){
            int end=Math.max(0,Math.min(line.length(),remaining));
            if(end>0)art.text(c,line.substring(0,end),x,baseline,size,weight,DakonArtwork.INK,false);
            remaining-=line.length()+1;baseline+=spacing;
        }
    }
    private void wrapped(Canvas c,String text,float x,float baseline,float width,float size,float spacing,int weight){
        art.text(c,"",x,baseline,size,weight,DakonArtwork.INK,false);String line="";float y=baseline;
        for(String word:text.split(" +")){
            String next=line.isEmpty()?word:line+" "+word;
            if(!line.isEmpty()&&art.paint.measureText(next)>width){art.text(c,line,x,y,size,weight,DakonArtwork.INK,false);y+=spacing;line=word;}
            else line=next;
        }
        if(!line.isEmpty())art.text(c,line,x,y,size,weight,DakonArtwork.INK,false);
    }
    private void drawHeader(Canvas c,boolean reduced){
        art.stroke(GameStyle.CLOSE,2.5f);c.drawLine(21,20,35,34,art.paint);c.drawLine(35,20,21,34,art.paint);
        float progress=session.getStage()==0?60:session.getStage()==1?90+session.getIndex()*20:session.getStage()==2?164+session.getIndex()*24:240;
        if(session.getLevel()==0&&session.getStage()==0)progress=240*session.getTriangleStep()/6f;
        progressFill.draw(c,art,240,progress,animationMillis,reduced);
        art.stroke(GameStyle.CLOSE,2.5f);Path p=new Path();p.moveTo(321,23);p.lineTo(325,23);p.lineTo(331,18);p.lineTo(331,36);p.lineTo(325,31);p.lineTo(321,31);p.close();c.drawPath(p,art.paint);
        if(host.isSoundEnabled()){p.reset();p.moveTo(336,22);p.cubicTo(341,25,341,29,336,32);c.drawPath(p,art.paint);}
        else{c.drawLine(336,23,342,31,art.paint);c.drawLine(342,23,336,31,art.paint);}
    }
    private Bitmap fieldArt;
    private SackRacerArtwork.RaceSprites raceSprites;
    private final RectF fieldBounds=new RectF(15,FIELD_TOP-1,345,FIELD_TOP+FIELD_HEIGHT+7);
    private final Paint fieldPaint=new Paint(Paint.FILTER_BITMAP_FLAG);
    @Override protected void onSizeChanged(int w,int h,int oldW,int oldH){
        super.onSizeChanged(w,h,oldW,oldH);
        if(w!=oldW){fieldArt=null;raceSprites=null;}
    }
    private void drawField(Canvas c){
        art.round(c,16,FIELD_TOP+6,328,FIELD_HEIGHT,24,0xFFD4AA73);
        art.round(c,16,FIELD_TOP,328,FIELD_HEIGHT,24,0xFFF5D7A8);
        // Sparse, fixed pebbles keep the ground flat and illustrated rather than noisy.
        for(int lane=0;lane<4;lane++){
            float ground=FIRST_GROUND+lane*LANE_HEIGHT;
            for(int stone=0;stone<4;stone++){
                float x=112+stone*52+((lane+stone)%2)*7;
                float y=ground-34+(stone%2)*16;
                art.round(c,x,y,stone%2==0?4:3,2,1,0xFFE6BD85);
            }
            if(lane<3){art.stroke(0xFFFFF4DE,2);c.drawLine(30,ground+21,330,ground+21,art.paint);}
        }
        art.stroke(0xFFC29761,2);art.paint.setPathEffect(startDashes);c.drawLine(52,226,52,514,art.paint);art.paint.setPathEffect(null);
        for(int row=0;row<24;row++)for(int col=0;col<2;col++)art.round(c,309+col*5,226+row*12,5,12,0,(row+col)%2==0?0xFF9A714C:0xFFFFF8EB);
    }
    private void prepareTrack(){
        if(fieldArt==null&&getWidth()>0){
            float density=Math.min(4f,scale());
            fieldArt=Bitmap.createBitmap((int)Math.ceil(fieldBounds.width()*density),
                    (int)Math.ceil(fieldBounds.height()*density),Bitmap.Config.ARGB_8888);
            Canvas buffer=new Canvas(fieldArt);
            buffer.scale(fieldArt.getWidth()/fieldBounds.width(),fieldArt.getHeight()/fieldBounds.height());
            buffer.translate(-fieldBounds.left,-fieldBounds.top);
            drawField(buffer);
            raceSprites=new SackRacerArtwork.RaceSprites(scale()*.64f);
        }
    }
    private void drawTrack(Canvas c,boolean reduced){
        prepareTrack();
        c.drawBitmap(fieldArt,null,fieldBounds,fieldPaint);
        for(int i=0;i<4;i++){
            float ground=FIRST_GROUND+i*LANE_HEIGHT;
            double distance=guided()?session.getQuestion().distance:BalapKarungSession.RACE_DISTANCE;
            double speed=guided()?session.getQuestion().speed*BalapKarungSession.raceSpeed(i)/2.0:BalapKarungSession.raceSpeed(i);
            double position=Math.min(distance,seconds*speed);
            SackRacerArtwork.drawRace(c,raceSprites,i,52,260,ground,.64f,(float)seconds,(float)(distance/speed),
                    afterRaceMillis*.001f,animationMillis*.001f,reduced);
            art.text(c,BalapKarungSession.racerName(i),33,ground+15,11.5f,800,i==selected?DakonArtwork.INK:0xFF795B3D,false);
            if(position>=distance)art.text(c,number(distance/speed)+" detik",274,ground+15,11.5f,800,0xFF795B3D,true);
        }
    }
    private void drawData(Canvas c){
        boolean reveal=!guided()||correct();BalapKarungSession.Question q=session.getQuestion();
        String[] labels={"Jarak","Waktu","Kecepatan"};
        String[] values;
        if(!guided())values=new String[]{"12 m",number(BalapKarungSession.raceFinishSeconds(selected))+" detik",number(BalapKarungSession.raceSpeed(selected))+" m/detik"};
        else values=new String[]{!reveal&&q.unknown==BalapKarungSession.Quantity.DISTANCE?"?":q.distance+" m",!reveal&&q.unknown==BalapKarungSession.Quantity.TIME?"?":q.seconds+" detik",!reveal&&q.unknown==BalapKarungSession.Quantity.SPEED?"?":q.speed+" m/detik"};
        for(int i=0;i<3;i++){
            float x=16+i*112;art.round(c,x,554,104,43,12,0xFFF7F7F7);
            art.text(c,labels[i],x+52,568,10.5f,800,0xFF777777,true);art.text(c,values[i],x+52,590,16,800,DakonArtwork.INK,true);
        }
    }
    private void drawAnswerBox(Canvas c){
        int border=session.getFeedback()==BalapKarungSession.Feedback.INCORRECT?DakonArtwork.CORAL:correct()?DakonArtwork.GREEN:GameStyle.LINE;
        GameStyle.field(c,art,16,605,328,54,border);
        // Garis merah di sekeliling tombol Satuan yang belum dipilih.
        if(session.isUnitMissing()){art.stroke(DakonArtwork.CORAL,2.5f);c.drawRoundRect(244.5f,607.5f,340.5f,656.5f,13,13,art.paint);}
    }
    private void drawStory(Canvas c,String story,float x,float baseline,float width){
        String line="";float y=baseline;art.paint.setTextSize(18);
        for(String word:story.split(" ")){
            String next=line.isEmpty()?word:line+" "+word;
            if(art.paint.measureText(next)>width&&!line.isEmpty()){art.text(c,line,x,y,18,700,DakonArtwork.INK,false);y+=25;line=word;}
            else line=next;
        }
        if(!line.isEmpty())art.text(c,line,x,y,18,700,DakonArtwork.INK,false);
    }
    private void smallButton(Canvas c,int id,float x,float y,float w,float h,String label){
        float down=pressed==id?GameStyle.LIP-1:0;GameStyle.raised(c,art.paint,x,y,w,h,down);
        art.text(c,label,x+w/2,y+27+down,14,GameStyle.BOLD,GameStyle.INK,true);
    }
    private int hit(float x,float y){
        if(x>=4&&x<=52&&y>=3&&y<=51)return EXIT;
        if(x>=305&&x<=353&&y>=3&&y<=51)return SOUND;
        if(x>=16&&x<=344&&y>=actionY()&&y<=actionY()+MainButton.HEIGHT)return ACTION;
        if((guided()||session.getStage()==2)&&INLINE_TRIANGLE.contains(x,y))return TRIANGLE;
        if(session.isTriangleTutorial())return -1;
        if(session.getStage()==0){
            if(y>=610&&y<=658){if(x>=16&&x<=172)return PLAY;if(x>=188&&x<=344)return REPLAY;}
            if(x>=16&&x<=344&&y>=FIELD_TOP&&y<FIELD_TOP+FIELD_HEIGHT)return 10+Math.max(0,Math.min(3,(int)((y-FIELD_TOP)/LANE_HEIGHT)));
        }
        return -1;
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        float x=event.getX()/scale(),y=event.getY()/scale();int id=hit(x,y);
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN){pressed=id;invalidate();return true;}
        if(event.getActionMasked()==MotionEvent.ACTION_MOVE){if(pressed!=id)pressed=-1;invalidate();return true;}
        if(event.getActionMasked()==MotionEvent.ACTION_CANCEL){pressed=-1;invalidate();return true;}
        if(event.getActionMasked()==MotionEvent.ACTION_UP){int old=pressed;pressed=-1;if(id==old&&id>0&&id!=TRIANGLE){performClick();activate(id);}invalidate();return true;}
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    private boolean activate(int id){return activate(id,false);}
    private boolean activate(int id,boolean fromTutorial){
        // Saat petunjuk dibuka, tombol aslinya menerima ketukan dari NiteniPopup.
        // Sentuhan kanvas, papan ketik dan TalkBack tidak boleh melewati langkah itu.
        if(!fromTutorial && session.getLevel()==BalapKarungSession.NITENI
                && session.getStage()==BalapKarungSession.NITENI){
            if(id==ACTION || id==PLAY && seconds==0 && !playing)return false;
            if(tutorialReadyAnnounced && id!=SOUND && id!=EXIT)return false;
        }
        if(!fromTutorial && id!=SOUND)GameAudio.tap();
        if(id==205&&(guided()||session.getStage()==2)){host.onRequestInput(false);return true;}
        if(id==206&&session.getStage()==2){host.onRequestInput(true);return true;}
        if(id==EXIT){host.onExit();return true;}if(id==SOUND){host.onSoundToggle();return true;}
        if(session.getStage()==0){
            if(id>=10&&id<14){selected=id-10;invalidate();sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);return true;}
            if(id==REPLAY){resetRace();invalidate();return true;}
            if(id==PLAY){
                tutorialReadyAnnounced=false;
                updateClock();if(playing)playing=false;else{if(seconds>=duration()){seconds=0;afterRaceMillis=0;}playing=true;tick=SystemClock.uptimeMillis();if(host.isReducedMotion()){seconds=duration();playing=false;}}
                invalidate();return true;
            }
        }
        if(id==ACTION&&actionEnabled()){
            int stage=session.getStage();
            if(guided()&&correct()&&SystemClock.uptimeMillis()-solvedAt<NEXT_DELAY)return true;
            if(session.isLevelComplete()){host.onExit();return true;}
            if(stage==0||stage==3||correct()){
                TutorialPage left=null;
                if(session.isTriangleTutorial()&&!host.isReducedMotion()){left=tutorialPage();left.last=tutorialFrame();}
                session.advance();resetRace();leaving=left;host.onSessionChanged();
            }
            else{
                BalapKarungSession.Feedback result=session.submitMeasured();host.onSessionChanged();host.playTap(result==BalapKarungSession.Feedback.CORRECT);
                if(result==BalapKarungSession.Feedback.CORRECT&&guided()){solvedAt=SystemClock.uptimeMillis();playSolvedRace();}
                announceForAccessibility(result==BalapKarungSession.Feedback.CORRECT?"Benar.":session.wrongPartMessage());
            }
            sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);invalidate();return true;
        }
        return false;
    }
    private RectF bounds(int id){
        if(id==TRIANGLE)return new RectF(INLINE_TRIANGLE);
        if(id==ACTION)return new RectF(16,actionY(),344,actionY()+MainButton.HEIGHT);
        if(id==EXIT)return new RectF(4,3,52,51);if(id==SOUND)return new RectF(305,3,353,51);
        if(id==PLAY)return new RectF(16,610,172,658);if(id==REPLAY)return new RectF(188,610,344,658);
        if(id==205)return new RectF(16,605,252,659);if(id==206)return new RectF(16,352,344,534);
        return new RectF(16,FIELD_TOP+(id-10)*LANE_HEIGHT,344,FIELD_TOP+(id-9)*LANE_HEIGHT);
    }
    private String label(int id){
        if(id==TRIANGLE)return JkwTriangleArtwork.description(session.triangleQuestionQuantity());
        if(id==ACTION)return actionLabel();if(id==EXIT)return "Simpan dan kembali";if(id==SOUND)return host.isSoundEnabled()?"Matikan suara dan petunjuk":"Nyalakan suara dan petunjuk";
        if(id==PLAY)return playing?"Jeda balapan":"Mulai balapan";if(id==REPLAY)return "Ulangi balapan";
        int racer=id-10;return BalapKarungSession.racerName(racer)+", jarak 12 meter, waktu "+number(BalapKarungSession.raceFinishSeconds(racer))+" detik, kecepatan "+number(BalapKarungSession.raceSpeed(racer))+" meter per detik";
    }
    private boolean validId(int id){
        if(id==ACTION||id==EXIT||id==SOUND)return true;
        if(id==TRIANGLE)return guided()||session.getStage()==2;
        if(session.isTriangleTutorial())return false;
        return session.getStage()==0&&(id==PLAY||id==REPLAY||id>=10&&id<14);
    }
    @Override public AccessibilityNodeProvider getAccessibilityNodeProvider(){return provider;}
    private final AccessibilityNodeProvider provider=new AccessibilityNodeProvider(){
        @Override public AccessibilityNodeInfo createAccessibilityNodeInfo(int id){
            if(id==View.NO_ID){
                AccessibilityNodeInfo root=AccessibilityNodeInfo.obtain(BalapKarungView.this);onInitializeAccessibilityNodeInfo(root);
                root.addChild(BalapKarungView.this,EXIT);root.addChild(BalapKarungView.this,SOUND);
                if(guided()||session.getStage()==2)root.addChild(BalapKarungView.this,TRIANGLE);
                if(!session.isTriangleTutorial()&&session.getStage()==0){
                    for(int i=10;i<14;i++)root.addChild(BalapKarungView.this,i);
                    root.addChild(BalapKarungView.this,PLAY);root.addChild(BalapKarungView.this,REPLAY);
                }
                root.addChild(BalapKarungView.this,ACTION);return root;
            }
            if(!validId(id))return null;
            AccessibilityNodeInfo node=AccessibilityNodeInfo.obtain();node.setSource(BalapKarungView.this,id);node.setParent(BalapKarungView.this);node.setPackageName(getContext().getPackageName());node.setClassName(id==TRIANGLE?"android.widget.ImageView":"android.widget.Button");node.setContentDescription(label(id));node.setClickable(id!=TRIANGLE);node.setFocusable(true);node.setAccessibilityFocused(accessibilityFocus==id);node.setEnabled(id!=ACTION||actionEnabled());node.setVisibleToUser(isShown());
            RectF b=bounds(id);float s=scale();Rect r=new Rect(Math.round(b.left*s),Math.round(b.top*s),Math.round(b.right*s),Math.round(b.bottom*s));node.setBoundsInParent(r);int[] loc=new int[2];getLocationOnScreen(loc);r.offset(loc[0],loc[1]);node.setBoundsInScreen(r);if(id!=TRIANGLE)node.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);node.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_ACCESSIBILITY_FOCUS);node.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLEAR_ACCESSIBILITY_FOCUS);return node;
        }
        @Override public boolean performAction(int id,int action,Bundle arguments){
            if(!validId(id))return false;
            if(action==AccessibilityNodeInfo.ACTION_CLICK)return activate(id);
            if(action==AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS){
                accessibilityFocus=id;RectF b=bounds(id);float s=scale();requestRectangleOnScreen(new Rect(Math.round(b.left*s),Math.round(b.top*s),Math.round(b.right*s),Math.round(b.bottom*s)),false);
                accessibilityEvent(id,AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);invalidate();return true;
            }
            if(action==AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS){accessibilityFocus=-1;accessibilityEvent(id,AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUS_CLEARED);invalidate();return true;}
            return false;
        }
    };
    private void accessibilityEvent(int id,int type){
        if(getParent()==null)return;
        AccessibilityEvent event=AccessibilityEvent.obtain(type);event.setSource(this,id);event.setPackageName(getContext().getPackageName());event.setClassName(id==TRIANGLE?"android.widget.ImageView":"android.widget.Button");event.setContentDescription(label(id));
        getParent().requestSendAccessibilityEvent(this,event);
    }
    @Override public boolean dispatchHoverEvent(MotionEvent event){
        AccessibilityManager manager=(AccessibilityManager)getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
        if(manager.isTouchExplorationEnabled()){
            int id=event.getActionMasked()==MotionEvent.ACTION_HOVER_EXIT?-1:hit(event.getX()/scale(),event.getY()/scale());
            if(id!=hovered){if(validId(hovered))accessibilityEvent(hovered,AccessibilityEvent.TYPE_VIEW_HOVER_EXIT);hovered=id;if(validId(id))accessibilityEvent(id,AccessibilityEvent.TYPE_VIEW_HOVER_ENTER);}
            return true;
        }
        return super.dispatchHoverEvent(event);
    }
    @Override public boolean onKeyDown(int code,KeyEvent event){
        if(code==KeyEvent.KEYCODE_ENTER||code==KeyEvent.KEYCODE_DPAD_CENTER){activate(keyboardFocus);return true;}
        int[] controls=session.isTriangleTutorial()?new int[]{EXIT,SOUND,ACTION}:session.getStage()==0?new int[]{EXIT,SOUND,10,11,12,13,PLAY,REPLAY,ACTION}:
                session.getStage()==2?new int[]{EXIT,SOUND,TRIANGLE,206,205,ACTION}:guided()?new int[]{EXIT,SOUND,TRIANGLE,205,ACTION}:new int[]{EXIT,SOUND,ACTION};
        int direction=code==KeyEvent.KEYCODE_TAB?(event.isShiftPressed()?-1:1):code==KeyEvent.KEYCODE_DPAD_LEFT||code==KeyEvent.KEYCODE_DPAD_UP?-1:code==KeyEvent.KEYCODE_DPAD_RIGHT||code==KeyEvent.KEYCODE_DPAD_DOWN?1:0;
        if(direction==0)return super.onKeyDown(code,event);
        int index=0;for(int i=0;i<controls.length;i++)if(controls[i]==keyboardFocus)index=i;
        int next=index+direction;
        keyboardFocus=controls[(next+controls.length)%controls.length];
        accessibilityFocus=keyboardFocus;invalidate();return true;
    }
}
