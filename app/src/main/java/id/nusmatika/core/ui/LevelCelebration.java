package id.nusmatika.core.ui;

import android.content.Context;
import android.graphics.*;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.widget.*;
import java.io.*;

public final class LevelCelebration extends FrameLayout {
    private final Stage stage;
    private final Button back;
    private final TextView title;
    private float unit;

    public static void show(FrameLayout safe, Typeface font, Runnable returnToMap) {
        if(safe.getChildAt(0) instanceof LevelCelebration) return;
        safe.removeAllViews();
        safe.addView(new LevelCelebration(safe.getContext(),font,returnToMap),new FrameLayout.LayoutParams(-1,-1));
    }

    private LevelCelebration(Context context, Typeface font, Runnable returnToMap) {
        super(context);
        setBackgroundColor(Color.WHITE);
        title=new TextView(context);
        title.setText("Level selesai!");
        title.setTypeface(font,Typeface.BOLD);
        title.setTextColor(0xff353535);
        title.setGravity(Gravity.CENTER);
        stage=new Stage(context);
        addView(stage);
        addView(title);
        back=new Button(context);
        back.setText("Kembali ke jalur");
        back.setAllCaps(false);
        back.setPadding(0,0,0,0);
        back.setTextColor(0xff25351a);
        back.setTypeface(font,Typeface.BOLD);
        back.setStateListAnimator(null);
        back.setOnClickListener(v->returnToMap.run());
        addView(back);
    }
    private GradientDrawable rounded(int color) {
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(color);bg.setCornerRadius(16*unit);return bg;
    }
    @Override protected void onMeasure(int w,int h) {
        int width=MeasureSpec.getSize(w),height=MeasureSpec.getSize(h);
        unit=Math.min(width/360f,height/640f);
        title.setTextSize(TypedValue.COMPLEX_UNIT_PX,32*unit);
        back.setTextSize(TypedValue.COMPLEX_UNIT_PX,17*unit);
        LayerDrawable bg=new LayerDrawable(new android.graphics.drawable.Drawable[]{rounded(ThemeColor.current().edge),rounded(ThemeColor.current().face)});
        bg.setLayerInset(1,0,0,0,Math.round(5*unit));
        back.setBackground(bg);
        stage.measure(w,h);
        title.measure(w,exact(54*unit));
        back.measure(exact(328*unit),exact(59*unit));
        setMeasuredDimension(width,height);
    }
    private int exact(float px){return MeasureSpec.makeMeasureSpec(Math.round(px),MeasureSpec.EXACTLY);}
    @Override protected void onLayout(boolean changed,int l,int t,int r,int b){
        int w=r-l,h=b-t;
        stage.layout(0,0,w,h);
        int y=Math.round((h-640*unit)/2+366*unit);
        title.layout(0,y,w,y+title.getMeasuredHeight());
        int x=(w-back.getMeasuredWidth())/2, end=h-Math.round(24*unit);
        back.layout(x,end-back.getMeasuredHeight(),x+back.getMeasuredWidth(),end);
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
