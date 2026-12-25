package id.nusmatika.core.karakter;

import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import static id.nusmatika.core.karakter.WelcomeCharacterArtwork.path;

/** The seated and pointing cuts use the approved models on the original opening-page joints. */
final class WelcomeBimaTara {
    private WelcomeBimaTara() {}
    private static final int B_SKIN=0xfffdb46a, HAIR=0xff203c4d, BLUE=0xff08b1e5,
            BLUE_FOLD=0xff008bbc, PANTS=0xff0875a7, FAR_PANTS=0xff066c9b, CORAL=0xffff7354,
            SOLE=0xff075b7f, T_SKIN=0xfff4b994, TUNIC=0xffffa0dc, PINK=0xfff6a2d7,
            PINK_FOLD=0xffe78cc6, VIOLET=0xff8460d7, PLUM=0xff6f4dbc;

    // Bima's approved flat head from the side-lying rig, before that rig's head rotation.
    private static final Path B_FACE=path("M213 418 C203 382 195 327 215 275 C241 207 309 176 392 176 "
            +"C460 173 508 219 533 282 Q548 326 543 394 C552 393 559 398 565 405 "
            +"C576 419 573 441 562 456 Q549 474 531 469 C518 514 491 543 455 557 "
            +"C413 576 359 571 325 558 Q261 542 237 490 Q219 499 204 485 C190 473 185 456 189 440 Q194 418 213 418 Z");
    private static final Path B_HAIR=path("M195 387 C174 357 164 326 167 289 C170 225 208 174 264 150 "
            +"C313 124 388 123 438 144 C510 169 550 222 552 288 L552 303 Q552 312 546 308 "
            +"L484 287 L439 218 L370 265 L319 251 L269 318 Q261 327 251 339 L203 388 Q199 394 195 387 Z");
    private static final Path B_BROWS=path("M252 323 Q273 302 310 303 Q331 302 334 313 Q337 327 322 325 "
            +"Q296 321 268 342 Q259 350 252 342 Q247 336 252 323 Z "
            +"M394 300 Q421 282 452 291 Q471 295 477 306 Q480 314 472 318 Q466 320 457 315 Q430 305 405 318 Q394 323 389 314 Q386 306 394 300 Z");
    private static final Path B_MOUTH=path("M-27 -5 Q-24 -10 0 -11 Q25 -15 28 -8 C28 4 17 20 -3 20 Q-22 16 -27 -5 Z");
    private static final Path B_HOODIE=path("M-11 -18 Q-18 -20 -24 -12 Q-28 -7 -26 0 "
            +"L-22 24 Q-22 32 -15 34 Q2 37 18 32 Q25 31 25 23 L23 -5 Q23 -15 12 -18 Z");
    private static final Path B_POCKET=path("M-12 11 Q-10 9 -8 10 Q0 13 9 9 Q12 8 13 11 L16 20 "
            +"Q16 23 12 24 Q0 28 -13 26 Q-16 26 -16 23 Z");
    private static final Path B_HOOD=path("M-18 -16 Q-18 -23 -9 -24 Q3 -26 15 -21 "
            +"Q22 -18 20 -12 Q12 -11 3 -3 Q-4 -10 -14 -11 Q-18 -12 -18 -16 Z");
    private static final Path B_HOOD_IN=path("M-12 -17 Q0 -23 14 -16 Q8 -12 3 -8 Q-3 -14 -12 -17 Z");
    private static final Path SHOE=path("M-8 -3 Q-4 -8 1 -6 Q5 -5 8 -2 Q11 0 16 1 "
            +"Q23 4 21 9 Q20 12 14 12 L-7 11 Q-13 11 -12 6 Q-12 1 -8 -3 Z");
    private static final Path SHOE_SOLE=path("M-12 6 Q-9 9 -5 9 L14 10 Q19 10 21 7 Q22 12 15 13 L-7 12 Q-13 12 -12 6 Z");

    // Tara's front head, face aperture, inner cap and long front panel come from
    // tari-rig-putar. The scarf is attached to the same head as the eyes and mouth.
    private static final Path T_SHELL=path("M-30 5 C-31 -6 -28 -23 -21 -33 C-16 -41 -8 -45 1 -45 "
            +"C18 -45 30 -31 33 -15 Q35 -5 33 7 C31 16 27 31 19 45 Q17 49 12 48 L6 47 "
            +"Q3 46 6 42 C9 36 12 29 14 22 C2 29 -13 25 -22 18 Q-29 14 -30 5 Z");
    private static final Path T_PANEL=path("M22 -34 C33 -23 35 -7 33 7 C31 16 27 31 19 45 Q17 49 12 48 L6 47 "
            +"Q3 46 6 42 Q18 40 23 23 C31 7 29 -15 22 -34 Z");
    private static final Path T_OPEN=path("M-14 -18 C-10 -24 -5 -29 0 -29 C5 -29 10 -24 14 -18 "
            +"C18 -12 21 -6 21 0 C20 12 11 21 0 21 C-11 21 -19 13 -20 2 C-20 -6 -18 -12 -14 -18 Z");
    private static final Path T_CAP=path("M-14 -18 C-10 -24 -5 -29 0 -29 C5 -29 10 -24 14 -18 Q0 -24 -14 -18 Z");
    private static final Path T_RIM=path("M-22 18 Q-11 26 1 26 Q8 26 14 22 L16 16 Q6 24 -4 22 Q-16 21 -23 11 Q-24 15 -22 18 Z");
    private static final Path T_DRAPE=path("M-17 -18 Q-11 -29 1 -27 L12 -25 Q17 -24 19 -16 "
            +"C15 -10 11 -1 4 3.6 Q.4 6 -3.6 3.8 C-12 -.8 -15.5 -7 -21 -10 Q-21 -15 -17 -18 Z");
    private static final Path T_FOLD=path("M-18 -13 C-11 -7 2 -7 15 -14 L14 -10 Q2 -3 -8 -6 Q-14 -8 -18 -13 Z");
    private static final Path T_TUNIC=path("M-14 -18 Q-23 -15 -23 -4 L-19 15 L-25 37 Q-18 43 -3 43 L21 40 Q28 39 25 31 L18 11 L20 -5 Q19 -17 8 -20 Z");
    private static final Path T_HEM=path("M-25 37 Q-4 42 25 35 L25 39 Q2 46 -25 41 Z");
    private static final Path T_FAR_LEG=path("M-18 31 L-2 34 L-9 51 L-3 65 Q0 72 -7 74 Q-14 76 -17 70 L-24 54 Q-27 46 -18 31 Z");
    private static final Path T_NEAR_LEG=path("M3 32 Q10 29 18 33 Q20 43 28 50 L35 63 Q39 71 31 74 Q23 75 20 67 L13 55 Q6 48 3 32 Z");
    private static final Path T_SHOE=path("M-6.3 -2.9 Q-3.4 -5.1 1.8 -4.6 C5 -4.5 6.4 -2.8 7.4 -.7 C8.5 1.8 10.5 3.75 10.1 6.5 Q9.6 9.4 5 9.6 L-4.7 9.6 Q-9.8 9.35 -9.9 6.35 Q-9.85 3.6 -7.7 -.45 Z");
    private static final Path T_SOLE=path("M-9.9 6.1 Q-8.7 7.7 -4.7 7.8 L5 7.8 Q8.8 7.8 10.1 6.2 Q9.8 9.4 5 9.6 L-4.7 9.6 Q-9.8 9.35 -9.9 6.1 Z");
    private static final Path T_BROWS=path("M-12.8 -12.3 Q-8.7 -15.7 -4.6 -12.3 M4.6 -12.3 Q8.7 -15.7 12.8 -12.3");
    private static final Path T_SMILE=path("M-6.8 8.5 Q0 13.4 6.8 8.5 C6.7 14.4 4 17.3 0 17.3 C-4 17.3 -6.7 14.4 -6.8 8.5 Z");
    private static final Path T_TEETH=path("M-6.8 8.5 Q0 13.4 6.8 8.5 Q6.4 10.8 5.5 11.7 Q0 14.5 -5.5 11.7 Z");

    static void draw(Canvas c,Paint p,int id,float breath,float gesture,float follow,float gaze,float blink,float expression) {
        boolean tara=id==3;
        if(tara){
            c.save(); c.rotate(follow*1.2f,0,30);
            shape(c,p,T_FAR_LEG,PLUM); taraShoe(c,p,-10,70,-16,true);
            shape(c,p,T_NEAR_LEG,VIOLET); taraShoe(c,p,29,69,-20,false); c.restore();
        }else{
            seatedLeg(c,p,-10,51+follow*4,18,20,-82,15,true);
            seatedLeg(c,p,10,-30-follow*3,22,18,76,16,false);
            round(c,p,-23,15,24,38,12,PANTS);
        }
        c.save(); c.translate(0,breath); c.rotate(follow*3.5f,0,4);
        arm(c,p,tara,-1,(tara?28:105)+gesture*9,tara?-20:70,.9f);
        if(tara){
            shape(c,p,T_TUNIC,TUNIC); shape(c,p,T_HEM,0xfff291d0);
        }else{
            shape(c,p,B_HOODIE,BLUE); shape(c,p,B_POCKET,BLUE_FOLD);
            shape(c,p,B_HOOD,BLUE_FOLD); shape(c,p,B_HOOD_IN,0xff006e9c);
            line(c,p,-4,-9,-5,1,2,0xfffff8e9); line(c,p,8,-10,8,0,2,0xfffff8e9);
        }
        arm(c,p,tara,1,(tara?-100:-118)-gesture*(tara?5:10),(tara?8:-35)+follow*5,1f);
        if(tara){
            shape(c,p,T_DRAPE,0xffffb6e6); shape(c,p,T_FOLD,0xfff59ed7);
        }
        c.save(); c.translate(tara?-1:2,-39); c.rotate(-3+follow*5.5f,0,5);
        if(tara) taraHead(c,p,gaze,blink,expression); else bimaHead(c,p,gaze,blink,expression);
        c.restore(); c.restore();
    }

    private static void seatedLeg(Canvas c,Paint p,float x,float angle,float thigh,float shin,float knee,float width,boolean far){
        int color=far?FAR_PANTS:PANTS;
        c.save(); c.translate(x,25); c.rotate(angle);
        round(c,p,-width/2,-5,width/2,thigh+5,width/2,color);
        c.translate(0,thigh); c.rotate(knee);
        round(c,p,-width/2,-width/2,width/2,shin+width/2,width/2,color);
        c.translate(0,shin); c.rotate(-angle*.35f-knee*.45f);
        if(far)c.scale(.92f,.92f);
        shape(c,p,SHOE,CORAL); shape(c,p,SHOE_SOLE,SOLE); c.restore();
    }
    private static void taraShoe(Canvas c,Paint p,float x,float y,float angle,boolean far){
        c.save(); c.translate(x,y+4); c.rotate(angle);
        c.scale(far?-.96f:1.04f,far?.9f:.96f);
        shape(c,p,T_SHOE,far?0xffac368f:0xffc43ea1);
        shape(c,p,T_SOLE,far?0xff912878:0xffa53087); c.restore();
    }
    private static void arm(Canvas c,Paint p,boolean tara,int side,float shoulder,float elbow,float size){
        int skin=tara?T_SKIN:B_SKIN, cloth=tara?TUNIC:BLUE;
        c.save(); c.translate(side*(tara?18:23),-9); c.rotate(shoulder); c.scale(size,size);
        round(c,p,-7,-5,7,24,7,tara?cloth:skin);
        round(c,p,-8,-5,8,tara?24:14,6,cloth);
        c.translate(0,20); c.rotate(elbow);
        round(c,p,-6.4f,-6.7f,6.4f,22,6.2f,tara?cloth:skin);
        if(tara)round(c,p,-6.6f,12.5f,6.6f,20,2,0xffffb6e6);
        round(c,p,-6.2f,tara?18:13,6.5f,tara?30:27,6,skin);
        p.setColor(skin);c.drawCircle(side*5.4f,tara?23.7f:19,3.7f,p);
        c.restore();
    }
    private static void bimaHead(Canvas c,Paint p,float gaze,float blink,float expression){
        c.save(); c.scale(.147f,.147f); c.translate(-375,-400);
        shape(c,p,B_FACE,B_SKIN); shape(c,p,B_HAIR,HAIR); shape(c,p,B_BROWS,HAIR);
        eye(c,p,312.5f,404.5f,45.2f,48.3f,18.8f,24.6f,6.7f+gaze*4,blink,false);
        eye(c,p,436.5f,390.6f,44.1f,47.8f,18.8f,24.6f,-1.5f+gaze*4,blink,false);
        c.translate(391,495); c.scale(1,.40f+.60f*expression);shape(c,p,B_MOUTH,0xffa94c38);
        c.clipPath(B_MOUTH);p.setColor(0xffef7150);c.drawOval(-21,10,23,33,p);c.restore();
    }
    private static void taraHead(Canvas c,Paint p,float gaze,float blink,float expression){
        shape(c,p,T_SHELL,PINK); shape(c,p,T_PANEL,PINK_FOLD); shape(c,p,T_OPEN,T_SKIN);
        shape(c,p,T_CAP,0xffd875b5); shape(c,p,T_RIM,0xffffb5e4);
        eye(c,p,-8.7f,-3.1f,5.8f,5.9f,2.5f,2.9f,1.2f+gaze*.35f,blink,true);
        eye(c,p,8.7f,-3.1f,5.8f,5.9f,2.5f,2.9f,1.2f+gaze*.35f,blink,true);
        stroke(c,p,T_BROWS,2.6f,0xff66312b);
        c.save();c.scale(1,.65f+.35f*expression,0,9);shape(c,p,T_SMILE,0xff945049);
        shape(c,p,T_TEETH,0xfffff8ef);c.restore();
    }
    private static void eye(Canvas c,Paint p,float x,float y,float rx,float ry,float px,float py,float gaze,float blink,boolean tara){
        c.save();c.translate(x,y);c.scale(1,1-.93f*blink);
        int alpha=Math.round(255*Math.min(1,(1-blink)/.26f));
        p.setStyle(Paint.Style.FILL);p.setColor(tara?0xfffffcef:0xfffff7e7);p.setAlpha(alpha);
        if(tara)c.drawRoundRect(-rx,-ry,rx,ry,5.35f,5.35f,p);else c.drawOval(-rx,-ry,rx,ry,p);
        p.setColor(tara?0xff4a2b26:0xff4c2c23);p.setAlpha(alpha);
        c.drawOval(gaze-px,ry*.05f-py,gaze+px,ry*.05f+py,p);c.restore();
        if(blink>.58f){
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(tara?1.44f:5.3f);
            p.setColor(tara?0xff66312b:0xff775039);p.setAlpha(Math.round(255*(blink-.58f)/.42f));
            c.drawArc(x-rx*.72f,y-ry*.18f,x+rx*.72f,y+ry*.2f,10,160,false,p);
        }
        p.setStyle(Paint.Style.FILL);p.setAlpha(255);
    }
    private static void shape(Canvas c,Paint p,Path path,int color){
        p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawPath(path,p);
    }
    private static void round(Canvas c,Paint p,float l,float t,float r,float b,float radius,int color){
        p.setColor(color);p.setStyle(Paint.Style.FILL);c.drawRoundRect(l,t,r,b,radius,radius,p);
    }
    private static void line(Canvas c,Paint p,float x,float y,float xx,float yy,float width,int color){
        p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);c.drawLine(x,y,xx,yy,p);p.setStyle(Paint.Style.FILL);
    }
    private static void stroke(Canvas c,Paint p,Path path,float width,int color){
        p.setColor(color);p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(width);c.drawPath(path,p);p.setStyle(Paint.Style.FILL);
    }
}
