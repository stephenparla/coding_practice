package src.lru_cache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.LongSupplier;


/*
Open question?
When the cache is full and some other entry has already expired, 
we currently evict the valid LRU entry. How would you change put so expired entries are removed first, 
and what would it cost? 
Give me your approach, and a hint: think about whether entries in the list are 
ordered by expiry time, and whether a second structure helps.

Ans: I would add another DS ArrayDeque.

Your answers, reviewed:
Good instinct. A second structure ordered by write time is the right idea, and ArrayDeque works, with one catch you should be ready for.
Why it works
With a fixed TTL, entries expire in the order they were written. The oldest write is at the front of the deque and the newest at the back, so the next entry to expire is always peekFirst().
expiryQueue (front -> back):  [oldest write] ... [newest write]
To purge, look at the front: if it's expired, remove it and repeat. Stop at the first one that isn't expired, because everything behind it is newer.
The catch: removing from the middle
An entry can leave the cache without being at the front of the deque:
LRU eviction removes it.
put on an existing key resets its expiry, so its old deque position is now wrong.
ArrayDeque.remove(Object) is O(n), which defeats the purpose. The fix is lazy deletion: leave the stale item in the deque and skip it when it reaches the front.
An item is stale if its node is no longer in the map, or its expiresAt no longer matches the node's current one.

Cleaner alternative:
Give each node a second pair of pointers (expPrev, expNext) and keep a second doubly linked list ordered 
by write time. Removal from the middle becomes O(1) and exact, there are no stale entries, and memory stays
bounded by capacity. The cost is more pointer code. This is how you'd get strict O(1) with no caveats.
If each entry had its own TTL, write order no longer equals expiry order, and you'd need a min-heap keyed
by expiresAt (with lazy deletion), giving O(log n).

Question:
Still open from before: how would you make this generic as LRUCache<K, V>, and how do you represent a "missing" result when null can be a 
legitimate value? Consider Optional<V> versus returning null, and what -1 was doing for us.

Ans:
What -1 was doing for us
It was a sentinel value: a special return value that means "no result." The caller checks if (result == -1) to tell "missing" from "found."
Once the cache becomes LRUCache<K, V>:
V could be Integer, String, User, anything.
-1 might be a perfectly valid stored value.
There is no universal "impossible value" for an arbitrary V.
The null problem
The obvious replacement is returning null for "missing." That works until someone stores null as a legitimate value:
java
cache.put("k", null);
cache.get("k");   // returns null: is the key missing, or is the value null?
The caller can't tell the two apart. That ambiguity is the real issue.

public void put(K key, V value) {
        Objects.requireNonNull(key);
        Objects.requireNonNull(value);
        // ... same logic as before
    }


 */

public class TtlLRUCacheExpiry {

    private final int capacity;
    private final long ttlNanos;
    private final LongSupplier clock;
    private final Map<Integer, Node> cache = new HashMap<>();
    private final ReentrantLock lock = new ReentrantLock();

    // LRU list sentinels: head = most recently used, tail.prev = LRU
    private final Node lruHead = new Node(0, 0, 0);
    private final Node lruTail = new Node(0, 0, 0);

    // Expiry list sentinels: head = newest write, tail.prev = oldest write
    private final Node expHead = new Node(0, 0, 0);
    private final Node expTail = new Node(0, 0, 0);

    public TtlLRUCacheExpiry(int capacity, long ttlNanos) {
        this(capacity, ttlNanos, System::nanoTime);
    }

    TtlLRUCacheExpiry(int capacity, long ttlNanos, LongSupplier clock) {
        if (capacity <= 0 || ttlNanos <= 0) throw new IllegalArgumentException();
        this.capacity = capacity;
        this.ttlNanos = ttlNanos;
        this.clock = clock;
        lruHead.next = lruTail;  lruTail.prev = lruHead;
        expHead.expNext = expTail;  expTail.expPrev = expHead;
    }

    public int get(int key) {
        lock.lock();
        try {
            Node node = cache.get(key);
            if (node == null) return -1;
            if (isExpired(node)) {
                removeCompletely(node);
                return -1;
            }
            lruUnlink(node);            // get refreshes recency only,
            lruAddToFront(node);        // not the expiry position
            return node.value;
        } finally {
            lock.unlock();
        }
    }

    public void put(int key, int value) {
        lock.lock();
        try {
            long expiresAt = clock.getAsLong() + ttlNanos;
            Node node = cache.get(key);

            if (node != null) {                       // overwrite existing key
                node.value = value;
                node.expiresAt = expiresAt;
                lruUnlink(node);   lruAddToFront(node);
                expUnlink(node);   expAddToFront(node);   // newest write
                return;
            }

            if (cache.size() == capacity) {
                purgeExpired();                       // reclaim dead entries first
            }
            if (cache.size() == capacity) {
                removeCompletely(lruTail.prev);       // evict true LRU
            }

            Node n = new Node(key, value, expiresAt);
            cache.put(key, n);
            lruAddToFront(n);
            expAddToFront(n);
        } finally {
            lock.unlock();
        }
    }

    // Caller must hold the lock
    private void purgeExpired() {
        while (expTail.expPrev != expHead && isExpired(expTail.expPrev)) {
            removeCompletely(expTail.expPrev);
        }
    }

    private boolean isExpired(Node n) {
        return clock.getAsLong() - n.expiresAt >= 0;  // overflow-safe
    }

    // Remove from both lists AND the map
    private void removeCompletely(Node n) {
        lruUnlink(n);
        expUnlink(n);
        cache.remove(n.key);
    }

    // ---- LRU list helpers ----
    private void lruAddToFront(Node n) {
        n.prev = lruHead;
        n.next = lruHead.next;
        lruHead.next.prev = n;
        lruHead.next = n;
    }

    private void lruUnlink(Node n) {
        n.prev.next = n.next;
        n.next.prev = n.prev;
    }

    // ---- Expiry list helpers ----
    private void expAddToFront(Node n) {
        n.expPrev = expHead;
        n.expNext = expHead.expNext;
        expHead.expNext.expPrev = n;
        expHead.expNext = n;
    }

    private void expUnlink(Node n) {
        n.expPrev.expNext = n.expNext;
        n.expNext.expPrev = n.expPrev;
    }

    private static final class Node {
        final int key;
        int value;
        long expiresAt;
        Node prev, next;          // LRU list
        Node expPrev, expNext;    // expiry list

        Node(int key, int value, long expiresAt) {
            this.key = key;
            this.value = value;
            this.expiresAt = expiresAt;
        }
    }
}