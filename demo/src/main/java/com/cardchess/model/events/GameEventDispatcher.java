package com.cardchess.model.events;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import java.util.Queue;

/**
 * Queues game events and delivers them to subscribed listeners in FIFO order.
 */
public final class GameEventDispatcher {
    private final List<GameEventListener> listeners = new ArrayList<>();
    private final Queue<GameEvent> eventQueue = new ArrayDeque<>();
    private boolean processing;

    /**
     * Adds an event to the queue without dispatching it immediately.
     *
     * @param event the event to queue
     * @throws IllegalArgumentException if {@code event} is {@code null}
     */
    public void publish(GameEvent event) {
        if (event == null) {
            throw new IllegalArgumentException("Event must not be null.");
        }
        eventQueue.add(event);
    }

    /**
     * Subscribes a listener once by object identity.
     *
     * <p>A listener subscribed during delivery is included beginning with the
     * next event.</p>
     *
     * @param listener the listener to subscribe
     * @throws IllegalArgumentException if {@code listener} is {@code null}
     */
    public void subscribe(GameEventListener listener) {
        if (listener == null) {
            throw new IllegalArgumentException("Listener must not be null.");
        }
        for (GameEventListener existing : listeners) {
            if (existing == listener) {
                return;
            }
        }
        listeners.add(listener);
    }

    /**
     * Delivers queued events in FIFO order, notifying listeners in subscription
     * order for each event.
     *
     * <p>Events published by listeners are appended to the queue. A nested call
     * while processing is ignored; the outer call continues draining the queue.
     * Each event uses a snapshot of the listeners registered when its delivery
     * begins.</p>
     *
     * <p>If a listener throws an unchecked exception, it propagates immediately.
     * The current event has been consumed, later listeners are not called for
     * that event, and remaining queued events can be processed by a later call.</p>
     */
    public void processQueue() {
        if (processing) {
            return;
        }

        processing = true;
        try {
            while (!eventQueue.isEmpty()) {
                GameEvent event = eventQueue.remove();
                List<GameEventListener> listenersForEvent = List.copyOf(listeners);
                for (GameEventListener listener : listenersForEvent) {
                    listener.onEvent(event);
                }
            }
        } finally {
            processing = false;
        }
    }
}
