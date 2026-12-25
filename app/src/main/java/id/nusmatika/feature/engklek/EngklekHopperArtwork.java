package id.nusmatika.feature.engklek;

import android.graphics.Canvas;
import android.graphics.Paint;

/** Tokoh anak bertumpu satu kaki, dengan kaki lain terangkat seperti bermain engklek. */
final class EngklekHopperArtwork {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

    void draw(Canvas canvas, float x, float footY, float scale, boolean inAir) {
        canvas.save();
        canvas.translate(x, footY);
        canvas.scale(scale, scale);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x22CF6C25);
        canvas.drawOval(-10, -2, 10, 3, paint);
        // One supporting leg and one bent leg stay visibly separate.
        line(canvas, -2,-17,-3,-3,0xFF284B79,4);
        line(canvas, 4,-17,10,-12,0xFF284B79,4);
        line(canvas, 10,-12,5,-9,0xFF284B79,4);
        line(canvas, -5,-2,0,-2,0xFFF28B37,4);
        line(canvas, 3,-8,8,-8,0xFFF28B37,4);
        line(canvas, -6,-30,-13,inAir?-36:-25,0xFFD79B70,3);
        line(canvas, 6,-30,13,inAir?-35:-24,0xFFD79B70,3);
        paint.setColor(0xFF65B53E);
        canvas.drawRoundRect(-7,-33,7,-16,3,3,paint);
        paint.setColor(0xFFF2C097);
        canvas.drawCircle(0,-42,8,paint);
        paint.setColor(0xFF49362E);
        canvas.drawArc(-8,-51,8,-35,180,180,true,paint);
        canvas.drawRect(-8,-43,-5,-38,paint);
        paint.setColor(0xFF26364A);
        canvas.drawCircle(-3,-41,1,paint);
        canvas.drawCircle(3,-41,1,paint);
        line(canvas,-2,-37,2,-37,0xFFB46D52,1);
        canvas.restore();
    }
    private void line(Canvas canvas,float x1,float y1,float x2,float y2,int color,float width) {
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setColor(color);
        canvas.drawLine(x1,y1,x2,y2,paint);
        paint.setStyle(Paint.Style.FILL);
    }
}
