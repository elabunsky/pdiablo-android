// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker;

import java.util.Arrays;
import java.util.Random;

/** A single next-card exercise. The first two cards are private, the rest are the board. */
final class Deal {
    static final int STRAIGHT = 0, FLUSH = 1, TRIPS = 2, FULL = 3, QUADS = 4;
    final int[] cards, outs, choices;
    final int goal;

    Deal(long seed) {
        Random random = new Random(seed);
        cards = new int[random.nextBoolean() ? 5 : 6];
        int[] deck = new int[52];
        for (int i = 0; i < deck.length; i++) deck[i] = i;
        int target;
        int[] hits;
        do {
            for (int i = 0; i < cards.length; i++) {
                int j = i + random.nextInt(52 - i);
                int c = deck[j];
                deck[j] = deck[i];
                cards[i] = deck[i] = c;
            }
            target = random.nextInt(5);
            hits = findOuts(cards, target);
        } while (hits.length == 0);
        goal = target;
        outs = hits;
        choices = new int[3];
        int correct = random.nextInt(3);
        choices[correct] = outs.length;
        for (int i = 0; i < 3; i++) {
            if (i == correct) continue;
            int candidate;
            do {
                candidate = 1 + random.nextInt(10);
            } while (candidate == choices[0] || candidate == choices[1] || candidate == choices[2]);
            choices[i] = candidate;
        }
    }

    // Ranks run from deuce (0) to ace (12). Add an extra ace bit below the deuce.
    private static int straight(int ranks) {
        int mask = (ranks << 1) | (ranks >> 12);
        return Integer.highestOneBit(mask & mask >> 1 & mask >> 2 & mask >> 3 & mask >> 4);
    }

    static int[] findOuts(int[] known, int goal) {
        int[] ranks = new int[13], suits = new int[4], boardSuits = new int[4];
        int mask = 0, board = 0;
        boolean[] seen = new boolean[52];
        for (int i = 0; i < known.length; i++) {
            int c = known[i];
            if (seen[c]) throw new IllegalArgumentException("Duplicate card");
            seen[c] = true;
            ranks[c % 13]++;
            suits[c / 13]++;
            mask |= 1 << (c % 13);
            if (i >= 2) {
                boardSuits[c / 13]++;
                board |= 1 << (c % 13);
            }
        }
        int pairs = 0, triples = 0;
        for (int n : ranks) {
            if (n == 4) return new int[0];
            if (n == 2) pairs++;
            if (n == 3) triples++;
        }
        for (int n : suits) if (n >= 5) return new int[0];
        if (straight(mask) != 0 || (triples > 0 && pairs + triples > 1)) return new int[0];

        int[] result = new int[52];
        int count = 0;
        for (int c = 0; c < 52; c++) {
            if (seen[c]) continue;
            int r = c % 13, s = c / 13;
            boolean hole = known[0] % 13 == r || known[1] % 13 == r;
            boolean match;
            switch (goal) {
                case STRAIGHT:
                    match = straight(mask | 1 << r) > straight(board | 1 << r);
                    break;
                case FLUSH:
                    match = suits[s] == 4 && boardSuits[s] < 4;
                    break;
                case TRIPS:
                    match = triples == 0 && pairs == 1 && ranks[r] == 2 && hole;
                    break;
                case FULL:
                    // Avoid questions where the player would only play the board.
                    match = ((triples == 1 && ranks[r] == 1)
                            || (pairs >= 2 && ranks[r] == 2)) && usesHoleForFullHouse(known, ranks, r);
                    break;
                case QUADS:
                    match = ranks[r] == 3 && hole;
                    break;
                default: throw new IllegalArgumentException("Unknown goal");
            }
            if (match) result[count++] = c;
        }
        return Arrays.copyOf(result, count);
    }

    private static boolean usesHoleForFullHouse(int[] known, int[] ranks, int next) {
        // When three pairs are possible, only the best remaining pair is played.
        int trips = -1;
        for (int r = 12; r >= 0; r--) {
            if (ranks[r] + (r == next ? 1 : 0) == 3) { trips = r; break; }
        }
        int pair = -1;
        for (int r = 12; r >= 0; r--) {
            if (r != trips && ranks[r] + (r == next ? 1 : 0) >= 2) { pair = r; break; }
        }
        for (int i = 0; i < 2; i++) {
            if (known[i] % 13 == trips || known[i] % 13 == pair) return true;
        }
        return false;
    }
}
