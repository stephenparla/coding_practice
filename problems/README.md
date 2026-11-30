# LRU Cache

## Interview Question

Design a data structure that supports:

- `get(key)`: return the value associated with `key`, or `-1` if the key does not exist.
- `put(key, value)`: insert or update a key. If the cache reaches its capacity, remove the least recently used key first.

Both operations should run in $O(1)$ average time.

Example:

```text
LRUCache cache = new LRUCache(2);
cache.put(1, 1);
cache.put(2, 2);
cache.get(1);       // 1
cache.put(3, 3);    // removes key 2
cache.get(2);       // -1
cache.put(4, 4);    // removes key 1
cache.get(1);       // -1
cache.get(3);       // 3
cache.get(4);       // 4
```

## Basic Interview Approach

Use a hash map for $O(1)$ key lookup and a doubly linked list to track usage order:

- **Head side**: most recently used
- **Tail side**: least recently used
- On `get`, move the found node to the head.
- On `put`, update an existing node or insert a new node at the head.
- If the capacity is exceeded, remove the tail node and its key from the map.

## Complexity

- `get`: $O(1)$
- `put`: $O(1)$
- Space: $O(capacity)$

## Review Notes

- What should happen when capacity is zero?
- Why does a singly linked list not fit this problem efficiently?
- Which nodes must be updated in a doubly linked list?
- Test updates of existing keys separately from insertion.

## Folder Structure

```text
problems/
├── src/
│   └── LRUCache.java
├── test/
│   └── LRUCacheTest.java
└── README.md
```

## Run Tests

From the `LRUCache` directory:

```bash
javac -d out src/*.java test/*.java
java -cp out LRUCacheTest
```
