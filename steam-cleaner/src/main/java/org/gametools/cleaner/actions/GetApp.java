package org.gametools.cleaner.actions;

import org.gametools.cleaner.InstalledApps;
import org.gametools.cleaner.InstalledApps.InstalledApp;
import org.gametools.cleaner.StorageLocator;
import org.gametools.utilities.Shortcut;
import org.gametools.utilities.ShortcutsReader;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

public class GetApp implements ActionRunner {

    private final ShortcutsReader shortcutsReader;
    private final StorageLocator storageLocator;
    private final InstalledApps installedApps;
    private final Long instanceId;

    public GetApp(ShortcutsReader shortcutsReader,
                  StorageLocator storageLocator,
                  InstalledApps installedApps,
                  Long instanceId) {
        this.shortcutsReader = shortcutsReader;
        this.storageLocator = storageLocator;
        this.installedApps = installedApps;
        this.instanceId = instanceId;
    }

    @Override
    public void run() {
        final Optional<InstalledApp> installedApp = installedApps.findApp(instanceId);
        if (installedApp.isPresent()) {
            installedApp.get().app().printDetails(installedApp.get().drive());
            return;
        }

        final Optional<Shortcut> shortcut = shortcutsReader.findUserShortcut(instanceId);
        if (shortcut.isPresent()) {
            ShortcutPrinter.printDetails(shortcut.get(), findCompatdata());
            return;
        }
        System.out.println("No app found");
    }

    private Optional<Path> findCompatdata() {
        return storageLocator.getDrives().stream()
            .map(drive -> Path.of(drive.getCompatdataPath(), instanceId.toString()))
            .filter(Files::isDirectory)
            .findFirst();
    }

}
