## Code Review

You are reviewing the following code submitted as part of a task to implement an item cache in a highly concurrent
application. The anticipated load includes: thousands of reads per second, hundreds of writes per second, tens of
concurrent threads.
Your objective is to identify and explain the issues in the implementation that must be addressed before deploying the
code to production. Please provide a clear explanation of each issue and its potential impact on production behaviour.

```kotlin
import java.util.concurrent.ConcurrentHashMap

class SimpleCache<K, V> {
    private val cache = ConcurrentHashMap<K, CacheEntry<V>>()
    private val ttlMs = 60000 // 1 minute

    data class CacheEntry<V>(val value: V, val timestamp: Long)

    fun put(key: K, value: V) {
        cache[key] = CacheEntry(value, System.currentTimeMillis())
    }

    fun get(key: K): V? {
        val entry = cache[key]
        if (entry != null) {
            if (System.currentTimeMillis() - entry.timestamp < ttlMs) {
                return entry.value
            }
        }
        return null
    }

    fun size(): Int {
        return cache.size
    }
}
```

# Code review response starts here

1. Memory Leak caused by No Eviction Strategy
   Impact: Application will eventually crash with OutOfMemoryError
   The cache never removes expired entries. When you check get(), it returns null for expired items but leaves them in
   the map. Under load (hundreds of writes/second), this means:
   360,000+ entries accumulate per hour. Hence, Memory grows unbounded until the JVM runs out of heap space

2. Race Condition in get() Method
   Impact: Stale or null data returned to clients
   For example in this snippet:
   ```kotlin val entry = cache[key]  // Thread 1 reads entry
   // Thread 2 could remove/update entry here
   if (entry != null) {
   if (System.currentTimeMillis() - entry.timestamp < ttlMs) {
   return entry.value  // Could return stale data
   }
   }
   ```
   With tens of concurrent threads, this check-then-act pattern is unsafe.
   Between reading entry and checking its timestamp, another thread could have: Removed the entry or Updated it with new data

3. Time-Based Race Condition
   Impact: Inconsistent behavior at TTL boundaries
   ```kotlin // Thread A
   put(key, value)  // timestamp = T

   // Thread B (59,999 ms later)
   get(key)  // valid, returns value

   // Thread C (60,001 ms later)  
   get(key)  // expired, returns null

   // Thread D
   get(key)  // still sees expired entry
    ```
   Multiple threads can observe different states of the same entry around expiration time. Some see valid data, others see
   expired. This creates unpredictable behavior that's difficult to debug in production.

4. No Maximum Size Limit
   Impact: Unbounded memory growth even without TTL issues
   There's no cap on cache size. A malicious actor or buggy client could:
   Insert millions of unique keys
   Exhaust memory before TTL even matters
   Cause cascading failures across the application

5. System.currentTimeMillis() Performance Issue
   Impact: Performance degradation under high read load
   At thousands of reads/second, calling System.currentTimeMillis() on every get() operation:
   Is relatively expensive (syscall overhead)
   Can become a bottleneck on heavily loaded systems
   Adds unnecessary latency to the hot path

6. Missing Metrics
   No way to track:
   Cache hit/miss ratios
   Eviction rates
   Memory usage
   Performance characteristics

7. No Null Value Handling
   Storing null values will throw NPE.

8. TTL is hardcoded.
   It should be in a configuration file or passed as a parameter to the constructor.