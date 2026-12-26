package io.aropl.academy;

final class Lesson {
    // Leave room for the mentor guide and chooser extras in Android's Binder transaction.
    static final int MAX_REQUEST = 32768;
    static final int MAX_PROMPT = 64 * 1024;

    static String prompt(String guide, String request) {
        if (request.length() > MAX_REQUEST || request.trim().isEmpty()) return null;
        return guide + "\n\n" + request;
    }

    /** What the page hands the app: the guide plus the learner's text, never empty or oversized. */
    static boolean fits(String text) {
        return text != null && !text.trim().isEmpty() && text.length() <= MAX_PROMPT;
    }
}
