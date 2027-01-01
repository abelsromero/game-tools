package org.gametools.cleaner.actions;

import org.gametools.cleaner.App;
import org.gametools.cleaner.StorageDrive;
import org.gametools.testing.TestLibraryTemplate;
import org.gametools.testing.TestResource;
import org.gametools.utilities.Shortcut;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.gametools.cleaner.actions.Fakes.*;

class GetAppTest {

    private OutputHandler output;

    @BeforeEach
    void beforeEach() {
        output = OutputHandler.start();
    }

    @AfterEach
    void afterEach() {
        output.release();
    }

    @Test
    void should_return_a_single_app() {
        var apps = List.of(app(1), app(2), app(3), app(4));
        final var storeDrive1 = getTestLibrary();
        final var storeDrive2 = getTestLibrary();
        final var fakeStorageLocator = fakeStorageLocator(List.of(
            new StorageDrive("0", storeDrive1.root()),
            new StorageDrive("1", storeDrive2.root())
        ));

        final ActionRunner actionRunner = new GetApp(fakeShortcutsReader(List.of()), fakeStorageLocator, fakeInstalledApps(fakeStorageLocator, apps), 1L);

        actionRunner.run();

        String output = this.output.getOutput();

        assertThat(output).matches("""
            Id:         1
            Name:       Game-01
            Location:   /tmp/game-tools-\\d+/steamapps/common/path/game/01
            Compatdata: /tmp/game-tools-\\d+/steamapps/compatdata/1 \\(0 MB\\)
            """);
    }

    private static TestLibraryTemplate.TestLibrary getTestLibrary() {
        return new TestLibraryTemplate(TestResource.fromFile("steam-drive"))
            .create()
            .addCompadata(1)
            .addCompadata(2)
            .addCompadata(3)
            .addCompadata(4)
            .get();
    }

    @Test
    void should_return_not_found() {
        final List<App> apps = List.of();
        final var fakeStorageLocator = fakeStorageLocator(List.of(
            new StorageDrive("0", "/home/me/.steam"),
            new StorageDrive("1", "/mount/other/games")
        ));

        final ActionRunner actionRunner = new GetApp(fakeShortcutsReader(List.of()), fakeStorageLocator, fakeInstalledApps(fakeStorageLocator, apps), 1L);

        actionRunner.run();

        String output = this.output.getOutput();

        assertThat(output).isEqualTo("""
            No app found
            """);
    }

    @Test
    void should_return_a_non_steam_app() {
        final var storeDrive = new TestLibraryTemplate(TestResource.fromFile("steam-drive"))
            .create()
            .addCompadata(3220786862L)
            .get();
        final var fakeStorageLocator = fakeStorageLocator(List.of(
            new StorageDrive("0", storeDrive.root())
        ));
        final var shortcuts = List.of(new Shortcut(-1074180434, "RetroArch", "/usr/bin/retroarch", ""));

        final ActionRunner actionRunner = new GetApp(fakeShortcutsReader(shortcuts),
            fakeStorageLocator,
            fakeInstalledApps(fakeStorageLocator, List.of()),
            3220786862L);

        actionRunner.run();

        assertThat(output.getOutput()).matches("""
            Id:         3220786862
            Name:       \\(non-steam\\) RetroArch
            Location:   /usr/bin/retroarch
            Compatdata: /tmp/game-tools-\\d+/steamapps/compatdata/3220786862 \\(0 MB\\)
            """);
    }

    @Test
    void should_return_a_non_steam_app_without_compatdata() {
        final var storeDrive = new TestLibraryTemplate(TestResource.fromFile("steam-drive"))
            .create()
            .get();
        final var fakeStorageLocator = fakeStorageLocator(List.of(
            new StorageDrive("0", storeDrive.root())
        ));
        final var shortcuts = List.of(new Shortcut(-1074180434, "RetroArch", "/usr/bin/retroarch", ""));

        final ActionRunner actionRunner = new GetApp(fakeShortcutsReader(shortcuts),
            fakeStorageLocator,
            fakeInstalledApps(fakeStorageLocator, List.of()),
            3220786862L);

        actionRunner.run();

        assertThat(output.getOutput()).matches("""
            Id:         3220786862
            Name:       \\(non-steam\\) RetroArch
            Location:   /usr/bin/retroarch
            Compatdata: \\(none\\)
            """);
    }
}
