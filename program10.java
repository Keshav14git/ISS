import java.util.*;

class program10 {
    private Map<String, List<String>> grammar = new HashMap<>();
    private Map<String, Set<Character>> firstSets = new HashMap<>();
    private Map<String, Set<Character>> followSets = new HashMap<>();
    private Map<String, Map<Character, String>> parsingTable = new HashMap<>();

    public program10() {
        defineGrammar();
        computeFirstSets();
        computeFollowSets();
        constructParsingTable();
        displayParsingTable();
    }

    private void defineGrammar() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter number of grammar rules: ");
        int n = scanner.nextInt();
        scanner.nextLine();

        for (int i = 0; i < n; i++) {
            System.out.print("Enter rule (e.g., E->TX): ");
            String input = scanner.nextLine();
            String[] parts = input.split("->");
            String nonTerminal = parts[0].trim();
            List<String> productions = Arrays.asList(parts[1].trim().replace("^", "ε").split("\\|"));
            grammar.put(nonTerminal, productions);
        }
        scanner.close();
    }

    private void computeFirstSets() {
        for (String nonTerminal : grammar.keySet()) {
            firstSets.put(nonTerminal, new HashSet<>());
        }

        boolean changed;
        do {
            changed = false;
            for (String nonTerminal : grammar.keySet()) {
                for (String production : grammar.get(nonTerminal)) {
                    for (int i = 0; i < production.length(); i++) {
                        char symbol = production.charAt(i);
                        if (!Character.isUpperCase(symbol)) { // Terminal or ε
                            changed |= firstSets.get(nonTerminal).add(symbol);
                            break;
                        } else { // Non-terminal
                            changed |= firstSets.get(nonTerminal).addAll(firstSets.get(String.valueOf(symbol)));
                            if (!firstSets.get(String.valueOf(symbol)).contains('ε')) {
                                break;
                            }
                        }
                    }
                }
            }
        } while (changed);
    }

    private void computeFollowSets() {
        for (String nonTerminal : grammar.keySet()) {
            followSets.put(nonTerminal, new HashSet<>());
        }

        String startSymbol = grammar.keySet().iterator().next();
        followSets.get(startSymbol).add('$'); // Start symbol gets '$'

        boolean changed;
        do {
            changed = false;
            for (String nonTerminal : grammar.keySet()) {
                for (String production : grammar.get(nonTerminal)) {
                    for (int i = 0; i < production.length(); i++) {
                        char symbol = production.charAt(i);
                        if (Character.isUpperCase(symbol)) { // Non-terminal
                            if (i + 1 < production.length()) {
                                char nextSymbol = production.charAt(i + 1);
                                if (!Character.isUpperCase(nextSymbol)) {
                                    changed |= followSets.get(String.valueOf(symbol)).add(nextSymbol);
                                } else {
                                    changed |= followSets.get(String.valueOf(symbol)).addAll(firstSets.get(String.valueOf(nextSymbol)));
                                    if (firstSets.get(String.valueOf(nextSymbol)).contains('ε')) {
                                        changed |= followSets.get(String.valueOf(symbol)).addAll(followSets.get(nonTerminal));
                                    }
                                }
                            } else {
                                changed |= followSets.get(String.valueOf(symbol)).addAll(followSets.get(nonTerminal));
                            }
                        }
                    }
                }
            }
        } while (changed);
    }

    private void constructParsingTable() {
        for (String nonTerminal : grammar.keySet()) {
            parsingTable.put(nonTerminal, new HashMap<>());

            for (String production : grammar.get(nonTerminal)) {
                if (production.equals("ε")) { // If production is ε, use FOLLOW set
                    for (char followSymbol : followSets.get(nonTerminal)) {
                        parsingTable.get(nonTerminal).put(followSymbol, production);
                    }
                } else {
                    for (int i = 0; i < production.length(); i++) {
                        char firstChar = production.charAt(i);
                        if (!Character.isUpperCase(firstChar)) { // Terminal
                            parsingTable.get(nonTerminal).put(firstChar, production);
                            break;
                        } else { // Non-terminal
                            for (char terminal : firstSets.get(String.valueOf(firstChar))) {
                                parsingTable.get(nonTerminal).put(terminal, production);
                            }
                            if (!firstSets.get(String.valueOf(firstChar)).contains('ε')) {
                                break;
                            }
                        }
                    }
                }
            }
        }
    }

    private void displayParsingTable() {
        System.out.println("\nPredictive Parsing Table:");
        for (String nonTerminal : parsingTable.keySet()) {
            System.out.print(nonTerminal + " -> ");
            for (Map.Entry<Character, String> entry : parsingTable.get(nonTerminal).entrySet()) {
                System.out.print("[" + entry.getKey() + " : " + entry.getValue() + "] ");
            }
            System.out.println();
        }
    }

    public static void main(String[] args) {
        new program10();
}
}
