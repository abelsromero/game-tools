package org.gametools.cleaner.actions;

import org.gametools.cleaner.App;
import org.gametools.cleaner.InstalledApps;
import org.gametools.cleaner.StorageDrive;
import org.gametools.cleaner.StorageLocator;
import org.gametools.utilities.Shortcut;
import org.gametools.utilities.ShortcutsReader;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

class Fakes {

    static StorageLocator fakeStorageLocator(List<StorageDrive> expected) {
        return new StorageLocator(null) {
            public List<StorageDrive> getDrives() {
                return expected;
            }
        };
    }

    static InstalledApps fakeInstalledApps(StorageLocator storageLocator, List<App> expected) {
        return new InstalledApps(storageLocator) {
            @Override
            public Map<StorageDrive, List<App>> getAppsByDrive() {
                final Map<StorageDrive, List<App>> apps = new LinkedHashMap<>();
                storageLocator.getDrives().forEach(drive -> apps.put(drive, expected));
                return apps;
            }
        };
    }

    static App app(long id) {
        return new App(id, "Game-0" + id, "path/game/0" + id);
    }

    static ShortcutsReader fakeShortcutsReader(List<Shortcut> shortcuts) {
        return new ShortcutsReader() {
            @Override
            public List<Shortcut> readUserShortcuts() {
                return shortcuts;
            }
        };
    }

}
