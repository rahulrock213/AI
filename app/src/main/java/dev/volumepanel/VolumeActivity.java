package dev.volumepanel;

import android.app.Activity;
import android.os.Bundle;

/** Launcher entry: shows the same panel as the Control Center tile. */
public class VolumeActivity extends Activity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        setContentView(new PanelView(this, new PanelView.Closer() {
            @Override
            public void close() {
                finish();
            }
        }));
    }
}
