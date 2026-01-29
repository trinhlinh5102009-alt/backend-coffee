package com.leenhouse.backend1.service.impl;

import com.leenhouse.backend1.dto.*;
import com.leenhouse.backend1.entity.*;
import com.leenhouse.backend1.repository.*;
import com.leenhouse.backend1.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class OrderServiceImpl implements OrderService {

        private final OrderRepository orderRepository;
        private final ProductRepository productRepository;
        private final UserRepository userRepository;
        private final CouponRepository couponRepository;
        private final NotificationRepository notificationRepository;

        /* ================== CREATE ORDER ================== */
        @Override
        @Transactional
        public OrderResponse create(OrderRequest request, String email) {

                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Không tìm thấy người dùng"));

                Order order = Order.builder()
                                .user(user)
                                .address(request.getAddress())
                                .phoneNumber(request.getPhoneNumber())
                                .note(request.getNote())
                                .paymentMethod(request.getPaymentMethod())
                                .shippingFee(request.getShippingFee())
                                .status(OrderStatus.PENDING)
                                .createdAt(LocalDateTime.now())
                                .build();

                if (request.getItems() == null || request.getItems().isEmpty()) {
                        throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Giỏ hàng rỗng!");
                }

                double subTotal = 0;
                List<OrderItem> items = new ArrayList<>();

                for (OrderItemRequest req : request.getItems()) {

                        Product product = productRepository.findById(req.getProductId())
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.NOT_FOUND, "Sản phẩm không tồn tại"));

                        double unitPrice = product.getPrice();

                        if (req.getSize() != null && product.getSizes() != null) {
                                unitPrice = product.getSizes().stream()
                                                .filter(s -> s.getSizeName().equalsIgnoreCase(req.getSize()))
                                                .findFirst()
                                                .map(ProductSize::getPrice)
                                                .orElse(product.getPrice());
                        }

                        double itemTotal = unitPrice * req.getQuantity();
                        subTotal += itemTotal;

                        items.add(OrderItem.builder()
                                        .order(order)
                                        .product(product)
                                        .quantity(req.getQuantity())
                                        .price(itemTotal)
                                        .selectedSize(req.getSize())
                                        .build());
                }

                order.setItems(items);

                double discountAmount = 0;
                if (request.getCouponCode() != null && !request.getCouponCode().trim().isEmpty()) {
                        Coupon coupon = couponRepository.findByCode(request.getCouponCode().trim())
                                        .orElseThrow(() -> new ResponseStatusException(
                                                        HttpStatus.NOT_FOUND, "Mã không tồn tại"));
                        discountAmount = coupon.getDiscountValue();
                }

                order.setTotalPrice(
                                Math.max(0, (subTotal + request.getShippingFee()) - discountAmount));

                Order savedOrder = orderRepository.save(order);

                createNotify(
                                user,
                                "Đã nhận đơn hàng",
                                "Đơn hàng #" + savedOrder.getId() + " đang chờ xác nhận.",
                                "ORDER");

                OrderResponse response = map(savedOrder);

                // ✅ SINH QR NGAY KHI ĐẶT
                if ("BANK_TRANSFER".equals(savedOrder.getPaymentMethod())) {
                        VietQr qr = buildVietQr(savedOrder);
                        response.setPaymentQr(qr.qrUrl());
                        response.setPaymentContent(qr.content());
                }

                return response;
        }

        /* ================== VIETQR ================== */
        private VietQr buildVietQr(Order order) {

                String bankCode = "TPB";
                String accountNo = "07585623501";
                String accountName = "TRINH PHUONG LINH";
                String content = "DON_HANG_" + order.getId();

                String qrUrl = String.format(
                                "https://img.vietqr.io/image/%s-%s-qr_only.png?amount=%.0f&addInfo=%s&accountName=%s",
                                bankCode,
                                accountNo,
                                order.getTotalPrice(),
                                content,
                                accountName);

                return new VietQr(qrUrl, content);
        }

        private record VietQr(String qrUrl, String content) {
        }

        /* ================== CLIENT ================== */
        @Override
        public OrderResponse getById(Long id) {
                return map(getOrder(id));
        }

        @Override
        public List<OrderResponse> getMyOrders(String email) {
                User user = userRepository.findByEmail(email)
                                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "User not found"));
                return orderRepository.findByUserId(user.getId())
                                .stream().map(this::map).toList();
        }

        @Override
        @Transactional
        public OrderResponse cancel(Long orderId, String email) {
                Order order = getOrder(orderId);

                if (!order.getUser().getEmail().equals(email)) {
                        throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Không có quyền hủy đơn");
                }

                order.setStatus(OrderStatus.CANCELLED);
                return map(orderRepository.save(order));
        }

        /* ================== ADMIN ================== */
        @Override
        public List<OrderResponse> getAll() {
                return orderRepository.findAll()
                                .stream().map(this::map).toList();
        }

        @Override
        @Transactional
        public OrderResponse confirm(Long orderId) {
                Order order = getOrder(orderId);
                order.setStatus(OrderStatus.CONFIRMED);
                return map(orderRepository.save(order));
        }

        @Override
        @Transactional
        public OrderResponse preparing(Long orderId) {
                Order order = getOrder(orderId);
                order.setStatus(OrderStatus.PREPARING);
                return map(orderRepository.save(order));
        }

        @Override
        @Transactional
        public OrderResponse done(Long orderId) {
                Order order = getOrder(orderId);
                order.setStatus(OrderStatus.DONE);
                return map(orderRepository.save(order));
        }

        @Override
        @Transactional
        public OrderResponse pay(Long orderId) {
                Order order = getOrder(orderId);
                order.setStatus(OrderStatus.PAID);
                return map(orderRepository.save(order));
        }

        /* ================== HELPER ================== */
        private void createNotify(User user, String title, String body, String type) {
                notificationRepository.save(Notification.builder()
                                .user(user)
                                .title(title)
                                .body(body)
                                .type(type)
                                .isRead(false)
                                .createdAt(LocalDateTime.now())
                                .build());
        }

        private Order getOrder(Long id) {
                return orderRepository.findById(id)
                                .orElseThrow(() -> new ResponseStatusException(
                                                HttpStatus.NOT_FOUND, "Không tìm thấy đơn hàng"));
        }

        private OrderResponse map(Order order) {
                return OrderResponse.builder()
                                .id(order.getId())
                                .fullName(order.getUser() != null ? order.getUser().getName() : "Khách")
                                .status(order.getStatus().name())
                                .totalPrice(order.getTotalPrice())
                                .shippingFee(order.getShippingFee())
                                .address(order.getAddress())
                                .phoneNumber(order.getPhoneNumber())
                                .note(order.getNote())
                                .paymentMethod(order.getPaymentMethod())
                                .createdAt(order.getCreatedAt())
                                .items(order.getItems() == null ? List.of()
                                                : order.getItems().stream().map(i -> OrderItemResponse.builder()
                                                                .productName(i.getProduct() != null
                                                                                ? i.getProduct().getName()
                                                                                : "Sản phẩm đã xóa")
                                                                .price(i.getPrice())
                                                                .quantity(i.getQuantity())
                                                                .size(i.getSelectedSize())
                                                                .build()).toList())
                                .build();
        }
}
