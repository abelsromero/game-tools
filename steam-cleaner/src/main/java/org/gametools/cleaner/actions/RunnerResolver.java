package org.gametools.cleaner.actions;

import org.gametools.cleaner.InstalledApps;
import org.gametools.cleaner.StorageLocator;
import org.gametools.utilities.ShortcutsReader;
import org.gametools.utilities.SteamPaths;

public class RunnerResolver {

    public ActionRunner resolver(Action action) {

        return switch (action.command()) {
            case GET -> switch (action.subCommand()) {
                case APP -> buildGetAppsActionRunner(action);
                case COMPATDATA -> buildGetCompatdatasActionRunner(action);
                case LIBRARY -> new GetLibraries(Factories.getStorageLocator());
            };
        };
    }

    private ActionRunner buildGetAppsActionRunner(Action action) {
        if (action.instanceId() == null) {
            return new GetApps(
                Factories.getShortcutsReader(),
                Factories.getInstalledApps());
        } else {
            return new GetApp(
                Factories.getShortcutsReader(),
                Factories.getStorageLocator(),
                Factories.getInstalledApps(),
                mapId(action.instanceId()));
        }
    }

    private ActionRunner buildGetCompatdatasActionRunner(Action action) {
        if (action.instanceId() == null) {
            return new GetCompatdatas(
                Factories.getShortcutsReader(),
                Factories.getStorageLocator(),
                Factories.getInstalledApps());
        } else {
            return new GetCompatdata(
                Factories.getShortcutsReader(),
                Factories.getStorageLocator(),
                Factories.getInstalledApps(),
                mapId(action.instanceId()));
        }
    }

    private static Long mapId(String id) {
        return Long.valueOf(id);
    }

    private final class Factories {

        private static ShortcutsReader getShortcutsReader() {
            return new ShortcutsReader();
        }

        private static StorageLocator getStorageLocator() {
            return new StorageLocator(SteamPaths.libraryFolders().toString());
        }

        private static InstalledApps getInstalledApps() {
            return new InstalledApps(getStorageLocator());
        }
    }
}
