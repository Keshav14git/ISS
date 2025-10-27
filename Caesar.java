import java.util.Scanner;

public class Caesar {

    public static void main(String[] args) {
        try (Scanner sc = new Scanner(System.in)) {
            System.out.println("Enter the string to be encrypted");
            String str = sc.nextLine();
            System.out.println("Enter the shift value");
            int shift = sc.nextInt();
            String encrypted = caesarEncrypt(str, shift);
            System.out.println("Encrypted string: " + encrypted);
            System.out.println("decrypted string");
            String decrypted = caesarDecrypt(encrypted, shift);
            System.out.println("Decrypted string: " + decrypted);
        }
            }
        
            public static String caesarDecrypt(String str, int shift) {
                StringBuilder sb = new StringBuilder();
                for (char c : str.toCharArray()) {
                    if (Character.isLetter(c)) {
                        char base = Character.isLowerCase(c) ? 'a' : 'A';
                        c = (char) ((c - base - shift + 26) % 26 + base);
                    }
                    sb.append(c);
                }
                return sb.toString();
            }
        
            public static String caesarEncrypt(String str, int shift) {
                StringBuilder sb = new StringBuilder();
                for (char c : str.toCharArray()) {
                    if (Character.isLetter(c)) {
                        char base = Character.isLowerCase(c) ? 'a' : 'A';
                        c = (char) ((c - base + shift) % 26 + base);
                    }
                    sb.append(c);
                }
                return sb.toString();
            }
}