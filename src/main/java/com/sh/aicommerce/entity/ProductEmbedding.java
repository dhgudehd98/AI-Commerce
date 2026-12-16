package com.sh.aicommerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Lob;
import jakarta.persistence.MapsId;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.nio.ByteBuffer;
import java.time.Instant;

@Entity
@Table(name = "product_embedding")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProductEmbedding {

    @Id
    @Column(name = "product_id")
    private Long productId;

    @MapsId
    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id")
    private Product product;

    @Column(nullable = false)
    private String modelName;

    @Column(nullable = false)
    private int dimensions;

    @Lob
    @Column(name = "embedding", nullable = false, columnDefinition = "BLOB")
    @Getter(AccessLevel.NONE)
    private byte[] embedding;

    @Column(nullable = false)
    private Instant updatedAt;

    public static ProductEmbedding create(Product product, String modelName, float[] vector) {
        ByteBuffer buffer = ByteBuffer.allocate(vector.length * Float.BYTES);
        for (float coordinate : vector) {
            buffer.putFloat(coordinate);
        }

        ProductEmbedding result = new ProductEmbedding();
        result.product = product;
        result.modelName = modelName;
        result.dimensions = vector.length;
        result.embedding = buffer.array();
        result.updatedAt = Instant.now();
        return result;
    }

    public float[] toVector() {
        ByteBuffer buffer = ByteBuffer.wrap(embedding);
        float[] vector = new float[dimensions];
        for (int i = 0; i < vector.length; i++) {
            vector[i] = buffer.getFloat();
        }
        return vector;
    }
}
