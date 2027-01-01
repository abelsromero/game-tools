package org.gametools.cleaner.actions;

import org.gametools.cleaner.App;
import org.gametools.cleaner.InstalledApps;
import org.gametools.cleaner.StorageDrive;
import org.gametools.utilities.Shortcut;
import org.gametools.utilities.ShortcutsReader;

import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class GetApps implements ActionRunner {

    private final ShortcutsReader shortcutsReader;
    private final InstalledApps installedApps;

    public GetApps(ShortcutsReader shortcutsReader,
                   InstalledApps installedApps) {
        this.shortcutsReader = shortcutsReader;
        this.installedApps = installedApps;
    }

    @Override
    public void run() {
        final Map<StorageDrive, List<App>> appsByDrive = installedApps.getAppsByDrive();
        final List<Shortcut> shortcuts = shortcutsReader.readUserShortcuts();

        int count = appsByDrive.values().stream().map(List::size).reduce(0, Integer::sum) + shortcuts.size();
        if (count == 0) {
            System.out.println("No apps found");
            return;
        } else {
            System.out.println("Found: " + count);
        }

        appsByDrive.forEach((drive, apps) -> {
            System.out.println();
            System.out.printf("= Library %s%n", drive.path());
            apps.stream()
                .sorted(Comparator.comparing(App::name))
                .forEach(app -> {
                    app.printSummary();
                });
        });

        if (!shortcuts.isEmpty()) {
            System.out.println();
            System.out.println("= Non-Steam");
            shortcuts.stream()
                .sorted(Comparator.comparing(Shortcut::appName))
                .forEach(shortcut -> System.out.printf("%-10d %-10s%n", shortcut.getShortcutId(), shortcut.appName()));
        }
    }

}
