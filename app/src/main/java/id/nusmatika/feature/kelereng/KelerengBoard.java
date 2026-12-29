package id.nusmatika.feature.kelereng;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.os.Bundle;
import android.os.SystemClock;
import android.view.HapticFeedbackConstants;
import android.view.MotionEvent;
import android.view.View;
import android.view.accessibility.AccessibilityNodeInfo;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.view.animation.LinearInterpolator;

final class KelerengBoard extends View {
    interface Listener {
        void aimChanged();
        void shotEnded(boolean hit);
        void placeRuler();
        void guideAimed();
        void guideMissed(boolean moved);
        void selectSector(int sector);
    }

    private static final int INK=0xff3c4543, BLUE=0xff118cc0, RED=0xffc74644;
    private static final int CHALK=0xffbca079, PAPER=0xfff7f7fc;
    private static final float W=320, H=226, X=(float)MarbleShot.X, Y=(float)MarbleShot.Y;
    /** Kemiringan busur sebelum disejajarkan, dalam derajat. */
    private static final float TILT=14;
    private static final int[][] GRAINS = {{24,38},{39,166},{64,45},{80,197},{110,25},{207,206},
            {247,26},{286,161},{301,62},{263,189},{27,116},{193,32}};
    private float fieldHeight() { return lesson.worksheet() ? H : H + 40; }
    private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Typeface font;
    private final KelerengLesson lesson;
    private final Listener listener;
    private final KelerengDrag drag;
    private ValueAnimator animator, demo;
    private MarbleShot flying;
    private float fraction;
    private float tilt=TILT;
    private float scale=1, left, top;
    private boolean touching;

    KelerengBoard(Context context, Typeface font, KelerengLesson lesson, Listener listener) {
        super(context);
        this.font=font; this.lesson=lesson; this.listener=listener;
        drag=new KelerengDrag(lesson);
        setClickable(true);
        setLayerType(View.LAYER_TYPE_SOFTWARE,null);
    }

    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        int width=MeasureSpec.getSize(widthSpec);
        int cap=Math.round(390*getResources().getDisplayMetrics().density);
        setMeasuredDimension(width, Math.min(cap, Math.round(width*fieldHeight()/W)));
    }

    void sync() {
        if (lesson.guided()) { stopDemo(); drag.sync(); }
        KelerengLesson.Step s=lesson.current();
        if (lesson.worksheet()) setContentDescription("Diagram dua jejak. Pilih daerah A, B, C, atau D.");
        else if (s.hit) setContentDescription("Jejak merah dari pusat lingkaran dan garis acuan ke kanan."
                + (s.ruler==2 ? " Busur sudah sejajar." : ""));
        else setContentDescription("Arena kelereng. Biru penyentil, merah sasaran di pusat lingkaran.");
        invalidate();
    }

    boolean playing() { return animator!=null; }
    void finishMotion() { stopDemo(); if (animator!=null) animator.end(); }

    void fire(boolean animate) {
        if (playing() || lesson.current().hit || lesson.worksheet()) return;
        final MarbleShot shot=lesson.shot();
        if (!animate) { listener.shotEnded(shot.hit); return; }
        flying=shot; fraction=0;
        animator=ValueAnimator.ofFloat(0,1);
        animator.setDuration(shot.hit?880:510);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a->{ fraction=(float)a.getAnimatedValue(); invalidate(); });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                animator=null; flying=null; listener.shotEnded(shot.hit); invalidate();
            }
        });
        animator.start();
    }

    /** Memutar busur sampai 0° berimpit dengan garis acuan, lalu menjalankan aligned. */
    void alignRuler(Runnable aligned) {
        if (playing()) return;
        animator=ValueAnimator.ofFloat(TILT,0);
        animator.setDuration(600);
        animator.setInterpolator(new AccelerateDecelerateInterpolator());
        animator.addUpdateListener(a->{ tilt=(float)a.getAnimatedValue(); invalidate(); });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) {
                animator=null; aligned.run(); tilt=TILT; invalidate();
            }
        });
        animator.start();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        scale=Math.min(getWidth()/W,getHeight()/fieldHeight());
        if(scale<=0) return;
        left=(getWidth()-W*scale)/2; top=(getHeight()-fieldHeight()*scale)/2 + (lesson.worksheet()?0:20*scale);
        canvas.save();
        canvas.translate(left,top); canvas.scale(scale,scale);
        if (lesson.worksheet()) drawWorksheet(canvas);
        else {
            drawArena(canvas);
            if (guiding()) drawDrag(canvas);
        }
        canvas.restore();
    }

    // ---- geseran bidikan Nirokke ----

    private static final int GREEN=0xff58cc02, DEEP=0xff3c8a00;
    private static final Path FINGER=finger();

    private boolean guiding() { return lesson.guided() && !lesson.finished && animator==null && drag.active(); }

    /** Peragaan: tangan menggeser bidikan ke sasaran, lalu bidikan kembali untuk giliran anak. */
    void demonstrate() {
        if (!guiding() || drag.held() || demo!=null || !ValueAnimator.areAnimatorsEnabled()) return;
        demo=ValueAnimator.ofFloat(0,1);
        demo.setDuration(2100);
        demo.setInterpolator(new LinearInterpolator());
        demo.addUpdateListener(a->{
            float t=(float)a.getAnimatedValue();
            drag.demo=ease(t,.12f,.62f)-ease(t,.78f,1);
            invalidate();
        });
        demo.addListener(new AnimatorListenerAdapter() {
            @Override public void onAnimationEnd(Animator animation) { demo=null; drag.demo=0; invalidate(); }
        });
        demo.start();
    }
    private void stopDemo() { if (demo!=null) demo.cancel(); }
    private static float ease(float value,float from,float to) {
        float t=Math.max(0,Math.min(1,(value-from)/(to-from)));
        return t*t*(3-2*t);
    }

    private boolean dragTouch(MotionEvent e,double x,double y) {
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                stopDemo();
                if(!drag.grab(x,y)) return false;
                getParent().requestDisallowInterceptTouchEvent(true);invalidate();return true;
            case MotionEvent.ACTION_MOVE:
            case MotionEvent.ACTION_UP:
                if(!drag.held()) return false;
                if(drag.move(x,y)) performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK);
                if(e.getActionMasked()==MotionEvent.ACTION_UP){performClick();release(true);}
                invalidate();return true;
            case MotionEvent.ACTION_CANCEL:
                if(drag.held()) release(false);
                return true;
            default:return true;
        }
    }
    private void release(boolean tell) {
        getParent().requestDisallowInterceptTouchEvent(false);
        boolean moved=drag.moved(), aimed=drag.drop();
        if(!tell) return;
        if(aimed) listener.guideAimed(); else listener.guideMissed(moved);
    }

    private void drawDrag(Canvas c) {
        boolean still=!ValueAnimator.areAnimatorsEnabled(), idle=!drag.held();
        float pulse=still || !idle?0:(float)Math.sin(SystemClock.uptimeMillis()/320.0);
        float goalX=(float)drag.pathX(1), goalY=(float)drag.pathY(1);
        float x=(float)drag.pathX(drag.demo), y=(float)drag.pathY(drag.demo);
        if(idle){
            double px=0,py=0,step=1/18.0;
            for(double t=.18;t<.84;t+=step){
                px=drag.pathX(t+step*.5);py=drag.pathY(t+step*.5);
                line(c,drag.pathX(t),drag.pathY(t),px,py,GREEN,2.6f);
            }
            arrowHead(c,px,py,px-drag.pathX(.78),py-drag.pathY(.78),GREEN,7);
        }
        stroke(drag.snapped()?GREEN:DEEP,drag.snapped()?3.4f:2.2f);
        for(int a=0;a<360;a+=drag.snapped()?360:30)
            c.drawArc(goalX-14,goalY-14,goalX+14,goalY+14,a,drag.snapped()?360:17,false,paint);
        stroke(0x6658cc02,3);if(idle)c.drawCircle(x,y,13+pulse*1.6f,paint);
        dot(c,x,y,9,0xffffffff);dot(c,x,y,7,GREEN);
        if(demo!=null && demo.getAnimatedFraction()<.8f) point(c,x,y);
        if(!still && idle && demo==null) postInvalidateDelayed(33);
    }
    private void point(Canvas c,float x,float y) {
        c.save();c.translate(x,y);c.rotate(-12);
        fill(0xffffffff);c.drawPath(FINGER,paint);
        stroke(0xff204a5a,1.9f);c.drawPath(FINGER,paint);
        c.restore();
    }
    private static Path finger() {
        Path p=new Path();
        p.moveTo(-3,17);p.lineTo(-3,3);p.cubicTo(-3,-1,3,-1,3,3);p.lineTo(3,12);
        p.quadTo(7,9,9,13);p.quadTo(13,11,15,15);p.quadTo(21,13,21,20);p.lineTo(20,27);
        p.quadTo(19,35,12,35);p.lineTo(5,35);p.quadTo(0,35,-4,29);p.lineTo(-11,19);
        p.cubicTo(-13,14,-8,13,-3,19);p.close();
        return p;
    }
    @Override public boolean performAccessibilityAction(int action, Bundle arguments) {
        if(action==AccessibilityNodeInfo.ACTION_CLICK && guiding()){listener.guideAimed();return true;}
        return super.performAccessibilityAction(action,arguments);
    }

    private void fill(int color) {
        paint.setColor(color); paint.setStyle(Paint.Style.FILL);
        paint.setPathEffect(null);
    }
    private void stroke(int color,float width) {
        fill(color); paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.ROUND); paint.setStrokeJoin(Paint.Join.ROUND);
    }
    private void line(Canvas c,double x,double y,double u,double v,int color,float width) {
        stroke(color,width); c.drawLine((float)x,(float)y,(float)u,(float)v,paint);
    }
    private void dashed(Canvas c,double x,double y,double u,double v,int color,float width) {
        double dx=u-x,dy=v-y,length=Math.hypot(dx,dy);
        if(length<1) return;
        for(double i=0;i<length;i+=8){
            double a=i/length,b=Math.min(i+3.4,length)/length;
            line(c,x+dx*a,y+dy*a,x+dx*b,y+dy*b,color,width);
        }
    }
    private void arrowHead(Canvas c,double x,double y,double dx,double dy,int color,float size) {
        double length=Math.hypot(dx,dy);
        if(length<.01)return;
        dx/=length;dy/=length;
        line(c,x,y,x-size*dx+size*.53*dy,y-size*dy-size*.53*dx,color,2.4f);
        line(c,x,y,x-size*dx-size*.53*dy,y-size*dy+size*.53*dx,color,2.4f);
    }
    private void dot(Canvas c,double x,double y,float r,int color){
        fill(color);c.drawCircle((float)x,(float)y,r,paint);
    }
    private void label(Canvas c,String text,double x,double y,float size,int color) {
        fill(color); paint.setTypeface(font); paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER); c.drawText(text,(float)x,(float)y,paint);
    }
    private void round(Canvas c,float x,float y,float u,float v,float r,int color) {
        fill(color);c.drawRoundRect(x,y,u,v,r,r,paint);
    }

    private void marble(Canvas c,double px,double py,boolean blue) {
        float x=(float)px,y=(float)py;
        fill(0x200e1a17); c.drawOval(x-9,y+6,x+10,y+11,paint);
        dot(c,x,y,9.4f,blue?0xff0878ad:0xffc34a49);
        dot(c,x,y-1.2f,8.4f,blue?0xff23b6ed:0xffff776b);
        stroke(blue?0xff7addff:0xffffaa89,1.8f);
        c.drawArc(x-5,y-6,x+6,y+5,14,80,false,paint);
        fill(0xfff5feff);c.drawOval(x-5.1f,y-5.8f,x-.9f,y-3,paint);
    }

    private void drawArena(Canvas c) {
        round(c,0,-20,W,H+20,20,0xffdcc59d);
        round(c,0,-20,W,H+17,20,0xfff8e9cd);
        for(int[] mark:GRAINS){
            line(c,mark[0],mark[1],mark[0]+3,mark[1]-1,0xffdfc7a1,1.6f);
        }
        dot(c,X,Y,93,0xfffbedda);
        stroke(0xffd2bb96,4.8f);c.drawCircle(X,Y+1,93,paint);
        stroke(0xfffff9e7,3.2f);c.drawCircle(X,Y,93,paint);
        KelerengLesson.Step s=lesson.current();
        MarbleShot shot=flying!=null?flying:guiding()
                ?new MarbleShot(s.station,drag.aim()):lesson.shot();
        boolean struck=s.hit || (flying!=null && shot.hit && fraction>=.40f);
        double bx=shot.startX,by=shot.startY,tx=X,ty=Y;
        if(s.hit){
            bx=shot.blueEndX;by=shot.blueEndY;tx=shot.endX;ty=shot.endY;
        } else if(flying!=null){
            if(struck){
                double t=Math.min(1,(fraction-.40)/.60);
                t=1-(1-t)*(1-t);
                bx=mix(shot.contactX,shot.blueEndX,t);
                by=mix(shot.contactY,shot.blueEndY,t);
                tx=mix(X,shot.endX,t);ty=mix(Y,shot.endY,t);
            } else {
                double t=shot.hit?Math.min(1,fraction/.40):fraction;
                bx=mix(shot.startX,shot.contactX,t);by=mix(shot.startY,shot.contactY,t);
            }
        }
        if(struck){
            reference(c);
            int flip=shot.normalY>0?1:-1;
            if(s.ruler>0) drawRuler(c,flip,s.ruler==2?0:tilt);
            // Show the distance actually travelled as the red marble rolls out.
            line(c,X,Y,tx,ty,RED,3.2f);
            double distance=Math.hypot(tx-X,ty-Y);
            // Dengan busur, garis bantu berhenti tepat sebelum garis skalanya.
            int reach=s.ruler>0?88:96;
            if(s.hit && distance<reach)
                dashed(c,tx,ty,X+reach*shot.normalX,Y+reach*shot.normalY,RED,1.6f);
            if(distance>27)
                arrowHead(c,tx-11*shot.normalX,ty-11*shot.normalY,shot.normalX,shot.normalY,RED,6);
            dot(c,X,Y,3.4f,INK);
            if(distance>18 && s.ruler==0) {
                stroke(0xff8c5ab6,2.2f);
                c.drawArc(X-18,Y-18,X+18,Y+18,0,flip*shot.degrees,false,paint);
            }
        } else if(flying==null && !(lesson.level==0 && lesson.page==0)){
            if (shot.hit) {
                reference(c);
                stroke(0xff9662ad,1.8f);
                c.drawArc(X-15,Y-15,X+15,Y+15,0,
                        shot.normalY>0 ? shot.degrees : -shot.degrees,false,paint);
                dashed(c,X,Y,shot.endX,shot.endY,RED,2.3f);
                // The centre of this open marker is the simulated resting point.
                dot(c,shot.endX,shot.endY,4.4f,0xfffff8eb);
                stroke(RED,1.9f);
                c.drawCircle((float)shot.endX,(float)shot.endY,4.4f,paint);
            }
            dashed(c,shot.startX,shot.startY,shot.contactX,shot.contactY,BLUE,2.5f);
            arrowHead(c,shot.contactX,shot.contactY,shot.inX,shot.inY,BLUE,6);
        }
        if (struck && flying!=null && fraction<.58f) {
            float p=(fraction-.40f)/.18f;
            stroke((Math.max(0,(int)(150*(1-p)))<<24)|0x00fff9e7,2.2f);
            c.drawCircle(X,Y,10+10*p,paint);
        }
        marble(c,bx,by,true);marble(c,tx,ty,false);
        if(lesson.level==0 && lesson.page==2){
            dot(c,X+96*shot.normalX,Y+96*shot.normalY,2.8f,RED);
            round(c,273,2,304,20,7,0xfffffbef);
            label(c,"50°",288.5,15,11.5f,0xffa13c39);
        }
        if(lesson.level==0 && lesson.page==0) {
            label(c,"Penyentil",bx,by+24,12,0xff125674);
            label(c,"Sasaran",X,Y-18,12,0xff963836);
        }
    }
    private static double mix(double a,double b,double t){return a+(b-a)*t;}

    private void reference(Canvas c) {
        line(c,X,Y,X+104,Y,0xff726e63,2);
        arrowHead(c,X+104,Y,1,0,0xff726e63,5);
        if(lesson.current().ruler==0) label(c,"0°",X+114,Y+4,11,INK);
    }

    private void drawRuler(Canvas c,int side,float tilt){
        c.save(); c.translate(X,Y);
        c.rotate(side*tilt);
        c.scale(1,-side);
        fill(0x3db6e5f3);c.drawArc(-96,-96,96,96,180,180,true,paint);
        stroke(0xff48889e,1.5f);c.drawArc(-96,-96,96,96,180,180,false,paint);
        line(c,-96,0,96,0,0xff48889e,1.3f);
        for(int a=0;a<=180;a+=5){
            boolean major=a%30==0;
            int inner=major?86:(a%10==0?89:92);
            double dx=MarbleShot.cos(a),dy=-MarbleShot.sin(a);
            line(c,dx*inner,dy*inner,dx*96,dy*96,0xff367187,major?1.6f:.95f);
            if(major){
                float labelX=(float)(dx*115);
                float labelY=(float)(dy*115);
                c.save();c.translate(labelX,labelY);
                c.scale(1,-side);
                label(c,a==0 || a==180 ? a+"°" : String.valueOf(a),0,3.5f,10.5f,0xff245466);c.restore();
            }
        }
        c.restore();
    }

    private void drawWorksheet(Canvas c) {
        int a=lesson.given(), selected=lesson.current().sector;
        round(c,0,0,W,H,20,0xffdcd7e9);round(c,0,0,W,H-3,20,PAPER);
        for(int i=0;i<4;i++){
            int start=(i/2)*180+(i%2)*a, sweep=i%2==0?a:180-a;
            fill(i==selected?0xffd7c2fa:i==0?0xffede3fb:0xffeeeeF5);
            c.drawArc(X-50,Y-50,X+50,Y+50,-start,-sweep,true,paint);
            stroke(i==selected?0xff8250b4:0xffd5cfe1,i==selected?2:1);
            c.drawArc(X-50,Y-50,X+50,Y+50,-start,-sweep,false,paint);
        }
        double dx=MarbleShot.cos(a),dy=-MarbleShot.sin(a);
        dashed(c,X-110,Y,X,Y,BLUE,2.3f);
        line(c,X,Y,X+110,Y,BLUE,2.5f);
        dashed(c,X-dx*92,Y-dy*92,X,Y,RED,2.3f);
        line(c,X,Y,X+dx*92,Y+dy*92,RED,2.5f);
        arrowHead(c,X+110,Y,1,0,BLUE,6);
        marble(c,X-93,Y,true);marble(c,X+dx*92,Y+dy*92,false);
        dot(c,X,Y,3.2f,INK);
        for(int i=0;i<4;i++){
            double angle=KelerengLesson.sectorMid(i,a);
            label(c,String.valueOf((char)('A'+i)),X+34*MarbleShot.cos(angle),
                    Y-34*MarbleShot.sin(angle)+4,13,i==selected?0xff573085:INK);
        }
        round(c,12,12,78,36,9,0xffeae1f5);
        label(c,"A = "+a+"°",45,28.5,12,0xff66458b);
    }

    private void aimAt(double x,double y) {
        MarbleShot shot=lesson.shot();
        if(Math.hypot(x-shot.startX,y-shot.startY)<4)return;
        if(Math.hypot(x-X,y-Y)<=5){ x=X;y=Y; }
        lesson.current().aim=MarbleShot.bearing(x-shot.startX,y-shot.startY);
        invalidate();
    }

    @Override public boolean onTouchEvent(MotionEvent e){
        if(scale<=0 || playing() || lesson.level==0 || lesson.current().correct)return false;
        double x=(e.getX()-left)/scale,y=(e.getY()-top)/scale;
        if(lesson.guided()){
            return guiding() && dragTouch(e,x,y);
        }
        KelerengLesson.Step s=lesson.current();
        boolean aiming=!lesson.worksheet()&&!s.hit;
        if(!aiming && !lesson.worksheet() && s.ruler>=2)return false;
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN:
                touching=true;getParent().requestDisallowInterceptTouchEvent(true);
                if(aiming)aimAt(x,y);return true;
            case MotionEvent.ACTION_MOVE:
                if(!touching)return false;
                if(aiming)aimAt(x,y);return true;
            case MotionEvent.ACTION_UP:
                if(!touching)return false;
                touching=false;getParent().requestDisallowInterceptTouchEvent(false);performClick();
                if(aiming){aimAt(x,y);listener.aimChanged();}
                else if(lesson.worksheet() && Math.hypot(x-X,y-Y)>10)
                    listener.selectSector(KelerengLesson.sectorAt(MarbleShot.bearing(x-X,y-Y),lesson.given()));
                else if(!lesson.worksheet() && ((s.ruler==0 && Math.hypot(x-X,y-Y)<26)
                        || (s.ruler==1 && x>X+28 && Math.abs(y-Y)<18))) listener.placeRuler();
                return true;
            case MotionEvent.ACTION_CANCEL:
                touching=false;getParent().requestDisallowInterceptTouchEvent(false);
                if(aiming)listener.aimChanged();return true;
            default:return super.onTouchEvent(e);
        }
    }
    @Override public boolean performClick(){super.performClick();return true;}
}
