package service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import model.BloodRequest;
import model.Donor;
import model.HospitalStaff;

/**
 * Lets a donor accept or decline a request, and lists donor replies for a hospital.
 * Used by the Android app; kept here with the shared code so the automated tests cover it.
 * Replies are read from the saved audit log.
 * The audit log is stored in audit.csv, so replies survive an app restart, unlike in-memory inboxes.
 * Entries look like: "2026-12-04 21:45:10 | D009 | Donor D009 accepted REQ-001".
 */
public final class DonorReplies {

    /** One donor reply. */
    public static final class Reply {
        public final String time;
        public final String donorId;
        public final boolean accepted;
        public final String requestId;
        /** True while the request is still open; false once it is fulfilled or cancelled. */
        public final boolean requestOpen;

        Reply(String time, String donorId, boolean accepted, String requestId, boolean requestOpen) {
            this.time = time;
            this.donorId = donorId;
            this.accepted = accepted;
            this.requestId = requestId;
            this.requestOpen = requestOpen;
        }
    }

    private static final Pattern REPLY = Pattern.compile(
            "^(.+?) \\| .+? \\| Donor (\\S+) (accepted|declined) (\\S+)$");

    private DonorReplies() {
    }

    /** The text written to the audit log, the same wording the staff "Record a donor's reply" uses. */
    public static String auditText(Donor donor, BloodRequest request, boolean accepted) {
        return "Donor " + donor.getId() + (accepted ? " accepted " : " declined ") + request.getRequestId();
    }

    /** The alert text a donor receives; same wording as MatchingService's alert message. */
    public static String alertMessage(BloodRequest request) {
        return String.format("%s: %s needs %s blood (%d unit(s)). Please respond within %d minutes.",
                request.getUrgency(), request.getHospitalName(), request.getBloodTypeNeeded(),
                request.getUnitsNeeded(), request.getUrgency().getResponseWindowMinutes());
    }

    /** All replies to requests of the given hospital, oldest first. */
    public static List<Reply> forHospital(Registry registry, String hospitalName) {
        List<Reply> replies = new ArrayList<>();
        for (String entry : registry.getAuditLog().getEntries()) {
            Matcher match = REPLY.matcher(entry.trim());
            if (!match.matches()) {
                continue;
            }
            String requestId = match.group(4);
            for (BloodRequest request : registry.getRequests()) {
                if (request.getRequestId().equalsIgnoreCase(requestId)
                        && request.getHospitalName().equalsIgnoreCase(hospitalName)) {
                    replies.add(new Reply(match.group(1), match.group(2),
                            "accepted".equals(match.group(3)), requestId,
                            request.getStatus() == BloodRequest.Status.OPEN));
                    break;
                }
            }
        }
        return replies;
    }

    /**
     * The donor answers a request: the same steps as the staff's "Record a donor's reply".
     * Updates reliability, tells the hospital (the contact number only on accept), removes the
     * invitation and writes the reply to the audit log. Returns the staff member who was told.
     */
    public static HospitalStaff respond(Registry registry, MatchingService matching, Donor donor,
            BloodRequest request, boolean accepted) {
        HospitalStaff staff = staffFor(registry, request);
        matching.recordResponse(donor, staff, request, accepted); // checks consent, open request, hospital
        if (!accepted) {
            staff.receiveAlert("Donor " + donor.getId() + " (" + donor.getName() + ") declined "
                    + request.getRequestId() + ".");
        }
        registry.removeAlerted(request.getRequestId(), donor);
        registry.getAuditLog().record(donor.getId(), auditText(donor, request, accepted));
        return staff;
    }

    /** The staff member who should hear the reply: the one who posted, or anyone at that hospital. */
    public static HospitalStaff staffFor(Registry registry, BloodRequest request) {
        HospitalStaff fallback = null;
        for (HospitalStaff staff : registry.getStaff()) {
            if (!staff.getHospitalName().equalsIgnoreCase(request.getHospitalName())) {
                continue;
            }
            if (staff.getId().equalsIgnoreCase(request.getRequestedByStaffId())) {
                return staff;
            }
            if (fallback == null) {
                fallback = staff;
            }
        }
        if (fallback == null) {
            throw new IllegalStateException(request.getHospitalName()
                    + " has no staff account to receive your reply. Please call the hospital directly.");
        }
        return fallback;
    }

    /** Open requests that invited this donor and are still waiting for the donor's answer. */
    public static List<BloodRequest> waitingFor(Registry registry, Donor donor) {
        List<BloodRequest> waiting = new ArrayList<>();
        for (BloodRequest request : registry.getRequests()) {
            if (request.getStatus() == BloodRequest.Status.OPEN
                    && registry.getAlerted(request.getRequestId()).contains(donor)) {
                waiting.add(request);
            }
        }
        return waiting;
    }
}
