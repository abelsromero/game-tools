package org.gametools.cleaner.actions;

import org.gametools.utilities.FileUtils;
import org.gametools.utilities.Shortcut;

import java.nio.file.Path;
import java.util.Optional;

class ShortcutPrinter {

    static void printDetails(Shortcut shortcut, Optional<Path> compatdata) {
        System.out.printf("%-11s %d%n", "Id:", shortcut.getShortcutId());
        System.out.printf("%-11s %s%n", "Name:", "(non-steam) " + shortcut.appName());
        System.out.printf("%-11s %s%n", "Location:", shortcut.exe().isEmpty() ? "(unknown)" : shortcut.exe());
        System.out.printf("%-11s %s%n", "Compatdata:", compatdata
            .map(path -> "%s (%s)".formatted(path, FileUtils.sizeFormatted(path)))
            .orElse("(none)"));
    }

}
