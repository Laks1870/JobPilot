package com.example.jobpilot.agent;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryConversationMemoryTest {

    @Test
    void keepsOnlyTheMostRecentTurns() {
        InMemoryConversationMemory m = new InMemoryConversationMemory();
        for (int i = 1; i <= 10; i++) m.append("k", new ConversationMemory.Turn("q" + i, "a" + i));

        List<ConversationMemory.Turn> turns = m.recent("k");
        assertEquals(InMemoryConversationMemory.MAX_TURNS, turns.size());
        assertEquals("q10", turns.get(turns.size() - 1).user());
        assertEquals("q5", turns.get(0).user());
    }

    @Test void unknownKeyGivesEmptyList() {
        assertTrue(new InMemoryConversationMemory().recent("nope").isEmpty());
    }
}