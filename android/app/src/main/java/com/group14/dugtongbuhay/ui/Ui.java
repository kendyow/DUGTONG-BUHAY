package com.group14.dugtongbuhay.ui;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.Context;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.net.Uri;
import android.text.Editable;
import android.text.InputType;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.group14.dugtongbuhay.R;

import model.BloodType;
import model.Hospital;

/** Small helpers so every screen looks the same without repeating layout code. */
public final class Ui {

    /** An action that may fail with a message for the user. */
    public interface Action {
        void run() throws Exception;
    }

    private Ui() {
    }

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    // =====================================================================
    //  Edge-to-edge: the red header sits under the status bar
    // =====================================================================

    /**
     * Draws the app behind the status and navigation bars, then pads the header (top) and the
     * bottom view so nothing is hidden. When the keyboard opens, the bottom view can be hidden.
     */
    @SuppressWarnings("deprecation")
    public static void applySystemBars(Activity activity, View root, View top, View bottom,
            boolean hideBottomForKeyboard) {
        activity.getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                | View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR);
        final int topPadding = top.getPaddingTop();
        final int bottomPadding = bottom.getPaddingBottom();
        // A bottom inset bigger than a sixth of the screen can only be the on-screen keyboard.
        final int keyboardThreshold = activity.getResources().getDisplayMetrics().heightPixels / 6;
        root.setOnApplyWindowInsetsListener((view, insets) -> {
            int inset = insets.getSystemWindowInsetBottom();
            boolean keyboard = inset > keyboardThreshold;
            top.setPadding(top.getPaddingLeft(), topPadding + insets.getSystemWindowInsetTop(),
                    top.getPaddingRight(), top.getPaddingBottom());
            if (keyboard && hideBottomForKeyboard) {
                bottom.setVisibility(View.GONE);
                view.setPadding(insets.getSystemWindowInsetLeft(), 0, insets.getSystemWindowInsetRight(), inset);
            } else {
                bottom.setVisibility(View.VISIBLE);
                bottom.setPadding(bottom.getPaddingLeft(), bottom.getPaddingTop(),
                        bottom.getPaddingRight(), bottomPadding + inset);
                view.setPadding(insets.getSystemWindowInsetLeft(), 0, insets.getSystemWindowInsetRight(), 0);
            }
            return insets.consumeSystemWindowInsets();
        });
        root.requestApplyInsets();
    }

    // =====================================================================
    //  Building blocks
    // =====================================================================

    public static TextView section(ViewGroup parent, String title) {
        TextView label = new TextView(parent.getContext(), null, 0, R.style.Text_Section);
        label.setText(title);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.setMargins(dp(parent.getContext(), 4), dp(parent.getContext(), 22), 0,
                dp(parent.getContext(), 8));
        parent.addView(label, params);
        return label;
    }

    /** A white rounded card that stacks its children vertically. */
    public static LinearLayout card(ViewGroup parent) {
        Context context = parent.getContext();
        LinearLayout card = new LinearLayout(context, null, 0, R.style.Card);
        card.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.bottomMargin = dp(context, 10);
        parent.addView(card, params);
        return card;
    }

    public static TextView text(ViewGroup parent, String value, int style) {
        TextView view = new TextView(parent.getContext(), null, 0, style);
        view.setText(value);
        parent.addView(view, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return view;
    }

    /** A tappable row with an icon, a title, a subtitle and a chevron. */
    public static View actionRow(ViewGroup parent, int icon, String title, String subtitle,
            View.OnClickListener onClick) {
        View row = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_action, parent, false);
        ((ImageView) row.findViewById(R.id.action_icon)).setImageResource(icon);
        ((TextView) row.findViewById(R.id.action_title)).setText(title);
        TextView sub = row.findViewById(R.id.action_subtitle);
        if (subtitle == null || subtitle.isEmpty()) {
            sub.setVisibility(View.GONE);
        } else {
            sub.setText(subtitle);
        }
        if (onClick == null) {
            row.findViewById(R.id.action_chevron).setVisibility(View.GONE);
            row.setBackground(null);
        } else {
            row.setOnClickListener(onClick);
        }
        parent.addView(row);
        return row;
    }

    /** Same as {@link #actionRow}, but red, for actions such as deactivating an account. */
    public static View dangerRow(ViewGroup parent, int icon, String title, String subtitle,
            View.OnClickListener onClick) {
        View row = actionRow(parent, icon, title, subtitle, onClick);
        ((TextView) row.findViewById(R.id.action_title)).setTextColor(
                parent.getContext().getColor(R.color.status_critical));
        return row;
    }

    /** A row with a label, a description and an on/off switch. */
    public static Switch switchRow(ViewGroup parent, String title, String subtitle, boolean checked) {
        Context context = parent.getContext();
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setPadding(0, dp(context, 8), 0, dp(context, 8));

        LinearLayout texts = new LinearLayout(context);
        texts.setOrientation(LinearLayout.VERTICAL);
        TextView name = text(texts, title, R.style.Text);
        name.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
        text(texts, subtitle, R.style.Text_Caption);
        row.addView(texts, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        Switch toggle = new Switch(context);
        toggle.setChecked(checked);
        toggle.setThumbTintList(new ColorStateList(
                new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { context.getColor(R.color.primary), 0xFFF4F1F1 }));
        toggle.setTrackTintList(new ColorStateList(
                new int[][] { { android.R.attr.state_checked }, {} },
                new int[] { 0x88AA1E2D, 0xFFCFC6C7 }));
        row.addView(toggle);
        row.setOnClickListener(v -> toggle.toggle());
        parent.addView(row);
        return toggle;
    }

    /** A thin line between rows inside a card. */
    public static void divider(ViewGroup parent) {
        View line = new View(parent.getContext());
        line.setBackgroundColor(parent.getContext().getColor(R.color.divider));
        parent.addView(line, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 1));
    }

    /** A red banner with up to three numbers, used at the top of the role screens. */
    public static LinearLayout statBanner(ViewGroup parent, String[] values, String[] labels) {
        Context context = parent.getContext();
        LinearLayout banner = new LinearLayout(context);
        banner.setOrientation(LinearLayout.HORIZONTAL);
        banner.setBackgroundResource(R.drawable.bg_hero);
        banner.setElevation(dp(context, 2));
        int pad = dp(context, 14);
        banner.setPadding(pad, pad, pad, pad);
        for (int i = 0; i < values.length; i++) {
            LinearLayout box = new LinearLayout(context);
            box.setOrientation(LinearLayout.VERTICAL);
            box.setBackgroundResource(R.drawable.bg_stat);
            int inner = dp(context, 10);
            box.setPadding(inner, inner, inner, inner);
            TextView value = text(box, values[i], R.style.Text_Headline);
            value.setTextColor(context.getColor(R.color.text_on_primary));
            TextView label = text(box, labels[i], R.style.Text_Caption);
            label.setTextColor(context.getColor(R.color.text_on_primary_muted));
            label.setTextSize(12);
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            if (i > 0) {
                params.setMarginStart(dp(context, 8));
            }
            banner.addView(box, params);
        }
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        parent.addView(banner, params);
        return banner;
    }

    // =====================================================================
    //  Blood types, stock status, spinners
    // =====================================================================

    /** Fills a GridLayout with eight blood-type chips and returns them in BloodType order. */
    public static List<TextView> bloodTypeChips(GridLayout grid, BloodType selected,
            ChipListener listener) {
        Context context = grid.getContext();
        grid.removeAllViews();
        List<TextView> chips = new ArrayList<>();
        for (BloodType type : BloodType.values()) {
            TextView chip = new TextView(context);
            chip.setText(type.getLabel());
            chip.setGravity(Gravity.CENTER);
            chip.setTextSize(16);
            chip.setTypeface(android.graphics.Typeface.create("sans-serif-medium", android.graphics.Typeface.NORMAL));
            chip.setBackgroundResource(R.drawable.bg_chip);
            chip.setTextColor(context.getColorStateList(R.color.chip_text));
            chip.setSelected(type == selected);
            chip.setOnClickListener(v -> {
                for (TextView other : chips) {
                    other.setSelected(other == chip);
                }
                listener.selected(type);
            });
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED, 1f), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            params.height = dp(context, 46);
            int margin = dp(context, 4);
            params.setMargins(margin, margin, margin, margin);
            grid.addView(chip, params);
            chips.add(chip);
        }
        return chips;
    }

    public interface ChipListener {
        void selected(BloodType type);
    }

    /** Colours a pill according to the stock status, like the desktop stock board. */
    public static void styleStatus(TextView pill, Hospital.StockStatus status) {
        Context context = pill.getContext();
        int background;
        int text;
        String label;
        switch (status) {
            case OK:
                background = R.color.status_ok_bg;
                text = R.color.status_ok;
                label = "OK";
                break;
            case LOW:
                background = R.color.status_low_bg;
                text = R.color.status_low;
                label = "Low";
                break;
            case CRITICAL:
                background = R.color.status_critical_bg;
                text = R.color.status_critical;
                label = "Critical";
                break;
            default:
                background = R.color.status_out_bg;
                text = R.color.status_out;
                label = "Out";
        }
        pill.setText(label);
        pill.setTextColor(context.getColor(text));
        pill.setBackgroundTintList(ColorStateList.valueOf(context.getColor(background)));
    }

    /** Adds one stock cell per blood type to a two-column GridLayout. */
    public static void stockGrid(GridLayout grid, Hospital hospital, StockCellListener onTap) {
        Context context = grid.getContext();
        grid.removeAllViews();
        for (BloodType type : BloodType.values()) {
            View cell = LayoutInflater.from(context).inflate(R.layout.item_stock_cell, grid, false);
            ((TextView) cell.findViewById(R.id.cell_type)).setText(type.getLabel());
            int units = hospital.getUnits(type);
            ((TextView) cell.findViewById(R.id.cell_units)).setText(units + (units == 1 ? " unit" : " units"));
            styleStatus(cell.findViewById(R.id.cell_status), hospital.getStatus(type));
            if (onTap != null) {
                android.content.res.TypedArray ripple = context.obtainStyledAttributes(
                        new int[] { android.R.attr.selectableItemBackground });
                cell.setForeground(ripple.getDrawable(0));
                ripple.recycle();
                cell.setOnClickListener(v -> onTap.tapped(type));
            }
            GridLayout.LayoutParams params = new GridLayout.LayoutParams(
                    GridLayout.spec(GridLayout.UNDEFINED), GridLayout.spec(GridLayout.UNDEFINED, 1f));
            params.width = 0;
            int margin = dp(context, 4);
            params.setMargins(margin, margin, margin, margin);
            grid.addView(cell, params);
        }
    }

    public interface StockCellListener {
        void tapped(BloodType type);
    }

    public static <T> ArrayAdapter<T> spinnerAdapter(Context context, List<T> items) {
        ArrayAdapter<T> adapter = new ArrayAdapter<>(context, R.layout.item_spinner, items);
        adapter.setDropDownViewResource(R.layout.item_spinner_dropdown);
        return adapter;
    }

    public static String km(double value) {
        return String.format(Locale.US, "%.1f km", value);
    }

    // =====================================================================
    //  Messages and dialogs
    // =====================================================================

    public static void toast(Context context, String message) {
        Toast.makeText(context, message, Toast.LENGTH_SHORT).show();
    }

    public static void message(Context context, String title, String message) {
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setMessage(message)
                .setPositiveButton("OK", null)
                .show();
    }

    public static void error(Context context, String message) {
        message(context, "Something needs attention", message);
    }

    /** Runs an action, shows its error message if it fails, and saves afterwards (like ConsoleMenu). */
    public static boolean attempt(Context context, com.group14.dugtongbuhay.AppCore core, Action action) {
        boolean worked;
        try {
            action.run();
            worked = true;
        } catch (Exception e) {
            error(context, messageOf(e));
            worked = false;
        }
        String saveProblem = core.saveQuietly();
        if (saveProblem != null) {
            error(context, saveProblem);
        }
        return worked;
    }

    public static String messageOf(Exception e) {
        if (e instanceof java.io.IOException) {
            return "Could not save to storage: " + e.getMessage();
        }
        String text = e.getMessage();
        return text == null || text.isEmpty() ? e.getClass().getSimpleName() : text;
    }

    /** A non-cancellable "please wait" dialog for password hashing. */
    public static AlertDialog progress(Context context, String message) {
        LinearLayout row = new LinearLayout(context);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        int pad = dp(context, 24);
        row.setPadding(pad, pad, pad, pad);
        ProgressBar spinner = new ProgressBar(context);
        spinner.setIndeterminateTintList(ColorStateList.valueOf(context.getColor(R.color.primary)));
        row.addView(spinner, new LinearLayout.LayoutParams(dp(context, 36), dp(context, 36)));
        TextView text = new TextView(context, null, 0, R.style.Text);
        text.setText(message);
        text.setPadding(dp(context, 16), 0, 0, 0);
        row.addView(text);
        AlertDialog dialog = new AlertDialog.Builder(context).setView(row).setCancelable(false).create();
        dialog.show();
        return dialog;
    }

    /** Copies a password out of a field into a char[] and clears the field. */
    public static char[] takePassword(EditText field) {
        Editable value = field.getText();
        char[] password = new char[value.length()];
        value.getChars(0, value.length(), password, 0);
        value.clear();
        return password;
    }

    /** Same checks as InputReader.readNewPassword: 15+ characters and both fields equal. */
    public static char[] takeNewPassword(EditText field, EditText confirmation) {
        char[] password = takePassword(field);
        char[] repeated = takePassword(confirmation);
        try {
            if (password.length < 15) {
                throw new IllegalArgumentException("Use at least 15 characters for the password.");
            }
            if (!Arrays.equals(password, repeated)) {
                throw new IllegalArgumentException("The passwords did not match.");
            }
            return password;
        } catch (IllegalArgumentException e) {
            Arrays.fill(password, '\0');
            throw e;
        } finally {
            Arrays.fill(repeated, '\0');
        }
    }

    public static String phone(EditText field) {
        String phone = field.getText().toString().trim();
        if (!phone.matches("09\\d{9}")) {
            throw new IllegalArgumentException("Mobile number must be 11 digits starting with 09.");
        }
        return phone;
    }

    public static String required(EditText field, String what) {
        String value = field.getText().toString().trim();
        if (value.isEmpty()) {
            throw new IllegalArgumentException(what + " cannot be empty.");
        }
        return value;
    }

    public static int number(EditText field, String what, int min, int max) {
        int value;
        try {
            value = Integer.parseInt(field.getText().toString().trim());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(what + " must be a whole number.");
        }
        if (value < min || value > max) {
            throw new IllegalArgumentException(what + " must be from " + min + " to " + max + ".");
        }
        return value;
    }

    /** Opens a web address, for example an OpenStreetMap link. */
    public static void openUrl(Context context, String url) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
        } catch (ActivityNotFoundException e) {
            toast(context, "No browser is available on this device.");
        }
    }

    // =====================================================================
    //  Form dialogs
    // =====================================================================

    /** A vertical form that sits inside an AlertDialog. */
    public static final class Form {
        public interface Submit {
            /** Return true to close the dialog. Throw to show the message in the form. */
            boolean run(Form form) throws Exception;
        }

        private final Context context;
        private final LinearLayout layout;
        private final TextView error;
        private AlertDialog dialog;

        public Form(Context context) {
            this.context = context;
            layout = new LinearLayout(context);
            layout.setOrientation(LinearLayout.VERTICAL);
            int pad = dp(context, 22);
            layout.setPadding(pad, dp(context, 8), pad, 0);
            error = new TextView(context, null, 0, R.style.Text_Caption);
            error.setTextColor(context.getColor(R.color.status_critical));
            error.setVisibility(View.GONE);
        }

        public Form note(String text) {
            TextView view = Ui.text(layout, text, R.style.Text_Caption);
            ((LinearLayout.LayoutParams) view.getLayoutParams()).bottomMargin = dp(context, 6);
            return this;
        }

        private void label(String text) {
            TextView view = Ui.text(layout, text, R.style.Text_Label);
            LinearLayout.LayoutParams params = (LinearLayout.LayoutParams) view.getLayoutParams();
            params.topMargin = dp(context, 10);
            params.bottomMargin = dp(context, 4);
        }

        public EditText text(String label, String value, int inputType) {
            label(label);
            EditText field = new EditText(context, null, 0, R.style.Input);
            field.setInputType(inputType);
            field.setSingleLine(true);
            if (value != null) {
                field.setText(value);
            }
            layout.addView(field, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return field;
        }

        public EditText text(String label, String value) {
            return text(label, value, InputType.TYPE_CLASS_TEXT);
        }

        public EditText password(String label) {
            return text(label, null, InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_VARIATION_PASSWORD);
        }

        public EditText number(String label, int value) {
            return text(label, String.valueOf(value), InputType.TYPE_CLASS_NUMBER);
        }

        public EditText phone(String label, String value) {
            return text(label, value, InputType.TYPE_CLASS_PHONE);
        }

        public <T> Spinner choice(String label, List<T> items, int selected) {
            label(label);
            Spinner spinner = new Spinner(context);
            spinner.setBackgroundResource(R.drawable.bg_input);
            spinner.setAdapter(spinnerAdapter(context, items));
            spinner.setSelection(selected);
            layout.addView(spinner, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, dp(context, 52)));
            return spinner;
        }

        public void showError(String message) {
            error.setText(message);
            error.setVisibility(View.VISIBLE);
        }

        /** Disables the buttons while slow work runs. */
        public void setBusy(boolean busy) {
            if (dialog == null) {
                return;
            }
            Button ok = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
            Button cancel = dialog.getButton(AlertDialog.BUTTON_NEGATIVE);
            ok.setEnabled(!busy);
            ok.setText(busy ? "Please wait…" : ok.getTag() == null ? "OK" : ok.getTag().toString());
            if (cancel != null) {
                cancel.setEnabled(!busy);
            }
            dialog.setCancelable(!busy);
        }

        public void close() {
            if (dialog != null) {
                dialog.dismiss();
            }
        }

        /** Shows the form; the dialog stays open until submit returns true. */
        public AlertDialog show(String title, String okLabel, Submit submit) {
            return show(title, okLabel, submit, null, null);
        }

        /** Same as {@link #show(String, String, Submit)} with a second action button on the left. */
        public AlertDialog show(String title, String okLabel, Submit submit, String otherLabel, Submit other) {
            layout.addView(error);
            ((LinearLayout.LayoutParams) error.getLayoutParams()).topMargin = dp(context, 10);
            android.widget.ScrollView scroll = new android.widget.ScrollView(context);
            scroll.addView(layout);
            AlertDialog.Builder builder = new AlertDialog.Builder(context)
                    .setTitle(title)
                    .setView(scroll)
                    .setPositiveButton(okLabel, null)
                    .setNegativeButton("Cancel", null);
            if (otherLabel != null) {
                builder.setNeutralButton(otherLabel, null);
            }
            dialog = builder.create();
            dialog.setOnShowListener(d -> {
                Button ok = dialog.getButton(AlertDialog.BUTTON_POSITIVE);
                ok.setTag(okLabel);
                ok.setOnClickListener(v -> handle(submit));
                if (other != null) {
                    dialog.getButton(AlertDialog.BUTTON_NEUTRAL).setOnClickListener(v -> handle(other));
                }
            });
            dialog.show();
            return dialog;
        }

        private void handle(Submit submit) {
            error.setVisibility(View.GONE);
            try {
                if (submit.run(this)) {
                    dialog.dismiss();
                }
            } catch (Exception e) {
                showError(messageOf(e));
            }
        }
    }
}
