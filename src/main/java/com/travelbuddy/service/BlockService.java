package com.travelbuddy.service;

import com.travelbuddy.dto.UserDtos.UserSummary;
import com.travelbuddy.entity.BlockedUser;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.Role;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.mapper.UserMapper;
import com.travelbuddy.repository.BlockedUserRepository;
import com.travelbuddy.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** "Blocked users" on the Safety page. Blocked people cannot see your trips or send you requests. */
@Service
@RequiredArgsConstructor
public class BlockService {

    private final BlockedUserRepository blockedUserRepository;
    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional(readOnly = true)
    public List<UserSummary> list(Long userId) {
        return blockedUserRepository.findByBlockerIdOrderByCreatedAtDesc(userId).stream()
                .map(b -> userMapper.toSummary(b.getBlocked())).toList();
    }

    @Transactional
    public void block(Long userId, Long targetId) {
        if (userId.equals(targetId)) {
            throw ApiException.badRequest("You cannot block yourself");
        }
        User target = userRepository.findById(targetId).orElseThrow(() -> ApiException.notFound("User not found"));
        if (target.getRole() == Role.ADMIN) {
            throw ApiException.badRequest("Administrators cannot be blocked");
        }
        if (blockedUserRepository.existsByBlockerIdAndBlockedId(userId, targetId)) {
            return;
        }
        BlockedUser block = new BlockedUser();
        block.setBlocker(userRepository.getReferenceById(userId));
        block.setBlocked(target);
        blockedUserRepository.save(block);
    }

    @Transactional
    public void unblock(Long userId, Long targetId) {
        blockedUserRepository.findByBlockerIdAndBlockedId(userId, targetId).ifPresent(blockedUserRepository::delete);
    }
}
