package id.nusmatika.feature.petakumpet;

import id.nusmatika.core.ui.DakonArtwork;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;

/** Original 2D vector schoolyard and projected solids; no external game artwork. */
public final class PetakUmpetArtwork {
    private final DakonArtwork art;
    private final PetakUmpetCoverArtwork covers;
    private static final int WOOD=0xFFEFBF68, WOOD_TOP=0xFFFFD98D, WOOD_SIDE=0xFFC68B3F;
    private static final int CUBE=0xFF75CFF0, CUBE_TOP=0xFFACEDFF, CUBE_SIDE=0xFF359CC7;
    public PetakUmpetArtwork(Context context,Typeface font){art=new DakonArtwork(context,font);covers=new PetakUmpetCoverArtwork(art);}

    void scene(Canvas c, int stage, int found, int lifted){
        c.save();Path frame=new Path();frame.addRoundRect(0,0,360,310,20,20,Path.Direction.CW);c.clipPath(frame);
        art.round(c,0,0,360,310,20,0xFFEAF7FF);
        art.circle(c,303,36,19,0xFFFFDE84);
        art.round(c,20,28,50,12,6,0xFFFFFFFF);art.round(c,41,20,29,22,11,0xFFFFFFFF);
        art.round(c,0,145,360,165,0,0xFFDEECC6);
        path(c,0xFFCEE0AB,0,250,90,207,210,249,360,205,360,310,0,310);
        // A school and familiar playground objects provide visual search context.
        art.round(c,116,64,174,92,3,0xFFFFE7AA);
        path(c,0xFFE98576,100,68,203,21,306,68);
        art.round(c,184,100,32,56,3,0xFFBE8855);
        window(c,130,83);window(c,244,83);
        art.round(c,30,76,14,120,5,0xFFAD8156);
        art.circle(c,38,65,37,0xFF88BB6F);art.circle(c,68,78,29,0xFF9ACA77);
        art.circle(c,16,94,28,0xFF78AA62);
        art.round(c,124,169,106,10,4,0xFFB98C5C);
        art.round(c,134,181,9,24,2,0xFFA27448);art.round(c,211,181,9,24,2,0xFFA27448);
        art.round(c,129,148,98,14,4,0xFFD3A36A);
        for(int i=0;i<8;i++){
            art.round(c,251+i*14,199,8,38,3,0xFFF9F4DD);
        }
        art.round(c,247,209,113,6,2,0xFFE4D7AE);
        pot(c,24,244);pot(c,325,184);
        art.circle(c,109,239,11,0xFFFF9A81);art.stroke(0xFFF7DD89,2);
        c.drawLine(101,232,117,246,art.paint);c.drawLine(105,248,114,230,art.paint);
        for(int i=0;i<9;i++){
            float x=12+i*41,y=287+(i%3)*4;
            art.stroke(0xFF9BB872,2);c.drawLine(x,y,x-3,y-7,art.paint);c.drawLine(x,y,x+4,y-6,art.paint);
        }
        // Draw the solid first, cover it with foliage/objects, then draw found badges.
        for(int i=0;i<PetakUmpetCatalog.ITEM_COUNT;i++){
            PetakUmpetCatalog.Bounds b=PetakUmpetCatalog.sceneBounds(stage,i);
            if(i != lifted && (found & (1 << i)) == 0)solid(c,b.left,b.top+9,b.right-b.left-10,25,10,
                    PetakUmpetCatalog.piece(stage,i).kind,false);
            covers.draw(c,stage,i);
        }
        for(int i=0;i<PetakUmpetCatalog.ITEM_COUNT;i++){
            PetakUmpetCatalog.Bounds visible=PetakUmpetHiding.visible(stage,i);
            float x=visible.centerX(),y=visible.centerY();
            if((found & (1 << i)) != 0){
                art.circle(c,x,y,12,0xFF58CC02);
                art.stroke(0xFFFFFFFF,3);
                c.drawLine(x-6,y,x-1,y+5,art.paint);c.drawLine(x-1,y+5,x+7,y-5,art.paint);
            }
        }
        // Light foreground foliage partially overlaps the feet, never the whole object.
        for(float x:new float[]{19,119,245,338}){
            art.stroke(0xFF8DAE65,3);c.drawLine(x,304,x+5,292,art.paint);c.drawLine(x+5,304,x+11,296,art.paint);
        }
        art.stroke(0xFFD4E7ED,1.5f);c.drawRoundRect(1,1,359,309,20,20,art.paint);
        c.restore();
    }

    public void icon(Canvas c,float centerX,float baseline,float scale){
        c.save();c.translate(centerX,baseline);c.scale(scale,scale);
        solid(c,-40,-25,47,25,10,PetakUmpetCatalog.Kind.BALOK,false);
        solid(c,-40,-72,25,47,10,PetakUmpetCatalog.Kind.BALOK,false);
        solid(c,10,-25,25,25,10,PetakUmpetCatalog.Kind.KUBUS,false);
        art.stroke(0xFF777777,3);c.drawCircle(31,-48,13,art.paint);c.drawLine(40,-38,50,-28,art.paint);
        c.restore();
    }

    private void window(Canvas c,float x,float y){
        art.round(c,x,y,29,29,3,0xFFA0DDEC);art.stroke(0xFFFFFFFF,3);
        c.drawLine(x+14.5f,y,x+14.5f,y+29,art.paint);c.drawLine(x,y+14.5f,x+29,y+14.5f,art.paint);
    }
    private void pot(Canvas c,float x,float y){
        art.stroke(0xFF81A86C,4);c.drawLine(x,y-9,x,y-34,art.paint);
        art.circle(c,x-7,y-26,6,0xFF85B773);art.circle(c,x+7,y-34,7,0xFF9AC680);
        path(c,0xFFE7A07A,x-12,y-13,x+12,y-13,x+9,y+9,x-9,y+9);
        art.round(c,x-14,y-15,28,6,2,0xFFF2BA97);
    }
    private enum Layer { BACK, FRONT, BOTH }

    public void solid(Canvas c, float x, float y, float width, float height, float depth,
                      PetakUmpetCatalog.Kind kind, boolean ghost) {
        if (kind == PetakUmpetCatalog.Kind.TABUNG) x += depth * .24f;
        render(c, new RectF(x, y, x + width, y + height), depth, kind, ghost, Layer.BOTH);
    }

    void assemblyBack(Canvas c, RectF face, float depth, PetakUmpetCatalog.Kind kind) {
        render(c, face, depth, kind, false, Layer.BACK);
    }

    void assemblyFront(Canvas c, RectF face, float depth, PetakUmpetCatalog.Kind kind) {
        render(c, face, depth, kind, false, Layer.FRONT);
    }

    private void render(Canvas c, RectF face, float depth, PetakUmpetCatalog.Kind kind,
                        boolean ghost, Layer layer) {
        float rise = depth * .75f;
        float stroke = Math.min(1.3f, Math.max(.7f, Math.min(face.width(), face.height()) * .07f));
        if (kind == PetakUmpetCatalog.Kind.LIMAS || kind == PetakUmpetCatalog.Kind.PRISMA) {
            roof(c, face, depth, rise, stroke, kind == PetakUmpetCatalog.Kind.PRISMA, ghost, layer);
        } else if (kind == PetakUmpetCatalog.Kind.TABUNG) {
            cylinder(c, face, rise, stroke, ghost, layer);
        } else {
            if (layer != Layer.FRONT) {
                boxSide(c, face.left, face.top, face.right, face.top, depth, kind, ghost);
                boxSide(c, face.right, face.top, face.right, face.bottom, depth, kind, ghost);
            }
            if (layer != Layer.BACK) boxFront(c, face, kind, ghost, stroke);
        }
    }

    /** Sisi atas atau kanan yang terbuka, dari satu ujung rusuk ke ujung lainnya. */
    private void boxSide(Canvas c, float x, float y, float endX, float endY, float depth,
                 PetakUmpetCatalog.Kind kind, boolean ghost) {
        boolean wood = kind == PetakUmpetCatalog.Kind.BALOK;
        boolean top = y == endY;
        int light = ghost ? 0xFFF2F5F7 : wood ? WOOD_TOP : CUBE_TOP;
        int shade = ghost ? 0xFFD1DBDF : wood ? WOOD_SIDE : CUBE_SIDE;
        float rise = depth * .75f;
        Path side = new Path();
        side.moveTo(x, y);
        side.lineTo(x + depth, y - rise);
        side.lineTo(endX + depth, endY - rise);
        side.lineTo(endX, endY);
        side.close();
        art.fill(top ? light : shade);
        c.drawPath(side, art.paint);
        art.stroke(ghost ? 0xFF99ADB5 : wood ? 0xFFAB7836 : 0xFF258BB4, Math.min(1.3f, depth * .3f));
        c.drawPath(side, art.paint);
    }

    /** Muka persis sebesar bidang sentuh, tanpa bagian yang menjorok ke petak lain. */
    private void boxFront(Canvas c, RectF face, PetakUmpetCatalog.Kind kind, boolean ghost, float stroke) {
        boolean wood = kind == PetakUmpetCatalog.Kind.BALOK;
        art.fill(ghost ? 0xFFE6EBEE : wood ? WOOD : CUBE);
        c.drawRect(face, art.paint);
        art.stroke(ghost ? 0xFF99ADB5 : wood ? 0xFFAB7836 : 0xFF258BB4, stroke);
        c.drawRect(face, art.paint);
    }

    private static float cylinderRadius(float h, float rise) {
        return Math.min(h * .21f, Math.max(h * .145f, rise * .66f));
    }

    /** Dua segitiga sejajar pada prisma. Limas hanya punya satu puncak di atas tengah alas. */
    private void roof(Canvas c, RectF f, float d, float rise, float stroke,
                      boolean prism, boolean ghost, Layer layer) {
        int front = ghost ? 0xFFE6EBEE : prism ? 0xFFFF9782 : 0xFFC69AF6;
        int side = ghost ? 0xFFD1DBDF : prism ? 0xFFE76650 : 0xFF9560CE;
        int edge = ghost ? 0xFF99ADB5 : prism ? 0xFFB74938 : 0xFF7241A6;
        float peak = f.centerX() + (prism ? 0 : d * .5f);
        float apex = f.top - (prism ? 0 : rise * .5f);
        if (layer != Layer.FRONT) {
            Path surface = new Path();
            surface.moveTo(peak, apex);
            if (prism) surface.lineTo(peak + d, apex - rise);
            surface.lineTo(f.right + d, f.bottom - rise);
            surface.lineTo(f.right, f.bottom);
            surface.close();
            art.fill(side);
            c.drawPath(surface, art.paint);
            art.stroke(edge, stroke);
            c.drawPath(surface, art.paint);
        }
        if (layer != Layer.BACK) {
            Path triangle = new Path();
            triangle.moveTo(f.left, f.bottom);
            triangle.lineTo(peak, apex);
            triangle.lineTo(f.right, f.bottom);
            triangle.close();
            art.fill(front);
            c.drawPath(triangle, art.paint);
            art.stroke(edge, stroke);
            c.drawPath(triangle, art.paint);
        }
    }

    /** Tutup menjorok ke atas. Badan berhenti di lengkung depan tutup dan alasnya. */
    private void cylinder(Canvas c, RectF f, float rise, float stroke, boolean ghost, Layer layer) {
        int front = ghost ? 0xFFE6EBEE : 0xFF63CFB3;
        int top = ghost ? 0xFFF2F5F7 : 0xFFB3F3DD;
        int side = ghost ? 0xFFD1DBDF : 0xFF2FA383;
        int edge = ghost ? 0xFF99ADB5 : 0xFF188068;
        float ry = cylinderRadius(f.height(), rise);
        float rim = f.top - rise + ry, base = f.bottom - ry;
        if (layer != Layer.FRONT) {
            art.fill(top);
            c.drawOval(f.left, rim - ry, f.right, rim + ry, art.paint);
            art.stroke(edge, stroke);
            c.drawOval(f.left, rim - ry, f.right, rim + ry, art.paint);
        }
        if (layer == Layer.BACK) return;
        Path body = new Path();
        body.moveTo(f.left, rim);
        body.lineTo(f.left, base);
        body.arcTo(f.left, base - ry, f.right, f.bottom, 180, -180, false);
        body.lineTo(f.right, rim);
        body.arcTo(f.left, rim - ry, f.right, rim + ry, 0, 180, false);
        body.close();
        art.fill(front);
        c.drawPath(body, art.paint);
        float shade = f.right - f.width() * .19f;
        Path shadow = new Path();
        shadow.moveTo(shade, rim + ry * .79f);
        shadow.lineTo(shade, base + ry * .79f);
        shadow.arcTo(f.left, base - ry, f.right, f.bottom, 52, -52, false);
        shadow.lineTo(f.right, rim);
        shadow.arcTo(f.left, rim - ry, f.right, rim + ry, 0, 52, false);
        shadow.close();
        art.fill(side);
        c.drawPath(shadow, art.paint);
        art.stroke(edge, stroke);
        c.drawPath(body, art.paint);
    }
    private void path(Canvas c,int color,float... points){
        Path p=new Path();p.moveTo(points[0],points[1]);for(int i=2;i<points.length;i+=2)p.lineTo(points[i],points[i+1]);p.close();art.fill(color);c.drawPath(p,art.paint);
    }
}
