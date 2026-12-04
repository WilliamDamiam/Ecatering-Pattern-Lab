package vn.edu.patterrnsdemo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.attribute.BasicFileAttributes;

final class LocalFiles {
    private LocalFiles() {}

    static BasicFileAttributes attributesIfPresent(Path path) throws IOException {
        try {
            return Files.readAttributes(path, BasicFileAttributes.class, LinkOption.NOFOLLOW_LINKS);
        } catch (NoSuchFileException missing) {
            return null;
        }
    }

    static boolean isPlainDirectory(BasicFileAttributes attributes) {
        // Windows can mark junctions as both directories and "other" file types.
        return attributes.isDirectory() && !attributes.isOther() && !attributes.isSymbolicLink();
    }

    static boolean isPlainFile(BasicFileAttributes attributes) {
        return attributes.isRegularFile() && !attributes.isOther() && !attributes.isSymbolicLink();
    }
}
