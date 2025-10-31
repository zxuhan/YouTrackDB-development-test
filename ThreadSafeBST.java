import java.util.Arrays;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * A thread-safe Binary Search Tree implementation that stores byte[] keys and values.
 * Uses ReadWriteLock to allow multiple concurrent readers or a single writer.
 * 
 * Worst-case O(n) if tree is inbalanced.
 */
public class ThreadSafeBST {
    private Node root;
    private final ReadWriteLock lock;

    /**
     * Internal node class for the BST.
     */
    private static class Node {
        byte[] key;
        byte[] value;
        Node left;
        Node right;
        
        Node(byte[] key, byte[] value) {
            this.key = key;
            this.value = value;
            this.left = null;
            this.right = null;
        }
    }

    /**
     * Initializes an empty thread-safe BST.
     */
    public ThreadSafeBST() {
        this.root = null;
        this.lock = new ReentrantReadWriteLock();
    }
    
    /**
     * Get the value associated with the given key.
     * 
     * @param key the key to search for
     * @return the value associated with the key, or null if key not found
     * @throws IllegalArgumentException if key is null
     */
    public byte[] get(byte[] key) {
        if (key == null) {
            throw new IllegalArgumentException("calls get() with a null key");
        }

        lock.readLock().lock();
        try {
            Node node = getNode(root, key);
            return node == null ? null : copyArray(node.value);
        } finally {
            lock.readLock().unlock();
        }
    }

    /**
     * Inserts or updates a key-value pair in the BST.
     * 
     * @param key the key to insert or update
     * @param value the value to associate with the key
     * @throws IllegalArgumentException if key or value is null
     */
    public void put(byte[] key, byte[] value) {
        if (key == null) {
            throw new IllegalArgumentException("calls put() with a null key");
        }
        if (value == null) {
            throw new IllegalArgumentException("calls put() with a null value");
        }

        lock.writeLock().lock();
        try {
            root = putNode(root, key, value);
        } finally {
            lock.writeLock().unlock();
        }
    }
    

    /******************************************************
     * Helper methods
     ******************************************************/
    

    /**
     * Recursive helper method to find a node with the given key.
     * 
     * @param node the current node being examined
     * @param key the key to search for
     * @return the node containing the key, or null if not found
     */
    private Node getNode(Node node, byte[] key) {
        if (node == null) {
            return null;
        }

        int cmp = compareByteArrays(key, node.key);

        if (cmp < 0) {
            return getNode(node.left, key);
        } else if (cmp > 0) {
            return getNode(node.right, key);
        } else {
            return node;
        }
    }

    /**
     * Recursive helper method to insert or update a key-value pair.
     * 
     * @param node the current node being examined
     * @param key the key to insert or update
     * @param value the value to associate with the key
     * @return the updated subtree root
     */
    private Node putNode(Node node, byte[] key, byte[] value) {
        if (node == null) {
            return new Node(copyArray(key), copyArray(value));
        }

        int cmp = compareByteArrays(key, node.key);

        if (cmp < 0) {
            node.left = putNode(node.left, key, value);
        } else if (cmp > 0) {
            node.right = putNode(node.right, key, value);
        } else {
            node.value = copyArray(value);
        }

        return node;
    }

    /**
     * Compares two byte arrays lexicographically.
     * 
     * @param a first byte array
     * @param b second byte array
     * @return negative if a < b, zero if a == b, positive if a > b
     */
    private int compareByteArrays(byte[] a, byte[] b) {
        int minLength = Math.min(a.length, b.length);

        for (int i = 0; i < minLength; i += 1) {
            int byteA = a[i];
            int byteB = b[i];

            if (byteA != byteB) {
                return byteA - byteB;
            }
        }

        // If all bytes match up to minLength, the shorter array is "less than"
        return a.length - b.length;
    }
    
    /**
     * Creates a defensive copy of a byte array.
     * 
     * @param array the array to copy
     * @return a new array with the same contents
     */
    private byte[] copyArray(byte[] array) {
        if (array == null) {
            return null;
        }
        return Arrays.copyOf(array, array.length);
    }
}
