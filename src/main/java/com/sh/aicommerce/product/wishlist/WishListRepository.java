package com.sh.aicommerce.product.wishlist;

import com.sh.aicommerce.entity.WishList;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface WishListRepository extends JpaRepository<WishList, Long> {

    boolean existsByMember_IdAndProduct_Id(Long memberId, Long productId);

    long countByProduct_Id(Long productId);

    @Modifying
    @Query(value = """
            INSERT INTO wish_list (member_id, product_id, created_at)
            VALUES (:memberId, :productId, :createdAt)
            ON DUPLICATE KEY UPDATE wish_list_id = wish_list_id
            """, nativeQuery = true)
    void addIfAbsent(@Param("memberId") Long memberId, @Param("productId") Long productId,
                     @Param("createdAt") LocalDateTime createdAt);

    @Modifying
    @Query("delete from WishList w where w.member.id = :memberId and w.product.id = :productId")
    void remove(@Param("memberId") Long memberId, @Param("productId") Long productId);

    @Query("""
            select new com.sh.aicommerce.product.wishlist.WishListItem(w.product.id, w.createdAt)
            from WishList w where w.member.id = :memberId order by w.createdAt desc, w.id desc
            """)
    Page<WishListItem> findItems(@Param("memberId") Long memberId, Pageable pageable);
}
