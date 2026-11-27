package dev.volumepanel;

import android.app.Dialog;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.media.AudioManager;
import android.os.Build;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;
import android.view.ViewGroup;
import android.view.Window;

public class VolumeTileService extends TileService {

    @Override
    public void onStartListening() {
        Tile tile = getQsTile();
        if (tile == null) return;

        tile.setLabel(getString(R.string.tile_label));
        tile.setState(Tile.STATE_INACTIVE);

        if (Build.VERSION.SDK_INT >= 29) {
            AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            int max = am.getStreamMaxVolume(AudioManager.STREAM_MUSIC);
            int cur = am.getStreamVolume(AudioManager.STREAM_MUSIC);
            int pct = max > 0 ? Math.round(cur * 100f / max) : 0;
            tile.setSubtitle(getString(R.string.media_percent, pct));
        }
        tile.updateTile();
    }

    @Override
    public void onClick() {
        // Preferred: draw the panel as a Quick Settings dialog. Unlike starting an activity,
        // this is not blocked by MIUI's "start in background" restrictions.
        try {
            final Dialog dialog = new Dialog(this, R.style.PanelTheme);
            dialog.setContentView(new PanelView(dialog.getContext(), new PanelView.Closer() {
                @Override
                public void close() {
                    dialog.dismiss();
                }
            }));
            Window w = dialog.getWindow();
            if (w != null) {
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
                w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            }
            showDialog(dialog);
        } catch (RuntimeException e) {
            openActivity();
        }
    }

    @SuppressWarnings("deprecation")
    private void openActivity() {
        Intent intent = new Intent(this, VolumeActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pi = PendingIntent.getActivity(
                    this, 0, intent, PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
            startActivityAndCollapse(pi);
        } else {
            startActivityAndCollapse(intent);
        }
    }
}
