package com.agrolink.order.service;

import com.agrolink.customer.entity.Customer;
import com.agrolink.customer.repository.CustomerRepository;
import com.agrolink.order.dto.OrderCreateRequest;
import com.agrolink.order.dto.OrderRequestDto;
import com.agrolink.order.dto.OrderStatusUpdateRequest;
import com.agrolink.order.entity.OrderRequest;
import com.agrolink.order.entity.OrderStatus;
import com.agrolink.order.entity.OrderStatusHistory;
import com.agrolink.order.repository.OrderRequestRepository;
import com.agrolink.order.repository.OrderStatusHistoryRepository;
import com.agrolink.product.entity.ProductItem;
import com.agrolink.product.repository.ProductItemRepository;
import com.agrolink.shared.exception.ApiException;
import com.agrolink.user.entity.RoleName;
import com.agrolink.user.entity.User;
import com.agrolink.user.repository.UserRepository;
import com.agrolink.whatsapp.WhatsAppService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.OffsetDateTime;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRequestRepository orderRepository;
    private final OrderStatusHistoryRepository historyRepository;
    private final ProductItemRepository itemRepository;
    private final UserRepository userRepository;
    private final CustomerRepository customerRepository;
    private final WhatsAppService whatsAppService;

    @Transactional
    public OrderRequestDto create(Long farmerId, OrderCreateRequest req) {
        User farmer = userRepository.findById(farmerId)
                .orElseThrow(() -> ApiException.notFound("Agricultor no encontrado"));
        if (farmer.getRoles().stream().noneMatch(r -> r.getName() == RoleName.AGRICULTOR)) {
            throw ApiException.forbidden("Solo agricultores pueden crear solicitudes");
        }
        ProductItem item = itemRepository.findById(req.productItemId())
                .orElseThrow(() -> ApiException.notFound("Producto no encontrado"));
        if (!item.isActive() || item.getStock() < req.quantity()) {
            throw ApiException.badRequest("Stock insuficiente");
        }
        User provider = userRepository.findById(item.getDefinition().getProviderId())
                .orElseThrow(() -> ApiException.notFound("Proveedor no encontrado"));

        BigDecimal total = item.getPrice().multiply(BigDecimal.valueOf(req.quantity()));

        OrderRequest order = OrderRequest.builder()
                .farmer(farmer)
                .provider(provider)
                .productItem(item)
                .quantity(req.quantity())
                .unitPrice(item.getPrice())
                .total(total)
                .status(OrderStatus.PENDIENTE)
                .notes(req.notes())
                .build();
        orderRepository.save(order);

        // Initial history entry
        historyRepository.save(OrderStatusHistory.builder()
                .orderRequest(order)
                .previousStatus(null)
                .newStatus(OrderStatus.PENDIENTE)
                .changedByUserId(farmerId)
                .comment("Solicitud creada")
                .build());

        upsertCustomer(provider.getId(), farmer);

        return toDto(order);
    }

    public List<OrderRequestDto> listForUser(Long userId, RoleName role) {
        List<OrderRequest> orders = switch (role) {
            case AGRICULTOR -> orderRepository.findAllByFarmer_IdOrderByCreatedAtDesc(userId);
            case PROVEEDOR  -> orderRepository.findAllByProvider_IdOrderByCreatedAtDesc(userId);
            case ADMIN      -> orderRepository.findAll();
        };
        return orders.stream().map(this::toDto).toList();
    }

    /**
     * Valid status transitions:
     *   PENDIENTE -> EN_PROCESO | CANCELADO
     *   EN_PROCESO -> CONTACTADO | CANCELADO
     *   CONTACTADO -> CERRADO | CANCELADO
     */
    @Transactional
    public OrderRequestDto changeStatus(Long providerId, Long orderId, OrderStatusUpdateRequest req) {
        OrderRequest order = orderRepository.findById(orderId)
                .orElseThrow(() -> ApiException.notFound("Pedido no encontrado"));
        if (!order.getProvider().getId().equals(providerId)) {
            throw ApiException.forbidden("No es tu pedido");
        }
        OrderStatus from = order.getStatus();
        OrderStatus to = req.newStatus();
        if (!isValidTransition(from, to)) {
            throw ApiException.badRequest("Transicion invalida: " + from + " -> " + to);
        }
        order.setStatus(to);
        historyRepository.save(OrderStatusHistory.builder()
                .orderRequest(order)
                .previousStatus(from)
                .newStatus(to)
                .changedByUserId(providerId)
                .comment(req.comment())
                .build());
        return toDto(order);
    }

    private boolean isValidTransition(OrderStatus from, OrderStatus to) {
        Set<OrderStatus> allowed = switch (from) {
            case PENDIENTE  -> EnumSet.of(OrderStatus.EN_PROCESO, OrderStatus.CANCELADO);
            case EN_PROCESO -> EnumSet.of(OrderStatus.CONTACTADO, OrderStatus.CANCELADO);
            case CONTACTADO -> EnumSet.of(OrderStatus.CERRADO, OrderStatus.CANCELADO);
            case CERRADO, CANCELADO -> EnumSet.noneOf(OrderStatus.class);
        };
        return allowed.contains(to);
    }

    private void upsertCustomer(Long providerId, User farmer) {
        Customer c = customerRepository.findByProviderIdAndFarmerId(providerId, farmer.getId())
                .orElseGet(() -> Customer.builder()
                        .providerId(providerId)
                        .farmerId(farmer.getId())
                        .farmerName(farmer.getFullName())
                        .farmerEmail(farmer.getEmail())
                        .farmerPhone(farmer.getPhone())
                        .totalRequests(0)
                        .build());
        c.setTotalRequests(c.getTotalRequests() + 1);
        c.setLastContactAt(OffsetDateTime.now());
        c.setFarmerName(farmer.getFullName());
        c.setFarmerEmail(farmer.getEmail());
        c.setFarmerPhone(farmer.getPhone());
        customerRepository.save(c);
    }

    private OrderRequestDto toDto(OrderRequest o) {
        String waUrl = whatsAppService.buildOrderLink(
                o.getProvider().getPhone(),
                o.getProductItem().getDefinition().getName(),
                o.getQuantity(),
                o.getId(),
                o.getTotal()
        );
        return new OrderRequestDto(
                o.getId(),
                o.getFarmer().getId(), o.getFarmer().getFullName(), o.getFarmer().getPhone(),
                o.getProvider().getId(), o.getProvider().getBusinessName(),
                o.getProductItem().getId(), o.getProductItem().getDefinition().getName(),
                o.getQuantity(), o.getUnitPrice(), o.getTotal(),
                o.getStatus(), o.getNotes(), waUrl, o.getCreatedAt()
        );
    }
}
