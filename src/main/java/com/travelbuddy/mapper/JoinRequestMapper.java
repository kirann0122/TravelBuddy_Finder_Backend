package com.travelbuddy.mapper;

import com.travelbuddy.dto.JoinRequestDtos.JoinRequestResponse;
import com.travelbuddy.entity.JoinRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JoinRequestMapper {

    private final UserMapper userMapper;
    private final TripMapper tripMapper;

    public JoinRequestResponse toResponse(JoinRequest jr) {
        return new JoinRequestResponse(jr.getId(), jr.getStatus(), jr.getMessage(), jr.getCreatedAt(),
                jr.getRespondedAt(), tripMapper.toSummary(jr.getTrip()), userMapper.toSummary(jr.getRequester()),
                userMapper.toSummary(jr.getTrip().getHost()));
    }
}
