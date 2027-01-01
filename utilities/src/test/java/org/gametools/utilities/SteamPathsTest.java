package org.gametools.utilities;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SteamPathsTest {

    @Test
    void should_ignore_user_zero(@TempDir Path tempDir) throws IOException {
        Files.createDirectory(tempDir.resolve("0"));
        assertThatThrownBy(() -> SteamPaths.userData(tempDir))
            .isInstanceOf(FileNotFoundException.class);

        final Path user = Files.createDirectory(tempDir.resolve("123"));
        assertThat(SteamPaths.userData(tempDir)).isEqualTo(user);
    }

    @Test
    void should_fail_if_user_data_does_not_exist(@TempDir Path tempDir) {
        assertThatThrownBy(() -> SteamPaths.userData(tempDir.resolve("missing")))
            .isInstanceOf(FileNotFoundException.class);
    }
}
