package com.sh.aicommerce.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Lob;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.nio.ByteBuffer;
import java.time.LocalDateTime;

@Entity
@Table(name = "member_cluster_profile")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MemberClusterProfile {

    public static final int UNASSIGNED = -1;

    @Id
    @Column(name = "member_id")
    private Long memberId;

    @Version
    private Long version;

    @Column(nullable = false)
    private int clusterId;

    @Column(name = "last_processed_at", nullable = false)
    private LocalDateTime lastProcessedAt;

    @Lob
    @Column(nullable = false, columnDefinition = "BLOB")
    @Getter(AccessLevel.NONE)
    private byte[] embedding;

    public static MemberClusterProfile create(Long memberId) {
        MemberClusterProfile profile = new MemberClusterProfile();
        profile.memberId = memberId;
        return profile;
    }

    public void update(int clusterId, LocalDateTime processedAt, double[] vector) {
        this.clusterId = clusterId;
        this.lastProcessedAt = processedAt;
        ByteBuffer buffer = ByteBuffer.allocate(vector.length * Double.BYTES);
        for (double coordinate : vector) {
            buffer.putDouble(coordinate);
        }
        this.embedding = buffer.array();
    }

    public double[] toVector() {
        ByteBuffer buffer = ByteBuffer.wrap(embedding);
        double[] vector = new double[embedding.length / Double.BYTES];
        for (int i = 0; i < vector.length; i++) {
            vector[i] = buffer.getDouble();
        }
        return vector;
    }
}
