package org.gametools.utilities;// ShortcutsVdfParser.java

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class ShortcutsReader {

    private final BinaryVdfParser binaryVdfParser = new BinaryVdfParser();

    public ShortcutsReader() {}

    public List<Shortcut> readUserShortcuts() {
        try {
            return read(SteamPaths.userData().resolve("config"));
        } catch (FileNotFoundException e) {
            return Collections.emptyList();
        }
    }

    public Optional<Shortcut> findUserShortcut(long shortcutId) {
        return readUserShortcuts().stream()
            .filter(shortcut -> shortcut.getShortcutId() == shortcutId)
            .findFirst();
    }

    public List<Shortcut> read(Path path) {
        try {
            final Path configPath = path.resolve("shortcuts.vdf");

            if (!Files.exists(configPath)) {
                return Collections.emptyList();
            }

            final List<String> requiredProperties = List.of("appid", "AppName", "Exe", "LaunchOptions");
            List<Map<String, Object>> maps = binaryVdfParser.parse(configPath, requiredProperties).get("shortcuts");

            if (maps == null) {
                return Collections.emptyList();
            }

            return maps
                .stream()
                .map(entry -> {
                    int appId = (int) entry.get("appid");
                    String appName = entry.get("AppName").toString();
                    String exe = removeQuotes(entry.getOrDefault("Exe", "").toString());
                    String launchOptions = entry.get("LaunchOptions").toString();
                    return new Shortcut(appId, appName, exe, launchOptions);
                })
                .toList();
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    // Steam can write the path between double quotes
    static String removeQuotes(String value) {
        if (value.length() >= 2 && value.startsWith("\"") && value.endsWith("\"")) {
            return value.substring(1, value.length() - 1);
        }
        return value;
    }

}
