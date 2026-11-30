package be.alterra.morphehelper;

import android.os.Bundle;

/** Full-screen settings search that lists individual rows, not just sections. */
public class SettingsSearchActivity extends SettingsActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getIntent().putExtra(EXTRA_SEARCH_ONLY, true);
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0);
    }
}
