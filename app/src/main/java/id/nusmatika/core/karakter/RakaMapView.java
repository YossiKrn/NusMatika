package id.nusmatika.core.karakter;

import android.content.Context;
import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Rect;
import android.os.SystemClock;
import android.util.Log;
import android.view.View;

import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;

/** Plays Raka's authored 2D rig on the Petak Umpet path. */
public final class RakaMapView extends View {
    public static final float WIDTH = 126f;
    public static final float HEIGHT = 178f;
    // The new frame adds 29 artwork pixels on the right of the previous frame.
    public static final float RIGHT_GAP = 64f - 29f * HEIGHT / 1232f;
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Matrix transform = new Matrix();
    private final float[] values = {1, 0, 0, 0, 1, 0, 0, 0, 1};
    private Clip clip;
    private boolean running;
    private long startTime, pausedAt;

    public RakaMapView(Context context) {
        super(context);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    public void resume(boolean reducedMotion) {
        if (clip == null) {
            try {
                clip = new Clip(getContext().getAssets());
            } catch (IOException error) {
                Log.e("RakaMap", "Unable to load Petak Umpet animation", error);
                return;
            }
        }
        if (reducedMotion) pausedAt = 0;
        startTime = SystemClock.uptimeMillis() - pausedAt;
        running = !reducedMotion;
        invalidate();
    }

    public void pause() {
        if (running && clip != null) pausedAt = (SystemClock.uptimeMillis() - startTime) % clip.duration;
        running = false;
    }

    public void releaseArtwork() {
        pause();
        clip = null;
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        if (clip == null) return;
        long time = running ? SystemClock.uptimeMillis() - startTime : pausedAt;
        int frame = (int) ((time % clip.duration) * clip.frameCount / clip.duration);
        int saved = canvas.save();
        float scale = Math.min(getWidth() / (float) clip.width, getHeight() / (float) clip.height);
        canvas.translate(getWidth() - clip.width * scale, (getHeight() - clip.height * scale) / 2f);
        canvas.scale(scale, scale);
        for (int i = clip.firstOp[frame]; i < clip.firstOp[frame + 1]; i++) {
            int tile = clip.tiles[i] & 255;
            System.arraycopy(clip.matrices, i * 6, values, 0, 6);
            transform.setValues(values);
            int savePart = canvas.save();
            canvas.concat(transform);
            paint.setAlpha(clip.opacity[i] & 255);
            canvas.drawBitmap(clip.atlas, clip.source[tile], clip.local[tile], paint);
            canvas.restoreToCount(savePart);
        }
        canvas.restoreToCount(saved);
        if (running && isShown()) postInvalidateOnAnimation();
    }

    private static final class Clip {
        final Bitmap atlas;
        final int width, height, frameCount, duration;
        final Rect[] source, local;
        final int[] firstOp;
        final byte[] tiles, opacity;
        final float[] matrices;

        Clip(AssetManager assets) throws IOException {
            try (InputStream image = assets.open("raka/petak-atlas.webp")) {
                atlas = BitmapFactory.decodeStream(image);
            }
            if (atlas == null) throw new IOException("Empty Raka atlas");
            atlas.setDensity(Bitmap.DENSITY_NONE);
            atlas.setHasMipMap(true);
            try (DataInputStream data = new DataInputStream(new BufferedInputStream(
                    assets.open("raka/petak-gerak.bin")))) {
                if (data.readInt() != 0x524B3239) throw new IOException("Unknown Raka timeline");
                width = data.readUnsignedShort();
                height = data.readUnsignedShort();
                int tileCount = data.readUnsignedShort();
                frameCount = data.readUnsignedShort();
                duration = data.readUnsignedShort();
                int count = data.readInt();
                if (width == 0 || height == 0 || tileCount == 0 || tileCount > 256 || frameCount == 0
                        || duration == 0 || count < frameCount || count > 100000) {
                    throw new IOException("Invalid Raka timeline size");
                }
                source = new Rect[tileCount];
                local = new Rect[tileCount];
                for (int i = 0; i < tileCount; i++) {
                    int x = data.readUnsignedShort(), y = data.readUnsignedShort();
                    int w = data.readUnsignedShort(), h = data.readUnsignedShort();
                    if (w == 0 || h == 0 || x + w > atlas.getWidth() || y + h > atlas.getHeight()) {
                        throw new IOException("Raka sprite outside atlas");
                    }
                    source[i] = new Rect(x, y, x + w, y + h);
                    local[i] = new Rect(0, 0, w, h);
                }
                firstOp = new int[frameCount + 1];
                tiles = new byte[count];
                opacity = new byte[count];
                matrices = new float[count * 6];
                for (int frame = 0; frame < frameCount; frame++) {
                    int end = firstOp[frame] + data.readUnsignedShort();
                    if (end > count) throw new IOException("Raka frame overrun");
                    firstOp[frame + 1] = end;
                    for (int i = firstOp[frame]; i < end; i++) {
                        int tile = data.readUnsignedByte();
                        if (tile >= tileCount) throw new IOException("Unknown Raka sprite");
                        tiles[i] = (byte) tile;
                        opacity[i] = data.readByte();
                        for (int j = 0; j < 6; j++) matrices[i * 6 + j] = data.readFloat();
                    }
                }
                if (firstOp[frameCount] != count || data.read() != -1) throw new IOException("Invalid Raka frame count");
            }
        }
    }
}
