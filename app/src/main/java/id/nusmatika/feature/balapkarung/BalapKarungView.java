package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.karakter.BaraTutor;
import id.nusmatika.core.karakter.CharacterMotion;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.accessibility.AccessibilityEvent;
import java.util.Collections;

/** Niteni (segitiga JKW, lalu balapan untuk diamati) dan Nambahi. */
final class BalapKarungView extends BalapCanvas {
    private final BalapKarungSession session;
    private static final RectF INTRO_TRIANGLE=new RectF(16,142,344,558),EXAMPLE_TRIANGLE=new RectF(16,200,344,558);
    private final TebakJuaraSession race;
    private final RaceTrack track;
    private final JkwTriangleArtwork triangle;
    private long tick=SystemClock.uptimeMillis(), animationMillis, changedAt;
    private boolean running=true;
    private long tutorialMillis;
    private boolean tutorialReadyAnnounced;
    private Runnable tutorialReady=()->{};
    /** Saat jagoan dipilih atau balapan selesai, menurut animationMillis. */
    private long raceStepAt;
    /** Halaman tutorial sekarang, dan halaman yang baru saja ditinggalkan. */
    private TutorialPage page,leaving;
    private final RectF triangleBounds=new RectF();

    BalapKarungView(Context context,BalapKarungSession session,TebakJuaraSession race,BaraTutor bara,Host host){
        super(context,bara,host);this.session=session;this.race=race;
        track=new RaceTrack(art);triangle=new JkwTriangleArtwork(context);
    }
    private boolean correct(){return session.getFeedback()==BalapKarungSession.Feedback.CORRECT;}
    private boolean guided(){return session.getLevel()==BalapKarungSession.NITENI&&session.getStage()==BalapKarungSession.NITENI;}
    private boolean watching(){return session.getStage()==BalapKarungSession.NITENI&&!session.isTriangleTutorial();}
    @Override void setRunning(boolean active){
        updateClock();running=active;tick=SystemClock.uptimeMillis();
        if(active)invalidate();
    }
    @Override void onEdited(){invalidate();}
    private void openPage(){tick=SystemClock.uptimeMillis();accessibilityFocus=-1;
        tutorialMillis=0;tutorialReadyAnnounced=false;leaving=null;
        keyboardFocus=ACTION;}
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
            if(watching()&&track.tick(race,delta,host.isReducedMotion())){
                changedAt=SystemClock.uptimeMillis();raceStepAt=animationMillis;
                post(()->{host.playTap(race.won());announceForAccessibility(race.resultMessage());raceChanged();});
            }
        }
        tick=now;
    }
    @Override boolean actionEnabled(){
        int stage=session.getStage();
        if(session.isTriangleTutorial())return tutorialFrame().ready;
        if(watching())return race.getPhase()==TebakJuaraSession.Phase.RACE||(guided()?tutorialReadyAnnounced:race.isSolved());
        if(stage==BalapKarungSession.COMPLETE)return true;
        if(correct())return true;
        return session.canSubmit();
    }
    @Override String actionLabel(){
        int stage=session.getStage();
        if(stage==BalapKarungSession.COMPLETE)return session.getLevel()>=0?"Kembali ke jalur":"Main lagi";
        if(session.isTriangleTutorial())return session.tutorialStep(false).button;
        if(watching())switch(race.getPhase()){
            case PICK:return "Pilih jagoan dulu";
            case READY:return BalapKarungSession.START_RACE;
            case RACE:return "Lewati";
            default:return "Selesai";
        }
        if(correct())return "Lanjut";
        return "Periksa";
    }
    @Override protected void onDraw(Canvas c){
        super.onDraw(c);if(getWidth()==0)return;
        updateClock(getDrawingTime());c.save();c.scale(scale(),scale());
        int stage=session.getStage();
        boolean reduced=host.isReducedMotion();
        drawHeader(c,progress(),animationMillis,reduced);
        if(session.isTriangleTutorial())drawTutorial(c);
        else if(leaving!=null&&JkwTutorialMotion.leave(turnMillis())>0)drawLeavingTutorial(c);
        else drawStage(c,stage,reduced);
        announceRace(reduced);
        drawAction(c,session.isTriangleTutorial()?tutorialFrame().button:actionEnabled()?1:0);
        c.restore();
        if(running&&isShown()&&(!reduced||race.getPhase()==TebakJuaraSession.Phase.RACE))postInvalidateOnAnimation();
    }
    private int fade(Canvas c,float top,float bottom,float alpha){
        return alpha<1?c.saveLayerAlpha(new RectF(0,top,360,bottom),Math.round(255*alpha)):c.save();
    }
    private void drawStage(Canvas c,int stage,boolean reduced){
        int layer=leaving==null?c.save():fade(c,56,actionY()-2,JkwTutorialMotion.enter(turnMillis()));
        int namedStage=session.isLevelComplete()?session.getLevel():stage;
        String stageName=namedStage==0?"Niteni":namedStage==1?"Nirokke":namedStage==2?"Nambahi":"Balap Karung";
        if(stage==2)stageName+=" · "+(TebakJuaraSession.ROUNDS+session.getIndex()+1)+"/6";
        GameStyle.small(c,art,stageName,16,76,328);
        String title=stage==0?"Kenali balap karung":stage==2?"Caramu sendiri":"Selesai!";
        GameStyle.title(c,art,title,16,112,328);
        if(stage==3){
            bara.draw(c,new RectF(74,190,286,450),animationMillis,reduced,BaraTutor.CHEER);
            if(session.isLevelComplete()){
                art.text(c,"Level "+(session.getLevel()+1)+" selesai",180,487,22,850,AppTheme.text(),true);
                art.text(c,stageName+" tuntas!",180,521,17,800,AppTheme.pick(0xFF3C8A00, 0xFF9DE55C),true);
                art.text(c,session.getLevel()<2?"Tahap berikutnya terbuka di jalur.":"Semua tahap Balap Karung tuntas.",180,557,14,700,AppTheme.muted(),true);
            }
        }else if(stage==0)drawWatching(c,reduced);
        else{
            CharacterMotion.Cue cue=correct()?CharacterMotion.Cue.CORRECT
                    :session.getFeedback()==BalapKarungSession.Feedback.INCORRECT?CharacterMotion.Cue.RETRY
                    :CharacterMotion.Cue.IDLE;
            int mood=correct()?BaraTutor.SURPRISE
                    :cue==CharacterMotion.Cue.RETRY?BaraTutor.PUZZLED
                    :BaraTutor.COUNT;
            bara.draw(c,new RectF(19,126,161,198),animationMillis,reduced,mood);
            drawStory(c,session.getQuestion().story,16,235,328);
            GameStyle.label(c,art,"Caramu menghitung",16,337);
            GameStyle.field(c,art,16,352,328,182,AppTheme.line());
            GameStyle.label(c,art,"Jawaban",16,583);drawAnswerBox(c);
            message(c,147,155,34);
        }
        c.restoreToCount(layer);
    }
    private void drawWatching(Canvas c,boolean reduced){
        boolean result=race.getPhase()==TebakJuaraSession.Phase.RESULT;
        bara.draw(c,new RectF(19,126,161,198),animationMillis,reduced,!result?BaraTutor.LISTEN:race.won()?BaraTutor.CHEER:BaraTutor.PUZZLED);
        art.text(c,"Amati data tiap pemain",157,160,12.5f,GameStyle.BOLD,AppTheme.muted(),false);
        if(result)GameStyle.message(c,art,Collections.singletonList(race.resultMessage()),147,170,197,22,race.won());
        else art.text(c,track.status(race),157,185,18,GameStyle.BOLD,AppTheme.text(),false);
        track.draw(c,race,animationMillis,reduced);
        GameStyle.label(c,art,result?"Waktu paling sedikit jadi juara":race.getPick()<0?"Ketuk salah satu pemain":"Siapa yang sampai duluan?",16,574);
        track.drawNames(c,race,pressed);
    }
    private void raceChanged(){host.onSessionChanged();sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);invalidate();}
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
        art.text(c,"Niteni · ",16,76,GameStyle.SMALL,GameStyle.BOLD,AppTheme.muted(),false);
        float leave=leaving==null?0:JkwTutorialMotion.leave(time);
        if(leave>0)drawTutorialText(c,old,leave,leave,Integer.MAX_VALUE,leave);
        else drawTutorialText(c,now,leaving==null?1:JkwTutorialMotion.enter(time),
                leaving==null?1:JkwTutorialMotion.story(time,old.bounds!=now.bounds),frame.visibleChars,frame.calculationAlpha);
        if(frame.ready&&!tutorialReadyAnnounced){
            // Lintasan disiapkan selagi contoh terakhir dibaca, agar perpindahannya tidak tersendat.
            if(session.getTriangleExampleIndex()==2)post(()->track.prepare(scale()));
            announceTutorial(1300);
            sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
        }
    }
    private void announceTutorial(long delay){
        tutorialReadyAnnounced=true;
        postDelayed(()->{
            if(tutorialReadyAnnounced && isAttachedToWindow())tutorialReady.run();
        },delay);
    }
    /** Beri waktu melihat jagoannya melompat dan urutan juaranya sebelum tombolnya disorot. */
    private void announceRace(boolean reduced){
        TebakJuaraSession.Phase phase=race.getPhase();
        if(!guided()||!watching()||tutorialReadyAnnounced)return;
        long waited=reduced?Long.MAX_VALUE:animationMillis-raceStepAt;
        if(phase==TebakJuaraSession.Phase.READY&&waited>=1000||phase==TebakJuaraSession.Phase.RESULT&&waited>=2400)announceTutorial(0);
    }
    /** Tombol utama ditekan lewat sorotan; bunyi ketuknya sudah dari sana. */
    void followTutorial(){changedAt=0;activateContent(ACTION);tutorialReadyAnnounced=false;}
    void onTutorialReady(Runnable ready){tutorialReady=ready;}
    /** Selama Niteni tombol utama hanya lewat sorotan, kecuali "Lewati" saat balapan. */
    @Override boolean allows(int id){
        if(!guided()||id==SOUND||id==EXIT)return true;
        return !tutorialReadyAnnounced&&(id!=ACTION||watching()&&race.getPhase()==TebakJuaraSession.Phase.RACE);
    }
    private void drawTutorialText(Canvas c,TutorialPage text,float heading,float story,int visible,float calculation){
        if(heading>0){
            int layer=fade(c,60,124,heading);
            art.text(c,"Niteni · ",-1000,76,GameStyle.SMALL,GameStyle.BOLD,AppTheme.muted(),false);
            art.text(c,text.counter,16+art.paint.measureText("Niteni · "),76,GameStyle.SMALL,GameStyle.BOLD,AppTheme.muted(),false);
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
        art.text(c,"Niteni · ",16,76,GameStyle.SMALL,GameStyle.BOLD,AppTheme.muted(),false);
        drawTutorialText(c,leaving,1,1,leaving.instruction.length(),1);
        c.restoreToCount(layer);
    }
    private void typed(Canvas c,String text,int visible,float x,float baseline,float size,float spacing,int weight){
        int remaining=visible;
        // Explicit full-message line breaks keep the layout fixed while letters appear.
        for(String line:text.split("\\n",-1)){
            int end=Math.max(0,Math.min(line.length(),remaining));
            if(end>0)art.text(c,line.substring(0,end),x,baseline,size,weight,AppTheme.text(),false);
            remaining-=line.length()+1;baseline+=spacing;
        }
    }
    private void wrapped(Canvas c,String text,float x,float baseline,float width,float size,float spacing,int weight){
        art.text(c,"",x,baseline,size,weight,AppTheme.text(),false);String line="";float y=baseline;
        for(String word:text.split(" +")){
            String next=line.isEmpty()?word:line+" "+word;
            if(!line.isEmpty()&&art.paint.measureText(next)>width){art.text(c,line,x,y,size,weight,AppTheme.text(),false);y+=spacing;line=word;}
            else line=next;
        }
        if(!line.isEmpty())art.text(c,line,x,y,size,weight,AppTheme.text(),false);
    }
    private float progress(){
        if(session.getStage()==0)return session.getTriangleStep()/6f;
        // Tiga soal pertama Nambahi ada di Tebak juaranya.
        return session.getStage()==2?(TebakJuaraSession.ROUNDS+session.getIndex())/6f:1;
    }
    private void drawAnswerBox(Canvas c){
        int border=session.getFeedback()==BalapKarungSession.Feedback.INCORRECT?DakonArtwork.CORAL:correct()?DakonArtwork.GREEN:AppTheme.line();
        GameStyle.field(c,art,16,605,328,54,border);
        // Garis merah di sekeliling tombol Satuan yang belum dipilih.
        if(session.isUnitMissing()){art.stroke(DakonArtwork.CORAL,2.5f);c.drawRoundRect(244.5f,607.5f,340.5f,656.5f,13,13,art.paint);}
    }
    private void drawStory(Canvas c,String story,float x,float baseline,float width){
        String line="";float y=baseline;art.paint.setTextSize(18);
        for(String word:story.split(" ")){
            String next=line.isEmpty()?word:line+" "+word;
            if(art.paint.measureText(next)>width&&!line.isEmpty()){art.text(c,line,x,y,18,700,AppTheme.text(),false);y+=25;line=word;}
            else line=next;
        }
        if(!line.isEmpty())art.text(c,line,x,y,18,700,AppTheme.text(),false);
    }
    @Override int hitContent(float x,float y){
        if(!watching())return -1;
        int lane=RaceTrack.hit(race,x,y);
        return lane<0?RaceTrack.hitName(race,x,y):lane;
    }
    @Override boolean activateContent(int id){
        if(id==205&&session.getStage()==2){host.onRequestInput(false);return true;}
        if(id==206&&session.getStage()==2){host.onRequestInput(true);return true;}
        if(watching()&&RaceTrack.isRacer(id)){
            boolean fresh=id-RaceTrack.RACER!=race.getPick();
            if(!race.choose(id-RaceTrack.RACER))return false;
            if(fresh)track.picked();
            changedAt=0;raceStepAt=animationMillis;raceChanged();return true;
        }
        if(id==ACTION&&watching()&&actionEnabled()&&race.getPhase()!=TebakJuaraSession.Phase.RESULT){
            if(SystemClock.uptimeMillis()-changedAt<TebakJuaraView.TAP_DELAY)return true;
            changedAt=tick=SystemClock.uptimeMillis();
            if(race.getPhase()==TebakJuaraSession.Phase.RACE)track.skip(race);
            else{race.start();track.begin();raceChanged();}
            invalidate();return true;
        }
        if(id==ACTION&&watching()&&SystemClock.uptimeMillis()-changedAt<TebakJuaraView.TAP_DELAY)return true;
        if(id==ACTION&&actionEnabled()){
            int stage=session.getStage();
            if(session.isLevelComplete()){host.onExit();return true;}
            if(stage==0||stage==3||correct()){
                TutorialPage left=null;
                if(session.isTriangleTutorial()&&!host.isReducedMotion()){left=tutorialPage();left.last=tutorialFrame();}
                session.advance();openPage();leaving=left;host.onSessionChanged();
            }
            else{
                BalapKarungSession.Feedback result=session.submitMeasured();host.onSessionChanged();host.playTap(result==BalapKarungSession.Feedback.CORRECT);
                announceForAccessibility(result==BalapKarungSession.Feedback.CORRECT?"Benar.":session.wrongPartMessage());
            }
            sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);invalidate();return true;
        }
        return false;
    }
    @Override RectF contentBounds(int id){
        if(id==205)return new RectF(16,605,252,659);if(id==206)return new RectF(16,352,344,534);
        return RaceTrack.bounds(id);
    }
    @Override boolean hasHint(){return session.getStage()==BalapKarungSession.NAMBAHI;}
    @Override BalapKarungSession.Quantity hintQuantity(){return hasHint()&&!correct()?session.getQuestion().unknown:null;}
    @Override int[] controls(){
        if(session.isTriangleTutorial())return new int[]{EXIT,SOUND,ACTION};
        if(watching())return race.canPick()?new int[]{EXIT,SOUND,10,11,12,13,ACTION}:new int[]{EXIT,SOUND,ACTION};
        return session.getStage()==2?new int[]{EXIT,HINT,SOUND,206,205,ACTION}:new int[]{EXIT,SOUND,ACTION};
    }
    @Override String contentLabel(int id){return RaceTrack.describe(race,id);}
}
