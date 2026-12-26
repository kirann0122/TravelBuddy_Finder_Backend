package com.travelbuddy.mapper;

import com.travelbuddy.dto.UserDtos.ReviewResponse;
import com.travelbuddy.entity.Review;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class ReviewMapper {

    private final UserMapper userMapper;

    public ReviewResponse toResponse(Review r) {
        return new ReviewResponse(r.getId(), userMapper.toSummary(r.getReviewer()), r.getTrip().getId(),
                r.getTrip().getTitle(), r.getRating(), r.getComment(), r.getCreatedAt());
    }
}
