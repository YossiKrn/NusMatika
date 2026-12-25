package id.nusmatika.feature.dakon;

import id.nusmatika.core.ui.DakonArtwork;

import android.graphics.Canvas;
import android.graphics.Path;

/** Rounded, layered glyphs using the Dakon board's flat colors. */
public final class DakonToolIcons {
    static final int HELP = -1;
    private final Path curve = new Path();

    public void draw(Canvas canvas, DakonArtwork art, int tool, float x, float y) {
        int saved = canvas.save();
        canvas.translate(x, y);
        switch (tool) {
            case DakonSession.REMOVE: drawEraser(canvas, art); break;
            case DakonLearningSession.UNDO: drawUndo(canvas, art); break;
            case DakonLearningSession.CLEAR: drawBin(canvas, art); break;
            case HELP: drawHelp(canvas, art); break;
            default: break;
        }
        canvas.restoreToCount(saved);
    }

    private void drawEraser(Canvas canvas, DakonArtwork art) {
        canvas.rotate(-36);
        art.round(canvas,-11,-6,22,14,4.5f,0xFFD84F69);
        art.round(canvas,-11,-7.5f,22,13,4.5f,0xFFFF8092);
        int clip = canvas.save();
        canvas.clipRect(-11,-9,-3,8);
        art.round(canvas,-11,-7.5f,22,13,4.5f,0xFFFFCDD4);
        canvas.restoreToCount(clip);
        art.round(canvas,0,-5.9f,7,2.1f,1.05f,0xFFFFA6B2);
    }

    private void drawUndo(Canvas canvas, DakonArtwork art) {
        curve.reset();
        curve.moveTo(-8,-3);curve.lineTo(1,-3);
        curve.cubicTo(12,-3,12,8,3,8);curve.lineTo(-1,8);
        art.stroke(0xFF117CA8,4.4f);
        canvas.translate(0,1.4f);
        canvas.drawPath(curve,art.paint);
        canvas.drawLine(-9,-3,-4,-8,art.paint);canvas.drawLine(-9,-3,-4,2,art.paint);
        canvas.translate(0,-1.4f);
        art.stroke(0xFF1CB0EA,4.4f);
        canvas.drawPath(curve,art.paint);
        canvas.drawLine(-9,-3,-4,-8,art.paint);canvas.drawLine(-9,-3,-4,2,art.paint);
    }

    private void drawBin(Canvas canvas, DakonArtwork art) {
        art.round(canvas,-7.5f,-5,15,16,3.5f,0xFFCE862C);
        art.round(canvas,-7.5f,-6,15,15,3.5f,0xFFF5AC50);
        art.round(canvas,-9.5f,-8,19,4,2,0xFFD38B32);
        art.round(canvas,-4.3f,-11,8.6f,5,2,0xFFFFC775);
        art.round(canvas,-9.5f,-9.2f,19,4,2,0xFFFFC775);
        art.stroke(0xFFFFD79A,1.8f);
        canvas.drawLine(-2.4f,-2,-2.4f,5,art.paint);canvas.drawLine(2.4f,-2,2.4f,5,art.paint);
    }

    private void drawHelp(Canvas canvas, DakonArtwork art) {
        art.fill(0xFF794ACA);canvas.drawCircle(0,1.5f,13,art.paint);
        art.fill(0xFFA477EC);canvas.drawCircle(0,-.5f,13,art.paint);
        curve.reset();curve.moveTo(-3.4f,-4.3f);
        curve.cubicTo(-3.4f,-8.4f,4.7f,-8.4f,4.6f,-4);
        curve.cubicTo(4.5f,-1.25f,.3f,-1.2f,.3f,1.65f);
        art.stroke(0xFFFFFFFF,2.7f);canvas.drawPath(curve,art.paint);
        art.fill(0xFFFFFFFF);canvas.drawCircle(.3f,6,1.45f,art.paint);
    }
}
