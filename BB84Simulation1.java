package qkd;

import java.util.*;

public class BB84Simulation1 {

    public static class BB84Result {
        public List<Integer> finalKey;
        public double qber;

        public BB84Result(List<Integer> key, double qber) {
            this.finalKey = key;
            this.qber = qber;
        }
    }

    public static BB84Result generateSharedKey(int n) {
        Random rand = new Random();
        List<Integer> senderBits = new ArrayList<>();
        List<Integer> senderBases = new ArrayList<>();
        List<Integer> receiverBases = new ArrayList<>();
        List<Integer> receiverBits = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            senderBits.add(rand.nextInt(2));
            senderBases.add(rand.nextInt(2));
            receiverBases.add(rand.nextInt(2));
        }

        for (int i = 0; i < n; i++) {
            receiverBits.add(senderBases.get(i).equals(receiverBases.get(i))
                    ? senderBits.get(i) : rand.nextInt(2));
        }

        List<Integer> key = new ArrayList<>();
        int errors = 0, matches = 0;

        for (int i = 0; i < n; i++) {
            if (senderBases.get(i).equals(receiverBases.get(i))) {
                matches++;
                key.add(senderBits.get(i));
                if (!senderBits.get(i).equals(receiverBits.get(i))) errors++;
            }
        }

        return new BB84Result(key, matches == 0 ? 0 : (double) errors / matches);
    }
}
