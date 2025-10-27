import java.util.*;

class Symbol {
    private String name;
    private String type;
    private int address;
    private int scope;

    public Symbol(String name, String type, int address, int scope) {
        this.name = name;
        this.type = type;
        this.address = address;
        this.scope = scope;
    }

    public String getName() {
        return name;
    }

    public String getType() {
        return type;
    }

    public int getAddress() {
        return address;
    }

    public int getScope() {
        return scope;
    }

    @Override
    public String toString() {
        return "Symbol{name='" + name + "', type='" + type + "', address=" + address + ", scope=" + scope + "}";
    }
}

public class SymbolTable {
    private Map<String, List<Symbol>> table;
    private int currentScope;

    public SymbolTable() {
        table = new HashMap<>();
        currentScope = 0;
    }

    public void enterScope() {
        currentScope++;
    }

    public void exitScope() {
        for (String key : table.keySet()) {
            table.get(key).removeIf(symbol -> symbol.getScope() == currentScope);
        }
        currentScope--;
    }

    public void insert(String name, String type, int address) {
        Symbol symbol = new Symbol(name, type, address, currentScope);
        table.putIfAbsent(name, new ArrayList<>());
        table.get(name).add(symbol);
        System.out.println("Inserted: " + symbol);
    }

    public Symbol lookup(String name) {
        List<Symbol> symbols = table.get(name);
        if (symbols != null) {
            for (int i = symbols.size() - 1; i >= 0; i--) {
                if (symbols.get(i).getScope() <= currentScope) {
                    return symbols.get(i);
                }
            }
        }
        return null;
    }

    public void display() {
        System.out.println("Symbol Table:");
        for (List<Symbol> symbols : table.values()) {
            for (Symbol symbol : symbols) {
                System.out.println(symbol);
            }
        }
    }

    public static void main(String[] args) {
        SymbolTable symbolTable = new SymbolTable();
        symbolTable.insert("x", "int", 100);
        symbolTable.enterScope();
        symbolTable.insert("y", "float", 104);
        symbolTable.insert("z", "char", 108);
        System.out.println("Lookup x: " + symbolTable.lookup("x"));
        symbolTable.exitScope();
        symbolTable.display();
    }
}
