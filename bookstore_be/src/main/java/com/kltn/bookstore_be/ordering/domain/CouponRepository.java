package com.kltn.bookstore_be.ordering.domain;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CouponRepository extends JpaRepository<Coupon, Long> {
    List<Coupon> findAllByOrderByIdDesc();
    Optional<Coupon> findByCode(String code);
    List<Coupon> findByUserIdOrUserIsNull(Long userId);
    List<Coupon> findByUserId(Long userId);
}