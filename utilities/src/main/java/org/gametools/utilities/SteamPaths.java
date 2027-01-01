package org.gametools.utilities;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.stream.Stream;

public class SteamPaths {

    private static final String DEFAULT_INSTALLATION = ".local/share/Steam/steamapps";
    private static final String USER_DATA = ".local/share/Steam/userdata";
    // Storage Drives' index
    public static final String LIBRARY_FOLDERS = "libraryfolders.vdf";

    public static Path libraryFolders() {
        return home().resolve(DEFAULT_INSTALLATION).resolve(LIBRARY_FOLDERS);
    }

    public static Path userData() throws FileNotFoundException {
        // Ask user id as input
        return userData(home().resolve(USER_DATA));
    }

    static Path userData(Path userData) throws FileNotFoundException {
        if (!Files.exists(userData)) {
            throw new FileNotFoundException(userData.toString());
        }
        try (Stream<Path> users = Files.list(userData)) {
            // Steam uses the folder "0" when no user is logged in
            return users
                .filter(Files::isDirectory)
                .filter(path -> !path.getFileName().toString().equals("0"))
                .findFirst()
                .orElseThrow(() -> new FileNotFoundException("No Steam user in " + userData));
        } catch (FileNotFoundException e) {
            throw e;
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static Path home() {
        return Path.of(System.getProperty("user.home")).toAbsolutePath();
    }

}
