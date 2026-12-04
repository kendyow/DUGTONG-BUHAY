package com.group14.dugtongbuhay;

import android.app.Activity;
import android.app.AlertDialog;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.Arrays;

import com.group14.dugtongbuhay.ui.Ui;

/**
 * Base screen for a signed-in user. Subclasses add their sections in {@link #render}.
 * The account options shared by every role (change password, deactivate) live here,
 * just like ConsoleMenu.changePassword and ConsoleMenu.deactivateAccount.
 */
public abstract class RoleActivity extends Activity {

    public static final String EXTRA_USER_ID = "userId";

    protected AppCore core;
    protected String userId;
    protected LinearLayout content;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_role);
        Ui.applySystemBars(this, findViewById(R.id.root), findViewById(R.id.header),
                findViewById(R.id.role_scroll), false);
        core = AppCore.get();
        userId = getIntent().getStringExtra(EXTRA_USER_ID);
        if (core == null || userId == null) {
            finish();
            return;
        }
        content = findViewById(R.id.role_content);
        findViewById(R.id.role_back).setOnClickListener(v -> finish());
        findViewById(R.id.role_sign_out).setOnClickListener(v -> finish());
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (core != null && userId != null) {
            refresh();
        }
    }

    /** Rebuilds the whole screen from the current records. */
    protected final void refresh() {
        content.removeAllViews();
        try {
            render(content);
        } catch (Exception e) {
            // For example, the profile no longer exists.
            Ui.toast(this, Ui.messageOf(e));
            finish();
        }
    }

    protected abstract void render(LinearLayout content) throws Exception;

    protected void setHeader(String title, String subtitle) {
        ((TextView) findViewById(R.id.role_title)).setText(title);
        ((TextView) findViewById(R.id.role_subtitle)).setText(subtitle);
    }

    /** Runs an action, shows any error, saves, then redraws the screen. */
    protected void act(Ui.Action action) {
        Ui.attempt(this, core, action);
        refresh();
    }

    protected static String firstName(String name) {
        String trimmed = name.trim();
        int space = trimmed.indexOf(' ');
        return space > 0 ? trimmed.substring(0, space) : trimmed;
    }

    // =====================================================================
    //  Account options shared by all roles
    // =====================================================================

    protected void addAccountSection(LinearLayout content) {
        Ui.section(content, "My account");
        LinearLayout card = Ui.card(content);
        card.setPadding(card.getPaddingLeft(), Ui.dp(this, 4), card.getPaddingRight(), Ui.dp(this, 4));
        Ui.actionRow(card, R.drawable.ic_key, "Change my password", "At least 15 characters",
                v -> showChangePassword());
        Ui.divider(card);
        Ui.dangerRow(card, R.drawable.ic_power, "Deactivate my account",
                "You will be signed out and no longer receive alerts", v -> showDeactivate());
    }

    private void showChangePassword() {
        Ui.Form form = new Ui.Form(this);
        EditText current = form.password("Current password");
        EditText fresh = form.password("New password (at least 15 characters)");
        EditText confirm = form.password("Confirm new password");
        form.show("Change password", "Change", f -> {
            if (current.length() == 0) {
                throw new IllegalArgumentException("Enter your current password.");
            }
            char[] replacement = Ui.takeNewPassword(fresh, confirm);
            char[] old = Ui.takePassword(current);
            f.setBusy(true);
            core.background(this, () -> {
                try {
                    return core.accounts.changePassword(userId, old, replacement);
                } finally {
                    Arrays.fill(old, '\0');
                    Arrays.fill(replacement, '\0');
                }
            }, changed -> {
                f.setBusy(false);
                if (!changed) {
                    f.showError("Current password is incorrect.");
                    return;
                }
                core.registry.getAuditLog().record(userId, "Changed password");
                core.saveQuietly();
                f.close();
                Ui.toast(this, "Password changed.");
            }, e -> {
                f.setBusy(false);
                f.showError(Ui.messageOf(e));
            });
            return false;
        });
    }

    private void showDeactivate() {
        Ui.Form form = new Ui.Form(this);
        form.note("Your account will be deactivated and you will be signed out. "
                + "An administrator can restore it later.");
        EditText password = form.password("Current password");
        form.show("Deactivate account?", "Deactivate", f -> {
            if (password.length() == 0) {
                throw new IllegalArgumentException("Enter your current password.");
            }
            char[] secret = Ui.takePassword(password);
            f.setBusy(true);
            core.background(this, () -> {
                try {
                    return core.accounts.deactivate(userId, secret);
                } finally {
                    Arrays.fill(secret, '\0');
                }
            }, done -> {
                f.setBusy(false);
                if (!done) {
                    f.showError("Current password is incorrect.");
                    return;
                }
                core.registry.getAuditLog().record(userId, "Deactivated account");
                core.saveQuietly();
                f.close();
                new AlertDialog.Builder(this)
                        .setTitle("Account deactivated")
                        .setMessage("You are now signed out.")
                        .setCancelable(false)
                        .setPositiveButton("OK", (d, w) -> finish())
                        .show();
            }, e -> {
                f.setBusy(false);
                f.showError(Ui.messageOf(e));
            });
            return false;
        });
    }
}
