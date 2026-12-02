package com.cardchess.model.events;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class GameEventDispatcherTest {
    @Test
    void publishQueuesEventsUntilProcessingAndEmptyProcessingIsHarmless() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();
        List<GameEvent> received = new ArrayList<>();
        dispatcher.subscribe(received::add);
        GameEvent event = new TestEvent("event");

        dispatcher.processQueue();
        dispatcher.publish(event);

        assertTrue(received.isEmpty());

        dispatcher.processQueue();

        assertEquals(List.of(event), received);
    }

    @Test
    void processesEventsWithoutListeners() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();

        dispatcher.publish(new TestEvent("event"));
        dispatcher.processQueue();
        dispatcher.processQueue();
    }

    @Test
    void dispatchesEventsInFifoOrderAndListenersInSubscriptionOrder() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();
        List<String> received = new ArrayList<>();
        GameEvent first = new TestEvent("first");
        GameEvent second = new TestEvent("second");
        dispatcher.subscribe(event -> received.add("one:" + ((TestEvent) event).name()));
        dispatcher.subscribe(event -> received.add("two:" + ((TestEvent) event).name()));

        dispatcher.publish(first);
        dispatcher.publish(second);
        dispatcher.processQueue();

        assertEquals(List.of("one:first", "two:first", "one:second", "two:second"), received);
    }

    @Test
    void appendsEventsPublishedDuringDeliveryAfterAlreadyQueuedEvents() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();
        List<String> received = new ArrayList<>();
        GameEvent first = new TestEvent("first");
        GameEvent second = new TestEvent("second");
        GameEvent generated = new TestEvent("generated");
        dispatcher.subscribe(event -> {
            received.add("one:" + ((TestEvent) event).name());
            if (event == first) {
                dispatcher.publish(generated);
            }
        });
        dispatcher.subscribe(event -> received.add("two:" + ((TestEvent) event).name()));

        dispatcher.publish(first);
        dispatcher.publish(second);
        dispatcher.processQueue();

        assertEquals(
                List.of(
                        "one:first",
                        "two:first",
                        "one:second",
                        "two:second",
                        "one:generated",
                        "two:generated"),
                received);
    }

    @Test
    void nestedQueueProcessingDoesNotRecurseAndOuterCallDrainsQueue() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();
        List<String> received = new ArrayList<>();
        GameEvent first = new TestEvent("first");
        GameEvent generated = new TestEvent("generated");
        int[] callbackDepth = {0};
        int[] maximumCallbackDepth = {0};
        dispatcher.subscribe(event -> {
            callbackDepth[0]++;
            maximumCallbackDepth[0] = Math.max(maximumCallbackDepth[0], callbackDepth[0]);
            received.add(((TestEvent) event).name());
            if (event == first) {
                dispatcher.publish(generated);
                dispatcher.processQueue();
            }
            callbackDepth[0]--;
        });

        dispatcher.publish(first);
        dispatcher.processQueue();

        assertEquals(List.of("first", "generated"), received);
        assertEquals(1, maximumCallbackDepth[0]);
    }

    @Test
    void subscribingTheSameListenerInstanceTwiceDoesNotDuplicateCallbacks() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();
        List<GameEvent> received = new ArrayList<>();
        GameEventListener listener = received::add;
        GameEvent event = new TestEvent("event");
        dispatcher.subscribe(listener);
        dispatcher.subscribe(listener);

        dispatcher.publish(event);
        dispatcher.processQueue();

        assertEquals(List.of(event), received);
    }

    @Test
    void distinctListenersRemainRegisteredEvenWhenTheyCompareEqual() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();
        List<GameEvent> received = new ArrayList<>();
        GameEvent event = new TestEvent("event");
        GameEventListener first = new RecordingListener(received);
        GameEventListener second = new RecordingListener(received);
        assertEquals(first, second);

        dispatcher.subscribe(first);
        dispatcher.subscribe(second);
        dispatcher.publish(event);
        dispatcher.processQueue();

        assertEquals(List.of(event, event), received);
    }

    @Test
    void listenerSubscribedDuringDeliveryStartsReceivingWithTheNextEvent() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();
        List<String> received = new ArrayList<>();
        GameEvent first = new TestEvent("first");
        GameEvent second = new TestEvent("second");
        GameEventListener lateListener =
                event -> received.add("late:" + ((TestEvent) event).name());
        boolean[] subscribed = {false};
        dispatcher.subscribe(event -> {
            received.add("existing:" + ((TestEvent) event).name());
            if (!subscribed[0]) {
                subscribed[0] = true;
                dispatcher.subscribe(lateListener);
            }
        });

        dispatcher.publish(first);
        dispatcher.publish(second);
        dispatcher.processQueue();

        assertEquals(
                List.of("existing:first", "existing:second", "late:second"),
                received);
    }

    @Test
    void rejectsNullEventsAndListeners() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();

        assertThrows(IllegalArgumentException.class, () -> dispatcher.publish(null));
        assertThrows(IllegalArgumentException.class, () -> dispatcher.subscribe(null));
    }

    @Test
    void propagatesListenerFailureAndAllowsRemainingEventsToBeProcessedLater() {
        GameEventDispatcher dispatcher = new GameEventDispatcher();
        List<GameEvent> received = new ArrayList<>();
        GameEvent failingEvent = new TestEvent("failing");
        GameEvent pendingEvent = new TestEvent("pending");
        dispatcher.subscribe(event -> {
            if (event == failingEvent) {
                throw new IllegalStateException("listener failed");
            }
        });
        dispatcher.subscribe(received::add);

        dispatcher.publish(failingEvent);
        dispatcher.publish(pendingEvent);

        assertThrows(IllegalStateException.class, dispatcher::processQueue);
        assertTrue(received.isEmpty());

        dispatcher.processQueue();

        assertEquals(List.of(pendingEvent), received);
        assertFalse(received.contains(failingEvent));
    }

    private record TestEvent(String name) implements GameEvent {
        @Override
        public GameEventType getType() {
            return GameEventType.CARD_DRAWN;
        }
    }

    private record RecordingListener(List<GameEvent> received) implements GameEventListener {
        @Override
        public void onEvent(GameEvent event) {
            received.add(event);
        }
    }
}
