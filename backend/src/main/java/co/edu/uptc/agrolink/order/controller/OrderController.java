package com.agrolink.order.controller;

import com.agrolink.order.dto.OrderCreateRequest;
import com.agrolink.order.dto.OrderRequestDto;
import com.agrolink.order.dto.OrderStatusUpdateRequest;
import com.agrolink.order.service.OrderService;
import com.agrolink.shared.exception.ApiException;
import com.agrolink.user.entity.RoleName;
import com.agrolink.user.service.AgrolinkUserPrincipal;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    @PreAuthorize("hasRole('AGRICULTOR')")
    public ResponseEntity<OrderRequestDto> create(@AuthenticationPrincipal AgrolinkUserPrincipal p,
                                                  @Valid @RequestBody OrderCreateRequest req) {
        return ResponseEntity.ok(orderService.create(p.getId(), req));
    }

    @GetMapping
    public List<OrderRequestDto> list(@AuthenticationPrincipal AgrolinkUserPrincipal p) {
        if (p == null) throw ApiException.unauthorized("No autenticado");
        RoleName role = resolveRole(p);
        return orderService.listForUser(p.getId(), role);
    }

    @PatchMapping("/{id}/status")
    @PreAuthorize("hasRole('PROVEEDOR')")
    public ResponseEntity<OrderRequestDto> changeStatus(@AuthenticationPrincipal AgrolinkUserPrincipal p,
                                                        @PathVariable Long id,
                                                        @Valid @RequestBody OrderStatusUpdateRequest req) {
        return ResponseEntity.ok(orderService.changeStatus(p.getId(), id, req));
    }

    private RoleName resolveRole(AgrolinkUserPrincipal p) {
        // Pick the most privileged role for filtering. Admin > Proveedor > Agricultor.
        boolean admin     = p.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        boolean proveedor = p.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_PROVEEDOR"));
        if (admin) return RoleName.ADMIN;
        if (proveedor) return RoleName.PROVEEDOR;
        return RoleName.AGRICULTOR;
    }
}
