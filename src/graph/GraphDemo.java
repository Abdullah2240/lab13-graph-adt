package graph;

import java.util.Map;
import java.util.Set;

/**
 * Runs the same operations on both Graph implementations and prints what each
 * operation returns and what the graph looks like, for the lab report.
 */
public class GraphDemo {

    /**
     * Print the demo.
     *
     * @param args unused
     */
    public static void main(String[] args) {
        run("ConcreteEdgesGraph", new ConcreteEdgesGraph<>());
        run("ConcreteVerticesGraph", new ConcreteVerticesGraph<>());

        System.out.println("== Edge");
        System.out.println("new Edge(\"a\", \"b\", 5)  -> " + new Edge<>("a", "b", 5));
        tryEdge(null, "b", 1);
        tryEdge("a", "b", -1);
    }

    private static void run(String name, Graph<String> graph) {
        System.out.println("== " + name);
        System.out.println("add(\"a\")              -> " + graph.add("a"));
        System.out.println("add(\"a\") again        -> " + graph.add("a"));
        System.out.println("set(\"a\", \"b\", 5)      -> " + graph.set("a", "b", 5));
        System.out.println("set(\"b\", \"c\", 2)      -> " + graph.set("b", "c", 2));
        System.out.println("set(\"c\", \"a\", 4)      -> " + graph.set("c", "a", 4));
        System.out.println("set(\"a\", \"b\", 9)      -> " + graph.set("a", "b", 9) + "   (previous weight)");
        System.out.println("targets(\"a\")          -> " + graph.targets("a"));
        System.out.println("sources(\"a\")          -> " + graph.sources("a"));
        System.out.println(indent(graph.toString()));
        System.out.println("set(\"b\", \"c\", 0)      -> " + graph.set("b", "c", 0) + "   (edge removed)");
        System.out.println("remove(\"c\")           -> " + graph.remove("c"));
        System.out.println("remove(\"c\") again     -> " + graph.remove("c"));
        Set<String> vertices = graph.vertices();
        try {
            vertices.add("z");
            System.out.println("vertices().add(\"z\")   -> allowed");
        } catch (UnsupportedOperationException e) {
            System.out.println("vertices().add(\"z\")   -> UnsupportedOperationException");
        }
        Map<String, Integer> targets = graph.targets("a");
        targets.put("z", 1);
        System.out.println("targets(\"a\").put(z)   -> graph unchanged: " + graph.targets("a"));
        System.out.println(indent(graph.toString()));
        System.out.println();
    }

    private static void tryEdge(String source, String target, int weight) {
        String call = "new Edge(" + quote(source) + ", " + quote(target) + ", " + weight + ")";
        try {
            new Edge<>(source, target, weight);
            System.out.println(call + " -> created");
        } catch (IllegalArgumentException e) {
            System.out.println(call + " -> IllegalArgumentException: " + e.getMessage());
        }
    }

    private static String quote(String label) {
        return label == null ? "null" : "\"" + label + "\"";
    }

    private static String indent(String text) {
        return "  toString():\n    " + text.replace("\n", "\n    ");
    }
}
