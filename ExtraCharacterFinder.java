public class ExtraCharacterFinder {

    // Returns the extra character in t (where t = s + 1 extra char, shuffled or not)
    public static char findExtraChar(String s, String t) {
        int xor = 0;

        for (int i = 0; i < s.length(); i++) {
            xor ^= s.charAt(i);
        }

        for (int i = 0; i < t.length(); i++) {
            xor ^= t.charAt(i);
        }

        return (char) xor;
    }

    // Returns the first non-repeating character, or null if none exists.
    public static Character firstNonRepeatingChar(String input) {
        if (input == null || input.isEmpty()) {
            return null;
        }

        int[] frequency = new int[Character.MAX_VALUE + 1];

        for (int i = 0; i < input.length(); i++) {
            frequency[input.charAt(i)]++;
        }

        for (int i = 0; i < input.length(); i++) {
            char c = input.charAt(i);
            if (frequency[c] == 1) {
                return c;
            }
        }

        return null;
    }

    // Returns true if input is a palindrome (ignoring case and non-alphanumeric chars).
    public static boolean isPalindrome(String input) {
        if (input == null) {
            return false;
        }

        int left = 0;
        int right = input.length() - 1;

        while (left < right) {
            char l = input.charAt(left);
            char r = input.charAt(right);

            if (!Character.isLetterOrDigit(l)) {
                left++;
                continue;
            }
            if (!Character.isLetterOrDigit(r)) {
                right--;
                continue;
            }

            if (Character.toLowerCase(l) != Character.toLowerCase(r)) {
                return false;
            }

            left++;
            right--;
        }

        return true;
    }

    public static void main(String[] args) {
        String s = "swiss";
        Character result = firstNonRepeatingChar(s);
        System.out.println("Input: " + s);
        System.out.println("First non-repeating character: " + (result == null ? "None" : result));

        String palindromeInput = "A man, a plan, a canal: Panama";
        System.out.println("Palindrome input: " + palindromeInput);
        System.out.println("Is palindrome: " + isPalindrome(palindromeInput));
    }
}
