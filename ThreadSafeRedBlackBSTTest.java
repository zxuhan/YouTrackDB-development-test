import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.Random;

/**
 * Comprehensive test suite for ThreadSafeRedBlackBST.
 * Tests correctness, thread safety, and Red-Black tree properties.
 */
public class ThreadSafeRedBlackBSTTest {
    
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== ThreadSafeRedBlackBST Test Suite ===\n");
        
        testBasicOperations();
        testTreeBalance();
        testRedBlackProperties();
        testSequentialInserts();
        testRandomInserts();
        testConcurrentReads();
        testConcurrentWrites();
        testMixedConcurrentOperations();
        testStressTest();
        
        System.out.println("\n=== All tests completed successfully ===");
    }
    
    /**
     * Test basic put and get operations.
     */
    private static void testBasicOperations() {
        System.out.println("Test 1: Basic Operations");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        
        // Test single put/get
        byte[] key1 = "key1".getBytes();
        byte[] value1 = "value1".getBytes();
        bst.put(key1, value1);
        byte[] result1 = bst.get(key1);
        assert arrayEquals(result1, value1) : "Failed: basic put/get";
        System.out.println("  ✓ Basic put/get works");
        
        // Test update
        byte[] value2 = "value2".getBytes();
        bst.put(key1, value2);
        byte[] result2 = bst.get(key1);
        assert arrayEquals(result2, value2) : "Failed: update value";
        System.out.println("  ✓ Update works");
        
        // Test non-existent key
        byte[] result3 = bst.get("nonexistent".getBytes());
        assert result3 == null : "Failed: non-existent key should return null";
        System.out.println("  ✓ Non-existent key returns null");
        
        // Test multiple keys
        bst.put("apple".getBytes(), "a".getBytes());
        bst.put("zebra".getBytes(), "z".getBytes());
        bst.put("banana".getBytes(), "b".getBytes());
        
        assert arrayEquals(bst.get("apple".getBytes()), "a".getBytes());
        assert arrayEquals(bst.get("zebra".getBytes()), "z".getBytes());
        assert arrayEquals(bst.get("banana".getBytes()), "b".getBytes());
        System.out.println("  ✓ Multiple keys work correctly");
        
        // Verify tree integrity
        assert bst.check() : "Failed: tree integrity check";
        System.out.println("  ✓ Tree integrity maintained\n");
    }
    
    /**
     * Test that the tree maintains balance (height ~ log N).
     */
    private static void testTreeBalance() {
        System.out.println("Test 2: Tree Balance");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        
        int n = 1000;
        for (int i = 0; i < n; i++) {
            String key = String.format("%05d", i);
            bst.put(key.getBytes(), ("value" + i).getBytes());
        }
        
        int height = bst.height();
        int maxHeight = (int)(2 * Math.ceil(Math.log(n + 1) / Math.log(2)));
        
        System.out.println("  Inserted " + n + " sequential keys");
        System.out.println("  Tree height: " + height);
        System.out.println("  Max allowed height (2*log N): " + maxHeight);
        assert height <= maxHeight : "Failed: tree too tall, not balanced";
        System.out.println("  ✓ Tree maintains logarithmic height");
        
        // Verify all keys can be retrieved
        int found = 0;
        for (int i = 0; i < n; i++) {
            String key = String.format("%05d", i);
            if (bst.get(key.getBytes()) != null) {
                found++;
            }
        }
        assert found == n : "Failed: could not retrieve all keys";
        System.out.println("  ✓ All " + n + " keys retrievable\n");
    }
    
    /**
     * Test Red-Black tree properties.
     */
    private static void testRedBlackProperties() {
        System.out.println("Test 3: Red-Black Tree Properties");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        
        // Insert various patterns
        String[] keys = {"M", "E", "R", "C", "X", "A", "H", "S", "L", "P", "T"};
        for (String key : keys) {
            bst.put(key.getBytes(), key.toLowerCase().getBytes());
        }
        
        boolean isValid = bst.check();
        assert isValid : "Failed: Red-Black tree properties violated";
        System.out.println("  ✓ BST ordering maintained");
        System.out.println("  ✓ No right-leaning red links");
        System.out.println("  ✓ No two consecutive red links");
        System.out.println("  ✓ Perfect black balance");
        System.out.println("  ✓ Size fields consistent\n");
    }
    
    /**
     * Test sequential inserts (worst case for unbalanced BST).
     */
    private static void testSequentialInserts() {
        System.out.println("Test 4: Sequential Inserts (Worst Case for BST)");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        
        int n = 500;
        // Insert in ascending order (would degenerate to linked list in basic BST)
        for (int i = 0; i < n; i++) {
            bst.put(String.format("%04d", i).getBytes(), ("val" + i).getBytes());
        }
        
        int height = bst.height();
        int maxHeight = (int)(2 * Math.ceil(Math.log(n + 1) / Math.log(2)));
        
        System.out.println("  Inserted " + n + " keys in ascending order");
        System.out.println("  Tree height: " + height);
        System.out.println("  Height if unbalanced: " + (n - 1));
        System.out.println("  Max allowed (2*log N): " + maxHeight);
        
        assert height <= maxHeight : "Failed: tree not maintaining balance";
        assert bst.check() : "Failed: tree integrity violated";
        System.out.println("  ✓ Tree remains balanced despite sequential inserts\n");
    }
    
    /**
     * Test random inserts.
     */
    private static void testRandomInserts() {
        System.out.println("Test 5: Random Inserts");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        Random rand = new Random(42);
        
        int n = 1000;
        for (int i = 0; i < n; i++) {
            int key = rand.nextInt(10000);
            bst.put(String.format("%05d", key).getBytes(), ("value" + key).getBytes());
        }
        
        int height = bst.height();
        int size = bst.size();
        int maxHeight = (int)(2 * Math.ceil(Math.log(size + 1) / Math.log(2)));
        
        System.out.println("  Inserted " + n + " random keys");
        System.out.println("  Actual size (unique keys): " + size);
        System.out.println("  Tree height: " + height);
        System.out.println("  Max allowed height: " + maxHeight);
        
        assert height <= maxHeight : "Failed: tree height exceeds bound";
        assert bst.check() : "Failed: tree integrity violated";
        System.out.println("  ✓ Tree maintains balance with random inserts\n");
    }
    
    /**
     * Test concurrent read operations.
     */
    private static void testConcurrentReads() throws InterruptedException {
        System.out.println("Test 6: Concurrent Reads");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        
        // Populate with data
        for (int i = 0; i < 100; i++) {
            bst.put(("key" + i).getBytes(), ("value" + i).getBytes());
        }
        
        int numThreads = 10;
        int readsPerThread = 1000;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);
        AtomicInteger successCount = new AtomicInteger(0);
        
        for (int t = 0; t < numThreads; t++) {
            executor.submit(() -> {
                try {
                    for (int i = 0; i < readsPerThread; i++) {
                        int keyNum = i % 100;
                        byte[] result = bst.get(("key" + keyNum).getBytes());
                        if (arrayEquals(result, ("value" + keyNum).getBytes())) {
                            successCount.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
        
        int expected = numThreads * readsPerThread;
        assert successCount.get() == expected : 
            "Failed: expected " + expected + " successful reads, got " + successCount.get();
        System.out.println("  ✓ " + successCount.get() + " concurrent reads successful\n");
    }
    
    /**
     * Test concurrent write operations.
     */
    private static void testConcurrentWrites() throws InterruptedException {
        System.out.println("Test 7: Concurrent Writes");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        
        int numThreads = 10;
        int writesPerThread = 100;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);
        
        for (int t = 0; t < numThreads; t++) {
            final int threadId = t;
            executor.submit(() -> {
                try {
                    for (int i = 0; i < writesPerThread; i++) {
                        String key = "thread" + threadId + "_key" + i;
                        String value = "thread" + threadId + "_value" + i;
                        bst.put(key.getBytes(), value.getBytes());
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
        
        // Verify all writes succeeded
        int successCount = 0;
        for (int t = 0; t < numThreads; t++) {
            for (int i = 0; i < writesPerThread; i++) {
                String key = "thread" + t + "_key" + i;
                String value = "thread" + t + "_value" + i;
                byte[] result = bst.get(key.getBytes());
                if (arrayEquals(result, value.getBytes())) {
                    successCount++;
                }
            }
        }
        
        int expected = numThreads * writesPerThread;
        assert successCount == expected : 
            "Failed: expected " + expected + " values, found " + successCount;
        
        // Verify tree integrity after concurrent writes
        assert bst.check() : "Failed: tree integrity violated after concurrent writes";
        
        System.out.println("  ✓ " + successCount + " concurrent writes successful");
        System.out.println("  ✓ Tree integrity maintained after concurrent writes\n");
    }
    
    /**
     * Test mixed concurrent read and write operations.
     */
    private static void testMixedConcurrentOperations() throws InterruptedException {
        System.out.println("Test 8: Mixed Concurrent Operations");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        
        // Prepopulate
        for (int i = 0; i < 50; i++) {
            bst.put(("initial" + i).getBytes(), ("value" + i).getBytes());
        }
        
        int numReaders = 5;
        int numWriters = 5;
        int operationsPerThread = 500;
        
        ExecutorService executor = Executors.newFixedThreadPool(numReaders + numWriters);
        CountDownLatch latch = new CountDownLatch(numReaders + numWriters);
        AtomicInteger readSuccess = new AtomicInteger(0);
        AtomicInteger writeSuccess = new AtomicInteger(0);
        
        // Start reader threads
        for (int t = 0; t < numReaders; t++) {
            executor.submit(() -> {
                try {
                    for (int i = 0; i < operationsPerThread; i++) {
                        int keyNum = i % 50;
                        byte[] result = bst.get(("initial" + keyNum).getBytes());
                        if (result != null) {
                            readSuccess.incrementAndGet();
                        }
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        // Start writer threads
        for (int t = 0; t < numWriters; t++) {
            final int threadId = t;
            executor.submit(() -> {
                try {
                    for (int i = 0; i < operationsPerThread; i++) {
                        String key = "writer" + threadId + "_" + i;
                        String value = "val" + threadId + "_" + i;
                        bst.put(key.getBytes(), value.getBytes());
                        writeSuccess.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        executor.awaitTermination(10, TimeUnit.SECONDS);
        
        System.out.println("  ✓ " + readSuccess.get() + " concurrent reads successful");
        System.out.println("  ✓ " + writeSuccess.get() + " concurrent writes successful");
        
        // Verify writes persisted
        int verifyCount = 0;
        for (int t = 0; t < numWriters; t++) {
            for (int i = 0; i < operationsPerThread; i++) {
                String key = "writer" + t + "_" + i;
                if (bst.get(key.getBytes()) != null) {
                    verifyCount++;
                }
            }
        }
        
        int expectedWrites = numWriters * operationsPerThread;
        assert verifyCount == expectedWrites : 
            "Failed: expected " + expectedWrites + " persisted writes, found " + verifyCount;
        
        // Verify tree integrity
        assert bst.check() : "Failed: tree integrity violated after mixed operations";
        
        System.out.println("  ✓ All writes persisted correctly");
        System.out.println("  ✓ Tree integrity maintained\n");
    }
    
    /**
     * Stress test with high concurrency and many operations.
     */
    private static void testStressTest() throws InterruptedException {
        System.out.println("Test 9: Stress Test");
        ThreadSafeRedBlackBST bst = new ThreadSafeRedBlackBST();
        
        int numThreads = 20;
        int operationsPerThread = 1000;
        
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        CountDownLatch latch = new CountDownLatch(numThreads);
        AtomicInteger operations = new AtomicInteger(0);
        Random rand = new Random(42);
        
        long startTime = System.currentTimeMillis();
        
        for (int t = 0; t < numThreads; t++) {
            final int threadId = t;
            executor.submit(() -> {
                Random threadRand = new Random(threadId);
                try {
                    for (int i = 0; i < operationsPerThread; i++) {
                        if (threadRand.nextBoolean()) {
                            // Write operation
                            String key = "key" + threadRand.nextInt(1000);
                            String value = "value" + threadId + "_" + i;
                            bst.put(key.getBytes(), value.getBytes());
                        } else {
                            // Read operation
                            String key = "key" + threadRand.nextInt(1000);
                            bst.get(key.getBytes());
                        }
                        operations.incrementAndGet();
                    }
                } finally {
                    latch.countDown();
                }
            });
        }
        
        latch.await();
        executor.shutdown();
        executor.awaitTermination(30, TimeUnit.SECONDS);
        
        long endTime = System.currentTimeMillis();
        long duration = endTime - startTime;
        
        System.out.println("  Threads: " + numThreads);
        System.out.println("  Operations: " + operations.get());
        System.out.println("  Duration: " + duration + " ms");
        System.out.println("  Throughput: " + (operations.get() * 1000 / duration) + " ops/sec");
        System.out.println("  Final tree size: " + bst.size());
        System.out.println("  Final tree height: " + bst.height());
        
        // Verify tree integrity after stress test
        assert bst.check() : "Failed: tree integrity violated after stress test";
        System.out.println("  ✓ Tree integrity maintained under stress\n");
    }
    
    /**
     * Helper method to compare byte arrays.
     */
    private static boolean arrayEquals(byte[] a, byte[] b) {
        if (a == null && b == null) return true;
        if (a == null || b == null) return false;
        if (a.length != b.length) return false;
        for (int i = 0; i < a.length; i++) {
            if (a[i] != b[i]) return false;
        }
        return true;
    }
}