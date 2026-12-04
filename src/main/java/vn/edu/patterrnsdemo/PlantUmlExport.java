package vn.edu.patterrnsdemo;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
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
        Path temp = Files.createTempFile(target.toAbsolutePath().getParent(), ".uml-", ".tmp");
        try {
            Files.writeString(temp, source(diagram), StandardCharsets.UTF_8);
            try {
                Files.move(temp, target, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException unsupported) {
                Files.move(temp, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }
}
