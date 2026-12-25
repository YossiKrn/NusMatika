package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.*;

/** Nara V3 facial layers in their original rig coordinates. */
final class WelcomeNara {
    private WelcomeNara() {}
    static final int SKIN=0xFFFB9347, TEE=0xFF008A84;
    private static final int HAIR=0xFF45241E, INK=0xFF48251F;
    private static final Path BACK = path(
            "M169 18 C202 18 231 27.5 249.5 48.3 C262.9 63.4 269 83.4 268.6 105 C268.3 122.1 266.2 136.2 "
            + "272.8 152.9 C276.4 162 280.9 170.3 280.6 179.3 C280.2 194.9 270.5 207.1 255.9 212 C241.4 216.9 "
            + "226.4 211.7 216.2 201 C203 193 183.1 191.9 166.3 193.1 C150.1 194.2 135.9 197.1 125.6 203.3 "
            + "C115.9 214.4 100.6 218.6 86.3 213.3 C67 206.2 54.1 191.4 54.3 175.1 C54.5 161.4 60.9 149 64.5 "
            + "136.1 C67.9 124.1 65.3 110.1 66 98.6 C67.4 75.5 75.6 56.9 90.3 43.5 C109.1 26.3 138.5 18 169 "
            + "18Z ");
    private static final Path EAR = path(
            "M-5 -12 C-1.5 -18.1 7.4 -19.4 13 -15.1 C19.5 -10.2 19 -1.6 15.7 5.8 C12.7 12.7 7.1 17.4 1.8 "
            + "16.1 C-4.2 14.6 -7.6 7.1 -8.3 .3 C-8.7 -4.9 -7.5 -9.1 -5 -12Z ");
    private static final Path FACE = path(
            "M100.1 133.7 C99.2 113.3 106.4 94.7 120.6 81.6 C134.9 68.4 153.6 62 174 62 C205.5 62 228.9 "
            + "78.6 237.4 102.3 C242.3 116 242.8 135.3 240.3 150.6 C237.9 165.4 232.2 178.6 222.9 188.7 "
            + "C209.9 202.8 191.8 210.1 175.6 210.5 C158.2 210.9 139.5 203.3 125.5 191.9 C111.9 180.8 103.7 "
            + "165.4 101.1 149.7 C100.3 144.5 100.3 139.2 100.1 133.7Z ");
    private static final Path FRINGE = path(
            "M77.8 102.5 C76.7 74.1 94.8 48.9 122.2 36.7 C148.7 24.9 182.7 25.5 208.7 34.1 C233 42.1 250.2 "
            + "62.7 251.8 86.8 C252.8 103.6 249.4 117.8 245.5 127.1 C244.2 130.2 242 132.9 239.2 134.1 C239.6 "
            + "122.8 236.5 112.5 232.2 102.5 C227.4 91.1 217.4 84.3 206 80.3 C194 98.1 169.4 109.2 143.1 "
            + "112.6 C132.2 114 120.8 114.6 112.2 113.1 C111.9 123 109.2 131.3 104.2 137.1 C102.2 139.4 99.6 "
            + "141.3 96.7 142 C96.4 135.6 93.6 130.7 89.5 126.5 C82.7 119.5 78.1 111.1 77.8 102.5Z ");
    private static final Path BROW = path(
            "M-13 2 Q0 -2 13 2 ");
    private static final Path LEFT = path(
            "M 134 139 Q 134 124 150 122 L 160 122 Q 175 122 176 138 L 176 152 Q 176 168 161 168 L 150 168 "
            + "Q 134 168 134 152 Z ");
    private static final Path RIGHT = path(
            "M 182 131 Q 182 116 197 115 L 203 115 Q 219 115 219 132 L 219 148 Q 219 165 203 165 L 198 165 "
            + "Q 182 165 182 149 Z ");

    private static final Path SMILE=path("M156 173 Q178 181 199 166 C202 179 192 195 178 195 Q161 195 156 173Z");
    private static final Path TEETH=path("M158 174 Q177 180 196 169 Q193 177 183 180 Q169 184 158 174Z");
    private static final Path TONGUE=path("M171 192 Q180 183 192 184 Q187 195 177 194Z");
    static void sleeves(Canvas c,Paint p) {
        fill(p,TEE); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(12);
        c.drawLine(-15,-9,-22,-4,p); c.drawLine(15,-10,22,-4,p);
        fill(p,0xFF007D78); c.drawOval(-7,-16,9,-7,p);
        fill(p,SKIN); c.drawRoundRect(-4.8f,-26,7.2f,-9,5,5,p);
    }
    static void head(Canvas c,Paint p,float gaze,float blink,float expression) {
        c.save(); c.scale(.288f,.349f); c.translate(-166,-142);
        shape(c,p,BACK,HAIR);
        c.save(); c.translate(101,154.8f); c.scale(-1,1); shape(c,p,EAR,SKIN); c.restore();
        c.save(); c.translate(236.5f,154.8f); shape(c,p,EAR,SKIN); c.restore();
        shape(c,p,FACE,SKIN); shape(c,p,FRINGE,HAIR);
        eye(c,p,true,gaze,blink); eye(c,p,false,gaze,blink);
        c.save(); c.scale(1,.42f+.58f*expression,179,173);
        shape(c,p,SMILE,0xFFA52F25); shape(c,p,TONGUE,0xFFF67F62);
        shape(c,p,TEETH,0xFFFFF9ED); c.restore();
        c.restore();
    }
    private static void eye(Canvas c,Paint p,boolean left,float gaze,float blink) {
        float x=left?155:200.5f;
        c.save(); c.translate(x,119.5f);
        fill(p,INK); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7); c.drawPath(BROW,p); c.restore();
        c.save(); c.scale(1,1-.93f*blink,x,147.5f);
        c.save(); c.translate(0,127); c.scale(1,left?41f/46f:.82f); c.translate(0,left?-122:-115);
        shape(c,p,left?LEFT:RIGHT,0xFFFFFDFC); c.restore();
        float pupil=x-1+gaze*2.6f;
        fill(p,0xFF49271F); c.drawOval(pupil-8.8f,135.8f,pupil+8.8f,159.2f,p);
        c.restore();
        if(blink>.65f) {
            fill(p,INK);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(3.4f);
            p.setAlpha(Math.round(255*(blink-.65f)/.35f));
            c.drawArc(x-15,144,x+15,151,10,160,false,p);
        }
    }
}
