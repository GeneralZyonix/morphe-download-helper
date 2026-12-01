package be.alterra.morphehelper;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.OvershootInterpolator;
import android.widget.Switch;
import android.widget.TextView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.materialswitch.MaterialSwitch;
import com.google.android.material.shape.CornerFamily;
import com.google.android.material.shape.MaterialShapeDrawable;

/**
 * Material 3 Expressive design tokens and lightweight component helpers.
 *
 * <p>The stable screens build their layouts in code and deliberately keep the
 * user-selected Dark / AMOLED / Light / System mode. Rather than forcing every
 * activity onto a fixed Material theme (which would ignore those choices), this
 * helper maps the existing {@link ThemePalette} onto Material 3 colour roles and
 * gives the screens one consistent set of shapes, type styles, ripples, and
 * press motion.</p>
 */
final class M3Ui {

    /** Material 3 Expressive extra-large corner radius. */
    static final int SHAPE_XL = 28;
    /** Card and sheet radius. */
    static final int SHAPE_L = 24;
    /** Field and small container radius. */
    static final int SHAPE_M = 16;
    /** Fully rounded pill. */
    static final int SHAPE_FULL = 999;

    enum ButtonStyle {
        FILLED,
        TONAL,
        OUTLINED
    }

    private M3Ui() {
    }

    // ------------------------------------------------------------------
    // Colour roles
    // ------------------------------------------------------------------

    static int surface(ThemePalette palette) {
        return palette.bgTop;
    }

    static int surfaceContainer(ThemePalette palette) {
        return palette.cardTop;
    }

    static int surfaceContainerHigh(ThemePalette palette) {
        return blend(palette.cardTop, palette.cardBottom, 0.5f);
    }

    static int surfaceContainerHighest(ThemePalette palette) {
        return blend(palette.cardTop, palette.text, palette.light ? 0.06f : 0.09f);
    }

    static int onSurface(ThemePalette palette) {
        return palette.text;
    }

    static int onSurfaceVariant(ThemePalette palette) {
        return palette.muted;
    }

    static int outline(ThemePalette palette) {
        return palette.border;
    }

    static int outlineVariant(ThemePalette palette) {
        return blend(palette.border, palette.cardTop, 0.55f);
    }

    static int primary(ThemePalette palette) {
        return palette.primaryStart;
    }

    static int onPrimary(ThemePalette palette) {
        return palette.onPrimary;
    }

    /** A tonal accent container: primary hue mixed into the card surface. */
    static int primaryContainer(ThemePalette palette) {
        return blend(palette.primaryStart, palette.cardTop, palette.light ? 0.84f : 0.74f);
    }

    static int onPrimaryContainer(ThemePalette palette) {
        return palette.light
                ? palette.accentText
                : blend(palette.primaryStart, Color.WHITE, 0.78f);
    }

    /** A quieter accent container for chips and secondary actions. */
    static int secondaryContainer(ThemePalette palette) {
        return blend(palette.primaryStart, palette.cardTop, palette.light ? 0.90f : 0.84f);
    }

    static int onSecondaryContainer(ThemePalette palette) {
        return palette.text;
    }

    static int error(ThemePalette palette) {
        return palette.red;
    }

    static int errorContainer(ThemePalette palette) {
        return blend(palette.red, palette.cardTop, palette.light ? 0.86f : 0.78f);
    }

    // ------------------------------------------------------------------
    // Shapes
    // ------------------------------------------------------------------

    static MaterialShapeDrawable card(Context context, ThemePalette palette) {
        return cardShape(context, palette, surfaceContainer(palette));
    }

    static MaterialShapeDrawable cardHigh(Context context, ThemePalette palette) {
        return cardShape(context, palette, surfaceContainerHigh(palette));
    }

    private static MaterialShapeDrawable cardShape(Context context,
                                                   ThemePalette palette,
                                                   int fill) {
        MaterialShapeDrawable shape = new MaterialShapeDrawable();
        shape.setFillColor(ColorStateList.valueOf(fill));
        shape.setStroke(Math.max(1, dp(context, 1)), outlineVariant(palette));
        shape.setShapeAppearanceModel(shape.getShapeAppearanceModel().toBuilder()
                .setAllCorners(CornerFamily.ROUNDED, dp(context, SHAPE_XL))
                .build());
        return shape;
    }

    /** Material card for screens that are moving to real M3 components. */
    static MaterialCardView cardView(Context context, ThemePalette palette) {
        MaterialCardView card = new MaterialCardView(context);
        card.setCardBackgroundColor(surfaceContainer(palette));
        card.setRadius(dp(context, SHAPE_XL));
        card.setStrokeColor(outlineVariant(palette));
        card.setStrokeWidth(Math.max(1, dp(context, 1)));
        card.setCardElevation(0f);
        card.setUseCompatPadding(false);
        card.setPreventCornerOverlap(true);
        return card;
    }

    static GradientDrawable hero(Context context, ThemePalette palette) {
        return filled(context, primaryContainer(palette), SHAPE_XL,
                Math.max(1, dp(context, 1)),
                blend(palette.primaryStart, palette.cardTop, 0.55f));
    }

    static GradientDrawable pill(Context context, int color) {
        return filled(context, color, SHAPE_FULL, 0, Color.TRANSPARENT);
    }

    static GradientDrawable field(Context context, ThemePalette palette) {
        return filled(context, surfaceContainerHigh(palette), SHAPE_M,
                Math.max(1, dp(context, 1)), outlineVariant(palette));
    }

    static GradientDrawable filled(Context context, int color, int radiusDp,
                                   int strokeWidth, int strokeColor) {
        GradientDrawable drawable = new GradientDrawable();
        drawable.setColor(color);
        drawable.setCornerRadius(dp(context, radiusDp));
        if (strokeWidth > 0) {
            drawable.setStroke(strokeWidth, strokeColor);
        }
        return drawable;
    }

    static GradientDrawable brandGradient(Context context, ThemePalette palette, int radiusDp) {
        GradientDrawable drawable = new GradientDrawable(
                GradientDrawable.Orientation.LEFT_RIGHT,
                new int[]{palette.primaryStart, palette.primaryEnd});
        drawable.setCornerRadius(dp(context, radiusDp));
        return drawable;
    }

    static RippleDrawable ripple(Context context, Drawable content, int color) {
        return new RippleDrawable(ColorStateList.valueOf(color), content, null);
    }

    // ------------------------------------------------------------------
    // Type
    // ------------------------------------------------------------------

    static TextView text(Context context, String value, float sizeSp, int color, int weight) {
        return text(context, value, sizeSp, color, weight, 0f);
    }

    static TextView text(Context context, String value, float sizeSp, int color,
                         int weight, float letterSpacing) {
        TextView view = new TextView(context);
        view.setText(value);
        view.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        view.setTextColor(color);
        view.setTypeface(Typeface.create("sans-serif",
                weight >= 600 ? Typeface.BOLD : Typeface.NORMAL));
        view.setLetterSpacing(letterSpacing);
        return view;
    }

    static TextView title(Context context, String value, float sizeSp, int color) {
        TextView view = text(context, value, sizeSp, color, 500, -0.01f);
        view.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        return view;
    }

    static TextView display(Context context, String value, float sizeSp, int color) {
        TextView view = text(context, value, sizeSp, color, 700, -0.03f);
        view.setLineSpacing(0, 0.98f);
        return view;
    }

    static TextView overline(Context context, String value, int color) {
        TextView view = text(context, value, 11, color, 700, 0.12f);
        view.setAllCaps(true);
        return view;
    }

    // ------------------------------------------------------------------
    // Buttons
    // ------------------------------------------------------------------

    /**
     * Real Material button for screens that are migrating off the hand-drawn
     * pill backgrounds. The brand gradient stays on {@link #primaryButton}.
     */
    static MaterialButton materialButton(Context context, ThemePalette palette,
                                         String label, ButtonStyle style) {
        MaterialButton button = new MaterialButton(context);
        button.setText(label);
        button.setAllCaps(false);
        button.setTextSize(14);
        button.setTypeface(Typeface.create("sans-serif-medium", Typeface.NORMAL));
        button.setCornerRadius(dp(context, SHAPE_FULL));
        button.setInsetTop(0);
        button.setInsetBottom(0);
        button.setMinHeight(dp(context, 46));
        button.setMinimumHeight(dp(context, 46));
        int fill;
        int foreground;
        boolean outlined = style == ButtonStyle.OUTLINED;
        if (style == ButtonStyle.TONAL) {
            fill = secondaryContainer(palette);
            foreground = onSecondaryContainer(palette);
        } else if (outlined) {
            fill = surfaceContainerHigh(palette);
            foreground = palette.text;
        } else {
            fill = primary(palette);
            foreground = onPrimary(palette);
        }
        button.setBackgroundTintList(ColorStateList.valueOf(fill));
        button.setTextColor(foreground);
        button.setStrokeWidth(outlined ? Math.max(1, dp(context, 1)) : 0);
        button.setStrokeColor(ColorStateList.valueOf(outlineVariant(palette)));
        button.setRippleColor(ColorStateList.valueOf(palette.ripple));
        button.setStateListAnimator(null);
        return button;
    }

    /**
     * Filled brand button. The accent gradient is intentionally preserved: it is
     * the helper's identity, and Material 3 leaves brand colour to the product.
     */
    static TextView primaryButton(Context context, ThemePalette palette,
                                  String label, int iconRes) {
        TextView button = text(context, label, 15, palette.onPrimary, 600, 0.01f);
        button.setGravity(Gravity.CENTER);
        button.setClickable(true);
        button.setFocusable(true);
        button.setPadding(dp(context, 18), dp(context, 13), dp(context, 18), dp(context, 13));
        button.setBackground(ripple(context,
                brandGradient(context, palette, SHAPE_FULL), 0x33FFFFFF));
        if (iconRes != 0) {
            Drawable icon = context.getDrawable(iconRes);
            if (icon != null) {
                icon.setTint(palette.onPrimary);
                button.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);
                button.setCompoundDrawablePadding(dp(context, 9));
            }
        }
        motion(button);
        return button;
    }

    /** Filled tonal button for secondary actions. */
    static MaterialButton tonalButton(Context context, ThemePalette palette,
                                      String label, int iconRes) {
        MaterialButton button = materialButton(context, palette, label,
                ButtonStyle.TONAL);
        applyButtonIcon(button, context, iconRes,
                onSecondaryContainer(palette));
        motion(button);
        return button;
    }

    /** Outlined button for low-emphasis actions. */
    static MaterialButton outlinedButton(Context context, ThemePalette palette,
                                         String label, int iconRes, int foreground) {
        MaterialButton button = materialButton(context, palette, label,
                ButtonStyle.OUTLINED);
        if (foreground != 0) {
            button.setTextColor(foreground);
        }
        applyButtonIcon(button, context, iconRes, foreground);
        motion(button);
        return button;
    }

    private static void applyButtonIcon(MaterialButton button, Context context,
                                        int iconRes, int tint) {
        if (iconRes == 0) {
            return;
        }
        Drawable icon = context.getDrawable(iconRes);
        if (icon == null) {
            return;
        }
        icon.setTint(tint);
        button.setIcon(icon);
        button.setIconGravity(MaterialButton.ICON_GRAVITY_TEXT_START);
        button.setIconPadding(dp(context, 8));
    }

    /** Borderless text button. */
    static TextView textButton(Context context, ThemePalette palette,
                               String label, int iconRes) {
        TextView button = text(context, label, 13, palette.accentText, 500, 0.01f);
        button.setGravity(Gravity.CENTER);
        button.setClickable(true);
        button.setFocusable(true);
        button.setPadding(dp(context, 12), dp(context, 10), dp(context, 12), dp(context, 10));
        button.setBackground(ripple(context, filled(context, Color.TRANSPARENT,
                SHAPE_FULL, 0, Color.TRANSPARENT), palette.ripple));
        if (iconRes != 0) {
            Drawable icon = context.getDrawable(iconRes);
            if (icon != null) {
                icon.setTint(palette.accentText);
                button.setCompoundDrawablesRelativeWithIntrinsicBounds(icon, null, null, null);
                button.setCompoundDrawablePadding(dp(context, 8));
            }
        }
        motion(button);
        return button;
    }

    /** Filled chip used for selected filters and status pills. */
    static TextView chip(Context context, ThemePalette palette, String label,
                         boolean selected) {
        int fill = selected ? secondaryContainer(palette) : surfaceContainerHigh(palette);
        int foreground = selected ? onSecondaryContainer(palette) : palette.text;
        TextView chip = text(context, label, 12, foreground, 500, 0.01f);
        chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(context, 12), dp(context, 7), dp(context, 12), dp(context, 7));
        chip.setBackground(filled(context, fill, SHAPE_FULL,
                selected ? 0 : Math.max(1, dp(context, 1)),
                selected ? fill : outlineVariant(palette)));
        return chip;
    }

    // ------------------------------------------------------------------
    // Motion
    // ------------------------------------------------------------------

    /**
     * A small expressive press response: the control contracts quickly and
     * springs back with a slight overshoot. Returning false keeps the normal
     * click and ripple behaviour intact.
     */
    static void motion(View view) {
        view.setOnTouchListener((v, event) -> {
            if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(0.97f).scaleY(0.97f)
                        .setDuration(90).setInterpolator(null).start();
            } else if (event.getActionMasked() == MotionEvent.ACTION_UP
                    || event.getActionMasked() == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f)
                        .setDuration(240)
                        .setInterpolator(new OvershootInterpolator(1.8f))
                        .start();
            }
            return false;
        });
    }

    // ------------------------------------------------------------------
    // Controls
    // ------------------------------------------------------------------

    /**
     * Styles a framework switch with a Material 3 track and thumb. A custom
     * drawable is used instead of tint lists so the switch keeps the saved
     * accent in every mode without requiring a Material components theme.
     */
    static void styleSwitch(Switch toggle, ThemePalette palette) {
        toggle.setThumbTintList(new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{palette.onPrimary, palette.muted}
        ));
        toggle.setTrackTintList(new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{palette.primaryStart, palette.secondaryBorder}
        ));
    }

    /** MaterialSwitch uses its own theme colors unless we override its tints. */
    static void styleMaterialSwitch(MaterialSwitch toggle, ThemePalette palette) {
        toggle.setThumbTintList(new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{palette.onPrimary, palette.muted}
        ));
        toggle.setTrackTintList(new ColorStateList(
                new int[][]{
                        new int[]{android.R.attr.state_checked},
                        new int[]{}
                },
                new int[]{palette.primaryStart, palette.secondaryBorder}
        ));
    }

    /** Overload for migrated screens that use the real Material switch. */
    static void styleSwitch(MaterialSwitch toggle, ThemePalette palette) {
        styleMaterialSwitch(toggle, palette);
    }

    static TextView versionBadge(Context context, ThemePalette palette, String version) {
        String label = versionBadgeLabel(version);
        boolean prerelease = !"R".equals(label);
        int foreground = prerelease
                ? palette.onPrimary
                : (palette.light ? Color.WHITE : Color.BLACK);
        TextView badge = text(context, label, 12, foreground, 700);
        badge.setGravity(Gravity.CENTER);
        badge.setIncludeFontPadding(false);
        badge.setContentDescription(context.getString(versionBadgeDescription(label)));
        GradientDrawable background = prerelease
                ? brandGradient(context, palette, 7)
                : filled(context, palette.green, 7, 0, Color.TRANSPARENT);
        badge.setBackground(background);
        return badge;
    }

    private static String versionBadgeLabel(String version) {
        String value = version == null ? "" : version.toLowerCase(java.util.Locale.US);
        if (value.contains("-rc")) {
            return "RC";
        }
        if (value.contains("-beta")) {
            return "BETA";
        }
        if (value.contains("-alpha")) {
            return "ALPHA";
        }
        return value.contains("-") ? "PRE" : "R";
    }

    private static int versionBadgeDescription(String label) {
        if ("RC".equals(label)) {
            return R.string.main_version_badge_release_candidate;
        }
        if ("BETA".equals(label)) {
            return R.string.main_version_badge_beta;
        }
        if ("ALPHA".equals(label)) {
            return R.string.main_version_badge_alpha;
        }
        if ("PRE".equals(label)) {
            return R.string.main_version_badge_prerelease;
        }
        return R.string.main_version_badge_release;
    }

    // ------------------------------------------------------------------
    // Helpers
    // ------------------------------------------------------------------

    static int dp(Context context, int value) {
        return (int) (value * context.getResources().getDisplayMetrics().density);
    }

    static int blend(int from, int to, float ratio) {
        float amount = Math.max(0f, Math.min(1f, ratio));
        return Color.rgb(
                Math.round(Color.red(from) + (Color.red(to) - Color.red(from)) * amount),
                Math.round(Color.green(from) + (Color.green(to) - Color.green(from)) * amount),
                Math.round(Color.blue(from) + (Color.blue(to) - Color.blue(from)) * amount));
    }
}
