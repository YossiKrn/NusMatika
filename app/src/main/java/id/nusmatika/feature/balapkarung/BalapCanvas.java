package id.nusmatika.feature.balapkarung;

import id.nusmatika.core.ui.AppTheme;
import id.nusmatika.core.ui.GameStyle;
import id.nusmatika.core.template.GuideBubble;
import id.nusmatika.core.ui.DakonArtwork;
import id.nusmatika.core.ui.GameAudio;
import id.nusmatika.core.ui.HintIcon;
import id.nusmatika.core.ui.LessonProgressFill;
import id.nusmatika.core.ui.MainButton;
import id.nusmatika.core.ui.SoundIcon;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityManager;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.accessibility.AccessibilityNodeProvider;

/** Kepala halaman, tombol utama, sentuhan, dan pembaca layar untuk semua halaman Balap Karung. */
abstract class BalapCanvas extends View {
    interface Host {
        void onSessionChanged();void onExit();void onSoundToggle();void onHint();
        void onRequestInput(boolean working);
        boolean isSoundEnabled();boolean isReducedMotion();void playTap(boolean correct);
    }
    static final int ACTION=200,EXIT=201,SOUND=202,HINT=208;
    final Host host;
    private final GuideBubble bubble = new GuideBubble();
    static final int GUIDE_LEFT = 16, GUIDE_WIDTH = 108, GUIDE_CENTER_Y = 162;
    final DakonArtwork art;
    private final LessonProgressFill progressFill=new LessonProgressFill();
    int pressed=-1,accessibilityFocus=-1,keyboardFocus=ACTION;
    private int hovered=-1;

    BalapCanvas(Context context,Host host){
        super(context);this.host=host;art=new DakonArtwork(context);
        setSoundEffectsEnabled(false);setBackgroundColor(AppTheme.background());setFocusable(true);setFocusableInTouchMode(true);setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_YES);
        // Sorotan bawaan membuat seluruh halaman tampak abu-abu; garis fokus digambar sendiri.
        setDefaultFocusHighlightEnabled(false);
    }
    abstract void setRunning(boolean active);
    abstract void onEdited();
    abstract boolean actionEnabled();
    abstract String actionLabel();
    /** Semua kendali halaman ini, urut seperti dibaca. */
    abstract int[] controls();
    /** Kendali isi halaman, atau -1. */
    abstract int hitContent(float x,float y);
    abstract RectF contentBounds(int id);
    abstract String contentLabel(int id);
    abstract boolean activateContent(int id);
    /** Halaman latihan punya lampu petunjuk. */
    abstract boolean hasHint();
    /** Bagian segitiga JKW yang dicari, atau null bila petunjuk sedang tidak diperlukan. */
    abstract BalapKarungSession.Quantity hintQuantity();

    void focusAction(){keyboardFocus=ACTION;invalidate();}
    float scale(){return getWidth()/360f;}
    float actionY(){return Math.max(668,getHeight()/Math.max(.01f,scale())-72);}

    /** Kemajuan dari 0 sampai 1. */
    void drawHeader(Canvas c,float progress,long time,boolean reduced){
        art.stroke(AppTheme.icon(),2.5f);c.drawLine(21,20,35,34,art.paint);c.drawLine(35,20,21,34,art.paint);
        float track=hasHint()?LessonProgressFill.SHORT:LessonProgressFill.FULL;
        progressFill.draw(c,art,track,track*progress,time,reduced);
        if(hasHint())HintIcon.draw(c,art,285,27+(pressed==HINT?1:0),hintQuantity()!=null);
        SoundIcon.draw(c,art,331,27,host.isSoundEnabled());
    }
    /** Bima menempati kiri baris ini. Lintasan tetap mulai pada y = 213. */
    final void drawBubble(Canvas canvas, float height) {
        bubble.draw(canvas, GUIDE_LEFT + GUIDE_WIDTH + 12, GUIDE_CENTER_Y - height / 2,
                344, GUIDE_CENTER_Y + height / 2, 1);
    }

    final void guideLine(Canvas canvas, String text, float y, float size, int color) {
        art.text(canvas, "", 148, y, size, GameStyle.BOLD, color, false);
        float width = art.paint.measureText(text);
        if (width > 184) size *= 184f / width;
        art.text(canvas, text, 148, y, size, GameStyle.BOLD, color, false);
    }

    void drawAction(Canvas c,float ready){
        float y=actionY(),press=pressed==ACTION&&actionEnabled()?MainButton.LIP-1:0;
        MainButton.draw(c,art.paint,16,y,328,MainButton.HEIGHT,ready,press);
        art.text(c,actionLabel(),180,y+31.5f+press,MainButton.TEXT,MainButton.WEIGHT,MainButton.ink(ready),true);
        if(accessibilityFocus>0){art.stroke(DakonArtwork.BLUE,2);c.drawRoundRect(bounds(accessibilityFocus),6,6,art.paint);}
    }

    private int hit(float x,float y){
        if(x>=4&&x<=52&&y>=3&&y<=51)return EXIT;
        if(validId(HINT)&&x>=261&&x<305&&y>=3&&y<=51)return HINT;
        if(x>=305&&x<=353&&y>=3&&y<=51)return SOUND;
        if(x>=16&&x<=344&&y>=actionY()&&y<=actionY()+MainButton.HEIGHT)return ACTION;
        return hitContent(x,y);
    }
    @Override public boolean onTouchEvent(MotionEvent event){
        float x=event.getX()/scale(),y=event.getY()/scale();int id=hit(x,y);
        if(event.getActionMasked()==MotionEvent.ACTION_DOWN){pressed=id;invalidate();return true;}
        if(event.getActionMasked()==MotionEvent.ACTION_MOVE){if(pressed!=id)pressed=-1;invalidate();return true;}
        if(event.getActionMasked()==MotionEvent.ACTION_CANCEL){pressed=-1;invalidate();return true;}
        if(event.getActionMasked()==MotionEvent.ACTION_UP){int old=pressed;pressed=-1;if(id==old&&id>0){performClick();activate(id);}invalidate();return true;}
        return true;
    }
    @Override public boolean performClick(){super.performClick();return true;}
    /** Halaman yang sedang memandu bisa menahan kendali di luar langkahnya. */
    boolean allows(int id){return true;}
    private boolean activate(int id){
        if(!allows(id))return false;
        GameAudio.tap();
        if(id==EXIT){host.onExit();return true;}
        if(id==SOUND){host.onSoundToggle();return true;}
        if(id==HINT){host.onHint();return true;}
        return activateContent(id);
    }
    /** Letak tombol utama dalam piksel, untuk tombol Android yang menumpang di atasnya. */
    final Rect actionBounds(){
        RectF box=bounds(ACTION);float s=scale();
        return new Rect(Math.round(box.left*s),Math.round(box.top*s),Math.round(box.right*s),Math.round(box.bottom*s));
    }
    private RectF bounds(int id){
        if(id==ACTION)return new RectF(16,actionY(),344,actionY()+MainButton.HEIGHT);
        if(id==EXIT)return new RectF(4,3,52,51);if(id==SOUND)return new RectF(305,3,353,51);if(id==HINT)return new RectF(261,3,305,51);
        return contentBounds(id);
    }
    private String label(int id){
        if(id==ACTION)return actionLabel();if(id==EXIT)return "Simpan dan kembali";if(id==HINT)return "Buka petunjuk untuk soal ini";
        if(id==SOUND)return host.isSoundEnabled()?"Matikan panduan suara":"Nyalakan panduan suara";
        return contentLabel(id);
    }
    /** Kotak isian (205 dan 206) sudah dibaca sebagai EditText sendiri. */
    private boolean validId(int id){
        if(id==205||id==206)return false;
        if(id==HINT&&hintQuantity()==null)return false;
        for(int control:controls())if(control==id)return true;
        return false;
    }
    @Override public AccessibilityNodeProvider getAccessibilityNodeProvider(){return provider;}
    private final AccessibilityNodeProvider provider=new AccessibilityNodeProvider(){
        @Override public AccessibilityNodeInfo createAccessibilityNodeInfo(int id){
            if(id==View.NO_ID){
                AccessibilityNodeInfo root=AccessibilityNodeInfo.obtain(BalapCanvas.this);onInitializeAccessibilityNodeInfo(root);
                for(int control:controls())if(validId(control))root.addChild(BalapCanvas.this,control);
                return root;
            }
            if(!validId(id))return null;
            AccessibilityNodeInfo node=AccessibilityNodeInfo.obtain();node.setSource(BalapCanvas.this,id);node.setParent(BalapCanvas.this);node.setPackageName(getContext().getPackageName());node.setClassName("android.widget.Button");node.setContentDescription(label(id));node.setClickable(true);node.setFocusable(true);node.setAccessibilityFocused(accessibilityFocus==id);node.setEnabled(id!=ACTION||actionEnabled());node.setVisibleToUser(isShown());
            RectF b=bounds(id);float s=scale();Rect r=new Rect(Math.round(b.left*s),Math.round(b.top*s),Math.round(b.right*s),Math.round(b.bottom*s));node.setBoundsInParent(r);int[] loc=new int[2];getLocationOnScreen(loc);r.offset(loc[0],loc[1]);node.setBoundsInScreen(r);node.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLICK);node.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_ACCESSIBILITY_FOCUS);node.addAction(AccessibilityNodeInfo.AccessibilityAction.ACTION_CLEAR_ACCESSIBILITY_FOCUS);return node;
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
        AccessibilityEvent event=AccessibilityEvent.obtain(type);event.setSource(this,id);event.setPackageName(getContext().getPackageName());event.setClassName("android.widget.Button");event.setContentDescription(label(id));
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
        int[] controls=controls();
        int direction=code==KeyEvent.KEYCODE_TAB?(event.isShiftPressed()?-1:1):code==KeyEvent.KEYCODE_DPAD_LEFT||code==KeyEvent.KEYCODE_DPAD_UP?-1:code==KeyEvent.KEYCODE_DPAD_RIGHT||code==KeyEvent.KEYCODE_DPAD_DOWN?1:0;
        if(direction==0)return super.onKeyDown(code,event);
        int index=0;for(int i=0;i<controls.length;i++)if(controls[i]==keyboardFocus)index=i;
        int next=index+direction;
        keyboardFocus=controls[(next+controls.length)%controls.length];
        accessibilityFocus=keyboardFocus;invalidate();return true;
    }
}
