package com.agrolink.customer.repository;

import com.agrolink.customer.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CustomerRepository extends JpaRepository<Customer, Long> {
    List<Customer> findAllByProviderIdOrderByLastContactAtDesc(Long providerId);
    Optional<Customer> findByProviderIdAndFarmerId(Long providerId, Long farmerId);
}
