package be.alterra.morphehelper;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import android.content.ContentValues;
import android.content.Context;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import androidx.test.ext.junit.runners.AndroidJUnit4;
import androidx.test.platform.app.InstrumentationRegistry;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;

@RunWith(AndroidJUnit4.class)
public class DownloadCopiesTest {

    @Test
    public void deletingAnApkRemovesEveryCacheCopy() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation()
                .getTargetContext();
        String name = "copy-test-" + System.currentTimeMillis() + ".apk";

        File internalDir = new File(context.getCacheDir(), "downloads");
        assertTrue(internalDir.exists() || internalDir.mkdirs());
        File internal = new File(internalDir, name);
        write(internal);

        File externalRoot = context.getExternalFilesDir(null);
        File external = null;
        if (externalRoot != null) {
            File externalDir = new File(externalRoot, "downloads");
            assertTrue(externalDir.exists() || externalDir.mkdirs());
            external = new File(externalDir, name);
            write(external);
        }

        try {
            int deleted = AppSettings.deleteDownloadCopies(context, name);
            assertFalse(internal.exists());
            if (external != null) {
                assertFalse(external.exists());
                assertTrue(deleted >= 2);
            } else {
                assertTrue(deleted >= 1);
            }
        } finally {
            //noinspection ResultOfMethodCallIgnored
            internal.delete();
            if (external != null) {
                //noinspection ResultOfMethodCallIgnored
                external.delete();
            }
        }
    }

    @Test
    public void deletingAnApkRemovesThePublicDownloadCopy() throws Exception {
        Context context = InstrumentationRegistry.getInstrumentation()
                .getTargetContext();
        String name = "public-copy-test-"
                + System.currentTimeMillis() + ".apk";

        ContentValues values = new ContentValues();
        values.put(MediaStore.MediaColumns.DISPLAY_NAME, name);
        values.put(MediaStore.MediaColumns.MIME_TYPE,
                "application/vnd.android.package-archive");
        values.put(MediaStore.MediaColumns.RELATIVE_PATH,
                Environment.DIRECTORY_DOWNLOADS + "/Morphe Helper");
        values.put(MediaStore.MediaColumns.IS_PENDING, 1);
        Uri uri = context.getContentResolver().insert(
                MediaStore.Downloads.EXTERNAL_CONTENT_URI, values);
        assertNotNull(uri);
        try (OutputStream output = context.getContentResolver()
                .openOutputStream(uri)) {
            assertNotNull(output);
            output.write(new byte[]{1, 2, 3, 4});
        }
        values.clear();
        values.put(MediaStore.MediaColumns.IS_PENDING, 0);
        context.getContentResolver().update(uri, values, null, null);

        try {
            assertTrue(AppSettings.deleteDownloadCopies(context, name) >= 1);
            try (android.database.Cursor cursor =
                         context.getContentResolver().query(
                                 MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                                 new String[]{MediaStore.MediaColumns._ID},
                                 MediaStore.MediaColumns.DISPLAY_NAME + " = ?",
                                 new String[]{name}, null)) {
                assertNotNull(cursor);
                assertFalse(cursor.moveToFirst());
            }
        } finally {
            context.getContentResolver().delete(
                    MediaStore.Downloads.EXTERNAL_CONTENT_URI,
                    MediaStore.MediaColumns.DISPLAY_NAME + " = ?",
                    new String[]{name});
        }
    }

    private static void write(File file) throws Exception {
        try (FileOutputStream output = new FileOutputStream(file)) {
            output.write(new byte[]{1, 2, 3, 4});
        }
    }
}
