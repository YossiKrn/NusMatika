package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import java.io.DataInputStream;
import java.io.BufferedInputStream;
import android.content.Context;
import java.io.IOException;

/** Plays an authored Bara vector clip with interpolated poses. */
public final class BaraClip {
    private static final int STEP = 50;
    public final int duration;
    private final Layer[] layers;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path path = new Path();

    public static BaraClip load(Context context, String asset) {
        try (DataInputStream input = new DataInputStream(new BufferedInputStream(context.getAssets().open(asset)))) {
            return new BaraClip(input);
        } catch (IOException error) {
            throw new IllegalStateException(asset, error);
        }
    }

    public BaraClip(DataInputStream in) throws IOException {
        int frames = in.readUnsignedByte();
        duration = (frames-1)*STEP;
        layers = new Layer[in.readUnsignedByte()];
        for(int i=0;i<layers.length;i++) layers[i]=new Layer(in,frames);
    }
    private static final class Layer {
        final int color;
        final int[] alpha;
        final float[][] poses;
        Layer(DataInputStream in, int frames) throws IOException {
            color = Color.rgb(in.readUnsignedByte(),in.readUnsignedByte(),in.readUnsignedByte());
            poses = new float[frames][2 + 6 * in.readUnsignedByte()];
            alpha = new int[frames];
            for (int i=0; i<frames; i++) {
                alpha[i]=in.readUnsignedByte();
                for (int j=0; j<poses[i].length; j++) poses[i][j]=in.readShort()*.01f;
            }
        }
    }
    private static float mix(float a,float b,float t) { return a+(b-a)*t; }
    /** A single, drawable silhouette. The tutor assets share layer order and topology. */
    public static final class Pose {
        final float[][] points;
        Pose(Layer[] layers) {
            points=new float[layers.length][];
            for(int i=0;i<points.length;i++)points[i]=new float[layers[i].poses[0].length];
        }
        void copyFrom(Pose other) {
            for(int i=0;i<points.length;i++)
                System.arraycopy(other.points[i],0,points[i],0,points[i].length);
        }
    }
    public Pose newPose(){return new Pose(layers);}
    public void samplePose(int time,Pose out,Pose from,float amount){
        int i=time/STEP;
        float t=time%STEP/(float)STEP;
        for(int j=0;j<layers.length;j++){
            float[] dst=out.points[j],a=layers[j].poses[i],b=layers[j].poses[i+1];
            for(int k=0;k<dst.length;k++){
                float target=mix(a[k],b[k],t);
                dst[k]=amount>=1?target:mix(from.points[j][k],target,amount);
            }
        }
    }
    public void drawPose(Canvas c,Pose pose){
        for(int j=0;j<layers.length;j++){
            float[] p=pose.points[j];
            path.rewind();path.moveTo(p[0],p[1]);
            for(int k=2;k<p.length;k+=6)path.cubicTo(p[k],p[k+1],p[k+2],p[k+3],p[k+4],p[k+5]);
            path.close();paint.setColor(layers[j].color);paint.setAlpha(layers[j].alpha[0]);
            c.drawPath(path,paint);
        }
    }
    public void draw(Canvas c,int time,float reveal) {
        int i=time/STEP, next=i+1;
        float f=(time%STEP)/(float)STEP;
        for (Layer layer:layers) {
            int alpha=Math.round(reveal*mix(layer.alpha[i],layer.alpha[next],f));
            if (alpha==0) continue;
            float[] a=layer.poses[i], b=layer.poses[next];
            path.rewind();
            path.moveTo(mix(a[0],b[0],f),mix(a[1],b[1],f));
            for(int j=2;j<a.length;j+=6) path.cubicTo(mix(a[j],b[j],f),mix(a[j+1],b[j+1],f),
                mix(a[j+2],b[j+2],f),mix(a[j+3],b[j+3],f),mix(a[j+4],b[j+4],f),mix(a[j+5],b[j+5],f));
            path.close();
            paint.setColor(layer.color); paint.setAlpha(alpha); c.drawPath(path,paint);
        }
    }
}
