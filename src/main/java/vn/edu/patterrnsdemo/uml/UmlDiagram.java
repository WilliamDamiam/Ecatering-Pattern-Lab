package vn.edu.patterrnsdemo.uml;

import java.util.List;

/** A class diagram of the participants used by one Pattern Lab example. */
public record UmlDiagram(String name, List<Type> types, List<Relation> relations) {
    public UmlDiagram {
        types = List.copyOf(types);
        relations = List.copyOf(relations);
    }

    public enum Kind { CLASS, ABSTRACT, INTERFACE, ENUM }

    public record Type(String name, Kind kind, List<String> members) {
        public Type {
            members = List.copyOf(members);
        }
    }

    public enum RelationKind { EXTENDS, IMPLEMENTS, ASSOCIATION, AGGREGATION, COMPOSITION, DEPENDENCY }

    /** In a whole–part relationship, from is the whole and to is the part. */
    public record Relation(String from, String to, RelationKind kind, String label) {}
}
