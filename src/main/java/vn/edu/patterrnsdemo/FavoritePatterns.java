package vn.edu.patterrnsdemo;

import java.io.IOException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;
import java.nio.file.attribute.PosixFilePermissions;
import java.util.HashSet;
import java.util.Set;

/** One marker per pattern lets separate app windows save different favorites independently. */
final class FavoritePatterns {
    private final Path directory;
    private final Set<String> catalog;

    FavoritePatterns(Path directory, Set<String> catalog) {
        this.directory = directory;
        this.catalog = Set.copyOf(catalog);
    }

    Set<String> load() throws IOException {
        Set<String> names = new HashSet<>();
        if (storageIsReady(false)) {
            for (String pattern : catalog) {
                if (isMarker(LocalFiles.attributesIfPresent(markerPath(pattern)))) {
                    names.add(pattern);
                }
            }
        }
        return names;
    }

    void setFavorite(String pattern, boolean favorite) throws IOException {
        if (!catalog.contains(pattern)) {
            throw new IOException("Mẫu yêu thích không có trong danh mục.");
        }
        if (!storageIsReady(favorite)) {
            return;
        }
        Path marker = markerPath(pattern);
        if (!favorite) {
            BasicFileAttributes attributes = LocalFiles.attributesIfPresent(marker);
            if (attributes != null) {
                if (!isMarker(attributes)) {
                    throw invalidMarker();
                }
                Files.deleteIfExists(marker);
            }
            return;
        }
        try {
            Files.createFile(marker);
        } catch (FileAlreadyExistsException alreadySaved) {
            if (!isMarker(LocalFiles.attributesIfPresent(marker))) {
                throw invalidMarker();
            }
        }
    }

    private boolean storageIsReady(boolean create) throws IOException {
        return checkDirectory(directory.getParent(), create) && checkDirectory(directory, create);
    }

    private static boolean checkDirectory(Path path, boolean create) throws IOException {
        BasicFileAttributes attributes = LocalFiles.attributesIfPresent(path);
        if (attributes == null && create) {
            try {
                if (path.getFileSystem().supportedFileAttributeViews().contains("posix")) {
                    Files.createDirectory(path, PosixFilePermissions.asFileAttribute(
                            PosixFilePermissions.fromString("rwx------")));
                } else {
                    Files.createDirectory(path);
                }
            } catch (FileAlreadyExistsException concurrentlyCreated) {
                // Confirm another window created an ordinary directory before using it.
            }
            attributes = LocalFiles.attributesIfPresent(path);
            if (attributes == null) {
                throw new NoSuchFileException(path.toString());
            }
        }
        if (attributes == null) {
            return false;
        }
        if (!LocalFiles.isPlainDirectory(attributes)) {
            throw new IOException("Thư mục lưu mẫu yêu thích không hợp lệ.");
        }
        return true;
    }

    private Path markerPath(String pattern) {
        return directory.resolve(pattern + ".fav");
    }

    private static boolean isMarker(BasicFileAttributes attributes) {
        return attributes != null && LocalFiles.isPlainFile(attributes) && attributes.size() == 0;
    }

    private static IOException invalidMarker() {
        return new IOException("Tệp đánh dấu mẫu yêu thích không hợp lệ.");
    }
}
