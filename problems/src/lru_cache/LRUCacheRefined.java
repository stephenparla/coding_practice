package src.lru_cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;

public class LRUCacheRefined {

    private final int capacity;
    private final Map<Integer, Node> cache = new HashMap<>();
    private final Node head = new Node(0, 0);
    private final Node tail = new Node(0, 0);
    private final ReentrantLock lock = new ReentrantLock(); // Use a ReentrantLock for thread safety

    public LRUCacheRefined(int capacity) {
        if (capacity <= 0) {
            throw new IllegalArgumentException("capacity must be positive");
        }
        this.capacity = capacity;
        head.next = tail;
        tail.prev = head;
    }

    public int get(int key) {
        lock.lock();
        try {   
            Node node = cache.get(key);
            if (node == null) {
                return -1;
            }
            moveToFront(node);
            return node.value;
        } finally {
            lock.unlock();
        }
    }               

    public void put(int key, int value) {
        lock.lock();
        try {           
            Node node = cache.get(key);
            if (node != null) {
                node.value = value;
                moveToFront(node);
                return;
            }
            if (cache.size() == capacity) {
                Node lru = tail.prev;
                unlink(lru);
                cache.remove(lru.key);
            }
            Node newNode = new Node(key, value);
            cache.put(key, newNode);
            addToFront(newNode);
        } finally {
            lock.unlock();
        }
    }

    private void moveToFront(Node node) {
        unlink(node);
        addToFront(node);
    }

    private void addToFront(Node node) {
        node.prev = head;
        node.next = head.next;
        head.next.prev = node;
        head.next = node;
    }

    private void unlink(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    private static final class Node {
        final int key;
        int value;
        Node prev, next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    }
}

/*
Core points to make LRU thread-safe:
1. Identify the shared mutable state. The HashMap, the list pointers (prev/next), head/tail, and node.value. All of it must be protected.
2. get is a write. It reorders the list, so it needs exclusive access, just like put. Don't use a read lock for get.
3. Use one lock for both methods. The map and list must change together atomically. If they're guarded by different locks, another thread can see a node in the list but not in the map.
4. Make the whole operation atomic. Check-then-act sequences (get the node, then move it; check size, then evict) must sit inside one critical section. Don't rely on ConcurrentHashMap alone, because the map being thread-safe doesn't make the map-plus-list combination safe.
5. Always unlock in finally. If an exception is thrown and the lock isn't released, every other thread blocks forever.
6. Keep the critical section small. Do only the map and pointer work inside the lock. No I/O, no loading from the database, no callbacks while holding it.
7. Don't leak internal state. Keep Node private, and don't return live references or let callers mutate nodes outside the lock.
 */
