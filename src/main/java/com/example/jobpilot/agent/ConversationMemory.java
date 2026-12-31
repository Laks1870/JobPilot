package com.example.jobpilot.agent;

import java.util.List;

public interface ConversationMemory {
    record Turn(String user,String assistant){}
    List<Turn> recent(String key);
    void append(String key,Turn turn);
}
