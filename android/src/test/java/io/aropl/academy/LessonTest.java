package io.aropl.academy;

import static org.junit.Assert.*;
import org.junit.Test;

public class LessonTest {
    @Test public void appendsLearnerTextWithoutChangingTheHandoff() {
        String handoff = "جلسه ۲\nH5: فروش منهای ___";
        assertEquals("Guide\n\n" + handoff, Lesson.prompt("Guide", handoff));
    }

    @Test public void refusesBlankOrOversizedRequests() {
        assertNull(Lesson.prompt("Guide", " \n\t"));
        assertNull(Lesson.prompt("Guide", new String(new char[32769]).replace('\0', 'x')));
    }
}
