# Thread-Safe Binary Search Tree Implementation

I implemented two versions to demonstrate trade-offs:

## Basic BST [`ThreadSafeBST.java`](./ThreadSafeBST.java)

### Pros
- Simple implementation
- Easy to understand and maintain
- Fast with random data insertion

### Cons
- Can become unbalanced
- Degenerates to linked list with sorted data
- Unpredictable performance

### Time Complexity
- **Best case**: O(log N) - balanced tree
- **Average case**: O(log N) - random insertions
- **Worst case**: O(N) - sorted insertions

## Red-Black BST [`ThreadSafeRedBlackBST.java`](./ThreadSafeRedBlackBST.java)

### Pros
- Self-balancing - always stays balanced
- Guaranteed O(log N) performance
- Handles any insertion order efficiently
- Production-ready

### Cons
- More complex implementation
- Harder to understand (rotations, color flips)
- Extra memory per node (color field)

### Time Complexity
- **Best case**: O(log N)
- **Average case**: O(log N)
- **Worst case**: O(log N)
