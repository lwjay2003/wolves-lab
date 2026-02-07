import java.util.List;
import java.util.ArrayList;
import java.util.Collections;
import java.util.UUID;
import java.util.Random;

public class SmartWolf implements Wolf {

    private final String id = UUID.randomUUID().toString();
    private Random random = new Random();

    @Override
    public int[] moveAll(List<int[]> wolvesSight, List<int[]> preysSight) {
        // 1. Post report to Blackboard
        Blackboard.post(new Blackboard.Report(id, wolvesSight, preysSight));

        // 2. Check for immediate prey
        if (!preysSight.isEmpty()) {
            // Found prey! Move towards the closest one.
            return moveTowards(preysSight.get(0));
        }

        // 3. Check reports from others
        List<Blackboard.Report> reports = Blackboard.getReports();
        for (Blackboard.Report report : reports) {
            if (report.id.equals(id))
                continue; // Skip my own report
            if (report.preysSight.isEmpty())
                continue; // Skip if they don't see prey

            // Try to locate this reporter relative to me
            int[] relativePos = locateReporter(report, wolvesSight);
            if (relativePos != null) {
                // Determine prey location relative to me
                int[] reporterPrey = report.preysSight.get(0);
                int[] myPreyEstimate = new int[] { relativePos[0] + reporterPrey[0], relativePos[1] + reporterPrey[1] };
                return moveTowards(myPreyEstimate);
            }
        }

        // 4. Default: Search behavior (move away from nearest wolf to spread out)
        if (!wolvesSight.isEmpty()) {
            // Sort by Manhattan distance to find the true nearest wolf
            Collections.sort(wolvesSight,
                    (a, b) -> (Math.abs(a[0]) + Math.abs(a[1])) - (Math.abs(b[0]) + Math.abs(b[1])));
            int[] nearestWolf = wolvesSight.get(0);
            return moveAway(nearestWolf);
        }

        // 5. Random movement if nothing else
        int[] move = new int[2];
        move[0] = random.nextInt(3) - 1;
        move[1] = random.nextInt(3) - 1;
        return move;
    }

    private int[] moveTowards(int[] target) {
        // target is (me - other), so we need -signum to move towards other
        int[] move = new int[2];
        move[0] = -Integer.signum(target[0]);
        move[1] = -Integer.signum(target[1]);
        return move;
    }

    /**
     * Tries to find the position of the reporter relative to me by matching visual
     * patterns.
     * 
     * @param report The report to analyze
     * @param myView My current view of other wolves
     * @return The relative position [row, col] of the reporter, or null if not
     *         found.
     */
    private int[] locateReporter(Blackboard.Report report, List<int[]> myView) {
        // Hypothesis: One of the wolves I see is the reporter.
        for (int[] candidate : myView) {
            // Assume 'candidate' is the reporter.
            // If candidate is reporter, then reporter sees ME at -candidate.
            // Let's see if the report contains a wolf at approx -candidate.

            boolean foundMe = false;
            for (int[] reportedWolf : report.wolvesSight) {
                if (isApprox(reportedWolf, new int[] { -candidate[0], -candidate[1] })) {
                    foundMe = true;
                    break;
                }
            }

            if (foundMe) {
                // Verify with other wolves if possible
                // For now, single match is good enough for 3 wolves scenario
                return candidate;
            }
        }
        return null; // Could not identify
    }

    private boolean isApprox(int[] p1, int[] p2) {
        // Exact match for now, assuming grid logic is consistent
        return p1[0] == p2[0] && p1[1] == p2[1];
    }

    @Override
    public int moveLim(List<int[]> wolvesSight, List<int[]> preysSight) {
        int[] move = moveAll(wolvesSight, preysSight);

        // Prioritize dominant axis if diagonal
        if (move[0] != 0 && move[1] != 0) {
            if (random.nextBoolean())
                move[1] = 0;
            else
                move[0] = 0;
        }

        // Mapping to Wolves.java constants:
        // 1: Left (-1, 0) -> move[0] == -1
        // 2: Down (0, 1) -> move[1] == 1
        // 3: Right (1, 0) -> move[0] == 1
        // 4: Up (0, -1) -> move[1] == -1

        if (move[0] == -1)
            return 1; // Left
        if (move[0] == 1)
            return 3; // Right
        if (move[1] == 1)
            return 2; // Down
        if (move[1] == -1)
            return 4; // Up

        return 0; // No movement
    }

    private int[] moveAway(int[] target) {
        // target is (me - other), so we need +signum to move away from other
        int[] move = new int[2];
        move[0] = Integer.signum(target[0]);
        move[1] = Integer.signum(target[1]);
        return move;
    }
}
