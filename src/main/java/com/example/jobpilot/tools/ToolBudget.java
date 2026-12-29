package com.example.jobpilot.tools;

public class ToolBudget {
    private final int max;
    private int used=0;
    public ToolBudget(int max) {
        this.max = max;
    }
    public synchronized boolean tryUse(){
        if(used>=max) return false;
        used++;
        return true;
    }
    public synchronized int used(){
        return used;
    }
}
