package id.nusmatika.core.ui;

import id.nusmatika.core.template.GameUi;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;

public final class LevelCelebration extends FrameLayout {
    private final Stage stage;
    private final MainButton primary;
    private final Button map;
    private final TextView title;
    private float unit;

    public static void show(FrameLayout safe, Runnable returnToMap) {
        show(safe, "Level selesai!", "Kembali ke jalur", returnToMap, null, null);
    }

    /** Misi yang langsung terhubung tetap bisa dilanjutkan tanpa melewati peta. */
    public static void showMission(FrameLayout safe, String heading, Runnable returnToMap,
                                    String nextLabel, Runnable next) {
        show(safe, heading, "Ke peta misi", returnToMap, nextLabel, next);
    }

    private static void show(FrameLayout safe, String heading, String mapLabel, Runnable returnToMap,
                             String nextLabel, Runnable next) {
        if(safe.getChildAt(0) instanceof LevelCelebration) return;
        safe.removeAllViews();
        safe.addView(new LevelCelebration(safe.getContext(), heading, mapLabel, returnToMap, nextLabel, next),
                new FrameLayout.LayoutParams(-1,-1));
    }

    private LevelCelebration(Context context, String heading, String mapLabel, Runnable returnToMap,
                             String nextLabel, Runnable next) {
        super(context);
        setBackgroundColor(AppTheme.background());
        title=new TextView(context);
        title.setText(heading);
        title.setTypeface(GameStyle.font(context,GameStyle.BOLD));
        title.setTextColor(AppTheme.text());
        title.setGravity(Gravity.CENTER);
        stage=new Stage(context);
        addView(stage);
        addView(title);
        map = next == null ? null : new GameUi(context).button(mapLabel, returnToMap);
        if (map != null) addView(map);
        primary = next == null ? new MainButton(context, mapLabel, returnToMap)
                : new MainButton(context, nextLabel, next);
        addView(primary);
    }
    @Override protected void onMeasure(int w,int h) {
        int width=MeasureSpec.getSize(w),height=MeasureSpec.getSize(h);
        unit=Math.min(width/360f,height/640f);
        title.setTextSize(TypedValue.COMPLEX_UNIT_PX,32*unit);
        primary.scale(unit);
        stage.measure(w,h);
        title.measure(w,exact(54*unit));
        if (map != null) map.measure(exact(328*unit),exact(50*unit));
        primary.measure(exact(328*unit),exact(MainButton.HEIGHT*unit));
        setMeasuredDimension(width,height);
    }
    private int exact(float px){return MeasureSpec.makeMeasureSpec(Math.round(px),MeasureSpec.EXACTLY);}
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        int w=r-l,h=b-t;
        stage.layout(0,0,w,h);
        int y=Math.round((h-640*unit)/2+366*unit);
        title.layout(0,y,w,y+title.getMeasuredHeight());
        int x=(w-primary.getMeasuredWidth())/2, end=h-Math.round(24*unit);
        primary.layout(x,end-primary.getMeasuredHeight(),x+primary.getMeasuredWidth(),end);
        if (map != null) {
            int bottom=primary.getTop()-Math.round(12*unit);
            map.layout(x,bottom-map.getMeasuredHeight(),x+map.getMeasuredWidth(),bottom);
        }
    }
    private final class Stage extends View {
        final int[][] frames;
        final Rect src=new Rect();
        final RectF dst=new RectF();
        final Paint paint=new Paint(Paint.FILTER_BITMAP_FLAG);
        final boolean reduced;
        Bitmap sheet;
        int page=-1;
        long last,elapsed;
        Stage(Context c){
            super(c);
            reduced=Settings.Global.getFloat(c.getContentResolver(),Settings.Global.ANIMATOR_DURATION_SCALE,1f)==0f;
            try(DataInputStream in=new DataInputStream(new BufferedInputStream(c.getAssets().open("perayaan/frames.bin")))){
                frames=new int[in.readUnsignedShort()][7];in.readUnsignedShort();
                for(int[] frame:frames)for(int i=0;i<frame.length;i++)frame[i]=in.readUnsignedShort();
            }catch(IOException e){throw new IllegalStateException("Data gerak Bara",e);}
            setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
        }
        @Override protected void onWindowVisibilityChanged(int visibility){super.onWindowVisibilityChanged(visibility);last=0;}
        @Override protected void onDraw(Canvas c){
            long now=SystemClock.uptimeMillis();
            if(last!=0)elapsed+=now-last;
            last=now;
            int frame=reduced?frames.length-1:elapsed<2850?(int)(elapsed/25):
                114+Math.min(frames.length-115,Math.round((elapsed-2850)*.03f));
            int[] f=frames[frame];
            if(page!=f[0]){
                try(InputStream in=getContext().getAssets().open("perayaan/"+f[0]+".webp")){
                    sheet=BitmapFactory.decodeStream(in);
                    page=f[0];
                }catch(IOException e){throw new IllegalStateException("Gambar Bara",e);}
            }
            float scale=unit/1.5f;
            float x=(getWidth()-540*scale)/2,y=(getHeight()-960*scale)/2;
            src.set(f[1],f[2],f[1]+f[3],f[2]+f[4]);
            dst.set(x+f[5]*scale,y+f[6]*scale,x+(f[5]+f[3])*scale,y+(f[6]+f[4])*scale);
            c.drawBitmap(sheet,src,dst,paint);
            title.setAlpha(reduced?1f:Math.min(1f,Math.max(0f,(elapsed-2650)/400f)));
            if(!reduced && frame<frames.length-1)postInvalidateOnAnimation();
        }
    }
}
