package io.floci.az.services.graph;

import io.floci.az.services.entra.DirectoryObject;
import io.floci.az.services.entra.GraphDirectoryStore;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.function.Predicate;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTimeoutPreemptively;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DirectoryFilterTest {

    private static final DirectoryObject USER =
            GraphDirectoryStore.user("tenant", "u1", "ana@example.test", "Ana", "ana@partner.test");

    @Test
    void anyWhitespaceSeparatesComparisons() {
        assertTrue(DirectoryFilter.USERS.compile("id eq 'none'  \t or   id eq 'u1'").test(USER));
        assertFalse(DirectoryFilter.USERS.compile("id eq 'u1'   and   id eq 'none'").test(USER));
    }

    @Test
    void aLongRunOfWhitespaceIsParsedInLinearTime() {
        Predicate<DirectoryObject> filter = assertTimeoutPreemptively(Duration.ofSeconds(5),
                () -> DirectoryFilter.USERS.compile("id" + " ".repeat(500_000) + "eq 'u1'"));
        assertTrue(filter.test(USER));
    }
}
