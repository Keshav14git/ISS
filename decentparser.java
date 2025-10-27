import java.util.Scanner;

public class decentparser {
    private String input;
    private int position;
    private char currentToken;

    public decentparser() {
        this.position = 0;
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        
        System.out.println("Recursive Descent Parser");
        System.out.println("This parser handles expressions with +, -, *, /, parentheses, and numbers");
        System.out.println("Example inputs: 2+3*4, (5+3)*2, 7*(4-2)/3");
        System.out.print("\nEnter an expression to parse: ");
        
        String expression = scanner.nextLine().trim();
        scanner.close();
        
        decentparser parser = new decentparser();
        
        try {
            double result = parser.parse(expression);
            System.out.println("Parsing successful!");
            System.out.println("Result: " + result);
        } catch (Exception e) {
            System.out.println("Error parsing expression: " + e.getMessage());
        }
    }

    public double parse(String input) {
        this.input = input;
        this.position = 0;
        
        if (input.length() > 0) {
            currentToken = input.charAt(position);
        } else {
            throw new RuntimeException("Empty input");
        }
        
        double result = parseExpression();
        
        if (position < input.length()) {
            throw new RuntimeException("Unexpected character: " + currentToken);
        }
        
        return result;
    }

    private void nextToken() {
        position++;
        if (position < input.length()) {
            currentToken = input.charAt(position);
        } else {
            currentToken = '\0';
        }
    }

    private void skipWhitespace() {
        while (position < input.length() && Character.isWhitespace(currentToken)) {
            nextToken();
        }
    }

    private double parseExpression() {
        double result = parseTerm();
        
        skipWhitespace();
        while (position < input.length() && (currentToken == '+' || currentToken == '-')) {
            char operator = currentToken;
            nextToken();
            double term = parseTerm();
            
            if (operator == '+') {
                result += term;
            } else {
                result -= term;
            }
            
            skipWhitespace();
        }
        
        return result;
    }

    private double parseTerm() {
        double result = parseFactor();
        
        skipWhitespace();
        while (position < input.length() && (currentToken == '*' || currentToken == '/')) {
            char operator = currentToken;
            nextToken();
            double factor = parseFactor();
            
            if (operator == '*') {
                result *= factor;
            } else {
                if (factor == 0) {
                    throw new ArithmeticException("Division by zero");
                }
                result /= factor;
            }
            
            skipWhitespace();
        }
        
        return result;
    }

    private double parseFactor() {
        skipWhitespace();
        
        if (currentToken == '(') {
            nextToken();
            double result = parseExpression();
            
            skipWhitespace();
            if (currentToken != ')') {
                throw new RuntimeException("Expected closing parenthesis");
            }
            nextToken();
            return result;
        } else if (Character.isDigit(currentToken) || currentToken == '.') {
            return parseNumber();
        } else {
            throw new RuntimeException("Unexpected character: " + currentToken);
        }
    }

    private double parseNumber() {
        StringBuilder sb = new StringBuilder();
        
        while (position < input.length() && Character.isDigit(currentToken)) {
            sb.append(currentToken);
            nextToken();
        }
        
        if (currentToken == '.') {
            sb.append(currentToken);
            nextToken();
            
            while (position < input.length() && Character.isDigit(currentToken)) {
                sb.append(currentToken);
                nextToken();
            }
        }
        
        if (sb.length() == 0) {
            throw new RuntimeException("Expected a number");
        }
        
        return Double.parseDouble(sb.toString());
    }
}