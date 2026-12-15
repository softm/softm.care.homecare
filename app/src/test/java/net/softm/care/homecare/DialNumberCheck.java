package net.softm.care.homecare;

/** Runs with javac/java; no Android runtime or test dependency required. */
public final class DialNumberCheck {
    public static void main(String[] args) {
        check("032-348-6321", "0323486321");
        check(" (02) 897.0078 ", "028970078");
        check("//0323486321", "0323486321");
        check("+82 32 348 6321", "+82323486321");
        check("０３２\u00a0３４８\u00a0６３２１", "0323486321");
        check("1588-1234", "15881234");
        for (String bad : new String[]{null, "", "//", "---", "미확인", "123", "++82323486321",
                "0323486321/0323486322", "0323486321;ext=2", "*123#", "1234567890123456"}) {
            check(bad, null);
        }
        System.out.println("PASS: 18 phone normalization and invalid-number cases");
    }
    private static void check(String input, String expected) {
        String actual = DialNumber.normalize(input);
        if (!java.util.Objects.equals(expected, actual)) throw new AssertionError("Unexpected normalization: " + input);
    }
}
