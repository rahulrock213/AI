package dev.volumepanel;

import android.app.Activity;
import android.content.Context;
import android.media.AudioManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/** Small floating panel with one slider (plus - / + buttons) per volume stream. */
public class VolumeActivity extends Activity {

    private AudioManager audio;
    private final List<Row> rows = new ArrayList<>();

    private static final class Row {
        final int stream;
        final SeekBar bar;
        final TextView value;

        Row(int stream, SeekBar bar, TextView value) {
            this.stream = stream;
            this.bar = bar;
            this.value = value;
        }
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        audio = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        setFinishOnTouchOutside(true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int pad = dp(20);
        root.setPadding(pad, pad, pad, dp(12));

        addRow(root, getString(R.string.stream_media), AudioManager.STREAM_MUSIC);
        addRow(root, getString(R.string.stream_ring), AudioManager.STREAM_RING);
        addRow(root, getString(R.string.stream_alarm), AudioManager.STREAM_ALARM);
        addRow(root, getString(R.string.stream_notification), AudioManager.STREAM_NOTIFICATION);

        Button done = new Button(this);
        done.setText(R.string.done);
        done.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.topMargin = dp(8);
        root.addView(done, lp);

        setContentView(root);
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshAll();
    }

    private void addRow(LinearLayout parent, String name, final int stream) {
        final TextView label = new TextView(this);
        label.setText(name);
        label.setTextSize(16);
        parent.addView(label);

        LinearLayout line = new LinearLayout(this);
        line.setOrientation(LinearLayout.HORIZONTAL);
        line.setGravity(Gravity.CENTER_VERTICAL);

        Button minus = new Button(this);
        minus.setText("−");
        line.addView(minus, new LinearLayout.LayoutParams(dp(48), dp(48)));

        final SeekBar bar = new SeekBar(this);
        bar.setMax(audio.getStreamMaxVolume(stream));
        line.addView(bar, new LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f));

        Button plus = new Button(this);
        plus.setText("+");
        line.addView(plus, new LinearLayout.LayoutParams(dp(48), dp(48)));

        final TextView value = new TextView(this);
        value.setGravity(Gravity.CENTER);
        line.addView(value, new LinearLayout.LayoutParams(dp(40), LinearLayout.LayoutParams.WRAP_CONTENT));

        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        lp.bottomMargin = dp(12);
        parent.addView(line, lp);

        final Row row = new Row(stream, bar, value);
        rows.add(row);

        bar.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                if (fromUser) {
                    setVolume(row, progress);
                }
            }

            @Override
            public void onStartTrackingTouch(SeekBar seekBar) { }

            @Override
            public void onStopTrackingTouch(SeekBar seekBar) { }
        });

        minus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setVolume(row, audio.getStreamVolume(stream) - 1);
            }
        });
        plus.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                setVolume(row, audio.getStreamVolume(stream) + 1);
            }
        });
    }

    private void setVolume(Row row, int target) {
        int max = audio.getStreamMaxVolume(row.stream);
        int level = Math.max(0, Math.min(max, target));
        try {
            audio.setStreamVolume(row.stream, level, 0);
        } catch (SecurityException e) {
            // Android refuses ring/notification changes while Do Not Disturb is on.
            Toast.makeText(this, R.string.dnd_blocked, Toast.LENGTH_SHORT).show();
        }
        refresh(row);
    }

    private void refreshAll() {
        for (Row row : rows) {
            refresh(row);
        }
    }

    private void refresh(Row row) {
        int cur = audio.getStreamVolume(row.stream);
        row.bar.setProgress(cur);
        row.value.setText(String.valueOf(cur));
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
