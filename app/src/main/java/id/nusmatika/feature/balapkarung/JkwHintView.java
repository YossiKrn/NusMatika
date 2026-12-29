package id.nusmatika.feature.balapkarung;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

/** Segitiga JKW di petunjuk: bagian yang dicari menghilang, lalu panah operasinya muncul. */
final class JkwHintView extends View {
    private static final float WIDTH = 204, UNIT = WIDTH / 360;
    private final BalapKarungSession.Quantity hidden;
    private final JkwTriangleArtwork triangle;
    private final RectF bounds = new RectF();
    private final long start = SystemClock.uptimeMillis();

    JkwHintView(Context context, BalapKarungSession.Quantity hidden) {
        super(context);
        this.hidden = hidden;
        triangle = new JkwTriangleArtwork(context, 24);
        setContentDescription(JkwTriangleArtwork.description(hidden));
    }
    /** Panah "Dikali" di bawah segitiga hanya perlu saat jarak dicari. */
    @Override protected void onMeasure(int widthSpec, int heightSpec) {
        float density = getResources().getDisplayMetrics().density;
        setMeasuredDimension(Math.round(WIDTH * density),
                Math.round((hidden == BalapKarungSession.Quantity.DISTANCE ? 446 : 354) * UNIT * density));
    }
    @Override protected void onDraw(Canvas canvas) {
        boolean moving = ValueAnimator.areAnimatorsEnabled();
        long time = moving ? SystemClock.uptimeMillis() - start : 1000000L;
        bounds.set(0, 0, getWidth(), getWidth() * 452f / 360);
        triangle.drawAnimated(canvas, bounds, null, hidden, JkwTutorialMotion.move(time - 340),
                JkwTutorialMotion.at(2 + hidden.ordinal(), time, !moving, ""));
        if (moving) postInvalidateOnAnimation();
    }
}
