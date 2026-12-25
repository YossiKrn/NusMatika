package id.nusmatika.core.karakter;

import android.content.res.AssetManager;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.util.Log;
import android.util.LruCache;

import java.io.IOException;
import java.io.InputStream;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** The Dakon map's 50 fps loop, including Tari's contact shadow. */
public final class TariMapArtwork {
    private static final int FRAME_WIDTH = 240;
    private static final int FRAME_HEIGHT = 440;
    private static final int COLUMNS = 4;
    private static final int ROWS = 4;
    private static final int SHEET_FRAMES = COLUMNS * ROWS;
    private static final int FRAME_COUNT = 320;
    private static final int FRAME_MS = 20;

    private final AssetManager assets;
    private final Bitmap restingPose;
    private final LruCache<Integer, Bitmap> sheets = new LruCache<>(3);
    private final Set<Integer> pending = ConcurrentHashMap.newKeySet();
    private final ExecutorService decoder = Executors.newSingleThreadExecutor();
    private final Paint paint = new Paint(Paint.FILTER_BITMAP_FLAG);
    private final Rect source = new Rect();
    private volatile boolean closed;
    private Bitmap lastSheet;
    private int lastFrame;

    private TariMapArtwork(AssetManager assets, Bitmap first) {
        this.assets = assets;
        restingPose = Bitmap.createBitmap(first, 0, 0, FRAME_WIDTH, FRAME_HEIGHT);
        sheets.put(0, first);
        lastSheet = first;
    }

    public static TariMapArtwork load(AssetManager assets) {
        Bitmap first = decode(assets, 0);
        return first == null ? null : new TariMapArtwork(assets, first);
    }

    private static Bitmap decode(AssetManager assets, int sheet) {
        try (InputStream stream = assets.open("tari/dakon-map-" + sheet + ".webp")) {
            Bitmap atlas = BitmapFactory.decodeStream(stream);
            if (atlas != null && atlas.getWidth() == COLUMNS * FRAME_WIDTH
                    && atlas.getHeight() == ROWS * FRAME_HEIGHT) {
                return atlas;
            }
            Log.e("TariMapArtwork", "Invalid Dakon map sprite sheet");
        } catch (IOException error) {
            Log.e("TariMapArtwork", "Cannot load the Dakon map sprite sheet", error);
        }
        return null;
    }

    private void preload(int sheet) {
        if (closed || sheets.get(sheet) != null || !pending.add(sheet)) return;
        decoder.execute(() -> {
            try {
                Bitmap atlas = decode(assets, sheet);
                if (!closed && atlas != null) sheets.put(sheet, atlas);
            } finally {
                pending.remove(sheet);
            }
        });
    }

    public void draw(Canvas canvas, RectF bounds, long elapsed, boolean reducedMotion) {
        if (reducedMotion) {
            canvas.drawBitmap(restingPose, null, bounds, paint);
            return;
        }
        int frame = (int) (elapsed / FRAME_MS % FRAME_COUNT);
        int index = frame / SHEET_FRAMES;
        Bitmap atlas = sheets.get(index);
        if (atlas != null) {
            lastSheet = atlas;
            lastFrame = frame % SHEET_FRAMES;
            preload((index + 1) % (FRAME_COUNT / SHEET_FRAMES));
        } else {
            preload(index);
        }
        int x = lastFrame % COLUMNS * FRAME_WIDTH;
        int y = lastFrame / COLUMNS * FRAME_HEIGHT;
        source.set(x, y, x + FRAME_WIDTH, y + FRAME_HEIGHT);
        canvas.drawBitmap(lastSheet, source, bounds, paint);
    }

    public void close() {
        closed = true;
        decoder.shutdownNow();
        sheets.evictAll();
        lastSheet = null;
    }
}
