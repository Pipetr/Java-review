# Java Multi-threading — 8 Practice Problems with Solutions

Companion file to Day 3 of the 10-Day Java Interview Prep Plan. Work through these in order — they build in difficulty from basic thread creation to coordination utilities. For each one, try to solve it yourself first before reading the solution.

---

### Problem 1 — Alternating Print (Ping-Pong Threads)
**Task:** Use two threads to print numbers 1 to 10 alternately — Thread A prints odd numbers, Thread B prints even numbers, in correct order (1, 2, 3, 4...).

**Why interviewers ask this:** It tests whether you understand `wait()`/`notify()` coordination, not just `synchronized` in isolation.

**Solution:**
```java
public class PingPong {
    private static final Object lock = new Object();
    private static int counter = 1;
    private static final int MAX = 10;

    public static void main(String[] args) {
        Thread odd = new Thread(() -> printNumbers(true));
        Thread even = new Thread(() -> printNumbers(false));
        odd.start();
        even.start();
    }

    private static void printNumbers(boolean isOdd) {
        synchronized (lock) {
            while (counter <= MAX) {
                boolean counterIsOdd = (counter % 2 != 0);
                if (counterIsOdd == isOdd) {
                    System.out.println(Thread.currentThread().getName() + ": " + counter);
                    counter++;
                    lock.notifyAll();
                } else {
                    try {
                        lock.wait();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                }
            }
        }
    }
}
```
**Key point to articulate:** `wait()` releases the lock while parked; `notifyAll()` wakes both threads, but only the one whose condition matches actually proceeds — the rest loop back to `wait()`.

---

### Problem 2 — Thread-Safe Singleton (Double-Checked Locking)
**Task:** Implement a Singleton class that is lazily initialized and safe under concurrent access, without synchronizing every call to `getInstance()`.

**Solution:**
```java
public class ConfigManager {
    private static volatile ConfigManager instance;

    private ConfigManager() { }

    public static ConfigManager getInstance() {
        if (instance == null) {                 // first check (no locking)
            synchronized (ConfigManager.class) {
                if (instance == null) {          // second check (inside lock)
                    instance = new ConfigManager();
                }
            }
        }
        return instance;
    }
}
```
**Key point to articulate:** `volatile` is required here — without it, another thread could see a partially-constructed object due to instruction reordering. The double-check avoids paying the synchronization cost on every call once the instance exists.

---

### Problem 3 — Producer-Consumer with `wait()`/`notify()` (classic version)
**Task:** Implement Producer-Consumer using a bounded buffer with manual `wait()`/`notify()` — not `BlockingQueue`. (You already did the `BlockingQueue` version in the main plan; interviewers sometimes specifically want to see you do it manually to prove you understand what `BlockingQueue` does internally.)

**Solution:**
```java
import java.util.LinkedList;
import java.util.Queue;

public class ProducerConsumer {
    private final Queue<Integer> buffer = new LinkedList<>();
    private final int capacity;

    public ProducerConsumer(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void produce(int value) throws InterruptedException {
        while (buffer.size() == capacity) {
            wait();
        }
        buffer.add(value);
        System.out.println("Produced: " + value);
        notifyAll();
    }

    public synchronized int consume() throws InterruptedException {
        while (buffer.isEmpty()) {
            wait();
        }
        int value = buffer.poll();
        System.out.println("Consumed: " + value);
        notifyAll();
        return value;
    }

    public static void main(String[] args) {
        ProducerConsumer pc = new ProducerConsumer(5);
        Runnable producer = () -> {
            for (int i = 1; i <= 10; i++) {
                try { pc.produce(i); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        };
        Runnable consumer = () -> {
            for (int i = 1; i <= 10; i++) {
                try { pc.consume(); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            }
        };
        new Thread(producer).start();
        new Thread(consumer).start();
    }
}
```
**Key point to articulate:** Why `while` and not `if` around `wait()` — to guard against spurious wakeups and to re-check the condition after waking up.

---

### Problem 4 — Demonstrate and Fix a Deadlock
**Task:** Write code that deadlocks two threads on two locks, then fix it.

**Solution — the deadlock:**
```java
public class DeadlockDemo {
    private static final Object lockA = new Object();
    private static final Object lockB = new Object();

    public static void main(String[] args) {
        Thread t1 = new Thread(() -> {
            synchronized (lockA) {
                System.out.println("T1: holding lockA");
                sleep(50);
                synchronized (lockB) {
                    System.out.println("T1: holding lockA and lockB");
                }
            }
        });

        Thread t2 = new Thread(() -> {
            synchronized (lockB) {
                System.out.println("T2: holding lockB");
                sleep(50);
                synchronized (lockA) {
                    System.out.println("T2: holding lockB and lockA");
                }
            }
        });

        t1.start();
        t2.start();
    }

    private static void sleep(long ms) {
        try { Thread.sleep(ms); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
    }
}
```
**The fix — consistent lock ordering:**
```java
// Both threads must acquire locks in the SAME order: lockA, then lockB.
Thread t2Fixed = new Thread(() -> {
    synchronized (lockA) {
        System.out.println("T2: holding lockA");
        sleep(50);
        synchronized (lockB) {
            System.out.println("T2: holding lockA and lockB");
        }
    }
});
```
**Key point to articulate:** Deadlock requires four conditions (mutual exclusion, hold-and-wait, no preemption, circular wait). Breaking circular wait via consistent lock ordering is the most common real-world fix; `Lock.tryLock(timeout)` is another.

---

### Problem 5 — `synchronized` vs `AtomicInteger` Performance/Correctness Comparison
**Task:** Show two ways to make a counter thread-safe, and explain when you'd pick each.

**Solution:**
```java
import java.util.concurrent.atomic.AtomicInteger;

class SynchronizedCounter {
    private int count = 0;
    public synchronized void increment() { count++; }
    public synchronized int get() { return count; }
}

class AtomicCounter {
    private final AtomicInteger count = new AtomicInteger(0);
    public void increment() { count.incrementAndGet(); }
    public int get() { return count.get(); }
}
```
**Key point to articulate:** `AtomicInteger` uses lock-free CAS (compare-and-swap) operations at the hardware level — generally faster under contention for simple operations. `synchronized` is more flexible when you need to protect multiple related fields or a multi-step operation atomically; `Atomic*` classes only protect the single value they wrap.

---

### Problem 6 — Parallel Sum with `ExecutorService` and `Future`
**Task:** Given a large array, split it into chunks, sum each chunk in parallel, then combine the results.

**Solution:**
```java
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

public class ParallelSum {
    public static void main(String[] args) throws InterruptedException, ExecutionException {
        int[] data = new int[1_000_000];
        for (int i = 0; i < data.length; i++) data[i] = i + 1;

        int numThreads = 4;
        int chunkSize = data.length / numThreads;
        ExecutorService executor = Executors.newFixedThreadPool(numThreads);
        List<Future<Long>> futures = new ArrayList<>();

        for (int i = 0; i < numThreads; i++) {
            int start = i * chunkSize;
            int end = (i == numThreads - 1) ? data.length : start + chunkSize;
            futures.add(executor.submit(() -> sumRange(data, start, end)));
        }

        long total = 0;
        for (Future<Long> f : futures) {
            total += f.get();   // blocks until that chunk's result is ready
        }

        executor.shutdown();
        System.out.println("Total: " + total);
    }

    private static long sumRange(int[] data, int start, int end) {
        long sum = 0;
        for (int i = start; i < end; i++) sum += data[i];
        return sum;
    }
}
```
**Key point to articulate:** `Future.get()` blocks the calling thread, so calling it inside the submission loop (rather than after all tasks are submitted) would serialize the work and defeat the purpose. Always submit all tasks first, then collect results.

---

### Problem 7 — `CountDownLatch` for Startup Coordination
**Task:** Simulate an application that must wait for 3 independent services to finish initializing before it "starts."

**Solution:**
```java
import java.util.concurrent.CountDownLatch;

public class StartupCoordinator {
    public static void main(String[] args) throws InterruptedException {
        CountDownLatch latch = new CountDownLatch(3);

        Runnable service = () -> {
            System.out.println(Thread.currentThread().getName() + " initializing...");
            try { Thread.sleep((long) (Math.random() * 500)); } catch (InterruptedException e) { }
            System.out.println(Thread.currentThread().getName() + " ready.");
            latch.countDown();
        };

        new Thread(service, "Database").start();
        new Thread(service, "CacheLayer").start();
        new Thread(service, "MessageQueue").start();

        latch.await();   // blocks main thread until all 3 have counted down
        System.out.println("All services ready. Application starting.");
    }
}
```
**Key point to articulate:** `CountDownLatch` is a one-time gate — once it reaches zero it can't be reset. If you need a reusable barrier (e.g., repeated rounds of parallel work), use `CyclicBarrier` instead.

---

### Problem 8 — `ReadWriteLock` for a Read-Heavy Cache
**Task:** Build a simple in-memory cache that allows many concurrent readers but exclusive access for writers.

**Solution:**
```java
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.locks.ReadWriteLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class SimpleCache<K, V> {
    private final Map<K, V> map = new HashMap<>();
    private final ReadWriteLock lock = new ReentrantReadWriteLock();

    public V get(K key) {
        lock.readLock().lock();
        try {
            return map.get(key);
        } finally {
            lock.readLock().unlock();
        }
    }

    public void put(K key, V value) {
        lock.writeLock().lock();
        try {
            map.put(key, value);
        } finally {
            lock.writeLock().unlock();
        }
    }
}
```
**Key point to articulate:** Multiple threads can hold the read lock simultaneously (good for read-heavy workloads like a cache), but the write lock is exclusive and blocks all readers and writers. This beats a plain `synchronized` map when reads vastly outnumber writes — `synchronized` would serialize even concurrent reads.

---

## Self-Test Checklist
Before moving on, make sure you can explain — without looking at the code — the difference between:
- `wait()`/`notify()` vs `BlockingQueue`
- `synchronized` vs `ReentrantLock` vs `AtomicInteger`
- `CountDownLatch` vs `CyclicBarrier`
- Why `volatile` alone isn't enough for compound operations like `count++`
