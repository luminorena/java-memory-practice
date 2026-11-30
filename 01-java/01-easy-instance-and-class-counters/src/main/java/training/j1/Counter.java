package training.j1;

public class Counter {

    Integer counter;
    private static int createdCount = 0;

    public Counter() {
        this.counter = 0;
        createdCount++;
    }

    public void increment() {
        counter++;
    }

    public int value() {
        return counter;
    }

    public static int createdCount() {
        return createdCount;
    }
}
