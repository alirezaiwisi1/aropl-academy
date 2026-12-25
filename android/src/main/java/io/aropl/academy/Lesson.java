package io.aropl.academy;

final class Lesson {
    static String prompt(String guide, String request) {
        // Leave room for the mentor guide and chooser extras in Android's Binder transaction.
        if (request.length() > 32768 || request.trim().isEmpty()) return null;
        return guide + "\n\n" + request;
    }
}
