import java.util.Arrays;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

/**
 * Thread-safe Left-Leaning Red-Black BST implementation.
 * Based on Sedgewick and Wayne's algorithms (algs4.cs.princeton.edu).
 * 
 * A Left-Leaning Red-Black BST is a BST that represents 2-3 trees as BSTs.
 * Red links lean left and represent 3-nodes in the 2-3 tree.
 * 
 * Guarantees:
 * - Balanced: height is guaranteed to be ~log N
 * - Thread-safe: uses ReadWriteLock for concurrent access
 * - O(log N) worst-case for get() and put()
 * 
 * @author Adapted from Robert Sedgewick and Kevin Wayne
 * https://algs4.cs.princeton.edu/code/edu/princeton/cs/algs4/RedBlackBST.java.html
 */
public class ThreadSafeRedBlackBST {
    private static final boolean RED   = true;
    private static final boolean BLACK = false;

    private Node root;
    private final ReadWriteLock lock;

    /**
     * Internal node class for the Red-Black BST.
     */
    private static class Node {
        byte[] key; // key
        byte[] value; // associated value
        Node left, right; // left and right subtrees
        boolean color; // color of parent link
        int size; // subtree count

        Node(byte[] key, byte[] value, boolean color, int size) {
            this.key = key;
            this.value = value;
            this.color = color;
            this.size = size;
        }
    }

    /**
     * Constructs an empty thread-safe Red-Black BST.
     */
    public ThreadSafeRedBlackBST() {
        this.root = null;
        this.lock = new ReentrantReadWriteLock();
    }


    /**
     * Retrieves the value associated with the given key.
     * Thread-safe: multiple concurrent reads allowed.
     * 
     * @param key the key to search for
     * @return the value associated with the key, or null if key not found
     * @throws IllegalArgumentException if key is null
     */
    public byte[] get(byte[] key) {
        if (key == null) {
            throw new IllegalArgumentException("argument to get() is null");
        }
        
        lock.readLock().lock();
        try {
            return get(root, key);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Inserts or updates a key-value pair in the Red-Black BST.
     * Thread-safe: exclusive write access.
     * 
     * @param key the key to insert or update
     * @param value the value to associate with the key
     * @throws IllegalArgumentException if key or value is null
     */
    public void put(byte[] key, byte[] value) {
        if (key == null) {
            throw new IllegalArgumentException("first argument to put() is null");
        }
        if (value == null) {
            throw new IllegalArgumentException("second argument to put() is null");
        }
        
        lock.writeLock().lock();
        try {
            root = put(root, key, value);
            root.color = BLACK;  // root is always black
        } finally {
            lock.writeLock().unlock();
        }
    }

    /***************************************************************************
     * Standard BST search 
     ***************************************************************************/
    
    private byte[] get(Node x, byte[] key) {
        while (x != null) {
            int cmp = compareByteArrays(key, x.key);
            if (cmp < 0) {
                x = x.left;
            } else if (cmp > 0) {
                x = x.right;
            } else {
                return copyArray(x.value);
            }
        }
        return null;
    }

    /***************************************************************************
     * Red-Black tree insertion.
     ***************************************************************************/
    
    private Node put(Node h, byte[] key, byte[] value) {
        if (h == null) {
            return new Node(copyArray(key), copyArray(value), RED, 1);
        }

        int cmp = compareByteArrays(key, h.key);
        if (cmp < 0) {
            h.left = put(h.left, key, value);
        } else if (cmp > 0) {
            h.right = put(h.right, key, value);
        } else {
            h.value = copyArray(value); // update existing key
        }

        // Fix-up any right-leaning links
        if (isRed(h.right) && !isRed(h.left)) {
            h = rotateLeft(h);
        }
        if (isRed(h.left) && isRed(h.left.left)) {
            h = rotateRight(h);
        }
        if (isRed(h.left) && isRed(h.right)) {
            flipColors(h);
        }

        h.size = size(h.left) + size(h.right) + 1;
        return h;
    }
    
    /***************************************************************************
     * Red-Black tree helper functions.
     ***************************************************************************/
    
    /**
     * Is node x red? Returns false if x is null.
     */
    private boolean isRed(Node x) {
        if (x == null) return false;
        return x.color == RED;
    }
    
    /**
     * Number of nodes in subtree rooted at x; 0 if x is null.
     */
    private int size(Node x) {
        if (x == null) return 0;
        return x.size;
    }
    
    /**
     * Make a left-leaning link lean to the right.
     */
    private Node rotateRight(Node h) {
        assert (h != null) && isRed(h.left);
        Node x = h.left;
        h.left = x.right;
        x.right = h;
        x.color = h.color;
        h.color = RED;
        x.size = h.size;
        h.size = size(h.left) + size(h.right) + 1;
        return x;
    }
    
    /**
     * Make a right-leaning link lean to the left.
     */
    private Node rotateLeft(Node h) {
        assert (h != null) && isRed(h.right);
        Node x = h.right;
        h.right = x.left;
        x.left = h;
        x.color = h.color;
        h.color = RED;
        x.size = h.size;
        h.size = size(h.left) + size(h.right) + 1;
        return x;
    }
    
    /**
     * Flip the colors of a node and its two children.
     */
    private void flipColors(Node h) {
        // h must have opposite color of its two children
        assert (h != null) && (h.left != null) && (h.right != null);
        assert (!isRed(h) && isRed(h.left) && isRed(h.right)) ||
                (isRed(h) && !isRed(h.left) && !isRed(h.right));
        h.color = !h.color;
        h.left.color = !h.left.color;
        h.right.color = !h.right.color;
    }

     /***************************************************************************
     * Utility functions.
     ***************************************************************************/
    
    /**
     * Compares two byte arrays lexicographically.
     * 
     * @param a first byte array
     * @param b second byte array
     * @return negative if a < b, zero if a == b, positive if a > b
     */
    private int compareByteArrays(byte[] a, byte[] b) {
        int minLength = Math.min(a.length, b.length);

        for (int i = 0; i < minLength; i++) {
            // Compare as unsigned bytes
            int byteA = a[i] & 0xFF;
            int byteB = b[i] & 0xFF;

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

    /**
     * Returns the height of the tree (for debugging/verification).
     * Not thread-safe - for internal testing only.
     * 
     * @return the height of the BST (a 1-node tree has height 0)
     */
    int height() {
        return height(root);
    }
    
    private int height(Node x) {
        if (x == null) return -1;
        return 1 + Math.max(height(x.left), height(x.right));
    }
    
    /**
     * Returns the number of key-value pairs in this symbol table.
     * 
     * @return the number of key-value pairs
     */
    public int size() {
        lock.readLock().lock();
        try {
            return size(root);
        } finally {
            lock.readLock().unlock();
        }
    }
    
    /**
     * Is this symbol table empty?
     * 
     * @return true if empty, false otherwise
     */
    public boolean isEmpty() {
        lock.readLock().lock();
        try {
            return root == null;
        } finally {
            lock.readLock().unlock();
        }
    }

    /***************************************************************************
     * Check integrity of Red-Black tree data structure (for testing).
     ***************************************************************************/
    
    /**
     * Checks if the tree maintains Red-Black BST invariants.
     * Not thread-safe - for testing only.
     */
    boolean check() {
        if (!isBST()) {
            System.err.println("Not in symmetric order");
            return false;
        }
        if (!isSizeConsistent()) {
            System.err.println("Subtree counts not consistent");
            return false;
        }
        if (!is23()) {
            System.err.println("Not a 2-3 tree");
            return false;
        }
        if (!isBalanced()) {
            System.err.println("Not balanced");
            return false;
        }
        return true;
    }
    
    // Does this binary tree satisfy symmetric order?
    private boolean isBST() {
        return isBST(root, null, null);
    }
    
    private boolean isBST(Node x, byte[] min, byte[] max) {
        if (x == null) return true;
        if (min != null && compareByteArrays(x.key, min) <= 0) return false;
        if (max != null && compareByteArrays(x.key, max) >= 0) return false;
        return isBST(x.left, min, x.key) && isBST(x.right, x.key, max);
    }
    
    // Are the size fields correct?
    private boolean isSizeConsistent() {
        return isSizeConsistent(root);
    }
    
    private boolean isSizeConsistent(Node x) {
        if (x == null) return true;
        if (x.size != size(x.left) + size(x.right) + 1) return false;
        return isSizeConsistent(x.left) && isSizeConsistent(x.right);
    }
    
    // Does the tree have no red right links, and at most one (left)
    // red links in a row on any path?
    private boolean is23() {
        return is23(root);
    }
    
    private boolean is23(Node x) {
        if (x == null) return true;
        if (isRed(x.right)) return false;
        if (x != root && isRed(x) && isRed(x.left)) return false;
        return is23(x.left) && is23(x.right);
    }
    
    // Do all paths from root to leaf have same number of black edges?
    private boolean isBalanced() {
        int black = 0;  // number of black links on path from root to min
        Node x = root;
        while (x != null) {
            if (!isRed(x)) black++;
            x = x.left;
        }
        return isBalanced(root, black);
    }
    
    // Does every path from the root to a leaf have the given number of black links?
    private boolean isBalanced(Node x, int black) {
        if (x == null) return black == 0;
        if (!isRed(x)) black--;
        return isBalanced(x.left, black) && isBalanced(x.right, black);
    }
}
