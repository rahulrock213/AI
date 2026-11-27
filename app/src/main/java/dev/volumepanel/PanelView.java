package dev.volumepanel;

import android.content.Context;
import android.media.AudioManager;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

/**
 * The whole volume panel: dark scrim and three vertical sliders (media, ring, alarm).
 * Used both inside an Activity and inside a Quick Settings dialog.
 */
public class PanelView extends FrameLayout {

    public interface Closer {
        void close();
    }

    private static final long AUTO_CLOSE_MS = 6000;

    private final AudioManager audio;
    private final Closer closer;
    private final List<Entry> entries = new ArrayList<>();
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable autoClose = new Runnable() {
        @Override
        public void run() {
            PanelView.this.closer.close();
        }
    };

    private static final class Entry {
        final int stream;
        final VerticalSlider slider;

        Entry(int stream, VerticalSlider slider) {
            this.stream = stream;
            this.slider = slider;
        }
    }

    public PanelView(Context context, Closer closer) {
        super(context);
        this.closer = closer;
        this.audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);

        setBackgroundColor(0xB0000000);
        setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                PanelView.this.closer.close();
            }
        });

        LinearLayout sliderRow = new LinearLayout(context);
        sliderRow.setOrientation(LinearLayout.HORIZONTAL);
        addSlider(sliderRow, AudioManager.STREAM_MUSIC, R.drawable.ic_headphones, false);
        addSlider(sliderRow, AudioManager.STREAM_RING, R.drawable.ic_bell, true);
        addSlider(sliderRow, AudioManager.STREAM_ALARM, R.drawable.ic_alarm, true);

        LayoutParams rowLp = new LayoutParams(
                LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT,
                Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        rowLp.topMargin = dp(150);
        addView(sliderRow, rowLp);
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        refreshAll();
        scheduleClose();
    }

    @Override
    protected void onDetachedFromWindow() {
        handler.removeCallbacks(autoClose);
        super.onDetachedFromWindow();
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        scheduleClose();
        return super.dispatchTouchEvent(ev);
    }

    private void addSlider(LinearLayout row, final int stream, int iconRes, boolean withLeftGap) {
        final VerticalSlider slider = new VerticalSlider(getContext());
        slider.setMaxValue(audio.getStreamMaxVolume(stream));
        slider.setIcon(iconRes);
        slider.setListener(new VerticalSlider.Listener() {
            @Override
            public void onValueChanged(int value) {
                setVolume(stream, value);
            }
        });
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(70), dp(200));
        if (withLeftGap) {
            lp.leftMargin = dp(36);
        }
        row.addView(slider, lp);
        entries.add(new Entry(stream, slider));
    }

    private void setVolume(int stream, int level) {
        try {
            audio.setStreamVolume(stream, level, 0);
        } catch (SecurityException e) {
            // Android refuses ring changes while Do Not Disturb is on.
            Toast.makeText(getContext(), R.string.dnd_blocked, Toast.LENGTH_SHORT).show();
        }
        refreshAll();
    }

    private void refreshAll() {
        for (Entry e : entries) {
            e.slider.setValue(audio.getStreamVolume(e.stream));
        }
    }

    private void scheduleClose() {
        handler.removeCallbacks(autoClose);
        handler.postDelayed(autoClose, AUTO_CLOSE_MS);
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }
}
