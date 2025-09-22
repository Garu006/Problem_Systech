package dao;

import java.util.concurrent.atomic.AtomicInteger;

/** Generador simple de IDs incrementales. */
public final class Ids {
    private static final AtomicInteger GEN = new AtomicInteger(1);
    private Ids() {}
    public static int next() { return GEN.getAndIncrement(); }
}
