package oopProject.services;

import oopProject.patterns.observer.IObservable;
import oopProject.patterns.observer.IObserver;
import oopProject.utils.Logger;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;


public final class UniversityJournal implements IObservable {

    /** Thread-safe subscriber list */
    private final CopyOnWriteArrayList<IObserver> subscribers = new CopyOnWriteArrayList<>();

    /** Immutable history of all published news items */
    private final List<String> newsHistory = new ArrayList<>();

    private static final class Holder {
        private static final UniversityJournal INSTANCE = new UniversityJournal();
    }

    private UniversityJournal() {}

    public static UniversityJournal getInstance() {
        return Holder.INSTANCE;
    }

    @Override
    public void subscribe(IObserver observer) {
        if (observer != null && !subscribers.contains(observer)) {
            subscribers.add(observer);
            Logger.getInstance().info("Journal: subscribed " + observer.getClass().getSimpleName());
        }
    }

    @Override
    public void unsubscribe(IObserver observer) {
        subscribers.remove(observer);
    }

    @Override
    public void notifyObservers(String message) {
        newsHistory.add(message);
        Logger.getInstance().info("Journal notification: " + message);
        // Iterate over snapshot — CopyOnWriteArrayList guarantees no ConcurrentModificationException
        for (IObserver observer : subscribers) {
            observer.update(message);
        }
    }

    
    public void printHistory() {
        System.out.println("\n  ══ University Journal — News Archive ══════════════");
        if (newsHistory.isEmpty()) {
            System.out.println("  (No news published yet)");
        } else {
            for (int i = 0; i < newsHistory.size(); i++) {
                System.out.printf("  [%02d] %s%n", i + 1, newsHistory.get(i));
            }
        }
        System.out.println("  ════════════════════════════════════════════════════\n");
    }

    /** Returns unmodifiable view of the history list. */
    public List<String> getHistory() {
        return Collections.unmodifiableList(newsHistory);
    }

    public int getSubscriberCount() {
        return subscribers.size();
    }
}
