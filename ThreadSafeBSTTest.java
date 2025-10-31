import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ThreadSafeBSTTest {
    public static void main(String[] args) throws InterruptedException {
        System.out.println("=== ThreadSafeBST Test Suite ===\n");
        
        testBasicOperations();
        testByteArrayComparison();
        testConcurrentReads();
        testConcurrentWrites();
        testMixedConcurrentOperations();
        
        System.out.println("\n=== All tests completed ===");
    }
    
    /**
     * Test basic put and get operations.
     */
    private static void testBasicOperations() {
        System.out.println("Test 1: Basic Operations");
        ThreadSafeBST bst = new ThreadSafeBST();
        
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
        System.out.println("  ✓ Multiple keys work correctly\n");
    }
    
    /**
     * Test byte array comparison logic.
     */
    private static void testByteArrayComparison() {
        System.out.println("Test 2: Byte Array Comparison");
        ThreadSafeBST bst = new ThreadSafeBST();
        
        // Insert in non-sorted order
        bst.put(new byte[]{3}, "three".getBytes());
        bst.put(new byte[]{1}, "one".getBytes());
        bst.put(new byte[]{5}, "five".getBytes());
        bst.put(new byte[]{2}, "two".getBytes());
        bst.put(new byte[]{4}, "four".getBytes());
        
        // Verify all can be retrieved
        assert arrayEquals(bst.get(new byte[]{1}), "one".getBytes());
        assert arrayEquals(bst.get(new byte[]{2}), "two".getBytes());
        assert arrayEquals(bst.get(new byte[]{3}), "three".getBytes());
        assert arrayEquals(bst.get(new byte[]{4}), "four".getBytes());
        assert arrayEquals(bst.get(new byte[]{5}), "five".getBytes());
        System.out.println("  ✓ Byte array ordering works correctly\n");
    }
    
    /**
     * Test concurrent read operations.
     */
    private static void testConcurrentReads() throws InterruptedException {
        System.out.println("Test 3: Concurrent Reads");
        ThreadSafeBST bst = new ThreadSafeBST();
        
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
        System.out.println("Test 4: Concurrent Writes");
        ThreadSafeBST bst = new ThreadSafeBST();
        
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
        System.out.println("  ✓ " + successCount + " concurrent writes successful\n");
    }
    
    /**
     * Test mixed concurrent read and write operations.
     */
    private static void testMixedConcurrentOperations() throws InterruptedException {
        System.out.println("Test 5: Mixed Concurrent Operations");
        ThreadSafeBST bst = new ThreadSafeBST();
        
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
        System.out.println("  ✓ All writes persisted correctly\n");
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
