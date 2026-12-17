package com.sh.aicommerce.batch.memberClustering.evaluation;

import elki.math.linearalgebra.VMath;

import java.util.List;

final class ClusterMetrics {
    private ClusterMetrics() {}

    static double distance(double[] a, double[] b) {
        return Math.max(0, 1 - VMath.scalarProduct(a, b));
    }

    static double[][] distances(List<double[]> samples) {
        double[][] result = new double[samples.size()][samples.size()];
        for (int i = 0; i < samples.size(); i++) {
            for (int j = 0; j < i; j++) {
                result[i][j] = result[j][i] = distance(samples.get(i), samples.get(j));
            }
        }
        return result;
    }

    // A singleton contributes zero, including when the other clusters are far away.
    static double silhouette(double[][] distances, int[] labels, int[] sizes) {
        double total = 0;
        for (int i = 0; i < labels.length; i++) {
            int own = labels[i];
            if (sizes[own] == 1) {
                continue;
            }
            double[] sums = new double[sizes.length];
            for (int j = 0; j < labels.length; j++) {
                sums[labels[j]] += distances[i][j];
            }
            double a = sums[own] / (sizes[own] - 1);
            double b = Double.POSITIVE_INFINITY;
            for (int c = 0; c < sizes.length; c++) {
                if (c != own) {
                    b = Math.min(b, sums[c] / sizes[c]);
                }
            }
            if (Math.max(a, b) > 0) {
                total += (b - a) / Math.max(a, b);
            }
        }
        return total / labels.length;
    }

    static double adjustedRand(int[] left, int[] right, int k) {
        int[][] overlap = new int[k][k];
        int[] rows = new int[k];
        int[] columns = new int[k];
        double common = 0;
        double first = 0;
        double second = 0;
        // Each new member contributes one pair per prior member in its cell.
        for (int i = 0; i < left.length; i++) {
            common += overlap[left[i]][right[i]]++;
            first += rows[left[i]]++;
            second += columns[right[i]]++;
        }
        double pairs = (double) left.length * (left.length - 1) / 2;
        double expected = first * second / pairs;
        double denominator = (first + second) / 2 - expected;
        return denominator == 0 ? 1 : (common - expected) / denominator;
    }
}
