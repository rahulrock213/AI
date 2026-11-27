package dev.volumepanel;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.drawable.Drawable;
import android.view.MotionEvent;
import android.view.View;

/** Tall rounded slider that fills from the bottom, like the system volume panel. */
public class VerticalSlider extends View {

    public interface Listener {
        void onValueChanged(int value);
    }

    private static final int COLOR_TRACK = 0x40FFFFFF;
    private static final int COLOR_FILL = 0xA6FFFFFF;
    private static final int COLOR_ICON = 0x99202020;

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path clip = new Path();
    private final RectF rect = new RectF();
    private final float radius;
    private Drawable icon;
    private int max = 1;
    private int value = 0;
    private Listener listener;

    public VerticalSlider(Context context) {
        super(context);
        radius = 20f * context.getResources().getDisplayMetrics().density;
    }

    public void setMaxValue(int max) {
        this.max = Math.max(1, max);
        invalidate();
    }

    /** Sets the position without notifying the listener. */
    public void setValue(int value) {
        this.value = Math.max(0, Math.min(max, value));
        invalidate();
    }

    public void setIcon(int resId) {
        icon = getContext().getDrawable(resId).mutate();
        icon.setTint(COLOR_ICON);
        invalidate();
    }

    public void setListener(Listener listener) {
        this.listener = listener;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        rect.set(0, 0, w, h);

        clip.reset();
        clip.addRoundRect(rect, radius, radius, Path.Direction.CW);

        canvas.save();
        canvas.clipPath(clip);
        paint.setColor(COLOR_TRACK);
        canvas.drawRect(rect, paint);
        float top = h - h * value / max;
        paint.setColor(COLOR_FILL);
        canvas.drawRect(0, top, w, h, paint);
        canvas.restore();

        if (icon != null) {
            float density = getResources().getDisplayMetrics().density;
            int size = Math.round(26 * density);
            int left = Math.round((w - size) / 2f);
            int iconTop = Math.round(h - size - 16 * density);
            icon.setBounds(left, iconTop, left + size, iconTop + size);
            icon.draw(canvas);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                update(e.getY());
                return true;
            case MotionEvent.ACTION_MOVE:
                update(e.getY());
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                return true;
            default:
                return super.onTouchEvent(e);
        }
    }

    private void update(float y) {
        float h = Math.max(1f, getHeight());
        int v = Math.round((1f - y / h) * max);
        v = Math.max(0, Math.min(max, v));
        if (v != value) {
            value = v;
            invalidate();
            if (listener != null) {
                listener.onValueChanged(v);
            }
        }
    }
}
