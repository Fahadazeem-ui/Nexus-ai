package com.nexusai.ai;

public final class CircuitBreaker {
    private final int threshold; private final long coolDownMs;
    private int failures; private long openUntil;
    public CircuitBreaker(int threshold, long coolDownMs){this.threshold=threshold;this.coolDownMs=coolDownMs;}
    public synchronized boolean allow(){ return System.currentTimeMillis()>=openUntil; }
    public synchronized void success(){ failures=0; openUntil=0; }
    public synchronized void failure(){ if(++failures>=threshold) openUntil=System.currentTimeMillis()+coolDownMs; }
    public synchronized String state(){ return allow()?"CLOSED":"OPEN"; }
}
