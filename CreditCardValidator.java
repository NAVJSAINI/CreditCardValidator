import java.util.Scanner;

public class CreditCardValidator {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter a credit card number (digits, or with spaces/dashes): ");
        String input = scanner.nextLine().trim();

        // Remove non-digit characters so user can paste "4388-5760-1841-0707" or "4388576018410707"
        String digitsOnly = input.replaceAll("\\D", "");
        if (digitsOnly.length() == 0) {
            System.out.println("No digits entered. Exiting.");
            return;
        }

        long number;
        try {
            number = Long.parseLong(digitsOnly);
        } catch (NumberFormatException e) {
            System.out.println("The number is too large or invalid.");
            return;
        }

        if (isValid(number)) {
            System.out.println(number + " is valid");
        } else {
            System.out.println(number + " is invalid");
        }
    }

    /** Return true if the card number is valid */
    public static boolean isValid(long number) {
        int size = getSize(number);
        // Step 1: must have 13 to 16 digits
        if (size < 13 || size > 16) return false;

        // Step 2: must have a valid prefix
        if (!(prefixMatched(number, 4)   // Visa
           || prefixMatched(number, 5)   // Master
           || prefixMatched(number, 37)  // American Express
           || prefixMatched(number, 6))) // Discover
            return false;

        // Step 3: Luhn check
        int sum = sumOfDoubleEvenPlace(number) + sumOfOddPlace(number);
        return sum % 10 == 0;
    }

    /** Get the result from Step 2: double every second digit from right to left,
     *  sum the resulting digits (if doubling produces two digits, add those digits) */
    public static int sumOfDoubleEvenPlace(long number) {
        int sum = 0;
        boolean isEvenPlace = false; // rightmost digit is position 1 (odd)
        while (number > 0) {
            int digit = (int) (number % 10);
            number /= 10;
            if (isEvenPlace) {
                sum += getDigit(digit * 2);
            }
            isEvenPlace = !isEvenPlace;
        }
        return sum;
    }

    /** Return this number if it is a single digit, otherwise return sum of the two digits */
    public static int getDigit(int number) {
        if (number < 10) return number;
        // if number is 12 -> 1 + 2 = 3
        return number / 10 + number % 10;
    }

    /** Return sum of odd-place digits in number (places counted from right starting at 1) */
    public static int sumOfOddPlace(long number) {
        int sum = 0;
        boolean isOddPlace = true;
        while (number > 0) {
            int digit = (int) (number % 10);
            number /= 10;
            if (isOddPlace) {
                sum += digit;
            }
            isOddPlace = !isOddPlace;
        }
        return sum;
    }

    /** Return true if the number d is a prefix for number */
    public static boolean prefixMatched(long number, int d) {
        int dSize = getSize((long) d);
        return getPrefix(number, dSize) == d;
    }

    /** Return the number of digits in d */
    public static int getSize(long d) {
        return Long.toString(Math.abs(d)).length();
    }

    /** Return the first k number of digits from number. If number's digits < k, return number. */
    public static long getPrefix(long number, int k) {
        int size = getSize(number);
        if (size <= k) return number;
        long divisor = 1;
        for (int i = 0; i < size - k; i++) {
            divisor *= 10L;
        }
        return number / divisor;
    }
}
