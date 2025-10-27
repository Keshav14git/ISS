import java.util.*;

public class program11 {
    private static final Map<String, List<String>> grammar = new HashMap<>();
    private static final Map<String, Map<String, String>> parsingTable = new HashMap<>();
    private static final Stack<String> stack = new Stack<>();

    static {
        // Define the grammar
        grammar.put("E", Arrays.asList("T E'"));
        grammar.put("E'", Arrays.asList("+ T E'", "ε"));
        grammar.put("T", Arrays.asList("F T'"));
        grammar.put("T'", Arrays.asList("* F T'", "ε"));
        grammar.put("F", Arrays.asList("( E )", "id"));

        // Define the parsing table
        parsingTable.put("E", Map.of("id", "T E'", "(", "T E'"));
        parsingTable.put("E'", Map.of("+", "+ T E'", ")", "ε", "$", "ε"));
        parsingTable.put("T", Map.of("id", "F T'", "(", "F T'"));
        parsingTable.put("T'", Map.of("+", "ε", "", " F T'", ")", "ε", "$", "ε"));
        parsingTable.put("F", Map.of("id", "id", "(", "( E )"));
    }

    public static boolean parse(List<String> tokens) {
        stack.clear();
        stack.push("$");
        stack.push("E"); // Start symbol

        tokens.add("$"); // End marker

        System.out.printf("%-20s%-20s%-30s%n", "Stack", "Input", "Action");
        System.out.println("------------------------------------------------------------");

        int index = 0;
        while (!stack.isEmpty()) {
            String top = stack.peek();
            String currentToken = tokens.get(index);

            System.out.printf("%-20s%-20s", stack, tokens.subList(index, tokens.size()));

            if (top.equals(currentToken)) { // Match terminal
                stack.pop();
                index++;
                System.out.println("Match");
            } else if (grammar.containsKey(top)) { // Non-terminal
                String rule = parsingTable.getOrDefault(top, Collections.emptyMap()).get(currentToken);
                if (rule != null) {
                    stack.pop();
                    if (!rule.equals("ε")) { // Push rule in reverse order
                        List<String> symbols = new ArrayList<>(Arrays.asList(rule.split(" ")));
                        Collections.reverse(symbols);
                        stack.addAll(symbols);
                    }
                    System.out.println("Apply: " + top + " → " + rule);
                } else {
                    System.out.println("Error: No rule found");
                    return false;
                }
            } else {
                System.out.println("Error: Mismatched token");
                return false;
            }
        }

        System.out.println("\nParsing successful!");
        return true;
    }

    public static void main(String[] args) {
        List<String> tokens = Arrays.asList("id", "+", "id", "*", "id"); // Example input: id + id * id
        parse(new ArrayList<>(tokens));
    }
}
