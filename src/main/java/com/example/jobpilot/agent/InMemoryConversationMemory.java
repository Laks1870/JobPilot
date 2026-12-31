package com.example.jobpilot.agent;

import org.springframework.stereotype.Component;

import java.util.*;

@Component
public class InMemoryConversationMemory implements ConversationMemory {
    static final int MAX_TURNS=6;
    static final int MAX_CONVERSATIONS=1000;
    private final Map<String, Deque<Turn>> store = new LinkedHashMap<String, Deque<Turn>>(16, 0.75f, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<String, Deque<Turn>> eldest) {
            return size() > MAX_CONVERSATIONS;
        }
    };

    @Override
    public synchronized List<Turn> recent(String key) {
        Deque<Turn> turns = store.get(key);
        return turns == null ? List.of() : List.copyOf(turns);
    }

    @Override
    public synchronized void append(String key, Turn turn) {
        Deque<Turn> turns = store.computeIfAbsent(key, k -> new ArrayDeque<>());
        turns.addLast(turn);
        while (turns.size() > MAX_TURNS) {
            turns.removeFirst();
        }
    }
}
