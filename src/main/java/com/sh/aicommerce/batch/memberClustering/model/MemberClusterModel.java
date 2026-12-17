package com.sh.aicommerce.batch.memberClustering.model;

import elki.clustering.kmeans.initialization.FarthestPoints;
import elki.clustering.kmeans.spherical.SphericalKMeans;
import elki.data.NumberVector;
import elki.data.type.TypeUtil;
import elki.database.StaticArrayDatabase;
import elki.datasource.ArrayAdapterDatabaseConnection;
import elki.math.linearalgebra.VMath;
import elki.utilities.random.RandomFactory;

import java.nio.DoubleBuffer;
import java.util.List;

public class MemberClusterModel {

    private static final int MAX_ITERATIONS = 50;
    private static final long INITIALIZATION_SEED = 42L;

    private final double[][] centers;

    public MemberClusterModel(double[][] centers) {
        this.centers = centers;
    }

    public static double[][] train(List<double[]> samples, int requestedClusters) {
        return train(samples, requestedClusters, INITIALIZATION_SEED);
    }

    public static double[][] train(List<double[]> samples, int requestedClusters, long seed) {
        if (samples.isEmpty() || requestedClusters < 1) {
            throw new MemberClusterException("군집 학습에는 유효한 회원 벡터와 양수인 군집 수가 필요합니다.");
        }

        int dimensions = samples.get(0).length;
        if (samples.stream().anyMatch(sample -> sample.length != dimensions)) {
            throw new MemberClusterException("서로 다른 차원의 상품 임베딩이 섞여 있습니다.");
        }

        long distinctVectors = samples.stream().map(DoubleBuffer::wrap).distinct().count();
        int clusterCount = (int) Math.min(requestedClusters, distinctVectors);
        var connection = new ArrayAdapterDatabaseConnection(samples.toArray(double[][]::new));
        var database = new StaticArrayDatabase(connection, null);
        database.initialize();

        var initializer = new FarthestPoints<NumberVector>(new RandomFactory(seed), false);
        var algorithm = new SphericalKMeans<NumberVector>(clusterCount, MAX_ITERATIONS, initializer);
        return algorithm.run(database.getRelation(TypeUtil.NUMBER_VECTOR_FIELD)).getAllClusters().stream()
                .filter(cluster -> cluster.size() > 0)
                .map(cluster -> cluster.getModel().getMean())
                .toArray(double[][]::new);
    }

    public int predict(double[] embedding) {
        if (embedding.length != centers[0].length) {
            throw new MemberClusterException("회원 벡터 차원이 학습한 군집 모델과 다릅니다.");
        }

        int bestCluster = 0;
        double bestSimilarity = Double.NEGATIVE_INFINITY;
        for (int i = 0; i < centers.length; i++) {
            double similarity = VMath.scalarProduct(embedding, centers[i]);
            if (similarity > bestSimilarity) {
                bestSimilarity = similarity;
                bestCluster = i;
            }
        }
        return bestCluster;
    }

    public static boolean normalize(double[] vector) {
        double magnitude = VMath.euclideanLength(vector);
        if (magnitude == 0 || !Double.isFinite(magnitude)) {
            return false;
        }
        VMath.timesEquals(vector, 1 / magnitude);
        return true;
    }
}
