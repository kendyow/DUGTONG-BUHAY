package com.group14.dugtongbuhay;

import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.text.InputType;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import java.time.LocalDate;
import java.time.Month;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

import com.group14.dugtongbuhay.ui.Ui;

import model.BloodRequest;
import model.BloodType;
import model.Donor;
import model.Hospital;
import model.HospitalStaff;
import model.UrgencyLevel;
import service.BalancedMatch;
import service.DonorReplies;
import service.MatchingService;
import service.MostReliableFirst;
import service.NearestFirst;

/** The hospital staff menu from ConsoleMenu.staffMenu, as one scrolling screen. */
public class StaffActivity extends RoleActivity {

    private final MatchingService matching = new MatchingService(new BalancedMatch());

    @Override
    protected void render(LinearLayout content) throws Exception {
        HospitalStaff staff = core.registry.findStaff(userId);
        Hospital hospital = core.registry.findHospitalByName(staff.getHospitalName());
        setHeader("Hi, " + firstName(staff.getName()), hospital.getName());
        List<BloodRequest> open = core.registry.getOpenRequestsFor(hospital.getName());

        Ui.statBanner(content,
                new String[] { String.valueOf(hospital.getTotalUnits()), String.valueOf(open.size()),
                        String.valueOf(hospital.getLowStockTypes().size()) },
                new String[] { "units in stock", "open requests", "types low" });

        // ---- Donor replies for requests that are still open (saved in the audit log) ----
        // Replies for fulfilled or cancelled requests are listed in Request history instead.
        List<DonorReplies.Reply> replies = DonorReplies.forHospital(core.registry, hospital.getName());
        int seen = Math.min(seenReplies(), replies.size());
        Set<String> removed = removedReplies();
        List<Integer> visible = new ArrayList<>();          // positions in replies, newest first
        for (int i = replies.size() - 1; i >= 0 && visible.size() < MAX_REPLIES; i--) {
            DonorReplies.Reply reply = replies.get(i);
            if (reply.requestOpen && !removed.contains(replyKey(reply))) {
                visible.add(i);
            }
        }
        if (!visible.isEmpty()) {
            int fresh = 0;
            for (int i : visible) {
                if (i >= seen) {
                    fresh++;
                }
            }
            Ui.section(content, fresh > 0 ? "Donor replies  ·  " + fresh + " new" : "Donor replies");
            LinearLayout list = Ui.card(content);
            if (fresh > 0) {
                list.setBackgroundResource(R.drawable.bg_card_highlight);
            }
            list.setPadding(list.getPaddingLeft(), Ui.dp(this, 4), list.getPaddingRight(), Ui.dp(this, 4));
            for (int n = 0; n < visible.size(); n++) {
                int i = visible.get(n);
                DonorReplies.Reply reply = replies.get(i);
                Donor donor = findDonor(reply.donorId);
                String who = reply.donorId + (donor == null ? "" : " " + donor.getName());
                String detail = (i >= seen ? "NEW  ·  " : "") + reply.time
                        + (reply.accepted && donor != null ? "  ·  Contact " + donor.getContactNumber() : "")
                        + "  ·  tap to remove";
                // Tapping a reply only removes it from this list (no pop-up). It stays in Request history.
                View row = Ui.actionRow(list, reply.accepted ? R.drawable.ic_check : R.drawable.ic_close,
                        who + (reply.accepted ? " accepted " : " declined ") + reply.requestId, detail,
                        v -> removeReply(reply));
                row.findViewById(R.id.action_chevron).setVisibility(View.GONE);
                ImageView icon = row.findViewById(R.id.action_icon);
                icon.setImageTintList(ColorStateList.valueOf(getColor(
                        reply.accepted ? R.color.status_ok : R.color.status_critical)));
                icon.setBackgroundTintList(ColorStateList.valueOf(getColor(
                        reply.accepted ? R.color.status_ok_bg : R.color.status_critical_bg)));
                if (i >= seen) {
                    ((TextView) row.findViewById(R.id.action_subtitle)).setTextColor(getColor(R.color.primary));
                }
                if (n < visible.size() - 1) {
                    Ui.divider(list);
                }
            }
        }

        // ---- Requests ----
        Ui.section(content, "Blood requests");
        Button post = new Button(this, null, 0, R.style.Button_Primary);
        post.setText("Post a blood request and find donors");
        LinearLayout.LayoutParams postParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT);
        postParams.bottomMargin = Ui.dp(this, 10);
        content.addView(post, postParams);
        post.setOnClickListener(v -> showPostRequest(staff));

        LinearLayout requests = Ui.card(content);
        requests.setPadding(requests.getPaddingLeft(), Ui.dp(this, 4), requests.getPaddingRight(), Ui.dp(this, 4));
        if (open.isEmpty()) {
            Ui.actionRow(requests, R.drawable.ic_check, "No open requests",
                    "Requests you post will appear here", null);
        }
        for (BloodRequest request : open) {
            int waiting = consentingWaiting(request).size();
            Ui.actionRow(requests, R.drawable.ic_drop,
                    request.getRequestId() + "  ·  " + request.getBloodTypeNeeded() + " × " + request.getUnitsNeeded()
                            + "  ·  " + request.getUrgency(),
                    "Patient " + request.getPatientCode() + "  ·  " + waiting
                            + (waiting == 1 ? " donor waiting to reply" : " donors waiting to reply"),
                    v -> showRequestOptions(staff, hospital, request));
            Ui.divider(requests);
        }
        Ui.actionRow(requests, R.drawable.ic_list, "Request history", "All requests from this hospital",
                v -> showHistory(hospital));

        // ---- Stock ----
        Ui.section(content, "Stock board  ·  tap a type to update");
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(2);
        content.addView(grid, new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT));
        Ui.stockGrid(grid, hospital, type -> showStockChange(staff, hospital, type));

        // ---- Tools ----
        Ui.section(content, "Tools");
        LinearLayout tools = Ui.card(content);
        tools.setPadding(tools.getPaddingLeft(), Ui.dp(this, 4), tools.getPaddingRight(), Ui.dp(this, 4));
        Ui.actionRow(tools, R.drawable.ic_trend, "Shortage forecast", "Projected stock for this month",
                v -> showForecast(hospital));
        Ui.divider(tools);
        Ui.actionRow(tools, R.drawable.ic_bell, "My inbox (" + staff.getInbox().size() + ")",
                "Donor acceptances and their contact numbers", v -> showInbox(staff));

        addAccountSection(content);
    }

    // =====================================================================
    //  New donor replies: pop-up when the screen opens, remembered per staff account
    // =====================================================================

    private static final int MAX_REPLIES = 10;

    @Override
    protected void onResume() {
        super.onResume();
        if (core != null && userId != null) {
            showNewReplies();
        }
    }

    private SharedPreferences prefs() {
        return getSharedPreferences("donor_replies", MODE_PRIVATE);
    }

    private int seenReplies() {
        return prefs().getInt("seen_" + userId, 0);
    }

    private void showNewReplies() {
        HospitalStaff staff;
        try {
            staff = core.registry.findStaff(userId);
        } catch (Exception e) {
            return;
        }
        List<DonorReplies.Reply> replies = DonorReplies.forHospital(core.registry, staff.getHospitalName());
        int seen = Math.min(seenReplies(), replies.size());
        if (seen == replies.size()) {
            return;
        }
        StringBuilder text = new StringBuilder();
        for (int i = replies.size() - 1; i >= seen; i--) {
            DonorReplies.Reply reply = replies.get(i);
            Donor donor = findDonor(reply.donorId);
            text.append(reply.accepted ? "✔ " : "✖ ").append(reply.donorId);
            if (donor != null) {
                text.append(' ').append(donor.getName());
            }
            text.append(reply.accepted ? " accepted " : " declined ").append(reply.requestId);
            if (reply.accepted && donor != null) {
                text.append("\n    Contact: ").append(donor.getContactNumber());
            }
            text.append("\n\n");
        }
        // Mark as seen when the pop-up is closed, so the NEW labels stay visible until then.
        int total = replies.size();
        new AlertDialog.Builder(this)
                .setTitle((total - seen) == 1 ? "New donor reply" : (total - seen) + " new donor replies")
                .setMessage(text.toString().trim())
                .setPositiveButton("OK", null)
                .setOnDismissListener(d -> {
                    prefs().edit().putInt("seen_" + userId, total).apply();
                    refresh();
                })
                .show();
    }

    private Donor findDonor(String id) {
        try {
            return core.registry.findDonor(id);
        } catch (Exception e) {
            return null;
        }
    }

    /** Replies this staff member has removed from the Donor replies list. */
    private Set<String> removedReplies() {
        return new HashSet<>(prefs().getStringSet("removed_" + userId, new HashSet<>()));
    }

    private static String replyKey(DonorReplies.Reply reply) {
        return reply.time + "|" + reply.donorId + "|" + reply.requestId + "|" + reply.accepted;
    }

    private void removeReply(DonorReplies.Reply reply) {
        Set<String> removed = removedReplies();
        removed.add(replyKey(reply));
        prefs().edit().putStringSet("removed_" + userId, removed).apply();
        refresh();
    }

    private List<Donor> consentingWaiting(BloodRequest request) {
        List<Donor> waiting = core.registry.getAlerted(request.getRequestId());
        waiting.removeIf(donor -> !donor.hasConsented());
        return waiting;
    }

    // =====================================================================
    //  Stock (ConsoleMenu.changeStock)
    // =====================================================================

    private void showStockChange(HospitalStaff staff, Hospital hospital, BloodType type) {
        Ui.Form form = new Ui.Form(this);
        form.note(type + " now: " + hospital.getUnits(type) + " unit(s), " + hospital.getStatus(type) + ".");
        EditText units = form.number("Units (1 to 100)", 1);
        form.show("Update " + type + " stock", "Add received", f -> {
            int amount = Ui.number(units, "Units", 1, 100);
            hospital.addUnits(type, amount);
            core.registry.getAuditLog().record(staff.getId(), "Added " + amount + " x " + type);
            core.save();
            Ui.toast(this, type + " now: " + hospital.getUnits(type));
            refresh();
            return true;
        }, "Use for patient", f -> {
            int amount = Ui.number(units, "Units", 1, 100);
            hospital.useUnits(type, amount); // may throw IllegalStateException
            core.registry.getAuditLog().record(staff.getId(), "Used " + amount + " x " + type);
            core.save();
            Ui.toast(this, type + " now: " + hospital.getUnits(type));
            refresh();
            return true;
        });
    }

    // =====================================================================
    //  Post a request and rank donors (ConsoleMenu.postRequestAndMatch)
    // =====================================================================

    private void showPostRequest(HospitalStaff staff) {
        Ui.Form form = new Ui.Form(this);
        form.note("Use a patient CODE, never a real name.");
        EditText code = form.text("Patient code (for example PT-0042)", null,
                InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        List<String> typeLabels = new ArrayList<>();
        for (BloodType type : BloodType.values()) {
            typeLabels.add(type.getLabel());
        }
        Spinner type = form.choice("Blood type needed", typeLabels, 0);
        EditText units = form.number("Units needed (1 to 10)", 1);
        List<String> urgencyLabels = new ArrayList<>();
        for (UrgencyLevel level : UrgencyLevel.values()) {
            urgencyLabels.add(String.format(Locale.US, "%s  ·  %.0f km  ·  reply within %d min",
                    level, level.getSearchRadiusKm(), level.getResponseWindowMinutes()));
        }
        Spinner urgency = form.choice("Urgency", urgencyLabels, 1);
        Spinner strategy = form.choice("Rank donors by",
                Arrays.asList("Balanced (recommended)", "Nearest first", "Most reliable first"), 0);

        form.show("New blood request", "Post and find donors", f -> {
            String patient = Ui.required(code, "Patient code");
            BloodType needed = BloodType.values()[type.getSelectedItemPosition()];
            int count = Ui.number(units, "Units needed", 1, 10);
            UrgencyLevel level = UrgencyLevel.values()[urgency.getSelectedItemPosition()];

            BloodRequest request = staff.postRequest(patient, needed, count, level);
            core.registry.addRequest(request);
            core.registry.getAuditLog().record(staff.getId(), "Posted " + request.getRequestId()
                    + " (" + needed + ", " + level + ")");
            core.save();

            switch (strategy.getSelectedItemPosition()) {
                case 1:
                    matching.setStrategy(new NearestFirst());
                    break;
                case 2:
                    matching.setStrategy(new MostReliableFirst());
                    break;
                default:
                    matching.setStrategy(new BalancedMatch());
            }
            showMatches(staff, request);
            return true;
        });
    }

    private void showMatches(HospitalStaff staff, BloodRequest request) {
        List<Donor> ranked = matching.findMatches(core.registry.getDonors(), request, LocalDate.now());
        StringBuilder text = new StringBuilder("Posted " + request.getRequestId() + ".\n\n");
        if (ranked.isEmpty()) {
            text.append("No eligible, consenting donors within ")
                    .append(String.format(Locale.US, "%.0f", request.getUrgency().getSearchRadiusKm()))
                    .append(" km. The request stays open.");
        } else {
            text.append("Ranked donors (").append(matching.getStrategy().getName()).append("):\n");
            int rank = 1;
            for (Donor donor : ranked) {
                text.append(String.format(Locale.US, "%d. %s %s  ·  %.1f km  ·  reliability %.2f%n", rank++,
                        donor.getId(), donor.getName(),
                        staff.getHospitalLocation().distanceKmTo(donor.getLocation()),
                        donor.getReliabilityScore()));
            }
            List<Donor> alerted = matching.sendAlerts(ranked, request);
            core.registry.recordAlerted(request.getRequestId(), alerted);
            for (Donor donor : alerted) {
                core.registry.getAuditLog().record(staff.getId(),
                        "Alerted donor " + donor.getId() + " for " + request.getRequestId());
            }
            text.append("\nSimulated in-app alerts sent to ").append(alerted.size()).append(" donor(s).");
        }
        String problem = core.saveQuietly();
        if (problem != null) {
            text.append("\n\n").append(problem);
        }
        Ui.message(this, "Request posted", text.toString());
        refresh();
    }

    // =====================================================================
    //  Replies and fulfilment (ConsoleMenu.recordReply / fulfillRequest)
    // =====================================================================

    private void showRequestOptions(HospitalStaff staff, Hospital hospital, BloodRequest request) {
        String[] options = { "Record a donor's reply", "Mark as fulfilled" };
        new AlertDialog.Builder(this)
                .setTitle(request.getRequestId() + "  ·  " + request.getBloodTypeNeeded()
                        + " × " + request.getUnitsNeeded())
                .setItems(options, (d, which) -> {
                    if (which == 0) {
                        chooseReplyingDonor(staff, request);
                    } else {
                        confirmFulfil(staff, request);
                    }
                })
                .setNegativeButton("Close", null)
                .show();
    }

    private void chooseReplyingDonor(HospitalStaff staff, BloodRequest request) {
        List<Donor> waiting = consentingWaiting(request);
        if (waiting.isEmpty()) {
            Ui.message(this, request.getRequestId(),
                    "No consenting donors are waiting to reply to " + request.getRequestId() + ".");
            return;
        }
        String[] names = new String[waiting.size()];
        for (int i = 0; i < names.length; i++) {
            names[i] = waiting.get(i).getId() + "  " + waiting.get(i).getName();
        }
        new AlertDialog.Builder(this)
                .setTitle("Which donor replied?")
                .setItems(names, (d, which) -> {
                    Donor donor = waiting.get(which);
                    new AlertDialog.Builder(this)
                            .setTitle(donor.getName())
                            .setMessage("Did the donor accept " + request.getRequestId() + "?")
                            .setPositiveButton("Accepted", (d2, w2) -> recordReply(staff, request, donor, true))
                            .setNegativeButton("Declined", (d2, w2) -> recordReply(staff, request, donor, false))
                            .setNeutralButton("Cancel", null)
                            .show();
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void recordReply(HospitalStaff staff, BloodRequest request, Donor donor, boolean accepted) {
        act(() -> {
            matching.recordResponse(donor, staff, request, accepted);
            core.registry.removeAlerted(request.getRequestId(), donor);
            core.registry.getAuditLog().record(staff.getId(), "Donor " + donor.getId()
                    + (accepted ? " accepted " : " declined ") + request.getRequestId());
            Ui.message(this, accepted ? "Donor accepted" : "Donor declined", accepted
                    ? "The donor's contact details were sent to your inbox."
                    : "The donor's reliability score was lowered.");
        });
    }

    private void confirmFulfil(HospitalStaff staff, BloodRequest request) {
        new AlertDialog.Builder(this)
                .setTitle("Mark " + request.getRequestId() + " as fulfilled?")
                .setMessage("Pending donor alerts for this request will be cleared.")
                .setPositiveButton("Fulfilled", (d, w) -> act(() -> {
                    request.fulfill();
                    core.registry.clearPendingAlerts(request.getRequestId());
                    core.registry.getAuditLog().record(staff.getId(), "Fulfilled " + request.getRequestId());
                    Ui.toast(this, request.getRequestId() + " is now " + request.getStatus() + ".");
                }))
                .setNegativeButton("Cancel", null)
                .show();
    }

    // =====================================================================
    //  History, forecast, inbox
    // =====================================================================

    private void showHistory(Hospital hospital) {
        List<DonorReplies.Reply> replies = DonorReplies.forHospital(core.registry, hospital.getName());
        StringBuilder text = new StringBuilder();
        for (BloodRequest request : core.registry.getRequests()) {
            if (hospital.getName().equalsIgnoreCase(request.getHospitalName())) {
                text.append(request.getRequestId()).append("  ·  ").append(request.getStatus()).append('\n')
                        .append(request.getBloodTypeNeeded()).append(" × ").append(request.getUnitsNeeded())
                        .append("  ·  ").append(request.getUrgency())
                        .append("  ·  patient ").append(request.getPatientCode()).append('\n')
                        .append("Posted ").append(request.getCreatedAt().toLocalDate())
                        .append(" by ").append(request.getRequestedByStaffId()).append('\n');
                // Donor replies stay on record here after the request is fulfilled.
                for (DonorReplies.Reply reply : replies) {
                    if (reply.requestId.equalsIgnoreCase(request.getRequestId())) {
                        Donor donor = findDonor(reply.donorId);
                        text.append(reply.accepted ? "  ✔ " : "  ✖ ").append(reply.donorId)
                                .append(donor == null ? "" : " " + donor.getName())
                                .append(reply.accepted ? " accepted" : " declined")
                                .append(reply.accepted && donor != null ? "  ·  " + donor.getContactNumber() : "")
                                .append('\n');
                    }
                }
                text.append('\n');
            }
        }
        Ui.message(this, "Request history",
                text.length() == 0 ? "No requests from this hospital yet." : text.toString().trim());
    }

    private void showForecast(Hospital hospital) {
        Month month = LocalDate.now().getMonth();
        StringBuilder text = new StringBuilder("Uses shared weekly history and seasonal simulation assumptions.\n\n");
        for (BloodType type : BloodType.values()) {
            boolean risk = core.registry.getForecast().isShortageRisk(hospital, type, month);
            text.append(String.format(Locale.US, "%-4s now %3d  ·  projected %.1f  ·  %s%n", type,
                    hospital.getUnits(type), core.registry.getForecast().projectedStock(hospital, type, month),
                    risk ? "AT RISK" : "ok"));
        }
        Ui.message(this, "Shortage forecast for " + month.toString().charAt(0)
                + month.toString().substring(1).toLowerCase(Locale.ROOT), text.toString().trim());
    }

    private void showInbox(HospitalStaff staff) {
        List<String> inbox = staff.getInbox();
        StringBuilder text = new StringBuilder();
        for (int i = inbox.size() - 1; i >= 0; i--) {
            text.append("•  ").append(inbox.get(i)).append("\n\n");
        }
        Ui.message(this, "Inbox", inbox.isEmpty() ? "No messages." : text.toString().trim());
    }
}
