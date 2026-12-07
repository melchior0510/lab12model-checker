package mn.edu.must.sqat;

import mn.edu.must.sqat.GumballMachine.State;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Мини bounded model checker: гүн 0..5, бүх дараалал, 3 эхний утга. */
class ExplorerTest {

    static final String[] EVENTS = {"insertCoin", "ejectCoin", "turnCrank", "refill(2)"};
    static final int[] INITIALS = {0, 1, 3};
    static final int MAX_DEPTH = 5;

    static void apply(GumballMachine m, String e) {
        switch (e) {
            case "insertCoin" -> m.insertCoin();
            case "ejectCoin"  -> m.ejectCoin();
            case "turnCrank"  -> m.turnCrank();
            case "refill(2)"  -> m.refill(2);
            default -> throw new IllegalArgumentException(e);
        }
    }

    /** Зөрчигдсөн инвариантуудын нэр (хоосон бол бүгд хэвийн). */
    static String violated(GumballMachine m) {
        StringBuilder v = new StringBuilder();
        if (!(m.getGumballs() >= 0)) v.append("I1 ");
        if ((m.getState() == State.SOLD_OUT) != (m.getGumballs() == 0)) v.append("I2 ");
        if (m.hasCoin() != (m.getState() == State.READY)) v.append("I3 ");
        return v.toString().trim();
    }

    @Test
    void boundedModelCheck_depth5_noInvariantViolation() {
        int total = 0, bad = 0;
        String shortest = null;
        for (int depth = 0; depth <= MAX_DEPTH; depth++) {          // iterative deepening
            int depthTotal = 0, depthBad = 0;
            int combos = (int) Math.pow(EVENTS.length, depth);
            for (int init : INITIALS) {
                for (int code = 0; code < combos; code++) {
                    GumballMachine m = new GumballMachine(init);
                    StringBuilder seq = new StringBuilder();
                    for (int i = 0, c = code; i < depth; i++) {
                        String e = EVENTS[(code / (int) Math.pow(EVENTS.length, depth - 1 - i)) % EVENTS.length];
                        apply(m, e);
                        seq.append(i == 0 ? "" : ", ").append(e);
                    }
                    depthTotal++;
                    String v = violated(m);
                    if (!v.isEmpty()) {
                        depthBad++;
                        if (shortest == null) {
                            shortest = "эхний бохь=" + init + ", дараалал=[" + seq + "], зөрчигдсөн=" + v
                                    + ", эцсийн төлөв=" + m.getState() + ", gumballs=" + m.getGumballs()
                                    + ", hasCoin=" + m.hasCoin();
                        }
                    }
                }
            }
            total += depthTotal;
            bad += depthBad;
            System.out.println("гүн " + depth + ": шалгасан=" + depthTotal + ", зөрчилтэй=" + depthBad);
        }
        System.out.println("НИЙТ шалгасан дараалал (хоосон дарааллыг оруулаад) = " + total);
        System.out.println("НИЙТ шалгасан дараалал (хоосон дарааллыг тоолоогүй) = " + (total - INITIALS.length));
        System.out.println("Зөрчилтэй дарааллын тоо = " + bad);
        System.out.println("Хамгийн БОГИНО сөрөг жишээ: " + (shortest == null ? "олдсонгүй" : shortest));
        assertEquals(0, bad, "Инвариант зөрчигдсөн; хамгийн богино сөрөг жишээ: " + shortest);
    }
}
