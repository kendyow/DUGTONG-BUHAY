package app;

import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayDeque;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

import auth.AccountAccess;
import auth.AccountStore;
import service.DataStore;
import service.Registry;
import service.SampleData;

public final class StaffSetupRecoveryTests {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("dugtong-staff-recovery-");
        char[] admin = "example administrator password".toCharArray();
        char[] staff = "example hospital staff password".toCharArray();
        char[] wrong = "wrong administrator password".toCharArray();
        try {
            Registry registry = new Registry();
            SampleData.load(registry);
            DataStore data = new DataStore(folder.toString());
            data.save(registry);
            AccountStore store = new AccountStore(folder);
            AccountAccess accounts = new AccountAccess(store, registry);
            accounts.enroll("A001", admin);
            String denied = run(registry, data, accounts,
                    List.of("A001", "9", "S001", "0"), List.of(admin, wrong));
            check(denied.contains("Administrator verification failed.")
                    && accounts.login("S001", staff).isEmpty(), "Incorrect administrator password is rejected");
            String completed = run(registry, data, accounts,
                    List.of("A001", "9", "S001", "0"), List.of(admin, admin, staff, staff));
            check(completed.contains("Staff account setup completed"), "Incomplete staff setup can be completed");
            AccountAccess reloaded = new AccountAccess(store, registry);
            check(reloaded.login("S001", staff).isPresent(), "Credentials work after reload");
            char[] replacement = "different staff test password".toCharArray();
            try {
                String existing = run(registry, data, accounts,
                        List.of("A001", "9", "S001", "0"), List.of(admin, admin, replacement, replacement));
                check(existing.contains("already has a password") && accounts.login("S001", staff).isPresent(),
                        "Existing staff password cannot be overwritten");
            } finally {
                Arrays.fill(replacement, '\0');
            }
            System.out.println("RESULT: 4 passed");
        } finally {
            Arrays.fill(admin, '\0');
            Arrays.fill(staff, '\0');
            Arrays.fill(wrong, '\0');
            try (var files = Files.newDirectoryStream(folder)) {
                for (Path file : files) Files.delete(file);
            }
            Files.delete(folder);
        }
    }

    private static String run(Registry registry, DataStore data, AccountAccess accounts,
                              List<String> answers, List<char[]> secrets) {
        Deque<String> fields = new ArrayDeque<>(answers);
        Deque<char[]> passwords = new ArrayDeque<>(secrets);
        StringWriter messages = new StringWriter();
        PrintWriter output = new PrintWriter(messages, true);
        InputReader input = new InputReader(output, prompt -> fields.removeFirst(),
                prompt -> passwords.removeFirst().clone());
        new ConsoleMenu(registry, data, accounts, input, output).runRole(ConsoleMenu.Role.ADMIN);
        return messages.toString();
    }

    private static void check(boolean condition, String message) {
        if (!condition) throw new AssertionError(message);
        System.out.println("PASS  " + message);
    }
}
