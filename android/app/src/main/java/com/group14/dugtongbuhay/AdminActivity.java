package com.group14.dugtongbuhay;

import android.app.AlertDialog;
import android.text.InputType;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;

import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import com.group14.dugtongbuhay.ui.Ui;

import exception.DataStorageException;
import model.Admin;
import model.BloodRequest;
import model.Donor;
import model.Hospital;
import model.HospitalStaff;

/** The admin menu from ConsoleMenu.adminMenu, as one scrolling screen. */
public class AdminActivity extends RoleActivity {

    @Override
    protected void render(LinearLayout content) throws Exception {
        Admin admin = core.registry.findAdmin(userId);
        setHeader("Hi, " + firstName(admin.getName()), "Administrator " + admin.getId());

        // ---- Summary (ConsoleMenu.showSummary) ----
        int consenting = 0;
        for (Donor donor : core.registry.getDonors()) {
            if (donor.hasConsented()) {
                consenting++;
            }
        }
        int open = 0;
        for (BloodRequest request : core.registry.getRequests()) {
            if (request.getStatus() == BloodRequest.Status.OPEN) {
                open++;
            }
        }
        Ui.statBanner(content,
                new String[] { core.registry.getDonors().size() + "", consenting + "",
                        open + "/" + core.registry.getRequests().size() },
                new String[] { "donors", "consenting", "open requests" });

        // ---- Accounts ----
        Ui.section(content, "Accounts");
        LinearLayout accounts = Ui.card(content);
        accounts.setPadding(accounts.getPaddingLeft(), Ui.dp(this, 4), accounts.getPaddingRight(), Ui.dp(this, 4));
        Ui.actionRow(accounts, R.drawable.ic_hospital, "Create a hospital staff account",
                "New profile and password for an existing hospital", v -> showCreateStaff(admin));
        Ui.divider(accounts);
        Ui.actionRow(accounts, R.drawable.ic_key, "Complete staff password setup",
                "First password for an existing staff profile", v -> showCompleteStaffSetup(admin));
        Ui.divider(accounts);
        Ui.actionRow(accounts, R.drawable.ic_shield, "Deactivate or restore an account",
                "Any donor or staff account except your own", v -> showAccountStatus(admin));
        Ui.divider(accounts);
        Ui.actionRow(accounts, R.drawable.ic_list, "Audit log",
                core.registry.getAuditLog().getEntries().size() + " recorded actions", v -> showAuditLog());

        // ---- Donors (ConsoleMenu.listDonors) ----
        Ui.section(content, "Donors  ·  tap for privacy requests");
        LinearLayout donors = Ui.card(content);
        donors.setPadding(donors.getPaddingLeft(), Ui.dp(this, 4), donors.getPaddingRight(), Ui.dp(this, 4));
        LocalDate today = LocalDate.now();
        List<Donor> list = core.registry.getDonors();
        for (int i = 0; i < list.size(); i++) {
            Donor donor = list.get(i);
            String status = (donor.isAccountActive() ? "" : "deactivated  ·  ")
                    + (donor.hasConsented() ? "consents" : "no consent") + "  ·  "
                    + (donor.canDonate(today) ? "eligible today" : "not eligible today");
            Ui.actionRow(donors, R.drawable.ic_person, donor.getId() + "  ·  " + donor.getName()
                    + "  ·  " + donor.getBloodType(), status, v -> showDonorOptions(admin, donor));
            if (i < list.size() - 1) {
                Ui.divider(donors);
            }
        }

        addAccountSection(content);
    }

    // =====================================================================
    //  Donor privacy request (ConsoleMenu.withdrawConsentFor)
    // =====================================================================

    private void showDonorOptions(Admin admin, Donor donor) {
        if (!donor.hasConsented()) {
            Ui.message(this, donor.getName(), donor.getId() + " is not receiving alerts. Nothing to withdraw.");
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("Withdraw consent for " + donor.getName() + "?")
                .setMessage("Use this for a privacy request. The donor will stop receiving alerts and "
                        + "pending invitations will be removed.")
                .setPositiveButton("Withdraw consent", (d, w) -> act(() -> {
                    admin.forceWithdrawConsent(donor);
                    core.registry.removePendingAlerts(donor);
                    core.registry.getAuditLog().record(admin.getId(), "Withdrew consent of " + donor.getId());
                    Ui.toast(this, "Consent withdrawn for " + donor.getName() + ".");
                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void showAuditLog() {
        List<String> entries = core.registry.getAuditLog().getEntries();
        StringBuilder text = new StringBuilder();
        for (int i = entries.size() - 1; i >= 0; i--) {
            text.append(entries.get(i)).append('\n');
        }
        Ui.message(this, "Audit log (newest first)", entries.isEmpty() ? "Audit log is empty." : text.toString().trim());
    }

    // =====================================================================
    //  Staff accounts (ConsoleMenu.createStaffAccount / completeStaffSetup)
    // =====================================================================

    private boolean idInUse(String id) {
        return core.registry.getDonors().stream().anyMatch(user -> user.getId().equalsIgnoreCase(id))
                || core.registry.getStaff().stream().anyMatch(user -> user.getId().equalsIgnoreCase(id))
                || core.registry.getAdmins().stream().anyMatch(user -> user.getId().equalsIgnoreCase(id));
    }

    private boolean isAdminPassword(Admin admin, char[] password) {
        return core.accounts.login(admin.getId(), password).filter(login -> "Admin".equals(login.role())).isPresent();
    }

    private void showCreateStaff(Admin admin) {
        List<Hospital> hospitals = core.registry.getHospitals();
        List<String> hospitalNames = new ArrayList<>();
        for (Hospital hospital : hospitals) {
            hospitalNames.add(hospital.getName());
        }
        Ui.Form form = new Ui.Form(this);
        EditText id = form.text("New staff account ID (for example S003)", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        EditText name = form.text("Staff full name", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_WORDS);
        EditText phone = form.phone("Mobile number (09XXXXXXXXX)", null);
        Spinner hospital = form.choice("Hospital", hospitalNames, 0);
        EditText adminPassword = form.password("Your administrator password");
        EditText staffPassword = form.password("Staff password (at least 15 characters)");
        EditText confirm = form.password("Confirm staff password");

        form.show("New staff account", "Create", f -> {
            String newId = Ui.required(id, "Account ID");
            String fullName = Ui.required(name, "Name");
            String mobile = Ui.phone(phone);
            Hospital chosen = hospitals.get(hospital.getSelectedItemPosition());
            if (idInUse(newId)) {
                throw new IllegalArgumentException("That account ID is already in use.");
            }
            if (adminPassword.length() == 0) {
                throw new IllegalArgumentException("Enter your administrator password.");
            }
            char[] password = Ui.takeNewPassword(staffPassword, confirm);
            char[] secret = Ui.takePassword(adminPassword);
            // Build the profile now so its own checks (name, phone) run before any slow work.
            HospitalStaff staff = new HospitalStaff(newId, fullName, mobile, chosen.getName(), chosen.getLocation());
            f.setBusy(true);
            core.background(this, () -> {
                try {
                    if (!isAdminPassword(admin, secret)) {
                        return "Administrator verification failed.";
                    }
                    core.registry.addStaff(staff);
                    core.save();
                    try {
                        core.accounts.enroll(staff.getId(), password);
                    } catch (IOException e) {
                        throw new DataStorageException("Staff profile " + staff.getId()
                                + " was saved, but its password could not be saved. Use account setup to complete it.");
                    }
                    core.registry.getAuditLog().record(admin.getId(), "Created staff account " + staff.getId());
                    core.save();
                    return null;
                } finally {
                    Arrays.fill(secret, '\0');
                    Arrays.fill(password, '\0');
                }
            }, problem -> {
                f.setBusy(false);
                if (problem != null) {
                    f.showError(problem);
                    return;
                }
                f.close();
                Ui.message(this, "Staff account created", staff.getId() + " can now sign in as hospital staff.");
                refresh();
            }, e -> {
                f.setBusy(false);
                f.showError(Ui.messageOf(e));
                refresh();
            });
            return false;
        });
    }

    private void showCompleteStaffSetup(Admin admin) {
        Ui.Form form = new Ui.Form(this);
        EditText id = form.text("Existing staff account ID", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        EditText adminPassword = form.password("Your administrator password");
        EditText staffPassword = form.password("Staff password (at least 15 characters)");
        EditText confirm = form.password("Confirm staff password");
        form.show("Complete staff setup", "Save", f -> {
            HospitalStaff staff = core.registry.findStaff(Ui.required(id, "Account ID"));
            if (adminPassword.length() == 0) {
                throw new IllegalArgumentException("Enter your administrator password.");
            }
            char[] password = Ui.takeNewPassword(staffPassword, confirm);
            char[] secret = Ui.takePassword(adminPassword);
            f.setBusy(true);
            core.background(this, () -> {
                try {
                    if (!isAdminPassword(admin, secret)) {
                        return "Administrator verification failed.";
                    }
                    core.accounts.enroll(staff.getId(), password);
                    core.registry.getAuditLog().record(admin.getId(), "Completed staff account setup " + staff.getId());
                    core.save();
                    return null;
                } finally {
                    Arrays.fill(secret, '\0');
                    Arrays.fill(password, '\0');
                }
            }, problem -> {
                f.setBusy(false);
                if (problem != null) {
                    f.showError(problem);
                    return;
                }
                f.close();
                Ui.message(this, "Setup completed", staff.getId() + " can now sign in.");
                refresh();
            }, e -> {
                f.setBusy(false);
                f.showError(Ui.messageOf(e));
            });
            return false;
        });
    }

    // =====================================================================
    //  Account status (ConsoleMenu.manageAccountStatus)
    // =====================================================================

    private void showAccountStatus(Admin admin) {
        Ui.Form form = new Ui.Form(this);
        EditText target = form.text("Account ID", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        Spinner change = form.choice("Change", Arrays.asList("Deactivate the account", "Restore the account"), 0);
        EditText adminPassword = form.password("Your administrator password");
        form.show("Account status", "Apply", f -> {
            String accountId = Ui.required(target, "Account ID");
            boolean restore = change.getSelectedItemPosition() == 1;
            if (adminPassword.length() == 0) {
                throw new IllegalArgumentException("Enter your administrator password.");
            }
            char[] secret = Ui.takePassword(adminPassword);
            f.setBusy(true);
            core.background(this, () -> {
                try {
                    return core.accounts.setAccountActive(admin.getId(), secret, accountId, restore);
                } finally {
                    Arrays.fill(secret, '\0');
                }
            }, changed -> {
                f.setBusy(false);
                if (!changed) {
                    f.showError("Administrator verification failed.");
                    return;
                }
                core.registry.getAuditLog().record(admin.getId(), (restore ? "Restored " : "Deactivated ") + accountId);
                core.saveQuietly();
                f.close();
                Ui.toast(this, restore ? "Account restored." : "Account deactivated.");
                refresh();
            }, e -> {
                f.setBusy(false);
                f.showError(Ui.messageOf(e));
            });
            return false;
        });
    }
}
