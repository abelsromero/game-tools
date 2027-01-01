package org.gametools.cleaner;

import org.gametools.cleaner.InstalledApps.InstalledApp;
import org.gametools.testing.TestLibraryTemplate;
import org.gametools.testing.TestResource;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class InstalledAppsTest {

    private static final App MOONRING = new App(2373630L, "Moonring", "Moonring");

    private final StorageDrive drive1 = drive("0");
    private final StorageDrive drive2 = drive("1");
    private final InstalledApps installedApps = installedApps(List.of(drive1, drive2));

    @Test
    void should_return_apps_by_drive_in_order() {
        final var apps = installedApps.getAppsByDrive();

        assertThat(apps.keySet()).containsExactly(drive1, drive2);
        assertThat(apps.get(drive1)).hasSize(7).contains(MOONRING);
        assertThat(apps.get(drive2)).hasSize(7).contains(MOONRING);
    }

    @Test
    void should_return_apps_by_id() {
        assertThat(installedApps.getAppsById())
            .hasSize(7)
            .containsEntry(2373630L, MOONRING);
    }

    @Test
    void should_find_app_in_first_drive() {
        assertThat(installedApps.findApp(2373630L)).contains(new InstalledApp(MOONRING, drive1));
    }

    @Test
    void should_not_find_unknown_app() {
        assertThat(installedApps.findApp(1234567890L)).isEmpty();
    }

    @Test
    void should_return_empty_when_there_are_no_drives() {
        final InstalledApps empty = installedApps(List.of());

        assertThat(empty.getAppsByDrive()).isEmpty();
        assertThat(empty.getAppsById()).isEmpty();
        assertThat(empty.findApp(2373630L)).isEmpty();
    }

    private static StorageDrive drive(String id) {
        final var library = new TestLibraryTemplate(TestResource.fromFile("steam-drive")).create().get();
        return new StorageDrive(id, library.root());
    }

    private static InstalledApps installedApps(List<StorageDrive> drives) {
        return new InstalledApps(new StorageLocator(null) {
            @Override
            public List<StorageDrive> getDrives() {
                return drives;
            }
        });
    }
}
