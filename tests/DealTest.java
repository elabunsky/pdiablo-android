// SPDX-License-Identifier: GPL-3.0-only
package me.pdiablo.poker;

import java.util.Arrays;

public final class DealTest {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }
    private static void example(String cards, int goal, int expected) {
        int[] hand = Arrays.stream(cards.split(" ")).mapToInt(s ->
                "shdc".indexOf(s.charAt(1)) * 13 + "23456789TJQKA".indexOf(s.charAt(0))).toArray();
        int n = Deal.findOuts(hand, goal).length;
        if (n != expected) throw new AssertionError(cards + " expected " + expected + ", got " + n);
    }

    public static void main(String[] args) {
        example("Ks 7s 2s 9s Qd", Deal.FLUSH, 9);
        example("Ks 7s 2d 9d Qd Ad", Deal.FLUSH, 0);
        example("5s 6d 7s 8h Ac", Deal.STRAIGHT, 8);
        example("As 3d 4s 5h Qc", Deal.STRAIGHT, 4);
        example("As Jd Ks Th 2c", Deal.STRAIGHT, 4);
        example("As 3c 5d 6h 7s 8c", Deal.STRAIGHT, 0);
        example("Ts 3c 5d 6h 7s 8c", Deal.STRAIGHT, 4);
        example("Qc 7d Ac Ah 3h Jc", Deal.TRIPS, 0);
        example("7d 7c Ac 2d Jc", Deal.TRIPS, 2);
        example("7d 7c 7h 2d Jc", Deal.QUADS, 1);
        example("7d 7c 7h 2d Jc", Deal.FULL, 6);
        example("7d 7c 7h 2d Jc 3c", Deal.FULL, 9);
        example("7d 2c 7h 2d Jc", Deal.FULL, 4);
        example("2d 2c 7h 7d Jc Jh", Deal.FULL, 2);
        example("Qs 9c 7h 7d 7c Jh", Deal.FULL, 6);
        int[] goals = new int[5];
        for (int i = 0; i < 10000; i++) {
            Deal d = new Deal(i);
            goals[d.goal]++;
            check(d.cards.length == 5 || d.cards.length == 6);
            check(d.outs.length >= 1 && d.outs.length <= 9);
            check(Arrays.stream(d.choices).distinct().count() == 3);
            check(Arrays.stream(d.choices).anyMatch(n -> n == d.outs.length));
            boolean[] used = new boolean[52];
            for (int c : d.cards) { check(!used[c]); used[c] = true; }
            for (int c : d.outs) { check(!used[c]); used[c] = true; }
            check(Arrays.equals(d.cards, new Deal(i).cards));
        }
        for (int n : goals) check(n > 0);
        System.out.println("Deal tests passed. 10000 hands by target " + Arrays.toString(goals));
    }
}
