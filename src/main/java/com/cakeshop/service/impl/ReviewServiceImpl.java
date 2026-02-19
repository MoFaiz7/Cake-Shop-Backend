package com.cakeshop.service.impl;

import com.cakeshop.dto.request.ReviewRequest;
import com.cakeshop.dto.response.ReviewResponse;
import com.cakeshop.entity.Cake;
import com.cakeshop.entity.Order;
import com.cakeshop.entity.Review;
import com.cakeshop.entity.User;
import com.cakeshop.exception.BadRequestException;
import com.cakeshop.exception.ResourceNotFoundException;
import com.cakeshop.mapper.ReviewMapper;
import com.cakeshop.repository.CakeRepository;
import com.cakeshop.repository.OrderRepository;
import com.cakeshop.repository.ReviewRepository;
import com.cakeshop.repository.UserRepository;
import com.cakeshop.service.ReviewService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class ReviewServiceImpl implements ReviewService {

    private final ReviewRepository reviewRepository;
    private final CakeRepository cakeRepository;
    private final UserRepository userRepository;
    private final OrderRepository orderRepository;
    private final ReviewMapper reviewMapper;

    @Override
    public ReviewResponse create(Long userId, ReviewRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Cake cake = cakeRepository.findById(request.getCakeId())
                .orElseThrow(() -> new ResourceNotFoundException("Cake", "id", request.getCakeId()));

        // Check if user already reviewed this cake
        if (reviewRepository.findByUserIdAndCakeId(userId, request.getCakeId()).isPresent()) {
            throw new BadRequestException("You have already reviewed this cake");
        }

        Review review = reviewMapper.toEntity(request);
        review.setUser(user);
        review.setCake(cake);
        review.setApproved(true); // Auto-approve for now

        // Check if verified purchase
        if (request.getOrderId() != null) {
            Order order = orderRepository.findById(request.getOrderId())
                    .orElseThrow(() -> new ResourceNotFoundException("Order", "id", request.getOrderId()));
            review.setOrder(order);
            review.setVerified(true);
        }

        review = reviewRepository.save(review);

        // Update cake rating
        updateCakeRating(cake.getId());

        return reviewMapper.toResponse(review);
    }

    @Override
    @Transactional(readOnly = true)
    public ReviewResponse getById(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));
        return reviewMapper.toResponse(review);
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getByCake(Long cakeId, Pageable pageable) {
        return reviewRepository.findByCakeIdAndApprovedTrue(cakeId, pageable)
                .map(reviewMapper::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReviewResponse> getByUser(Long userId) {
        return reviewRepository.findByUserId(userId).stream()
                .map(reviewMapper::toResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public Page<ReviewResponse> getAll(Pageable pageable) {
        return reviewRepository.findAll(pageable).map(reviewMapper::toResponse);
    }

    @Override
    public ReviewResponse update(Long userId, Long id, ReviewRequest request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));

        if (!review.getUser().getId().equals(userId)) {
            throw new BadRequestException("You can only update your own reviews");
        }

        reviewMapper.updateEntity(request, review);
        review = reviewRepository.save(review);

        // Update cake rating
        updateCakeRating(review.getCake().getId());

        return reviewMapper.toResponse(review);
    }

    @Override
    public void delete(Long id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));
        Long cakeId = review.getCake().getId();
        reviewRepository.delete(review);

        // Update cake rating
        updateCakeRating(cakeId);
    }

    @Override
    public ReviewResponse approve(Long id, boolean approved) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review", "id", id));
        review.setApproved(approved);
        review = reviewRepository.save(review);

        // Update cake rating
        updateCakeRating(review.getCake().getId());

        return reviewMapper.toResponse(review);
    }

    private void updateCakeRating(Long cakeId) {
        Cake cake = cakeRepository.findById(cakeId).orElse(null);
        if (cake == null)
            return;

        Double avgRating = reviewRepository.calculateAverageRating(cakeId);
        Integer reviewCount = reviewRepository.countApprovedReviews(cakeId);

        cake.setAverageRating(avgRating != null ? avgRating : 0.0);
        cake.setReviewCount(reviewCount != null ? reviewCount : 0);
        cakeRepository.save(cake);
    }
}
