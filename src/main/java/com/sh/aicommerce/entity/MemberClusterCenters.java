package com.sh.aicommerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.nio.ByteBuffer;

@Entity
@Table(name = "member_cluster_centers")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberClusterCenters {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Getter
    private Long id;

    @Getter
    @Column(nullable = false, unique = true)
    private String modelKey;

    @Getter
    @Column(name = "requested_k")
    private Integer requestedK;

    @Getter
    private Long clusterConfigId;

    public void recordSelection(Long configId) {
        this.clusterConfigId = configId;
    }

    @Getter
    @Column(nullable = false)
    private String embeddingModel;

    @Column(nullable = false)
    private int dimensions;

    @Lob
    @Column(nullable = false, columnDefinition = "LONGBLOB")
    private byte[] centers;

    public static MemberClusterCenters create(int requestedK, String embeddingModel, double[][] vectors) {
        return create(requestedK, embeddingModel, vectors, "");
    }

    public static String key(int k, String version) {
        return "member-recommendation-k" + k + version;
    }

    public static MemberClusterCenters create(int requestedK, String embeddingModel, double[][] vectors, String version) {
        MemberClusterCenters model = new MemberClusterCenters();
        model.modelKey = key(requestedK, version);
        model.requestedK = requestedK;
        model.embeddingModel = embeddingModel;
        model.dimensions = vectors[0].length;
        ByteBuffer buffer = ByteBuffer.allocate(vectors.length * model.dimensions * Double.BYTES);
        for (double[] vector : vectors) {
            for (double coordinate : vector) {
                buffer.putDouble(coordinate);
            }
        }
        model.centers = buffer.array();
        return model;
    }

    public double[][] toVectors() {
        ByteBuffer buffer = ByteBuffer.wrap(centers);
        double[][] vectors = new double[centers.length / (dimensions * Double.BYTES)][dimensions];
        for (double[] vector : vectors) {
            for (int i = 0; i < vector.length; i++) {
                vector[i] = buffer.getDouble();
            }
        }
        return vectors;
    }
}
