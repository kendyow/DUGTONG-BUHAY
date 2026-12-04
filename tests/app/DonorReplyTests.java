package app;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import model.BloodRequest;
import model.BloodType;
import model.Donor;
import model.HospitalStaff;
import model.UrgencyLevel;
import service.BalancedMatch;
import service.DataStore;
import service.DonorReplies;
import service.MatchingService;
import service.Registry;
import service.SampleData;

/**
 * Tests the donor reply flow used by the Android app: a donor accepts or declines an alert,
 * hospital staff are told, and replies are rebuilt from the saved audit log after a restart.
 */
public final class DonorReplyTests {
    private static int passed;

    private DonorReplyTests() {
    }

    public static void main(String[] args) throws Exception {
        Path directory = Files.createTempDirectory("dugtong-reply-tests-");
        try {
            Registry registry = new Registry();
            SampleData.load(registry);
            for (Donor donor : registry.getDonors()) {
                donor.giveConsent();
            }
            DataStore store = new DataStore(directory.toString());
            MatchingService matching = new MatchingService(new BalancedMatch());

            // AB+ can receive from every type, so several donors are invited.
            HospitalStaff poster = registry.findStaff("S001");
            BloodRequest request = poster.postRequest("PT-7001", BloodType.AB_POS, 3, UrgencyLevel.CRITICAL);
            registry.addRequest(request);
            List<Donor> ranked = matching.findMatches(registry.getDonors(), request, LocalDate.now());
            List<Donor> alerted = matching.sendAlerts(ranked, request);
            registry.recordAlerted(request.getRequestId(), alerted);
            check("At least three donors are invited", alerted.size() >= 3);

            Donor accepter = alerted.get(0);
            Donor decliner = alerted.get(1);
            Donor waiting = alerted.get(2);

            // ---- Alerts that need an answer ----
            check("An invited donor sees the request as waiting",
                    DonorReplies.waitingFor(registry, accepter).contains(request));
            check("The alert text matches the message in the donor's alerts",
                    accepter.getInbox().contains(DonorReplies.alertMessage(request)));

            // ---- Accept ----
            double accepterBefore = accepter.getReliabilityScore();
            HospitalStaff told = DonorReplies.respond(registry, matching, accepter, request, true);
            check("The staff member who posted the request is told", told == poster);
            check("Accepting shares the donor's contact number with the hospital",
                    poster.getInbox().stream().anyMatch(m -> m.contains(accepter.getContactNumber())));
            check("Accepting raises reliability", accepter.getReliabilityScore() > accepterBefore);
            check("An answered alert no longer waits", DonorReplies.waitingFor(registry, accepter).isEmpty());

            // ---- Decline ----
            double declinerBefore = decliner.getReliabilityScore();
            DonorReplies.respond(registry, matching, decliner, request, false);
            check("Declining tells the hospital",
                    poster.getInbox().stream().anyMatch(m -> m.contains(decliner.getId() + " (")
                            && m.contains("declined")));
            check("Declining does not share the donor's contact number",
                    poster.getInbox().stream().noneMatch(m -> m.contains(decliner.getContactNumber())));
            check("Declining lowers reliability", decliner.getReliabilityScore() < declinerBefore);

            // ---- Save, restart, reload ----
            store.save(registry);
            Registry reloaded = new Registry();
            new DataStore(directory.toString()).load(reloaded);
            Donor waitingAfter = reloaded.findDonor(waiting.getId());
            BloodRequest requestAfter = DonorReplies.waitingFor(reloaded, waitingAfter).stream()
                    .filter(r -> r.getRequestId().equals(request.getRequestId())).findFirst().orElse(null);
            check("A donor who has not answered still sees the alert after a restart", requestAfter != null);
            check("Donors who answered do not see it after a restart",
                    DonorReplies.waitingFor(reloaded, reloaded.findDonor(accepter.getId())).isEmpty());

            List<DonorReplies.Reply> replies = DonorReplies.forHospital(reloaded, poster.getHospitalName());
            check("Both replies are rebuilt from the saved audit log", replies.size() == 2);
            check("Replies keep their order and answer",
                    replies.get(0).accepted && replies.get(0).donorId.equals(accepter.getId())
                    && !replies.get(1).accepted && replies.get(1).donorId.equals(decliner.getId()));
            check("Another hospital does not see these replies",
                    DonorReplies.forHospital(reloaded, "Manila General Hospital").isEmpty());
            check("Replies to an open request are marked open",
                    replies.stream().allMatch(r -> r.requestOpen));

            // ---- A request closed before the donor answers ----
            int entriesBefore = reloaded.getAuditLog().getEntries().size();
            requestAfter.fulfill();
            check("A fulfilled request no longer waits for answers",
                    DonorReplies.waitingFor(reloaded, waitingAfter).isEmpty());
            check("Replies to a fulfilled request are marked closed (moved to request history)",
                    DonorReplies.forHospital(reloaded, poster.getHospitalName()).stream()
                            .filter(r -> r.requestId.equals(request.getRequestId())).noneMatch(r -> r.requestOpen));
            check("Answering a fulfilled request is refused", throwsIllegalState(() ->
                    DonorReplies.respond(reloaded, matching, waitingAfter, requestAfter, true)));
            check("A refused answer writes nothing to the audit log",
                    reloaded.getAuditLog().getEntries().size() == entriesBefore);

            // ---- Withdrawn consent ----
            BloodRequest second = poster.postRequest("PT-7002", BloodType.AB_POS, 1, UrgencyLevel.URGENT);
            registry.addRequest(second);
            registry.recordAlerted(second.getRequestId(), List.of(waiting));
            waiting.withdrawConsent();
            registry.removePendingAlerts(waiting);
            check("Withdrawing consent removes waiting alerts", DonorReplies.waitingFor(registry, waiting).isEmpty());
            check("A donor without consent cannot answer", throwsIllegalState(() ->
                    DonorReplies.respond(registry, matching, waiting, second, true)));

            // ---- Who is told ----
            BloodRequest fromUnknown = new BloodRequest("PT-7003", BloodType.O_POS, 1, UrgencyLevel.ROUTINE,
                    poster.getHospitalName(), poster.getHospitalLocation(), "S999");
            check("If the poster is unknown, another staff member of that hospital is told",
                    DonorReplies.staffFor(registry, fromUnknown).getHospitalName()
                            .equalsIgnoreCase(poster.getHospitalName()));
            BloodRequest noStaff = new BloodRequest("PT-7004", BloodType.O_POS, 1, UrgencyLevel.ROUTINE,
                    "Manila General Hospital", registry.findHospitalByName("Manila General Hospital").getLocation(),
                    "S999");
            check("A hospital without staff gives a clear message", throwsIllegalState(() ->
                    DonorReplies.staffFor(registry, noStaff)));

            // ---- Replies recorded by staff in the console are listed too ----
            registry.getAuditLog().record(poster.getId(), "Donor D001 accepted " + second.getRequestId());
            check("Replies recorded by staff are listed",
                    DonorReplies.forHospital(registry, poster.getHospitalName()).stream()
                            .anyMatch(r -> r.requestId.equals(second.getRequestId()) && r.accepted));

            System.out.println("RESULT: " + passed + " passed");
        } finally {
            try (var files = Files.newDirectoryStream(directory)) {
                for (Path file : files) {
                    if (Files.isDirectory(file)) {
                        try (var inner = Files.newDirectoryStream(file)) {
                            for (Path child : inner) {
                                Files.delete(child);
                            }
                        }
                    }
                    Files.delete(file);
                }
            }
            Files.delete(directory);
        }
    }

    private static boolean throwsIllegalState(Runnable action) {
        try {
            action.run();
            return false;
        } catch (IllegalStateException e) {
            return true;
        }
    }

    private static void check(String name, boolean condition) {
        if (!condition) {
            throw new AssertionError(name);
        }
        passed++;
        System.out.println("PASS  " + name);
    }
}
