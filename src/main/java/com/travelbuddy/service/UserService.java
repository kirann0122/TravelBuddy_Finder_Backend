package com.travelbuddy.service;

import com.travelbuddy.dto.UserDtos.*;
import com.travelbuddy.entity.JoinRequest;
import com.travelbuddy.entity.Review;
import com.travelbuddy.entity.Trip;
import com.travelbuddy.entity.User;
import com.travelbuddy.entity.enums.NotificationType;
import com.travelbuddy.entity.enums.RequestStatus;
import com.travelbuddy.entity.enums.TripStatus;
import com.travelbuddy.exception.ApiException;
import com.travelbuddy.mapper.ReviewMapper;
import com.travelbuddy.mapper.UserMapper;
import com.travelbuddy.repository.*;
import com.travelbuddy.service.CloudinaryService.UploadResult;
import com.travelbuddy.util.Texts;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final TripRepository tripRepository;
    private final JoinRequestRepository joinRequestRepository;
    private final ReviewRepository reviewRepository;
    private final UserMapper userMapper;
    private final ReviewMapper reviewMapper;
    private final PasswordEncoder passwordEncoder;
    private final CloudinaryService cloudinaryService;
    private final NotificationService notificationService;

    @Transactional(readOnly = true)
    public UserResponse getMe(Long userId) {
        return buildResponse(find(userId), true);
    }

    /** Public profile of any traveller (no email address). */
    @Transactional(readOnly = true)
    public UserResponse getPublicProfile(Long userId) {
        return buildResponse(find(userId), false);
    }

    @Transactional
    public UserResponse updateProfile(Long userId, UpdateProfileRequest req) {
        User user = find(userId);
        user.setFullName(req.fullName().trim());
        user.setLocation(Texts.blankToNull(req.location()));
        user.setBio(Texts.blankToNull(req.bio()));
        user.getInterests().clear();
        user.getInterests().addAll(Texts.cleanTags(req.interests()));
        return buildResponse(user, true);
    }

    @Transactional
    public UserResponse updateAvatar(Long userId, MultipartFile file) {
        User user = find(userId);
        UploadResult up = cloudinaryService.upload(file, "avatars");
        String oldId = user.getAvatarPublicId();
        user.setAvatarUrl(up.url());
        user.setAvatarPublicId(up.publicId());
        cloudinaryService.delete(oldId);
        return buildResponse(user, true);
    }

    @Transactional
    public UserResponse updateCover(Long userId, MultipartFile file) {
        User user = find(userId);
        UploadResult up = cloudinaryService.upload(file, "covers");
        String oldId = user.getCoverPublicId();
        user.setCoverUrl(up.url());
        user.setCoverPublicId(up.publicId());
        cloudinaryService.delete(oldId);
        return buildResponse(user, true);
    }

    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        User user = find(userId);
        if (!passwordEncoder.matches(req.currentPassword(), user.getPassword())) {
            throw ApiException.badRequest("Current password is incorrect");
        }
        user.setPassword(passwordEncoder.encode(req.newPassword()));
    }

    // ---------- reviews / community rating ----------

    @Transactional(readOnly = true)
    public List<ReviewResponse> listReviews(Long userId) {
        find(userId);
        return reviewRepository.findByRevieweeIdOrderByCreatedAtDesc(userId).stream()
                .map(reviewMapper::toResponse).toList();
    }

    /** A traveller can rate someone they shared a trip with (host or accepted member). */
    @Transactional
    public ReviewResponse addReview(Long reviewerId, Long revieweeId, ReviewRequest req) {
        if (reviewerId.equals(revieweeId)) {
            throw ApiException.badRequest("You cannot review yourself");
        }
        User reviewer = find(reviewerId);
        User reviewee = find(revieweeId);
        Trip trip = tripRepository.findById(req.tripId()).orElseThrow(() -> ApiException.notFound("Trip not found"));
        if (trip.getStatus() == TripStatus.DRAFT) {
            throw ApiException.badRequest("This trip is not published");
        }
        if (!takesPart(trip, reviewerId) || !takesPart(trip, revieweeId)) {
            throw ApiException.forbidden("You can only review people you shared a trip with");
        }
        if (reviewRepository.existsByReviewerIdAndRevieweeIdAndTripId(reviewerId, revieweeId, trip.getId())) {
            throw ApiException.conflict("You already reviewed this traveller for this trip");
        }
        Review review = new Review();
        review.setReviewer(reviewer);
        review.setReviewee(reviewee);
        review.setTrip(trip);
        review.setRating(req.rating());
        review.setComment(Texts.blankToNull(req.comment()));
        reviewRepository.saveAndFlush(review);

        Double avg = reviewRepository.averageRating(revieweeId);
        reviewee.setRatingAverage(avg == null ? 0 : avg);
        reviewee.setRatingCount((int) reviewRepository.countByRevieweeId(revieweeId));
        notificationService.send(reviewee, NotificationType.INFO,
                reviewer.getFullName() + " left you a " + req.rating() + "-star review.", "/profile");
        return reviewMapper.toResponse(review);
    }

    private boolean takesPart(Trip trip, Long userId) {
        return trip.getHost().getId().equals(userId)
                || joinRequestRepository.existsByTripIdAndRequesterIdAndStatus(trip.getId(), userId,
                RequestStatus.ACCEPTED);
    }

    // ---------- helpers ----------

    public UserStats statsFor(Long userId) {
        return new UserStats(joinRequestRepository.countByRequesterIdAndStatus(userId, RequestStatus.ACCEPTED),
                tripRepository.countByHostIdAndStatusNot(userId, TripStatus.DRAFT),
                tripRepository.countDistinctPlaces(userId));
    }

    private UserResponse buildResponse(User user, boolean includeEmail) {
        return userMapper.toResponse(user, statsFor(user.getId()), includeEmail);
    }

    private User find(Long id) {
        return userRepository.findById(id).orElseThrow(() -> ApiException.notFound("User not found"));
    }
}
