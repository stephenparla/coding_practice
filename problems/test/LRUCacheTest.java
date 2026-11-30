package test;

import src.lru_cache.LRUCache;

public class LRUCacheTest {
    private static int testsPassed;

    public static void main(String[] args) {
        testStandardEviction();
        testKeyZeroInsertion();
        testUpdatingExistingKeyMovesItToMostRecent();
        testGettingKeyMovesItToMostRecent();
        testCapacityOne();
        testCapacityZero();
        testMissingKey();

        System.out.println(testsPassed + " tests passed.");
    }

    private static void testStandardEviction() {
        LRUCache cache = new LRUCache(2);
        cache.put(1, 1);
        cache.put(2, 2);
        assertEquals(1, cache.get(1), "get existing key 1");

        cache.put(3, 3);
        assertEquals(-1, cache.get(2), "evict least recently used key 2");

        cache.put(4, 4);
        assertEquals(-1, cache.get(1), "evict key 1 after another insertion");
        assertEquals(3, cache.get(3), "key 3 remains in cache");
        assertEquals(4, cache.get(4), "key 4 remains in cache");
    }

    private static void testKeyZeroInsertion() {
        LRUCache cache = new LRUCache(2);
        cache.put(0, 10);
        cache.put(1, 11);

        assertEquals(10, cache.get(0), "insert and retrieve key 0");

        cache.put(2, 12);
        assertEquals(-1, cache.get(1), "key 1 is evicted after key 0 is accessed");
        assertEquals(10, cache.get(0), "key 0 remains after key 1 is evicted");
    }

    private static void testUpdatingExistingKeyMovesItToMostRecent() {
        LRUCache cache = new LRUCache(2);
        cache.put(1, 100);
        cache.put(2, 200);
        cache.put(1, 101);

        cache.put(3, 300);

        assertEquals(-1, cache.get(2), "key 2 is evicted after key 1 is updated");
        assertEquals(101, cache.get(1), "updated key 1 has its new value");
        assertEquals(300, cache.get(3), "key 3 remains in cache");
    }

    private static void testGettingKeyMovesItToMostRecent() {
        LRUCache cache = new LRUCache(2);
        cache.put(1, 10);
        cache.put(2, 20);
        assertEquals(10, cache.get(1), "access key 1");

        cache.put(3, 30);

        assertEquals(-1, cache.get(2), "key 2 is evicted after key 1 is accessed");
        assertEquals(10, cache.get(1), "key 1 remains most recently used");
    }

    private static void testCapacityOne() {
        LRUCache cache = new LRUCache(1);
        cache.put(7, 70);
        assertEquals(70, cache.get(7), "get key in one-entry cache");

        cache.put(8, 80);
        assertEquals(-1, cache.get(7), "key 7 is evicted in one-entry cache");
        assertEquals(80, cache.get(8), "key 8 replaces key 7");
    }

    private static void testCapacityZero() {
        LRUCache cache = new LRUCache(0);
        cache.put(0, 100);

        assertEquals(-1, cache.get(0), "zero-capacity cache stores no entries");
    }

    private static void testMissingKey() {
        LRUCache cache = new LRUCache(2);
        assertEquals(-1, cache.get(99), "missing key returns minus one");

        cache.put(5, 50);
        assertEquals(-1, cache.get(55), "another missing key returns minus one");
    }

    private static void assertEquals(int expected, int actual, String testName) {
        if (expected != actual) {
            throw new AssertionError(testName + ": expected " + expected + " but got " + actual);
        }
        testsPassed++;
    }
}
