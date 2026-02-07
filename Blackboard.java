import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Shared memory for wolves to communicate.
 * Manages its own lifecycle to avoid modifying the game engine.
 */
public class Blackboard {
    private static List<Report> reports = new ArrayList<>();
    private static final int PACK_SIZE = 3; // Fixed pack size as per lab description

    public static void post(Report r) {
        // If the board is full from the previous turn, clear it before the first wolf
        // of the new turn posts.
        // Synchronized just in case, though the game seems single-threaded.
        synchronized (Blackboard.class) {
            if (reports.size() >= PACK_SIZE) {
                reports.clear();
            }
            reports.add(r);
        }
    }

    public static List<Report> getReports() {
        synchronized (Blackboard.class) {
            return Collections.unmodifiableList(new ArrayList<>(reports));
        }
    }

    public static class Report {
        public final String id;
        public final List<int[]> wolvesSight;
        public final List<int[]> preysSight;

        public Report(String id, List<int[]> wolvesSight, List<int[]> preysSight) {
            this.id = id;
            this.wolvesSight = wolvesSight;
            this.preysSight = preysSight;
        }
    }
}
