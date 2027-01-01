package org.gametools.cleaner.actions;

import org.gametools.cleaner.App;
import org.gametools.cleaner.InstalledApps;
import org.gametools.cleaner.StorageDrive;
import org.gametools.cleaner.StorageLocator;
import org.gametools.utilities.FileUtils;
import org.gametools.utilities.Pair;
import org.gametools.utilities.Shortcut;
import org.gametools.utilities.ShortcutsReader;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;

public class GetCompatdata implements ActionRunner {

    private final ShortcutsReader shortcutsReader;
    private final StorageLocator storageLocator;
    private final InstalledApps installedApps;
    private final Long instanceId;

    public GetCompatdata(ShortcutsReader shortcutsReader,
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
        final Map<Long, App> appsById = installedApps.getAppsById();

        for (StorageDrive drive : storageLocator.getDrives()) {
            try {
                String compatdataPath = drive.getCompatdataPath();
                Optional<Pair> first = Files.list(Path.of(compatdataPath))
                    .filter(Files::isDirectory)
                    .map(path -> new Pair(extractId(path), path))
                    .sorted(Comparator.comparingLong(value -> (long) value.key()))
                    .filter(pair -> pair.key().equals(instanceId))
                    .findFirst();

                if (first.isPresent()) {
                    long appId = (long) first.get().key();
                    App app = appsById.get(appId);
                    if (app != null) {
                        app.printDetails(drive);
                        return;
                    }
                    Optional<Shortcut> shortcut = shortcutsReader.findUserShortcut(appId);
                    if (shortcut.isPresent()) {
                        ShortcutPrinter.printDetails(shortcut.get(), Optional.of((Path) first.get().value()));
                    } else {
                        System.out.printf("%-11s %d%n", "Id:", appId);
                        System.out.printf("%-11s %s%n", "Name:", "(unknown)");
                        System.out.printf("%-11s %s%n", "Location:", "(unknown)");
                        System.out.printf("%-11s %s/%s (%s)%n", "Compatdata:", compatdataPath, appId, FileUtils.sizeFormatted(Path.of(compatdataPath, Long.toString(appId))));
                    }
                    return;
                }
            } catch (IOException e) {
                throw new RuntimeException(e);
            }
        }
        System.out.println("No compatdata found");
    }

    private static long extractId(Path path) {
        return Long.parseLong(path.getFileName().toString());
    }

}
