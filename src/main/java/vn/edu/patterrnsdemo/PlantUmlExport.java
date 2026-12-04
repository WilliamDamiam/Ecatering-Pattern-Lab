package vn.edu.patterrnsdemo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.BasicFileAttributes;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import vn.edu.patterrnsdemo.uml.UmlDiagram;

final class PlantUmlExport {
    private PlantUmlExport() {}

    static String source(UmlDiagram diagram) {
        StringBuilder uml = new StringBuilder("@startuml\nskinparam classAttributeIconSize 0\n");
        uml.append("title ").append(diagram.name()).append("\n\n");
        Map<String, String> aliases = new HashMap<>();
        for (var type : diagram.types()) {
            String alias = "T" + (aliases.size() + 1);
            aliases.put(type.name(), alias);
            String keyword = switch (type.kind()) {
                case CLASS -> "class";
                case INTERFACE -> "interface";
                case ABSTRACT -> "abstract class";
                case ENUM -> "enum";
            };
            uml.append(keyword).append(" \"").append(type.name()).append("\" as ")
                    .append(alias).append(" {\n");
            for (String member : type.members()) {
                uml.append("  ").append(member).append('\n');
            }
            uml.append("}\n");
        }
        uml.append('\n');
        for (var relation : diagram.relations()) {
            String arrow = switch (relation.kind()) {
                case EXTENDS -> "--|>";
                case IMPLEMENTS -> "..|>";
                case ASSOCIATION -> "-->";
                case AGGREGATION -> "o--";
                case COMPOSITION -> "*--";
                case DEPENDENCY -> "..>";
            };
            uml.append(aliases.get(relation.from())).append(' ').append(arrow).append(' ')
                    .append(aliases.get(relation.to()));
            if (!relation.label().isBlank()) uml.append(" : ").append(relation.label());
            uml.append('\n');
        }
        return uml.append("@enduml\n").toString();
    }

    static void save(UmlDiagram diagram, Path target) throws IOException {
        Path destination = target.toAbsolutePath().normalize();
        Path parent = destination.getParent();
        if (parent == null || !destination.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".puml")) {
            throw new IOException("Tệp xuất sơ đồ phải có phần mở rộng .puml.");
        }
        checkDestination(destination);

        Path temp = Files.createTempFile(parent, ".uml-", ".tmp");
        try {
            Files.writeString(temp, source(diagram), StandardCharsets.UTF_8,
                    StandardOpenOption.WRITE, LinkOption.NOFOLLOW_LINKS);
            checkDestination(destination);
            try {
                Files.move(temp, destination, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                checkDestination(destination);
                Files.move(temp, destination, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private static void checkDestination(Path destination) throws IOException {
        BasicFileAttributes parent = LocalFiles.attributesIfPresent(destination.getParent());
        if (parent == null || !LocalFiles.isPlainDirectory(parent)) {
            throw new IOException("Hãy chọn một thư mục lưu sơ đồ hợp lệ.");
        }
        BasicFileAttributes attributes = LocalFiles.attributesIfPresent(destination);
        if (attributes != null && !LocalFiles.isPlainFile(attributes)) {
            throw new IOException("Chỉ có thể thay thế tệp .puml thông thường.");
        }
    }
}
