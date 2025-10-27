import java.util.*;

public class program8 {
    static Map<Character, List<String>> grammar = new HashMap<>();
    static Map<Character, Set<Character>> followSet = new HashMap<>();
    static char startSymbol;

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("Enter number of productions:");
        int n = scanner.nextInt();
        scanner.nextLine();

        System.out.println("Enter productions (Format: A->BC|b):");
        for (int i = 0; i < n; i++) {
            String production = scanner.nextLine();
            char nonTerminal = production.charAt(0);
            String rhs = production.substring(3);
            grammar.putIfAbsent(nonTerminal, new ArrayList<>());
            grammar.get(nonTerminal).addAll(Arrays.asList(rhs.split("\\|")));
            followSet.putIfAbsent(nonTerminal, new HashSet<>());
        }

        System.out.println("Enter the start symbol:");
        startSymbol = scanner.next().charAt(0);
        followSet.get(startSymbol).add('$'); // Add EOF symbol to start symbol

        for (char nt : grammar.keySet()) {
            computeFollow(nt);
        }

        System.out.println("FOLLOW sets:");
        for (char nt : followSet.keySet()) {
            System.out.println("FOLLOW(" + nt + ") = " + followSet.get(nt));
        }
    }

    static void computeFollow(char nonTerminal) {
        for (Map.Entry<Character, List<String>> entry : grammar.entrySet()) {
            char lhs = entry.getKey();
            for (String rhs : entry.getValue()) {
                for (int i = 0; i < rhs.length(); i++) {
                    if (rhs.charAt(i) == nonTerminal) {
                        if (i + 1 < rhs.length()) {
                            char next = rhs.charAt(i + 1);
                            if (Character.isUpperCase(next)) {
                                followSet.get(nonTerminal).addAll(firstOf(next));
                                followSet.get(nonTerminal).remove('ε'); // Remove epsilon if present
                            } else {
                                followSet.get(nonTerminal).add(next);
                            }
                        } else if (lhs != nonTerminal) {
                            followSet.get(nonTerminal).addAll(followSet.get(lhs));
                        }
                    }
                }
            }
        }
    }

    static Set<Character> firstOf(char nt) {
        Set<Character> first = new HashSet<>();
        for (String rhs : grammar.get(nt)) {
            char firstChar = rhs.charAt(0);
            if (Character.isUpperCase(firstChar)) {
                first.addAll(firstOf(firstChar));
            } else {
                first.add(firstChar);
            }
        }
        return first;
    }
}
    

