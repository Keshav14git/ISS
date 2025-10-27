import java.util.*;

public class FollowSetComputer {
    private Map<String, Set<String>> grammar;
    private Map<String, Set<String>> firstSets;
    private Map<String, Set<String>> followSets;
    private String startSymbol;

    public FollowSetComputer(Map<String, Set<String>> grammar, String startSymbol) {
        this.grammar = grammar;
        this.startSymbol = startSymbol;
        this.firstSets = new HashMap<>();
        this.followSets = new HashMap<>();
        computeFirstSets();
        initializeFollowSets();
        computeFollowSets();
    }

    private void initializeFollowSets() {
        for (String nonTerminal : grammar.keySet()) {
            followSets.put(nonTerminal, new HashSet<>());
        }
        followSets.get(startSymbol).add("$");
    }

    private void computeFirstSets() {
        for (String nonTerminal : grammar.keySet()) {
            firstSets.put(nonTerminal, new HashSet<>());
        }
        boolean changed;
        do {
            changed = false;
            for (Map.Entry<String, Set<String>> entry : grammar.entrySet()) {
                String nonTerminal = entry.getKey();
                Set<String> productions = entry.getValue();
                for (String production : productions) {
                    String[] symbols = production.split(" ");
                    if (symbols[0].equals("ε")) {
                        if (firstSets.get(nonTerminal).add("ε")) {
                            changed = true;
                        }
                        continue;
                    }
                    if (!grammar.containsKey(symbols[0])) {
                        if (firstSets.get(nonTerminal).add(symbols[0])) {
                            changed = true;
                        }
                    } else {
                        Set<String> firstOfSymbol = firstSets.get(symbols[0]);
                        if (firstOfSymbol != null) {
                            Set<String> firstWithoutEpsilon = new HashSet<>(firstOfSymbol);
                            firstWithoutEpsilon.remove("ε");
                            if (firstSets.get(nonTerminal).addAll(firstWithoutEpsilon)) {
                                changed = true;
                            }
                        }
                    }
                }
            }
        } while (changed);
    }

    private Set<String> getFirstOfSequence(String[] sequence) {
        Set<String> firstSet = new HashSet<>();
        for (int i = 0; i < sequence.length; i++) {
            String symbol = sequence[i];
            if (!grammar.containsKey(symbol)) {
                firstSet.add(symbol);
                break;
            }
            Set<String> symbolFirst = firstSets.get(symbol);
            Set<String> symbolFirstWithoutEpsilon = new HashSet<>(symbolFirst);
            symbolFirstWithoutEpsilon.remove("ε");
            firstSet.addAll(symbolFirstWithoutEpsilon);
            if (!symbolFirst.contains("ε")) {
                break;
            }
            if (i == sequence.length - 1 && symbolFirst.contains("ε")) {
                firstSet.add("ε");
            }
        }
        return firstSet;
    }

    private void computeFollowSets() {
        boolean changed;
        do {
            changed = false;
            for (Map.Entry<String, Set<String>> entry : grammar.entrySet()) {
                String nonTerminal = entry.getKey();
                Set<String> productions = entry.getValue();
                for (String production : productions) {
                    if (production.equals("ε")) continue;
                    String[] symbols = production.split(" ");
                    for (int i = 0; i < symbols.length; i++) {
                        String currentSymbol = symbols[i];
                        if (!grammar.containsKey(currentSymbol)) {
                            continue;
                        }
                        if (i < symbols.length - 1) {
                            String[] remainingSymbols = Arrays.copyOfRange(symbols, i + 1, symbols.length);
                            Set<String> firstOfRemainder = getFirstOfSequence(remainingSymbols);
                            Set<String> firstWithoutEpsilon = new HashSet<>(firstOfRemainder);
                            firstWithoutEpsilon.remove("ε");
                            if (followSets.get(currentSymbol).addAll(firstWithoutEpsilon)) {
                                changed = true;
                            }
                            if (firstOfRemainder.contains("ε")) {
                                if (followSets.get(currentSymbol).addAll(followSets.get(nonTerminal))) {
                                    changed = true;
                                }
                            }
                        } else {
                            if (followSets.get(currentSymbol).addAll(followSets.get(nonTerminal))) {
                                changed = true;
                            }
                        }
                    }
                }
            }
        } while (changed);
    }

    public Map<String, Set<String>> getFollowSets() {
        return followSets;
    }

    public static void main(String[] args) {
        Map<String, Set<String>> grammar = new HashMap<>();
        grammar.put("E", new HashSet<>(Arrays.asList("T E'")));
        grammar.put("E'", new HashSet<>(Arrays.asList("+ T E'", "ε")));
        grammar.put("T", new HashSet<>(Arrays.asList("F T'")));
        grammar.put("T'", new HashSet<>(Arrays.asList("* F T'", "ε")));
        grammar.put("F", new HashSet<>(Arrays.asList("( E )", "id")));
        FollowSetComputer computer = new FollowSetComputer(grammar, "E");
        Map<String, Set<String>> followSets = computer.getFollowSets();
        System.out.println("Follow Sets:");
        for (Map.Entry<String, Set<String>> entry : followSets.entrySet()) {
            System.out.println("Follow(" + entry.getKey() + ") = " + entry.getValue());
        }
    }
}
