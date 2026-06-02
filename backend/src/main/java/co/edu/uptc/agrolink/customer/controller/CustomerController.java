package com.agrolink.customer.controller;

import com.agrolink.customer.entity.Customer;
import com.agrolink.customer.repository.CustomerRepository;
import com.agrolink.user.service.AgrolinkUserPrincipal;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/customers")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('PROVEEDOR','ADMIN')")
public class CustomerController {

    private final CustomerRepository customerRepository;

    @GetMapping
    public List<Customer> listMyCustomers(@AuthenticationPrincipal AgrolinkUserPrincipal p) {
        return customerRepository.findAllByProviderIdOrderByLastContactAtDesc(p.getId());
    }
}
