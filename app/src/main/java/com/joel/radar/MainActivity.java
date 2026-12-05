package com.joel.radar;

import android.app.Activity;
import android.os.Bundle;

public class MainActivity extends Activity {
    private RadarView radar;
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        radar = new RadarView(this);
        setContentView(radar);
    }
    @Override protected void onResume() { super.onResume(); radar.start(); }
    @Override protected void onPause() { super.onPause(); radar.stop(); }
}
