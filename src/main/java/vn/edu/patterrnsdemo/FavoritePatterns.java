package vn.edu.patterrnsdemo;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;

/** One marker per pattern lets separate app windows save different favorites independently. */
final class FavoritePatterns {
    private final Path directory;

    FavoritePatterns(Path directory) {
        this.directory = directory;
    }

    Set<String> load() throws IOException {
        Set<String> names = new HashSet<>();
        try (var markers = Files.newDirectoryStream(directory, "*.fav")) {
            for (Path marker : markers) {
                String filename = marker.getFileName().toString();
                names.add(filename.substring(0, filename.length() - ".fav".length()));
            }
        } catch (NoSuchFileException firstLaunch) {
            // The folder is created when the first favorite is saved.
        }
        return names;
    }

    void setFavorite(String pattern, boolean favorite) throws IOException {
        Path marker = directory.resolve(pattern + ".fav");
        if (!favorite) {
            Files.deleteIfExists(marker);
            return;
        }
        Files.createDirectories(directory);
        try {
            Files.createFile(marker);
        } catch (FileAlreadyExistsException alreadySaved) {
            if (!Files.isRegularFile(marker)) {
                throw alreadySaved;
            }
        }
    }
}
