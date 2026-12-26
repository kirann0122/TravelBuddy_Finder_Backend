package com.travelbuddy.repository;

import com.travelbuddy.entity.BlockedUser;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface BlockedUserRepository extends JpaRepository<BlockedUser, Long> {

    Optional<BlockedUser> findByBlockerIdAndBlockedId(Long blockerId, Long blockedId);

    boolean existsByBlockerIdAndBlockedId(Long blockerId, Long blockedId);

    @EntityGraph(attributePaths = "blocked")
    List<BlockedUser> findByBlockerIdOrderByCreatedAtDesc(Long blockerId);

    @Query("select b.blocked.id from BlockedUser b where b.blocker.id = :userId")
    List<Long> findBlockedIds(@Param("userId") Long userId);

    @Query("select b.blocker.id from BlockedUser b where b.blocked.id = :userId")
    List<Long> findBlockerIds(@Param("userId") Long userId);

    @Query("select count(b) > 0 from BlockedUser b where (b.blocker.id = :a and b.blocked.id = :b) "
            + "or (b.blocker.id = :b and b.blocked.id = :a)")
    boolean isBlockedEitherWay(@Param("a") Long a, @Param("b") Long b);
}
