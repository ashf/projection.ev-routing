package org.egmp.carplay.ev.app;

// javac -d out native/mod/org/egmp/carplay/ev/app/Subscription.java native/tests/SubscriptionTest.java
// java -ea -cp out org.egmp.carplay.ev.app.SubscriptionTest
public final class SubscriptionTest {
    public static void main(String[] args) {
        for (int component : new int[]{5, 1}) {
            Subscription s = new Subscription();
            s.connected(component);
            s.posted(15);
            long first = s.start();
            assert s.current(first) && !s.takeReset(first);
            s.posted(15);
            assert s.start() == first;
            assert !s.posted(50) && s.current(first) : "transient ACK timeout stopped updates";
            assert s.posted(53);
            for (int i = 0; i < 3; i++) assert !s.posted(53);
            assert !s.current(first) : "a poll in flight could still send";
            assert s.start() == 0 : "a queued start revived a failed link";

            s.connected(component);
            s.posted(15);
            long next = s.start();
            assert s.current(next) && !s.current(first);
            assert !s.takeReset(first) : "old worker consumed the new worker's reset";
            assert s.takeReset(next) && !s.takeReset(next);
            assert !s.disconnected(component == 5 ? 1 : 5) && s.current(next);
            s.stop();
            assert !s.current(next);
            s.posted(15);
            assert s.current(s.start());
            assert s.disconnected(component);
            s.close();
            s.posted(15);
            assert s.start() == 0;
        }
        Subscription queued = new Subscription();
        queued.posted(15);
        queued.posted(53);
        assert queued.start() == 0 : "failure raced the first start callback";
        queued.posted(15);
        assert queued.current(queued.start());
        System.out.println("EV subscription checks passed");
    }
}
