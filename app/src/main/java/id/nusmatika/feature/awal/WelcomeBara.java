package id.nusmatika.feature.awal;

import id.nusmatika.core.karakter.BaraClip;

import android.content.res.AssetManager;
import android.graphics.Canvas;
import java.io.BufferedInputStream;
import java.io.DataInputStream;
import java.io.IOException;

/** The welcome gesture plays once, followed by a quiet breathing and blinking loop. */
final class WelcomeBara {
    private static final long ARRIVAL = 2540;
    private final BaraClip greeting, resting;

    WelcomeBara(AssetManager assets) {
        try (DataInputStream in = new DataInputStream(new BufferedInputStream(assets.open("bara_welcome.bin")))) {
            greeting = new BaraClip(in);
            resting = new BaraClip(in);
        } catch (IOException error) {
            throw new IllegalStateException("Aset Bara gagal dibaca", error);
        }
    }
    void draw(Canvas c,long elapsed,boolean reduced) {
        if (!reduced && elapsed < ARRIVAL) return;
        long age=Math.max(0,elapsed-ARRIVAL);
        int greetingMs=greeting.duration;
        boolean intro=!reduced && age<greetingMs;
        BaraClip clip=intro?greeting:resting;
        int time=reduced?0:intro?(int)age:(int)((age-greetingMs)%resting.duration);
        float reveal=reduced?1:Math.min(1,age/280f);
        reveal=reveal*reveal*(3-2*reveal);
        c.save();
        c.translate(151,337+6*(1-reveal));
        float scale=.43f*(.65f+.35f*reveal);
        c.scale(scale,scale); c.translate(-80,-139);
        clip.draw(c,time,reveal);
        c.restore();
    }
}
