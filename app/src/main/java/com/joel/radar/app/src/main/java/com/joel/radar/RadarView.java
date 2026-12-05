package com.joel.radar;

import android.content.Context;
import android.graphics.*;
import android.os.SystemClock;
import android.view.View;
import java.util.Random;

public class RadarView extends View {
    private static final float DEG_PER_SEC = 120f;
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint sweep = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint blipP = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bg = new Paint();
    private final Random rnd = new Random();
    private final float[] ba = new float[6];
    private final float[] br = new float[6];
    private final long[] bt = new long[6];
    private boolean running;
    private long startTime;
    private float lastAngle;

    public RadarView(Context c) {
        super(c);
        bg.setColor(Color.BLACK);
        ring.setStyle(Paint.Style.STROKE);
        ring.setColor(Color.rgb(0, 140, 40));
        ring.setStrokeWidth(2f);
        sweep.setStyle(Paint.Style.STROKE);
        sweep.setStrokeWidth(4f);
        blipP.setColor(Color.rgb(120, 255, 120));
        for (int i = 0; i < ba.length; i++) respawn(i);
    }

    private void respawn(int i) {
        ba[i] = rnd.nextFloat() * 360f;
        br[i] = 0.15f + rnd.nextFloat() * 0.8f;
        bt[i] = 0;
    }

    public void start() { running = true; startTime = SystemClock.uptimeMillis(); postInvalidate(); }
    public void stop() { running = false; }

    @Override protected void onDraw(Canvas c) {
        int w = getWidth(), h = getHeight();
        float cx = w / 2f, cy = h / 2f;
        float r = Math.min(w, h) / 2f - 10f;
        long now = SystemClock.uptimeMillis();
        float angle = ((now - startTime) * DEG_PER_SEC / 1000f) % 360f;

        c.drawRect(0, 0, w, h, bg);
        for (int i = 1; i <= 4; i++) c.drawCircle(cx, cy, r * i / 4f, ring);
        c.drawLine(cx - r, cy, cx + r, cy, ring);
        c.drawLine(cx, cy - r, cx, cy + r, ring);

        for (int i = 0; i < 40; i++) {
            float a = (float) Math.toRadians(angle - i * 1.5f);
            sweep.setColor(Color.argb(255 - i * 6, 0, 255, 70));
            c.drawLine(cx, cy, cx + (float) Math.cos(a) * r, cy + (float) Math.sin(a) * r, sweep);
        }

        for (int i = 0; i < ba.length; i++) {
            boolean crossed = lastAngle <= angle ? (ba[i] >= lastAngle && ba[i] < angle)
                                                 : (ba[i] >= lastAngle || ba[i] < angle);
            if (crossed) bt[i] = now;
            long age = now - bt[i];
            if (bt[i] != 0 && age < 2500) {
                blipP.setAlpha(255 - (int) (age * 255 / 2500));
                float a = (float) Math.toRadians(ba[i]);
                c.drawCircle(cx + (float) Math.cos(a) * r * br[i],
                             cy + (float) Math.sin(a) * r * br[i], 8f, blipP);
            } else if (bt[i] != 0 && age >= 2500) {
                respawn(i);
            }
        }
        lastAngle = angle;
        if (running) postInvalidateDelayed(16);
    }
}
