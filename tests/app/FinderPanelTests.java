package app;

import java.awt.Component;
import java.awt.Container;
import java.nio.file.Files;
import java.nio.file.Path;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.SwingUtilities;

import gui.FinderPanel;
import service.DataStore;
import service.Registry;
import service.SampleData;

/** Checks search feedback without opening a window. */
public final class FinderPanelTests {
    public static void main(String[] args) throws Exception {
        Path folder = Files.createTempDirectory("dugtong-finder-test-");
        Path blocked = Files.createFile(folder.resolve("blocked"));
        try {
            Registry registry = new Registry();
            SampleData.load(registry);
            SwingUtilities.invokeAndWait(() -> {
                FinderPanel panel = new FinderPanel(registry, new DataStore(blocked.toString()));
                JButton search = findButton(panel, "Search nearest hospitals");
                if (search == null) {
                    throw new AssertionError("Search button was not found");
                }
                search.doClick();
                if (!containsLabel(panel, "Could not save:")) {
                    throw new AssertionError("Save error was not visible after searching");
                }
                System.out.println("PASS  Search keeps the save error visible");
            });
        } finally {
            Files.delete(blocked);
            Files.delete(folder);
        }
    }

    private static JButton findButton(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JButton && text.equals(((JButton) component).getText())) {
                return (JButton) component;
            }
            if (component instanceof Container) {
                JButton button = findButton((Container) component, text);
                if (button != null) return button;
            }
        }
        return null;
    }

    private static boolean containsLabel(Container container, String text) {
        for (Component component : container.getComponents()) {
            if (component instanceof JLabel && ((JLabel) component).getText().contains(text)) return true;
            if (component instanceof Container && containsLabel((Container) component, text)) return true;
        }
        return false;
    }
}
