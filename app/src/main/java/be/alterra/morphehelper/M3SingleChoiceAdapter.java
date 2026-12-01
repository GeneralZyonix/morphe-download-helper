package be.alterra.morphehelper;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.TextView;

/** Single-choice rows for Material dialogs; the framework check mark is not used. */
final class M3SingleChoiceAdapter extends BaseAdapter {

    private final Context context;
    private final CharSequence[] items;
    private final int checkedItem;
    private final ThemePalette palette;

    M3SingleChoiceAdapter(Context context, CharSequence[] items,
                          int checkedItem, ThemePalette palette) {
        this.context = context;
        this.items = items == null ? new CharSequence[0] : items;
        this.checkedItem = checkedItem;
        this.palette = palette;
    }

    @Override
    public int getCount() {
        return items.length;
    }

    @Override
    public Object getItem(int position) {
        return items[position];
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setMinimumHeight(M3Ui.dp(context, 48));
        row.setPadding(M3Ui.dp(context, 20), M3Ui.dp(context, 10),
                M3Ui.dp(context, 20), M3Ui.dp(context, 10));

        RadioButton radio = new RadioButton(context);
        radio.setChecked(position == checkedItem);
        radio.setClickable(false);
        radio.setFocusable(false);
        radio.setButtonTintList(ColorStateList.valueOf(palette.accentText));
        LinearLayout.LayoutParams radioParams = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        radioParams.setMarginEnd(M3Ui.dp(context, 12));
        row.addView(radio, radioParams);

        TextView label = M3Ui.text(context, items[position].toString(), 16,
                palette.text, 400);
        row.addView(label, new LinearLayout.LayoutParams(
                0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        return row;
    }
}
