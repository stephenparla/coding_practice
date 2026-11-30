package src.lru_cache;

import java.util.HashMap;
import java.util.Map;

public class LRUCache {

    private int capacity;
    private Map<Integer, Node> cache;
    private Node head;
    private Node tail;

    public LRUCache(int capacity) {
        this.capacity = capacity;
        this.cache = new HashMap<>();
        this.head = new Node(0, 0);
        this.tail = new Node(0, 0);
        this.head.next = this.tail;
        this.tail.prev = this.head;
    }
    
    public int get(int key) {
        Node node = cache.get(key);
        if (node == null) {
            return -1;
        }
        // Move the accessed node to the head (most recently used)
        removeNode(node);
        addNode(node);
        return node.value;
    }
    
    public void put(int key, int value) {
        Node node = cache.get(key);
        if (node == null) {
            // Create a new node
            Node newNode = new Node(key, value);
            cache.put(key, newNode);
            addNode(newNode);
            // Check if we need to remove the least recently used node
            if (cache.size() > capacity) {
                Node lastNode = tail.prev;
                removeNode(lastNode);
                cache.remove(lastNode.key);
            }
        } else {
            // Update the value of the existing node
            node.value = value;
            // Move the updated node to the head (most recently used)
            removeNode(node);
            addNode(node);
        }
    }

    private void addNode(Node node) {
        node.prev = head;
        node.next = head.next;

        head.next.prev = node;
        head.next = node;
    }

    private void removeNode(Node node) {
        node.prev.next = node.next;
        node.next.prev = node.prev;
    }

    class Node {
        int key;
        int value;
        Node prev;
        Node next;

        Node(int key, int value) {
            this.key = key;
            this.value = value;
        }
    } 
}

// Review
/**
Improvements:
Naming: addNode and removeNode are fine, but addToFront and moveToFront say what they do. Extracting moveToFront(node) removes the duplicated remove-then-add pair in get and put.
Fields should be final: capacity, cache, head, tail never change.
Node should be private static final class: it doesn't use the outer instance, so a non-static inner class carries a pointless hidden reference to the LRUCache.
Capacity validation: the constraints say capacity >= 1, but mentioning a guard (IllegalArgumentException for capacity <= 0) shows production thinking. With capacity 0, your code would insert then immediately evict, which works by accident, so say it out loud.
Narration: in a real interview, state complexity and test cases unprompted. You didn't include them, so I've added them below.
 */
