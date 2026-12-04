package com.group14.dugtongbuhay;

import android.app.AlertDialog;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;

import com.group14.dugtongbuhay.ui.Ui;

import exception.DataStorageException;
import model.BloodRequest;
import model.Donation;
import model.Donor;
import model.HospitalStaff;
import model.Plasma;
import model.Platelets;
import model.WholeBlood;
import service.BalancedMatch;
import service.MatchingService;

/** The donor menu from ConsoleMenu.donorMenu, as one scrolling screen. */
public class DonorActivity extends RoleActivity {

    private static final DateTimeFormatter WHEN = DateTimeFormatter.ofPattern("MMM d, h:mm a", Locale.US);
    private final MatchingService matching = new MatchingService(new BalancedMatch());

    @Override
    protected void render(LinearLayout content) throws Exception {
        Donor donor = core.registry.findDonor(userId);
        LocalDate today = LocalDate.now();
        setHeader("Hi, " + firstName(donor.getName()), "Donor " + donor.getId());

        // ---- Profile ----
        LinearLayout profile = Ui.card(content);
        LinearLayout top = new LinearLayout(this);
        top.setOrientation(LinearLayout.HORIZONTAL);
        top.setGravity(Gravity.CENTER_VERTICAL);
        TextView badge = new TextView(this, null, 0, R.style.Text_Headline);
        badge.setText(donor.getBloodType().getLabel());
        badge.setGravity(Gravity.CENTER);
        badge.setTextColor(getColor(R.color.primary));
        badge.setBackgroundResource(R.drawable.bg_circle);
        top.addView(badge, new LinearLayout.LayoutParams(Ui.dp(this, 64), Ui.dp(this, 64)));
        LinearLayout who = new LinearLayout(this);
        who.setOrientation(LinearLayout.VERTICAL);
        who.setPadding(Ui.dp(this, 14), 0, 0, 0);
        Ui.text(who, donor.getName(), R.style.Text_Title);
        Ui.text(who, donor.getId() + "  ·  " + donor.getLocation().getName(), R.style.Text_Caption);
        Ui.text(who, "Mobile " + donor.getContactNumber(), R.style.Text_Caption);
        top.addView(who, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        profile.addView(top);

        LinearLayout facts = new LinearLayout(this);
        facts.setOrientation(LinearLayout.HORIZONTAL);
        facts.setPadding(0, Ui.dp(this, 16), 0, 0);
        boolean canDonate = donor.canDonate(today);
        addFact(facts, canDonate ? "Yes" : "Not yet", "Can donate today",
                canDonate ? R.color.status_ok : R.color.status_low);
        addFact(facts, donor.getNextEligibleDate(today).toString(), "Next eligible", R.color.text);
        addFact(facts, String.format(Locale.US, "%.2f", donor.getReliabilityScore()), "Reliability", R.color.text);
        profile.addView(facts);

        // ---- Requests waiting for this donor's answer ----
        List<BloodRequest> waiting = DonorReplies.waitingFor(core.registry, donor);
        if (!waiting.isEmpty()) {
            Ui.section(content, "Needs your answer (" + waiting.size() + ")");
            for (BloodRequest request : waiting) {
                addInvitation(content, donor, request);
            }
        }

        // ---- Availability ----
        Ui.section(content, "Availability");
        LinearLayout availability = Ui.card(content);
        availability.setPadding(availability.getPaddingLeft(), Ui.dp(this, 6),
                availability.getPaddingRight(), Ui.dp(this, 6));
        Switch consent = Ui.switchRow(availability, "Receive emergency alerts",
                "Hospitals see your contact details only after you accept a request", donor.hasConsented());
        consent.setOnCheckedChangeListener((button, on) -> act(() -> {
            if (on) {
                donor.giveConsent();
                core.registry.getAuditLog().record(donor.getId(), "Gave consent");
                Ui.toast(this, "Thank you! You may now receive emergency alerts.");
            } else {
                donor.withdrawConsent();
                core.registry.removePendingAlerts(donor);
                core.registry.getAuditLog().record(donor.getId(), "Withdrew consent");
                Ui.toast(this, "Consent withdrawn. You will not receive alerts.");
            }
        }));
        Ui.divider(availability);
        Switch healthy = Ui.switchRow(availability, "I am well and fit to donate",
                "Turn off while you are sick or taking medicine", donor.isHealthyToDonate());
        healthy.setOnCheckedChangeListener((button, on) -> act(() -> {
            donor.setHealthyToDonate(on);
            core.registry.getAuditLog().record(donor.getId(), "Updated health status");
        }));

        // ---- Alert messages (kept until the app closes) ----
        List<String> inbox = donor.getInbox();
        Ui.section(content, "Alert messages (" + inbox.size() + ")");
        LinearLayout alerts = Ui.card(content);
        if (inbox.isEmpty()) {
            Ui.text(alerts, donor.hasConsented()
                    ? "No alerts yet. Hospitals near you will appear here when they need your blood type."
                    : "Turn on emergency alerts above to be included in hospital requests.", R.style.Text_Caption);
        } else {
            for (int i = inbox.size() - 1; i >= 0; i--) {
                Ui.actionRow(alerts, R.drawable.ic_bell, inbox.get(i), null, null);
                if (i > 0) {
                    Ui.divider(alerts);
                }
            }
        }

        // ---- Donations ----
        Ui.section(content, "Donation history");
        LinearLayout history = Ui.card(content);
        List<Donation> donations = donor.getDonationHistory();
        if (donations.isEmpty()) {
            Ui.text(history, "No donations recorded yet.", R.style.Text_Caption);
        }
        for (Donation donation : donations) {
            Ui.actionRow(history, R.drawable.ic_drop, donation.getTypeName() + " on " + donation.getDonationDate(),
                    "Next eligible: " + donation.computeNextEligibleDate(), null);
            Ui.divider(history);
        }
        Ui.actionRow(history, R.drawable.ic_add, "Record a donation", "Whole blood, platelets or plasma",
                v -> showRecordDonation(donor));

        // ---- Profile and account ----
        Ui.section(content, "Profile");
        LinearLayout edit = Ui.card(content);
        edit.setPadding(edit.getPaddingLeft(), Ui.dp(this, 4), edit.getPaddingRight(), Ui.dp(this, 4));
        Ui.actionRow(edit, R.drawable.ic_edit, "Edit my name and mobile number", null, v -> showEditProfile(donor));
        addAccountSection(content);
    }

    /** A card for one hospital request with Decline and Accept buttons. */
    private void addInvitation(LinearLayout content, Donor donor, BloodRequest request) {
        LinearLayout card = Ui.card(content);
        card.setBackgroundResource(R.drawable.bg_card_highlight);
        TextView urgency = Ui.text(card, request.getUrgency().toString(), R.style.Text_Section);
        urgency.setTextColor(getColor(R.color.primary));
        TextView title = Ui.text(card, request.getHospitalName() + " needs " + request.getBloodTypeNeeded()
                + " blood", R.style.Text_Title);
        title.setPadding(0, Ui.dp(this, 4), 0, 0);
        int units = request.getUnitsNeeded();
        Ui.text(card, units + (units == 1 ? " unit" : " units") + "  ·  request " + request.getRequestId()
                + "  ·  " + Ui.km(donor.getLocation().distanceKmTo(request.getHospitalLocation())) + " away",
                R.style.Text_Caption);
        LocalDateTime now = LocalDateTime.now();
        String window = request.isExpired(now)
                ? "The reply window has passed, but the hospital may still need help."
                : "Please reply by " + request.getExpiryTime().format(WHEN) + ".";
        Ui.text(card, window, R.style.Text_Caption);

        LinearLayout buttons = new LinearLayout(this);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setPadding(0, Ui.dp(this, 12), 0, 0);
        Button decline = new Button(this, null, 0, R.style.Button_Outline);
        decline.setText("Decline");
        Button accept = new Button(this, null, 0, R.style.Button_Primary);
        accept.setText("Accept");
        LinearLayout.LayoutParams left = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        LinearLayout.LayoutParams right = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        right.setMarginStart(Ui.dp(this, 10));
        buttons.addView(decline, left);
        buttons.addView(accept, right);
        card.addView(buttons);

        accept.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Accept " + request.getRequestId() + "?")
                .setMessage(request.getHospitalName() + " will receive your name and mobile number ("
                        + donor.getContactNumber() + ") so they can contact you.")
                .setPositiveButton("Accept", (d, w) -> respond(donor, request, true))
                .setNegativeButton("Cancel", null)
                .show());
        decline.setOnClickListener(v -> new AlertDialog.Builder(this)
                .setTitle("Decline " + request.getRequestId() + "?")
                .setMessage(request.getHospitalName() + " will be told that you can't help this time. "
                        + "Your contact details are not shared.")
                .setPositiveButton("Decline", (d, w) -> respond(donor, request, false))
                .setNegativeButton("Cancel", null)
                .show());
    }

    /** Same steps as the staff's "Record a donor's reply", but started by the donor. */
    private void respond(Donor donor, BloodRequest request, boolean accepted) {
        act(() -> {
            HospitalStaff staff = DonorReplies.staffFor(core.registry, request);
            // Updates reliability and, when accepted, sends the donor's contact to the staff inbox.
            matching.recordResponse(donor, staff, request, accepted);
            if (!accepted) {
                staff.receiveAlert("Donor " + donor.getId() + " (" + donor.getName() + ") declined "
                        + request.getRequestId() + ".");
            }
            core.registry.removeAlerted(request.getRequestId(), donor);
            core.registry.getAuditLog().record(donor.getId(), DonorReplies.auditText(donor, request, accepted));
            Notifier.notifyStaff(this,
                    (accepted ? "Donor accepted " : "Donor declined ") + request.getRequestId(),
                    donor.getId() + " " + donor.getName() + (accepted
                            ? " can donate " + request.getBloodTypeNeeded() + ". Contact: " + donor.getContactNumber()
                            : " cannot donate for this request.")
                            + " (" + request.getHospitalName() + ")");
            Ui.toast(this, accepted
                    ? "Thank you! " + request.getHospitalName() + " will contact you."
                    : "Reply sent. Thank you for letting them know.");
        });
    }

    private void addFact(LinearLayout row, String value, String label, int color) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        TextView big = Ui.text(box, value, R.style.Text_Title);
        big.setTextColor(getColor(color));
        Ui.text(box, label, R.style.Text_Caption).setTextSize(12);
        row.addView(box, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
    }

    private void showRecordDonation(Donor donor) {
        Ui.Form form = new Ui.Form(this);
        Spinner type = form.choice("Donation type", Arrays.asList("Whole Blood", "Platelets", "Plasma"), 0);
        EditText daysAgo = form.number("How many days ago? (0 to 365)", 0);
        form.show("Record a donation", "Save", f -> {
            int days = Ui.number(daysAgo, "Days ago", 0, 365);
            LocalDate date = LocalDate.now().minusDays(days);
            Donation donation;
            switch (type.getSelectedItemPosition()) {
                case 0:
                    donation = new WholeBlood(date);
                    break;
                case 1:
                    donation = new Platelets(date);
                    break;
                default:
                    donation = new Plasma(date);
            }
            donor.recordDonation(donation);
            core.registry.getAuditLog().record(donor.getId(), "Recorded " + donation.getTypeName());
            core.save();
            Ui.toast(this, "Saved: " + donation.getTypeName());
            refresh();
            return true;
        });
    }

    /** Same steps as ConsoleMenu.editDonorProfile, including the undo if saving fails. */
    private void showEditProfile(Donor donor) {
        Ui.Form form = new Ui.Form(this);
        EditText name = form.text("Full name", donor.getName());
        EditText phone = form.phone("Mobile number (09XXXXXXXXX)", donor.getContactNumber());
        form.show("Edit profile", "Save", f -> {
            String newName = Ui.required(name, "Name");
            String newPhone = Ui.phone(phone);
            String previousName = donor.getName();
            String previousPhone = donor.getContactNumber();
            core.registry.updateDonorProfile(donor, newName, newPhone);
            try {
                core.save();
            } catch (DataStorageException e) {
                core.registry.updateDonorProfile(donor, previousName, previousPhone);
                throw e;
            }
            core.registry.getAuditLog().record(donor.getId(), "Updated profile");
            core.saveQuietly();
            Ui.toast(this, "Profile updated.");
            refresh();
            return true;
        });
    }
}
