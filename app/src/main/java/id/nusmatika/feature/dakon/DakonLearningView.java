package id.nusmatika.feature.dakon;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.karakter.LessonCharacter;
import id.nusmatika.core.template.GuideBubble;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.ui.LessonProgressFill;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Build;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;

import java.util.ArrayList;
import java.util.List;

/** Approved Dakon artwork with lesson cues; native controls are hosted by the activity. */
public final class DakonLearningView extends View {
    interface Host {
        void onBoardChanged();
        boolean isReducedMotion();
    }

    private final DakonLearningSession session;
    private final Host host;
    private final DakonArtwork art;
    private final LessonProgressFill progressFill = new LessonProgressFill();
    private final Paint wrappingPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
    final LessonCharacter.Artwork character;
    private final GuideBubble bubble = new GuideBubble();
    private final RectF guideArea = new RectF(16, 119, 72, 193);
    private long animationTick=SystemClock.uptimeMillis(), animationMillis;
    private boolean running=true;
    /** Lubang yang baru salah diketuk; ditandai merah sebentar. */
    private static final long WRONG_MILLIS=900;
    private int wrongHole;
    private final SeedMotion motion=new SeedMotion();
    private long wrongSince;
    private final RepeatTap repeat=new RepeatTap();
    private int pressed,accessibilityFocus=-1,hovered=-1,keyboardHole=1;

    DakonLearningView(Context context,DakonLearningSession session,Host host){
        super(context);
        this.session=session;this.host=host;
        art=new DakonArtwork(context);
        character = LessonCharacter.TARI.load(context);
        setBackgroundColor(AppTheme.background());
        setSoundEffectsEnabled(false);
        // This scrolling surface can exceed the screen height when the keyboard
        // opens. A software bitmap layer would exceed Android 9's drawing cache.
        setLayerType(View.LAYER_TYPE_NONE,null);
        setFocusable(true);setFocusableInTouchMode(true);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
    }

    private long animationTime(){
        long now=SystemClock.uptimeMillis();
        if(running)animationMillis+=Math.max(0,now-animationTick);
        animationTick=now;
        return animationMillis;
    }
    void setRunning(boolean value){animationTime();running=value;if(value)invalidate();}
    void release(){running=false;character.release();}
    float designScale(){return getWidth()/360f;}
    boolean boardVisible(){return !session.isWorksheet()&&!session.isComplete();}
    boolean threeOperandTools(){return boardVisible()&&session.operandCount()==3;}
    float toolsBottom(){return threeOperandTools()?664:602;}
    private float boardPromptTop(){return toolsBottom()+12;}

    private List<String> lines(String text,float width,float size){return lines(text,width,size,GameStyle.REGULAR);}
    private List<String> feedbackLines(){return lines(session.feedback(),302,GameStyle.MESSAGE,GameStyle.BOLD);}
    private List<String> lines(String text,float width,float size,int weight){
        List<String> result=new ArrayList<>();
        if(text==null||text.isEmpty())return result;
        wrappingPaint.setTypeface(GameStyle.font(getContext(),weight));wrappingPaint.setTextSize(size);
        for(String paragraph:text.split("\\n",-1)){
            String line="";
            for(String word:paragraph.split(" +")){
                String next=line.isEmpty()?word:line+" "+word;
                if(!line.isEmpty()&&wrappingPaint.measureText(next)>width){result.add(line);line=word;}
                else line=next;
            }
            result.add(line);
        }
        return result;
    }

    private float drawWrapped(Canvas c,String text,float x,float top,float width,float size,float spacing,int color,int weight){
        float y=top+size;
        for(String line:lines(text,width,size,weight)){art.text(c,line,x,y,size,weight,color,false);y+=spacing;}
        return y-spacing;
    }

    private boolean promptInHeading(){return boardVisible()&&session.prompt()!=null&&session.prompt().length()<=56&&!session.prompt().isEmpty();}
    private float promptBottom(){
        if(session.isComplete())return 250;
        if(session.isWorksheet())return 216+Math.max(1,lines(session.prompt(),328,20).size())*27;
        if(promptInHeading())return toolsBottom()+6;
        return boardPromptTop()+lines(session.prompt(),328,15).size()*20;
    }
    float workingTop(){return Math.max(340,promptBottom()+40);}
    float answerTop(){return session.isWorksheet()?workingTop()+174:promptBottom()+36;}
    float feedbackTop(){return session.isWorksheet()||session.isAnswerVisible()?answerTop()+66:promptBottom()+6;}
    /** Letak tombol selagi belum ada pesan. */
    private float restingBottom(){return session.isWorksheet()?answerTop()+128:session.isAnswerVisible()?answerTop()+124:promptBottom()+60;}
    private float messageBottom(){int count=feedbackLines().size();return count==0?0:feedbackTop()+GameStyle.messageHeight(count)+12;}
    float minimumActionTop(){
        if(session.isComplete())return 450;
        if(session.isWorksheet())return Math.max(restingBottom(),messageBottom());
        return Math.max(684+(threeOperandTools()?62:0),Math.max(restingBottom(),messageBottom()));
    }
    float minimumHeight(){return minimumActionTop()+78;}
    float actionTop(float designHeight){return Math.max(minimumActionTop(),designHeight-78);}

    @Override protected void onDraw(Canvas canvas){
        super.onDraw(canvas);if(getWidth()==0)return;
        float scale=designScale();canvas.save();canvas.scale(scale,scale);
        long elapsed=animationTime();
        boolean reduced=host.isReducedMotion();
        float track=session.canShowHint()?LessonProgressFill.SHORT:LessonProgressFill.FULL;
        progressFill.draw(canvas,art,track,track*session.progressFraction(),elapsed,reduced);
        String heading=promptInHeading()?session.prompt():session.isComplete()?"Selesai":session.title();
        boolean hint=session.canShowHint();
        String eyebrow=promptInHeading()||hint?session.title()+" · "+session.progressText():session.progressText();
        if(hint)eyebrow=eyebrow.replace(" / ","/");
        GameStyle.small(canvas,art,eyebrow,16,76,328);
        GameStyle.title(canvas,art,heading,16,112,328);
        if (!session.isComplete()) {
            character.draw(canvas, guideArea, reduced);
            String text = session.instruction();
            List<String> instruction = lines(text, 240, 15);
            float height = Math.max(48, 14 + instruction.size() * 19);
            bubble.draw(canvas, 80, 156 - height / 2, 344, 156 + height / 2, 1);
            float baseline = 161 - (instruction.size() - 1) * 9.5f;
            for (String line : instruction) {
                art.text(canvas, line, 92, baseline, 15, GameStyle.REGULAR, AppTheme.text(), false);
                baseline += 19;
            }
        }
        if(session.isComplete()){
            art.text(canvas,session.title()+" sudah selesai.",16,238,20,GameStyle.REGULAR,AppTheme.text(),false);
        }else if(boardVisible()){
            art.board(canvas,session,motion,SystemClock.uptimeMillis());
            drawBoardCues(canvas,elapsed,reduced);
            drawWrongHole(canvas,reduced);
            if(!promptInHeading())drawWrapped(canvas,session.prompt(),16,boardPromptTop(),328,15,20,AppTheme.text(),GameStyle.REGULAR);
        }else if(session.isWorksheet()){
            drawWrapped(canvas,session.prompt(),16,216,328,20,27,AppTheme.text(),GameStyle.REGULAR);
            GameStyle.label(canvas,art,"Caramu (boleh dikosongkan)",16,workingTop()-14);
            GameStyle.field(canvas,art,16,workingTop(),328,130,AppTheme.line());
        }
        if(!session.isComplete()&&session.isAnswerVisible()){
            GameStyle.label(canvas,art,"Jawaban",16,answerTop()-13);
            GameStyle.field(canvas,art,16,answerTop(),session.answerUnit().isEmpty()?328:228,54,AppTheme.line());
            if(!session.answerUnit().isEmpty())drawWrapped(canvas,session.answerUnit(),258,answerTop()+13,86,15,19,AppTheme.muted(),GameStyle.REGULAR);
        }
        if(!session.isComplete()&&!session.feedback().isEmpty()){
            List<String> feedback=feedbackLines();
            GameStyle.message(canvas,art,feedback,16,feedbackTop(),328,GameStyle.messageHeight(feedback.size()),session.isFeedbackCorrect());
        }
        if(boardVisible()&&accessibilityFocus>=1&&accessibilityFocus<=24){
            art.stroke(DakonArtwork.BLUE,2);canvas.drawRoundRect(holeBounds(accessibilityFocus),8,8,art.paint);
        }
        canvas.restore();
        if(running&&isShown()&&!reduced)postInvalidateOnAnimation();
    }

    private void drawBoardCues(Canvas c,long elapsed,boolean reduced){
        for(int hole:session.commonHoles()){
            if(hole<1||hole>24)continue;
            art.stroke(DakonArtwork.GREEN,2.2f);
            c.drawCircle(BoardGeometry.centerX(hole),BoardGeometry.centerY(hole),24.7f,art.paint);
        }
        int hole=session.highlightHole();
        if(hole<1||hole>24)return;
        float x=BoardGeometry.centerX(hole),y=BoardGeometry.centerY(hole);
        float pulse=reduced?0:(float)Math.sin(elapsed/320.0);
        art.stroke(0xFF58CC02,2.4f);art.paint.setAlpha(160+(int)(35*pulse));
        c.drawCircle(x,y,25.5f+pulse*.8f,art.paint);art.paint.setAlpha(255);
        // A short arrow points at the precise place to tap without hiding the seed.
        float top=y-36-(reduced?0:Math.max(0,pulse)*2);
        art.stroke(0xFF3C8A00,2.2f);c.drawLine(x,top-8,x,top+2,art.paint);
        Path arrow=new Path();arrow.moveTo(x-4,top-2);arrow.lineTo(x,top+3);arrow.lineTo(x+4,top-2);c.drawPath(arrow,art.paint);
    }

    /** Lingkaran merah bergoyang di lubang yang salah, lalu memudar. */
    private void drawWrongHole(Canvas c,boolean reduced){
        if(wrongHole==0)return;
        long time=SystemClock.uptimeMillis()-wrongSince;
        if(time>=WRONG_MILLIS){wrongHole=0;return;}
        float shake=reduced?0:(float)(Math.sin(time/28.0)*4*Math.max(0,1-time/400f));
        float x=BoardGeometry.centerX(wrongHole)+shake,y=BoardGeometry.centerY(wrongHole);
        art.stroke(DakonArtwork.CORAL,3);
        if(!reduced)art.paint.setAlpha(Math.round(255*Math.min(1,(WRONG_MILLIS-time)/300f)));
        c.drawCircle(x,y,24.7f,art.paint);art.paint.setAlpha(255);
        if(reduced)postInvalidateDelayed(WRONG_MILLIS-time);
    }
    private void markWrong(int hole){
        wrongHole=hole;wrongSince=SystemClock.uptimeMillis();
        performHapticFeedback(Build.VERSION.SDK_INT>=30?HapticFeedbackConstants.REJECT:HapticFeedbackConstants.LONG_PRESS);
    }

    private int hit(float x,float y){return boardVisible()?BoardGeometry.hitHole(x,y):0;}
    @Override public boolean onTouchEvent(MotionEvent event){
        // Di Niteni hanya tombol pada lubang yang disorot yang menerima ketukan.
        if(session.getLevel()==0)return false;
        float scale=designScale();if(scale<=0)return false;
        int hole=hit(event.getX()/scale,event.getY()/scale);
        switch(event.getActionMasked()){
            case MotionEvent.ACTION_DOWN:pressed=hole;return hole>0;
            case MotionEvent.ACTION_MOVE:if(hole!=pressed)pressed=0;return pressed>0;
            case MotionEvent.ACTION_CANCEL:pressed=0;return true;
            case MotionEvent.ACTION_UP:
                int down=pressed;pressed=0;
                if(hole>0&&hole==down){performClick();tap(hole);return true;}
                return down>0;
            default:return false;
        }
    }
    @Override public boolean performClick(){super.performClick();return true;}

    private void animateSeeds(int hole,int[] before){
        if(!host.isReducedMotion())motion.change(hole,before,session.getSeeds(hole),SystemClock.uptimeMillis());
    }
    /** Batalkan langkah terakhir, dengan gerak biji kebalikannya. */
    boolean undo(){
        int[][] before=new int[25][];
        for(int hole=1;hole<=24;hole++)before[hole]=session.getSeeds(hole);
        if(!session.undo())return false;
        for(int hole=1;hole<=24;hole++)animateSeeds(hole,before[hole]);
        return true;
    }

    boolean tap(int hole){
        if(!boardVisible())return false;
        // Di Niteni ketukan ulang sudah ditahan oleh sorotannya.
        if(session.getLevel()>0&&repeat.repeated(hole,SystemClock.uptimeMillis()))return false;
        int[] before=session.getSeeds(hole);
        if(session.tapHole(hole)){
            wrongHole=0;
            animateSeeds(hole,before);
            // Pilihan jawaban yang salah diterima papan, tetapi tetap ditandai.
            if(session.isGuidingTaps()&&!session.feedback().isEmpty())markWrong(hole);
            else performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
            host.onBoardChanged();invalidate();sendAccessibilityEvent(AccessibilityEvent.TYPE_WINDOW_CONTENT_CHANGED);
            return true;
        }
        if(session.isGuidingTaps()){
            // Lubang yang sudah benar tidak ditandai merah; panah tetap menunjuk lubang berikutnya.
            if(!session.isPlaced(hole))markWrong(hole);
            announceForAccessibility(session.highlightHole()>0?"Ketuk lubang "+session.highlightHole():session.instruction());
        }
        invalidate();return false;
    }

    private RectF holeBounds(int hole){
        float x=BoardGeometry.centerX(hole),y=BoardGeometry.centerY(hole);
        return new RectF(x-26,y-24,x+26,y+43);
    }
    private String holeLabel(int hole){
        int blue=0,coral=0,purple=0;
        for(int seed:session.getSeeds(hole)){
            if(seed==DakonSession.BLUE)blue++;
            else if(seed==DakonLearningSession.PURPLE)purple++;
            else coral++;
        }
        if(blue+coral+purple==0)return "Lubang "+hole+", kosong";
        String label="Lubang "+hole+", "+blue+" biji biru, "+coral+" biji merah";
        return session.operandCount()==3?label+", "+purple+" biji ungu":label;
    }

    @Override public AccessibilityNodeProvider getAccessibilityNodeProvider(){return provider;}
    private final AccessibilityNodeProvider provider=new AccessibilityNodeProvider(){
        @Override public AccessibilityNodeInfo createAccessibilityNodeInfo(int id){
            if(id==View.NO_ID){
                AccessibilityNodeInfo node=AccessibilityNodeInfo.obtain(DakonLearningView.this);
                onInitializeAccessibilityNodeInfo(node);
                if(boardVisible())for(int hole=1;hole<=24;hole++)node.addChild(DakonLearningView.this,hole);
                return node;
            }
            if(!boardVisible()||id<1||id>24)return null;
            AccessibilityNodeInfo node=AccessibilityNodeInfo.obtain();
            node.setSource(DakonLearningView.this,id);node.setParent(DakonLearningView.this);
            node.setPackageName(getContext().getPackageName());node.setClassName("android.widget.Button");
            node.setContentDescription(holeLabel(id));node.setFocusable(true);node.setClickable(true);node.setEnabled(true);
            node.setAccessibilityFocused(accessibilityFocus==id);node.setVisibleToUser(isShown());
            RectF b=holeBounds(id);float scale=designScale();
            Rect bounds=new Rect(Math.round(b.left*scale),Math.round(b.top*scale),Math.round(b.right*scale),Math.round(b.bottom*scale));
            node.setBoundsInParent(bounds);int[] location=new int[2];getLocationOnScreen(location);bounds.offset(location[0],location[1]);node.setBoundsInScreen(bounds);
            node.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);
            node.addAction(accessibilityFocus==id?AccessibilityNodeInfo.AccessibilityAction.ACTION_CLEAR_ACCESSIBILITY_FOCUS:AccessibilityNodeInfo.AccessibilityAction.ACTION_ACCESSIBILITY_FOCUS);
            return node;
        }
        @Override public boolean performAction(int id,int action,Bundle arguments){
            if(!boardVisible()||id<1||id>24)return false;
            if(action==AccessibilityNodeInfo.ACTION_CLICK)return tap(id);
            if(action==AccessibilityNodeInfo.ACTION_ACCESSIBILITY_FOCUS){accessibilityFocus=id;accessibilityEvent(id,AccessibilityEvent.TYPE_VIEW_ACCESSIBILITY_FOCUSED);invalidate();return true;}
            if(action==AccessibilityNodeInfo.ACTION_CLEAR_ACCESSIBILITY_FOCUS){accessibilityFocus=-1;invalidate();return true;}
            return false;
        }
    };

    private void accessibilityEvent(int hole,int type){
        if(getParent()==null)return;
        AccessibilityEvent event=AccessibilityEvent.obtain(type);event.setPackageName(getContext().getPackageName());
        event.setSource(this,hole);event.setContentDescription(holeLabel(hole));getParent().requestSendAccessibilityEvent(this,event);
    }
    @Override public boolean dispatchHoverEvent(MotionEvent event){
        AccessibilityManager manager=(AccessibilityManager)getContext().getSystemService(Context.ACCESSIBILITY_SERVICE);
        if(manager!=null&&manager.isTouchExplorationEnabled()&&boardVisible()){
            int hole=event.getActionMasked()==MotionEvent.ACTION_HOVER_EXIT?-1:hit(event.getX()/designScale(),event.getY()/designScale());
            if(hole!=hovered){
                if(hovered>0)accessibilityEvent(hovered,AccessibilityEvent.TYPE_VIEW_HOVER_EXIT);
                hovered=hole;if(hole>0)accessibilityEvent(hole,AccessibilityEvent.TYPE_VIEW_HOVER_ENTER);
            }
            return hole>0;
        }
        return super.dispatchHoverEvent(event);
    }

    @Override public boolean onKeyDown(int keyCode,KeyEvent event){
        if(!boardVisible())return super.onKeyDown(keyCode,event);
        if(keyCode==KeyEvent.KEYCODE_DPAD_CENTER||keyCode==KeyEvent.KEYCODE_ENTER){tap(keyboardHole);return true;}
        if(keyCode==KeyEvent.KEYCODE_DPAD_RIGHT)keyboardHole=Math.min(24,keyboardHole+1);
        else if(keyCode==KeyEvent.KEYCODE_DPAD_LEFT)keyboardHole=Math.max(1,keyboardHole-1);
        else if(keyCode==KeyEvent.KEYCODE_DPAD_DOWN){if(keyboardHole>18)return super.onKeyDown(keyCode,event);keyboardHole+=6;}
        else if(keyCode==KeyEvent.KEYCODE_DPAD_UP){if(keyboardHole<=6)return super.onKeyDown(keyCode,event);keyboardHole-=6;}
        else return super.onKeyDown(keyCode,event);
        accessibilityFocus=keyboardHole;invalidate();return true;
    }
}
