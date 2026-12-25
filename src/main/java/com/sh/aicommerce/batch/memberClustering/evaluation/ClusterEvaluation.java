package com.sh.aicommerce.batch.memberClustering.evaluation;

import com.sh.aicommerce.batch.memberClustering.model.MemberClusterException;
import com.sh.aicommerce.batch.memberClustering.model.MemberClusterModel;

import java.nio.DoubleBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Collections;

public final class ClusterEvaluation {
    private static final int MAX_MEMBERS = 2000;
    private static final int MAX_K = 20;
    private static final int RUNS = 20;
    private static final long FIRST_SEED = 42;

    public record Score(int k, int successfulRuns, long bestSeed, double loss, Double reductionPercent,
                        Double silhouette, Double meanAri, int minMembers, int maxMembers) {}
    public record Cluster(int clusterId, int members, double averageLoss, double averageSimilarity, Map<String, Integer> categoryMembers) {}

    public record Report(int members, int distinctVectors, int runsPerK, Integer elbowK, List<Score> scores,
                         Map<Integer, List<Cluster>> clustersByK) {}
    public record TrainedModel(long seed, double[][] centers, double loss) {}
    private record Trial(long seed, int[] labels, int[] sizes, double loss, double[][] centers) {}
    private record Search(Trial best, int runs, Double meanAri) {}

    public Report evaluate(List<double[]> samples) {
        return evaluate(samples, Collections.nCopies(samples.size(), Set.of()));
    }

    public Report evaluate(List<double[]> samples, List<Set<String>> categories) {
        if (samples.size() != categories.size()) {
            throw new MemberClusterException("회원 벡터와 카테고리 목록의 크기가 다릅니다.");
        }
        if (samples.size() < 3 || samples.size() > MAX_MEMBERS) {
            throw new MemberClusterException("평가 회원 수는 3명 이상 " + MAX_MEMBERS + "명 이하여야 합니다.");
        }
        int distinct = (int) samples.stream().map(DoubleBuffer::wrap).distinct().count();
        int limit = Math.min(MAX_K, Math.min(distinct, samples.size() - 1));
        if (limit < 2) {
            throw new MemberClusterException("서로 다른 회원 벡터가 부족합니다.");
        }
        double[][] distances = ClusterMetrics.distances(samples);
        Map<Integer, List<Cluster>> clusters = new TreeMap<>();
        List<Score> scores = new ArrayList<>();
        for (int k = 1; k <= limit; k++) {
            Search search = search(samples, k, true);
            Trial best = search.best();
            clusters.put(k, summarize(best, categories, samples));
            double prior = k == 1 ? 0 : scores.get(k - 2).loss();
            var sizes = Arrays.stream(best.sizes()).summaryStatistics();
            scores.add(new Score(k, search.runs(), best.seed(), best.loss(),
                    prior == 0 ? null : 100 * (prior - best.loss()) / prior,
                    k == 1 ? null : ClusterMetrics.silhouette(distances, best.labels(), best.sizes()),
                    search.meanAri(),
                    sizes.getMin(), sizes.getMax()));
        }
        return new Report(samples.size(), distinct, RUNS, elbow(scores), List.copyOf(scores), clusters);
    }

    private List<Cluster> summarize(Trial best, List<Set<String>> categories, List<double[]> samples) {
        double[] losses = new double[best.sizes().length];
        for (int i = 0; i < best.labels().length; i++) {
            int label = best.labels()[i];
            losses[label] += ClusterMetrics.distance(samples.get(i), best.centers()[label]);
        }
        List<Cluster> clusters = new ArrayList<>();
        for (int id = 0; id < best.sizes().length; id++) {
            double average = losses[id] / best.sizes()[id];
            clusters.add(new Cluster(id, best.sizes()[id], average, 1 - average, new TreeMap<>()));
        }
        for (int i = 0; i < best.labels().length; i++) {
            var counts = clusters.get(best.labels()[i]).categoryMembers();
            categories.get(i).forEach(category -> counts.merge(category, 1, Integer::sum));
        }
        return List.copyOf(clusters);
    }

    public TrainedModel trainSelected(List<double[]> samples, int k) {
        if (k < 2 || k > MAX_K || samples.size() < k
                || samples.stream().map(DoubleBuffer::wrap).distinct().count() < k) {
            throw new MemberClusterException("선택한 K로 학습할 수 없는 표본입니다. K=" + k);
        }
        Trial best = search(samples, k, false).best();
        return new TrainedModel(best.seed(), best.centers(), best.loss());
    }

    private Search search(List<double[]> samples, int k, boolean compareAssignments) {
        List<int[]> assignments = new ArrayList<>();
        Trial best = null;
        double ari = 0;
        for (long seed = FIRST_SEED; seed < FIRST_SEED + RUNS; seed++) {
            Trial trial = fit(samples, k, seed);
            if (trial == null) {
                continue;
            }
            for (int[] prior : assignments) {
                ari += ClusterMetrics.adjustedRand(prior, trial.labels(), k);
            }
            if (compareAssignments) {
                assignments.add(trial.labels());
            }
            if (best == null || trial.loss() < best.loss()) {
                best = trial;
            }
        }
        if (best == null) {
            throw new MemberClusterException("모든 시드에서 유효한 군집 생성 실패. K=" + k);
        }
        int n = assignments.size();
        return new Search(best, n, k == 1 || n < 2 ? null : ari / (n * (n - 1) / 2));
    }

    private Trial fit(List<double[]> samples, int k, long seed) {
        double[][] centers = MemberClusterModel.train(samples, k, seed);
        if (centers.length != k || Arrays.stream(centers).anyMatch(c -> !MemberClusterModel.normalize(c))) {
            return null;
        }
        var model = new MemberClusterModel(centers);
        int[] labels = new int[samples.size()];
        int[] sizes = new int[k];
        double loss = 0;
        for (int i = 0; i < samples.size(); i++) {
            double[] sample = samples.get(i);
            int label = model.predict(sample);
            labels[i] = label;
            sizes[label]++;
            loss += ClusterMetrics.distance(sample, centers[label]);
        }
        return Arrays.stream(sizes).min().orElseThrow() == 0 ? null : new Trial(seed, labels, sizes, loss, centers);
    }

    // Largest positive gap below the line connecting the normalized endpoints.
    static Integer elbow(List<Score> scores) {
        double start = scores.get(0).loss();
        int last = scores.size() - 1;
        double drop = start - scores.get(last).loss();
        if (drop <= 0) {
            return null;
        }
        double largest = 0;
        Integer candidate = null;
        for (int i = 1; i < last; i++) {
            double gap = (start - scores.get(i).loss()) / drop - (double) i / last;
            if (gap > largest) {
                largest = gap;
                candidate = scores.get(i).k();
            }
        }
        return candidate;
    }
}
