package org.gametools.cleaner;

import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class InstalledApps {

    private final StorageLocator storageLocator;

    public InstalledApps(StorageLocator storageLocator) {
        this.storageLocator = storageLocator;
    }

    public record InstalledApp(App app, StorageDrive drive) {
    }

    public Map<StorageDrive, List<App>> getAppsByDrive() {
        final Map<StorageDrive, List<App>> apps = new LinkedHashMap<>();
        for (StorageDrive drive : storageLocator.getDrives()) {
            apps.put(drive, new AppsRepository(drive.path()).getApps());
        }
        return apps;
    }

    public Map<Long, App> getAppsById() {
        final Map<Long, App> apps = new HashMap<>();
        getAppsByDrive().values().forEach(driveApps ->
            driveApps.forEach(app -> apps.put(app.id(), app)));
        return apps;
    }

    public Optional<InstalledApp> findApp(Long appId) {
        return getAppsByDrive().entrySet().stream()
            .flatMap(entry -> entry.getValue().stream()
                .filter(app -> app.id().equals(appId))
                .map(app -> new InstalledApp(app, entry.getKey())))
            .findFirst();
    }

}
