package be.alterra.morphehelper;

import android.app.PendingIntent;
import android.content.Intent;
import android.os.Build;
import android.service.quicksettings.TileService;

/**
 * Opens the helper from a Quick Settings tile. The no-icon build has no
 * launcher entry, and some OEM settings apps do not honor CATEGORY_INFO, so
 * this gives those users a system-level entry point without adding an icon to
 * the app drawer.
 */
public class HelperTileService extends TileService {

    @Override
    public void onClick() {
        Intent intent = new Intent(this, MorphePreviewActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK
                        | Intent.FLAG_ACTIVITY_CLEAR_TOP
                        | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if (Build.VERSION.SDK_INT >= 34) {
            PendingIntent pending = PendingIntent.getActivity(this, 0, intent,
                    PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
            startActivityAndCollapse(pending);
        } else {
            startActivityAndCollapse(intent);
        }
    }
}
