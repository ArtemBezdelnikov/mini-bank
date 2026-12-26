import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class TransferQueueTest {

    @Test
    void processesRequestsInFifoOrder() {
        TransferQueue queue = new TransferQueue();
        TransferRequest reqA = new TransferRequest(new AccountNumber("0000000001"), new AccountNumber("0000000002"), 100);
        TransferRequest reqB = new TransferRequest(new AccountNumber("0000000002"), new AccountNumber("0000000003"), 200);
        TransferRequest reqC = new TransferRequest(new AccountNumber("0000000003"), new AccountNumber("0000000001"), 300);

        queue.add(reqA);
        queue.add(reqB);
        queue.add(reqC);

        assertEquals(reqA, queue.next());
        assertEquals(reqB, queue.next());
        assertEquals(reqC, queue.next());
        assertTrue(queue.isEmpty());
    }

    @Test
    void peekDoesNotRemoveFirstElement() {
        TransferQueue queue = new TransferQueue();
        TransferRequest req = new TransferRequest(new AccountNumber("0000000001"), new AccountNumber("0000000002"), 500);
        queue.add(req);

        assertEquals(req, queue.peek());
        assertEquals(1, queue.size());
        assertFalse(queue.isEmpty());
    }

    @Test
    void nextOnEmptyQueueReturnsNull() {
        TransferQueue queue = new TransferQueue();

        assertNull(queue.next());
        assertNull(queue.peek());
        assertTrue(queue.isEmpty());
    }

    @Test
    void sizeDecreasesAfterNext() {
        TransferQueue queue = new TransferQueue();
        queue.add(new TransferRequest(new AccountNumber("0000000001"), new AccountNumber("0000000002"), 100));
        queue.add(new TransferRequest(new AccountNumber("0000000002"), new AccountNumber("0000000003"), 200));
        assertEquals(2, queue.size());

        queue.next();
        assertEquals(1, queue.size());

        queue.next();
        assertEquals(0, queue.size());
    }
}