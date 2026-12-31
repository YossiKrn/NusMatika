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
    public void solid(Canvas c,float x,float y,float width,float height,float depth,PetakUmpetCatalog.Kind kind,boolean ghost){
        float rise=depth*.75f;
        float stroke=Math.min(1.3f,Math.max(.7f,Math.min(width,height)*.07f));
        if(kind==PetakUmpetCatalog.Kind.LIMAS || kind==PetakUmpetCatalog.Kind.PRISMA){
            roof(c,x,y,width,height,depth,rise,stroke,kind==PetakUmpetCatalog.Kind.PRISMA,ghost);
            return;
        }
        if(kind==PetakUmpetCatalog.Kind.TABUNG){
            cylinder(c,x,y,width,height,depth,rise,stroke,ghost);
            return;
        }
        int front=ghost?0xFFE6EBEE:kind==PetakUmpetCatalog.Kind.BALOK?WOOD:CUBE;
        int top=ghost?0xFFF2F5F7:kind==PetakUmpetCatalog.Kind.BALOK?WOOD_TOP:CUBE_TOP;
        int side=ghost?0xFFD1DBDF:kind==PetakUmpetCatalog.Kind.BALOK?WOOD_SIDE:CUBE_SIDE;
        int edge=ghost?0xFF99ADB5:kind==PetakUmpetCatalog.Kind.BALOK?0xFFAB7836:0xFF258BB4;
        path(c,side,x+width,y,x+width+depth,y-rise,x+width+depth,y+height-rise,x+width,y+height);
        path(c,top,x,y,x+depth,y-rise,x+width+depth,y-rise,x+width,y);
        art.round(c,x,y,width,height,0,front);
        art.stroke(edge,stroke);
        Path outline=new Path();outline.moveTo(x,y);outline.lineTo(x+depth,y-rise);outline.lineTo(x+width+depth,y-rise);
        outline.lineTo(x+width+depth,y+height-rise);outline.lineTo(x+width,y+height);outline.lineTo(x,y+height);outline.close();
        c.drawPath(outline,art.paint);c.drawLine(x,y,x+width,y,art.paint);
        c.drawLine(x+width,y,x+width+depth,y-rise,art.paint);c.drawLine(x+width,y,x+width,y+height,art.paint);
    }

    /** Lindungi hanya muka yang benar-benar terisi, termasuk lengkung alas dan lereng atap. */
    static void clipFront(Canvas canvas, RectF face, float depth, PetakUmpetCatalog.Kind kind) {
        if (kind == PetakUmpetCatalog.Kind.KUBUS || kind == PetakUmpetCatalog.Kind.BALOK) {
            canvas.clipOutRect(face);
            return;
        }
        Path front = new Path();
        float rise = depth * .75f;
        if (kind == PetakUmpetCatalog.Kind.TABUNG) {
            float ry = cylinderRadius(face.height(), rise);
            front.moveTo(face.left, face.top);
            front.lineTo(face.left, face.bottom - ry);
            front.arcTo(face.left, face.bottom - 2 * ry, face.right, face.bottom, 180, -180, false);
            front.lineTo(face.right, face.top);
        } else {
            boolean prism = kind == PetakUmpetCatalog.Kind.PRISMA;
            front.moveTo(face.left, face.bottom);
            front.lineTo(face.centerX() + (prism ? 0 : depth * .5f),
                    face.top - (prism ? 0 : rise * .5f));
            front.lineTo(face.right, face.bottom);
        }
        front.close();
        canvas.clipOutPath(front);
    }

    private static float cylinderRadius(float h, float rise) {
        return Math.min(h * .21f, Math.max(h * .145f, rise * .66f));
    }

    /** Dua segitiga sejajar pada prisma. Limas hanya punya satu puncak di atas tengah alas. */
    private void roof(Canvas c,float x,float y,float w,float h,float d,float rise,
                      float stroke,boolean prism,boolean ghost){
        int front=ghost?0xFFE6EBEE:prism?0xFFFF9782:0xFFC69AF6;
        int side=ghost?0xFFD1DBDF:prism?0xFFE76650:0xFF9560CE;
        int edge=ghost?0xFF99ADB5:prism?0xFFB74938:0xFF7241A6;
        float bottom=y+h, right=x+w;
        float peak=x+w*.5f+(prism?0:d*.5f), apex=y-(prism?0:rise*.5f);
        Path surface=new Path();
        surface.moveTo(peak,apex);
        if(prism)surface.lineTo(peak+d,apex-rise);
        surface.lineTo(right+d,bottom-rise);
        surface.lineTo(right,bottom);
        surface.close();
        art.fill(side);
        c.drawPath(surface,art.paint);
        path(c,front,x,bottom,peak,apex,right,bottom);
        art.stroke(edge,stroke);
        c.drawPath(surface,art.paint);
        c.drawLine(x,bottom,peak,apex,art.paint);
        c.drawLine(x,bottom,right,bottom,art.paint);
    }

    /** Kedua tutup tabung memiliki diameter yang sama. Lengkung alas tetap terlihat saat ditumpuk. */
    private void cylinder(Canvas c,float x,float y,float w,float h,float d,float rise,
                          float stroke,boolean ghost){
        int front=ghost?0xFFE6EBEE:0xFF63CFB3;
        int top=ghost?0xFFF2F5F7:0xFFB3F3DD;
        int side=ghost?0xFFD1DBDF:0xFF2FA383;
        int edge=ghost?0xFF99ADB5:0xFF188068;
        float left=x+d*.24f, right=left+w;
        float ry=cylinderRadius(h,rise);
        float rim=y-rise+ry, base=y+h-ry;
        Path body=new Path();
        body.moveTo(left,rim);
        body.lineTo(left,base);
        body.arcTo(left,base-ry,right,base+ry,180,-180,false);
        body.lineTo(right,rim);
        body.close();
        art.fill(front);
        c.drawPath(body,art.paint);
        float shade=right-w*.19f;
        Path shadow=new Path();
        shadow.moveTo(shade,rim);
        shadow.lineTo(shade,base+ry*.75f);
        shadow.arcTo(left,base-ry,right,base+ry,52,-52,false);
        shadow.lineTo(right,rim);
        shadow.close();
        art.fill(side);
        c.drawPath(shadow,art.paint);
        art.stroke(edge,stroke);
        c.drawPath(body,art.paint);
        art.fill(top);
        c.drawOval(left,rim-ry,right,rim+ry,art.paint);
        art.stroke(edge,stroke);
        c.drawOval(left,rim-ry,right,rim+ry,art.paint);
    }
    private void path(Canvas c,int color,float... points){
        Path p=new Path();p.moveTo(points[0],points[1]);for(int i=2;i<points.length;i+=2)p.lineTo(points[i],points[i+1]);p.close();art.fill(color);c.drawPath(p,art.paint);
    }
}
