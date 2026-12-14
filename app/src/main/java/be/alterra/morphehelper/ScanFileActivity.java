package be.alterra.morphehelper;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageInfo;
import android.content.res.ColorStateList;
import android.database.Cursor;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.google.android.material.button.MaterialButton;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Locale;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Manual VirusTotal scan for an already-patched APK.
 *
 * <p>Morphe creates the patched file after the helper hands off the original
 * APK, so the helper cannot automatically see the result. This screen lets the
 * user pick any APK, reuses the normal VirusTotal settings, and shows the
 * result without tying the scan to a download or handoff.</p>
 */
public class ScanFileActivity extends Activity {

    private static final int REQUEST_PICK_APK = 4501;

    private ThemePalette palette;
    private String themeSignature;

    private final AtomicBoolean cancelled = new AtomicBoolean(false);
    private volatile boolean scanning;
    private volatile boolean preparing;
    private Thread prepareThread;
    private Thread scanThread;

    private File scanDir;
    private File scanFile;
    private String currentHash = "";

    private TextView fileNameView;
    private TextView fileMetaView;
    private TextView chooseButton;
    private TextView scanAgainButton;
    private LinearLayout progressCard;
    private ProgressBar progress;
    private TextView statusView;
    private MaterialButton cancelButton;
    private LinearLayout resultCard;
    private TextView resultTitle;
    private TextView resultBody;
    private LinearLayout hashBlock;
    private TextView hashView;
    private MaterialButton reportButton;
    private MaterialButton settingsButton;
    private TextView uploadNote;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PublicSettings.apply(this);
        palette = ThemeManager.palette(this);
        themeSignature = ThemeManager.signature(this);
        scanDir = new File(getCacheDir(), "scan-temp");
        deleteRecursively(scanDir);

        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackground(new GradientDrawable(
                GradientDrawable.Orientation.TOP_BOTTOM,
                new int[]{palette.bgTop, palette.bgBottom}));

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        int screen = getResources().getDisplayMetrics().widthPixels;
        final int horizontal = Math.max(dp(20), (screen - dp(720)) / 2);
        final int baseBottom = dp(32);
        root.setPadding(horizontal, dp(40), horizontal, baseBottom);
        ViewCompat.setOnApplyWindowInsetsListener(root, (view, insets) -> {
            int top = insets.getInsets(WindowInsetsCompat.Type.systemBars()).top;
            int navigation = insets.getInsets(WindowInsetsCompat.Type.navigationBars()).bottom;
            view.setPadding(horizontal, dp(40) + top, horizontal, baseBottom + navigation);
            return insets;
        });
        scroll.addView(root, new ScrollView.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(M3Ui.overline(this,
                getString(R.string.scan_overline), palette.accentText));

        TextView title = M3Ui.display(this, getString(R.string.scan_title), 30, palette.text);
        title.setPadding(0, dp(8), 0, 0);
        root.addView(title);

        TextView intro = M3Ui.text(this, getString(R.string.scan_intro), 13,
                palette.muted, 400);
        intro.setLineSpacing(dp(3), 1f);
        intro.setPadding(0, dp(10), 0, dp(8));
        root.addView(intro);

        LinearLayout fileCard = new LinearLayout(this);
        fileCard.setOrientation(LinearLayout.VERTICAL);
        fileCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        fileCard.setBackground(M3Ui.card(this, palette));
        fileCard.addView(M3Ui.overline(this,
                getString(R.string.scan_file_label), palette.accentText));

        fileNameView = M3Ui.title(this, getString(R.string.scan_no_file), 17, palette.text);
        fileNameView.setPadding(0, dp(6), 0, 0);
        fileCard.addView(fileNameView);

        fileMetaView = M3Ui.text(this, "", 12, palette.muted, 400);
        fileMetaView.setPadding(0, dp(4), 0, 0);
        fileMetaView.setVisibility(View.GONE);
        fileCard.addView(fileMetaView);

        chooseButton = M3Ui.primaryButton(this, palette,
                getString(R.string.scan_choose), R.drawable.ic_search);
        chooseButton.setOnClickListener(v -> pickFile());
        LinearLayout.LayoutParams chooseParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(50));
        chooseParams.topMargin = dp(14);
        fileCard.addView(chooseButton, chooseParams);

        scanAgainButton = M3Ui.outlinedButton(this, palette,
                getString(R.string.scan_scan_again), 0, palette.text);
        scanAgainButton.setOnClickListener(v -> startScan());
        scanAgainButton.setVisibility(View.GONE);
        LinearLayout.LayoutParams againParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        againParams.topMargin = dp(10);
        fileCard.addView(scanAgainButton, againParams);

        LinearLayout.LayoutParams fileParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        fileParams.topMargin = dp(14);
        root.addView(fileCard, fileParams);

        progressCard = new LinearLayout(this);
        progressCard.setOrientation(LinearLayout.VERTICAL);
        progressCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        progressCard.setBackground(M3Ui.cardHigh(this, palette));
        progressCard.setVisibility(View.GONE);

        progress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progress.setIndeterminate(true);
        progress.setProgressTintList(ColorStateList.valueOf(palette.accentText));
        progress.setIndeterminateTintList(ColorStateList.valueOf(palette.accentText));
        progressCard.addView(progress, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(6)));

        statusView = M3Ui.text(this, "", 13, palette.muted, 400);
        statusView.setPadding(0, dp(10), 0, 0);
        progressCard.addView(statusView);

        cancelButton = M3Ui.outlinedButton(this, palette,
                getString(R.string.scan_cancel), 0, palette.text);
        cancelButton.setOnClickListener(v -> cancelScan());
        cancelButton.setVisibility(View.GONE);
        LinearLayout.LayoutParams cancelParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        cancelParams.topMargin = dp(10);
        progressCard.addView(cancelButton, cancelParams);

        LinearLayout.LayoutParams progressParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        progressParams.topMargin = dp(12);
        root.addView(progressCard, progressParams);

        resultCard = new LinearLayout(this);
        resultCard.setOrientation(LinearLayout.VERTICAL);
        resultCard.setPadding(dp(16), dp(16), dp(16), dp(16));
        resultCard.setBackground(M3Ui.card(this, palette));
        resultCard.setVisibility(View.GONE);
        resultCard.addView(M3Ui.overline(this,
                getString(R.string.scan_result_label), palette.accentText));

        resultTitle = M3Ui.title(this, "", 18, palette.text);
        resultTitle.setPadding(0, dp(6), 0, 0);
        resultCard.addView(resultTitle);

        resultBody = M3Ui.text(this, "", 13, palette.steps, 400);
        resultBody.setLineSpacing(dp(3), 1f);
        resultBody.setPadding(0, dp(6), 0, 0);
        resultBody.setTextIsSelectable(true);
        resultCard.addView(resultBody);

        hashBlock = new LinearLayout(this);
        hashBlock.setOrientation(LinearLayout.VERTICAL);
        hashBlock.setPadding(0, dp(10), 0, 0);
        hashBlock.addView(M3Ui.overline(this,
                getString(R.string.scan_hash_label), palette.accentText));
        hashView = M3Ui.text(this, "", 11, palette.muted, 400);
        hashView.setPadding(0, dp(3), 0, 0);
        hashView.setTextIsSelectable(true);
        hashBlock.addView(hashView);
        resultCard.addView(hashBlock);

        reportButton = M3Ui.outlinedButton(this, palette,
                getString(R.string.virustotal_view_report),
                R.drawable.ic_external_link, palette.text);
        reportButton.setOnClickListener(v -> openReport());
        reportButton.setVisibility(View.GONE);
        LinearLayout.LayoutParams reportParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        reportParams.topMargin = dp(12);
        resultCard.addView(reportButton, reportParams);

        settingsButton = M3Ui.outlinedButton(this, palette,
                getString(R.string.scan_open_security), 0, palette.text);
        settingsButton.setOnClickListener(v -> openSecuritySettings());
        settingsButton.setVisibility(View.GONE);
        LinearLayout.LayoutParams settingsParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp(46));
        settingsParams.topMargin = dp(8);
        resultCard.addView(settingsButton, settingsParams);

        LinearLayout.LayoutParams resultParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        resultParams.topMargin = dp(12);
        root.addView(resultCard, resultParams);

        uploadNote = M3Ui.text(this, "", 12, palette.muted, 400);
        uploadNote.setLineSpacing(dp(3), 1f);
        uploadNote.setPadding(0, dp(14), 0, 0);
        root.addView(uploadNote);

        TextView advisory = M3Ui.text(this,
                getString(R.string.scan_advisory), 11, palette.muted, 400);
        advisory.setLineSpacing(dp(3), 1f);
        advisory.setPadding(0, dp(10), 0, 0);
        root.addView(advisory);

        TextView back = M3Ui.textButton(this, palette,
                getString(R.string.common_back), R.drawable.ic_arrow_back);
        back.setOnClickListener(v -> finish());
        LinearLayout.LayoutParams backParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        backParams.topMargin = dp(16);
        root.addView(back, backParams);

        setContentView(scroll);
        ThemeManager.applySystemBars(this);
        refreshUploadNote();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (themeSignature != null
                && !themeSignature.equals(ThemeManager.signature(this))) {
            recreate();
            return;
        }
        refreshUploadNote();
    }

    @Override
    protected void onDestroy() {
        cancelled.set(true);
        if (prepareThread != null) {
            prepareThread.interrupt();
        }
        if (scanThread != null) {
            scanThread.interrupt();
        }
        deleteRecursively(scanDir);
        super.onDestroy();
    }

    private void refreshUploadNote() {
        if (!AppSettings.virusTotalEnabled(this)
                || AppSettings.virusTotalApiKey(this).trim().isEmpty()) {
            uploadNote.setText(R.string.scan_security_hint);
        } else if (uploadsEnabled()) {
            uploadNote.setText(R.string.scan_privacy_upload);
        } else {
            uploadNote.setText(R.string.scan_privacy_hash);
        }
    }

    private boolean uploadsEnabled() {
        return AppSettings.virusTotalAlwaysUpload(this)
                || AppSettings.virusTotalUploadUnknown(this)
                || AppSettings.virusTotalUploadOnQuota(this);
    }

    private void pickFile() {
        if (scanning || preparing) {
            return;
        }
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT)
                .addCategory(Intent.CATEGORY_OPENABLE)
                .setType("*/*");
        try {
            startActivityForResult(intent, REQUEST_PICK_APK);
        } catch (Exception error) {
            Toast.makeText(this, R.string.download_import_no_picker,
                    Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode != REQUEST_PICK_APK
                || resultCode != RESULT_OK
                || data == null
                || data.getData() == null) {
            return;
        }
        prepareFile(data.getData());
    }

    private void prepareFile(Uri uri) {
        if (preparing || scanning) {
            return;
        }
        preparing = true;
        cancelled.set(false);
        scanFile = null;
        currentHash = "";
        fileNameView.setText(R.string.scan_no_file);
        fileMetaView.setVisibility(View.GONE);
        scanAgainButton.setVisibility(View.GONE);
        resultCard.setVisibility(View.GONE);
        chooseButton.setText(R.string.scan_choose);
        chooseButton.setEnabled(false);
        chooseButton.setAlpha(0.5f);
        progressCard.setVisibility(View.VISIBLE);
        progress.setIndeterminate(true);
        progress.setProgress(0);
        statusView.setText(R.string.scan_preparing);
        cancelButton.setVisibility(View.GONE);

        prepareThread = new Thread(() -> {
            File file = null;
            try {
                deleteRecursively(scanDir);
                if (!scanDir.mkdirs() && !scanDir.isDirectory()) {
                    throw new IOException("Could not create the scan cache directory");
                }
                String name = displayName(uri);
                file = new File(scanDir, safeFileName(name));
                copyUri(uri, file);
                if (file.length() == 0) {
                    throw new IOException(getString(R.string.download_import_empty));
                }
                PackageInfo info = readPackageInfo(file);
                final String meta = buildMeta(file, info);
                final File prepared = file;
                final String preparedName = name;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    preparing = false;
                    scanFile = prepared;
                    fileNameView.setText(preparedName);
                    fileMetaView.setText(meta);
                    fileMetaView.setVisibility(View.VISIBLE);
                    chooseButton.setText(R.string.scan_choose_another);
                    chooseButton.setEnabled(true);
                    chooseButton.setAlpha(1f);
                    progressCard.setVisibility(View.GONE);
                    scanAgainButton.setVisibility(View.VISIBLE);
                    scanAgainButton.setEnabled(true);
                    scanAgainButton.setAlpha(1f);
                    startScan();
                });
            } catch (Exception error) {
                if (file != null) {
                    //noinspection ResultOfMethodCallIgnored
                    file.delete();
                }
                HelperLog.error("Could not prepare file for VirusTotal", error);
                String detail = error.getMessage();
                if (TextUtils.isEmpty(detail)) {
                    detail = getString(R.string.file_details_unavailable);
                }
                final String message = detail;
                runOnUiThread(() -> {
                    if (isFinishing() || isDestroyed()) {
                        return;
                    }
                    preparing = false;
                    chooseButton.setEnabled(true);
                    chooseButton.setAlpha(1f);
                    progressCard.setVisibility(View.GONE);
                    scanAgainButton.setVisibility(View.GONE);
                    showResultCard(getString(R.string.scan_error_title),
                            getString(R.string.scan_file_failed, message),
                            M3Ui.error(palette), "", false, false);
                });
            }
        }, "virustotal-prepare");
        prepareThread.start();
    }

    private void startScan() {
        if (scanning || preparing || scanFile == null || !scanFile.exists()) {
            return;
        }
        scanning = true;
        cancelled.set(false);
        resultCard.setVisibility(View.GONE);
        progressCard.setVisibility(View.VISIBLE);
        progress.setIndeterminate(true);
        progress.setProgress(0);
        statusView.setText(R.string.virustotal_checking);
        cancelButton.setVisibility(View.VISIBLE);
        chooseButton.setEnabled(false);
        chooseButton.setAlpha(0.5f);
        scanAgainButton.setEnabled(false);
        scanAgainButton.setAlpha(0.5f);

        final File file = scanFile;
        final Context app = getApplicationContext();
        scanThread = new Thread(() -> {
            VirusTotalScanner.Result result;
            try {
                result = VirusTotalScanner.scan(app, file,
                        (message, percent, stage) -> runOnUiThread(() -> {
                            if (isFinishing() || isDestroyed() || !scanning) {
                                return;
                            }
                            statusView.setText(message);
                            if (percent >= 0) {
                                progress.setIndeterminate(false);
                                progress.setProgress(percent);
                            } else {
                                progress.setIndeterminate(true);
                            }
                        }),
                        () -> cancelled.get());
            } catch (Exception error) {
                HelperLog.error("VirusTotal manual scan failed", error);
                result = new VirusTotalScanner.Result(
                        VirusTotalScanner.Status.ERROR, "", 0, 0,
                        error.getMessage() == null ? getString(R.string.scan_error_title)
                                : error.getMessage());
            }
            final VirusTotalScanner.Result finalResult = result;
            runOnUiThread(() -> {
                if (isFinishing() || isDestroyed()) {
                    return;
                }
                finishScan(finalResult);
            });
        }, "virustotal-scan");
        scanThread.start();
    }

    private void cancelScan() {
        if (!scanning) {
            return;
        }
        cancelled.set(true);
        cancelButton.setVisibility(View.GONE);
        statusView.setText(R.string.scan_cancelling);
    }

    private void finishScan(VirusTotalScanner.Result result) {
        scanning = false;
        progressCard.setVisibility(View.GONE);
        chooseButton.setEnabled(true);
        chooseButton.setAlpha(1f);
        scanAgainButton.setEnabled(true);
        scanAgainButton.setAlpha(1f);

        String title;
        StringBuilder body = new StringBuilder();
        int titleColor = palette.text;
        boolean showReport = false;
        boolean showSettings = false;
        boolean showAgain = true;

        if (result == null) {
            result = new VirusTotalScanner.Result(
                    VirusTotalScanner.Status.ERROR, "", 0, 0,
                    getString(R.string.scan_error_title));
        }
        switch (result.status) {
            case CLEAN:
                title = getString(R.string.scan_clean_title);
                body.append(result.message);
                titleColor = palette.accentText;
                showReport = true;
                break;
            case DETECTED:
                title = getString(R.string.scan_detected_title);
                body.append(result.message);
                titleColor = M3Ui.error(palette);
                showReport = true;
                break;
            case UNKNOWN:
                title = getString(R.string.scan_unknown_title);
                body.append(result.message);
                showSettings = true;
                if (!uploadsEnabled()) {
                    body.append("\n\n").append(getString(R.string.scan_unknown_hint));
                }
                break;
            case UPLOAD_PENDING:
                title = getString(R.string.scan_pending_title);
                body.append(result.message).append("\n\n")
                        .append(getString(R.string.scan_pending_hint));
                showReport = true;
                break;
            case QUOTA_EXCEEDED:
                title = getString(R.string.scan_quota_title);
                body.append(result.message);
                titleColor = M3Ui.error(palette);
                showSettings = true;
                break;
            case DENIED:
                title = getString(R.string.scan_denied_title);
                body.append(result.message);
                titleColor = M3Ui.error(palette);
                showSettings = true;
                break;
            case DISABLED:
                title = getString(R.string.scan_disabled_title);
                body.append(getString(R.string.scan_disabled_body));
                showSettings = true;
                showAgain = false;
                break;
            case NO_KEY:
                title = getString(R.string.scan_no_key_title);
                body.append(getString(R.string.scan_no_key_body));
                showSettings = true;
                showAgain = false;
                break;
            case CANCELLED:
                title = getString(R.string.scan_cancelled_title);
                body.append(getString(R.string.scan_cancelled_body));
                break;
            case ERROR:
            default:
                title = getString(R.string.scan_error_title);
                body.append(result.message);
                titleColor = M3Ui.error(palette);
                break;
        }

        showResultCard(title, body.toString(), titleColor, result.hash,
                showReport, showSettings);
        scanAgainButton.setVisibility(showAgain && scanFile != null
                ? View.VISIBLE : View.GONE);
    }

    private void showResultCard(String title, String body, int titleColor,
                                String hash, boolean showReport, boolean showSettings) {
        resultCard.setVisibility(View.VISIBLE);
        resultTitle.setText(title);
        resultTitle.setTextColor(titleColor);
        resultBody.setText(body);
        resultBody.setVisibility(TextUtils.isEmpty(body) ? View.GONE : View.VISIBLE);
        currentHash = TextUtils.isEmpty(hash) ? "" : hash;
        boolean hasHash = !currentHash.isEmpty();
        hashBlock.setVisibility(hasHash ? View.VISIBLE : View.GONE);
        hashView.setText(currentHash);
        reportButton.setVisibility(showReport && hasHash ? View.VISIBLE : View.GONE);
        settingsButton.setVisibility(showSettings ? View.VISIBLE : View.GONE);
    }

    private void openReport() {
        if (currentHash.isEmpty()) {
            return;
        }
        try {
            startActivity(new Intent(Intent.ACTION_VIEW,
                    Uri.parse("https://www.virustotal.com/gui/file/" + currentHash)));
        } catch (Exception error) {
            Toast.makeText(this, R.string.scan_report_failed, Toast.LENGTH_SHORT).show();
        }
    }

    private void openSecuritySettings() {
        Intent intent = new Intent(this, SettingsActivity.class);
        intent.putExtra(SettingsActivity.EXTRA_SECTION,
                SettingsActivity.EXTRA_SECTION_SECURITY);
        startActivity(intent);
    }

    private void copyUri(Uri uri, File destination) throws IOException {
        try (InputStream input = getContentResolver().openInputStream(uri);
             FileOutputStream output = new FileOutputStream(destination)) {
            if (input == null) {
                throw new IOException("Could not open the selected file");
            }
            byte[] buffer = new byte[64 * 1024];
            int read;
            while ((read = input.read(buffer)) != -1) {
                output.write(buffer, 0, read);
            }
        } catch (Exception error) {
            //noinspection ResultOfMethodCallIgnored
            destination.delete();
            throw error instanceof IOException
                    ? (IOException) error
                    : new IOException("Could not copy the selected file", error);
        }
    }

    private String displayName(Uri uri) {
        try (Cursor cursor = getContentResolver().query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int column = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (column >= 0) {
                    String name = cursor.getString(column);
                    if (!TextUtils.isEmpty(name)) {
                        return name;
                    }
                }
            }
        } catch (Exception ignored) {
        }
        String fallback = uri.getLastPathSegment();
        return TextUtils.isEmpty(fallback) ? "patched.apk" : fallback;
    }

    private static String safeFileName(String name) {
        if (TextUtils.isEmpty(name)) {
            name = "patched.apk";
        }
        name = name.replaceAll("[\\\\/:*?\"<>|\\p{Cntrl}]", "_").trim();
        if (name.isEmpty() || ".".equals(name) || "..".equals(name)) {
            name = "patched.apk";
        }
        if (name.length() > 100) {
            int dot = name.lastIndexOf('.');
            String extension = dot > 0 && name.length() - dot <= 10
                    ? name.substring(dot) : "";
            name = name.substring(0, 100 - extension.length()) + extension;
        }
        return name;
    }

    private PackageInfo readPackageInfo(File file) {
        try {
            return getPackageManager().getPackageArchiveInfo(
                    file.getAbsolutePath(), 0);
        } catch (Exception error) {
            HelperLog.error("Could not read package info for scan file", error);
            return null;
        }
    }

    private String buildMeta(File file, PackageInfo info) {
        String size = formatSize(file.length());
        if (info == null) {
            return size;
        }
        String version = info.versionName == null ? "" : info.versionName;
        long code = Build.VERSION.SDK_INT >= 28
                ? info.getLongVersionCode() : info.versionCode;
        String details = info.packageName
                + (version.isEmpty() ? "" : " " + version)
                + " (" + code + ")";
        return getString(R.string.scan_file_meta, size, details);
    }

    private String formatSize(long bytes) {
        if (bytes >= 1024L * 1024L) {
            return String.format(Locale.US, "%.1f MB", bytes / (1024f * 1024f));
        }
        if (bytes >= 1024L) {
            return String.format(Locale.US, "%.0f KB", bytes / 1024f);
        }
        return bytes + " B";
    }

    private static void deleteRecursively(File file) {
        if (file == null || !file.exists()) {
            return;
        }
        File[] children = file.listFiles();
        if (children != null) {
            for (File child : children) {
                deleteRecursively(child);
            }
        }
        //noinspection ResultOfMethodCallIgnored
        file.delete();
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
