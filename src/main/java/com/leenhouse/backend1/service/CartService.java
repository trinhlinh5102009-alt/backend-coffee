package com.leenhouse.backend1.service;

import com.leenhouse.backend1.entity.CartItem;
import com.leenhouse.backend1.entity.Product;
import com.leenhouse.backend1.entity.User;
import com.leenhouse.backend1.repository.CartItemRepository;
import com.leenhouse.backend1.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CartService {

    @Autowired
    private CartItemRepository cartItemRepository;

    @Autowired
    private ProductRepository productRepository;

    /**
     * Lấy toàn bộ giỏ hàng của user
     */
    @Transactional(readOnly = true)
    public List<CartItem> getCartByUser(User user) {
        return cartItemRepository.findByUser(user);
    }

    /**
     * Thêm sản phẩm vào giỏ hàng (Tự động tính giá: S=Gốc, M=+5k, L=+10k)
     */
    public CartItem addToCart(User user, Long productId, int quantity, String selectedSize) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("Số lượng phải lớn hơn 0");
        }

        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm"));

        // 🌟 BƯỚC 1: XÁC ĐỊNH GIÁ TIỀN THEO QUY TẮC SIZE
        double priceToSave = product.getPrice(); // Mặc định là giá gốc (Size S)

        if (selectedSize != null) {
            String size = selectedSize.trim().toUpperCase();

            // Cách 1: Ưu tiên tìm giá cụ thể trong bảng ProductSize (nếu nàng có nhập trong
            // DB)
            Optional<Double> dbPrice = Optional.empty();
            if (product.getSizes() != null) {
                dbPrice = product.getSizes().stream()
                        .filter(s -> s.getSizeName().trim().equalsIgnoreCase(size))
                        .map(s -> s.getPrice())
                        .findFirst();
            }

            if (dbPrice.isPresent()) {
                priceToSave = dbPrice.get();
            } else {
                // Cách 2: Nếu DB không có giá cụ thể, tự động cộng tiền theo logic của nàng
                if (size.equals("M")) {
                    priceToSave += 5000.0;
                } else if (size.equals("L")) {
                    priceToSave += 10000.0;
                }
                // Size S hoặc các size khác giữ nguyên giá gốc
            }
        }

        // 🌟 BƯỚC 2: TÌM XEM MÓN NÀY + SIZE NÀY ĐÃ CÓ TRONG GIỎ CHƯA
        Optional<CartItem> existingItem = cartItemRepository.findByUserAndProductAndSelectedSize(user, product,
                selectedSize);

        if (existingItem.isPresent()) {
            CartItem item = existingItem.get();
            item.setQuantity(item.getQuantity() + quantity);
            item.setPriceAtPurchase(priceToSave); // Cập nhật giá mới nhất
            return cartItemRepository.save(item);
        } else {
            CartItem newItem = CartItem.builder()
                    .user(user)
                    .product(product)
                    .quantity(quantity)
                    .selectedSize(selectedSize)
                    .priceAtPurchase(priceToSave)
                    .build();
            return cartItemRepository.save(newItem);
        }
    }

    /**
     * Cập nhật số lượng sản phẩm trong giỏ hàng
     */
    public void updateQuantity(Long cartItemId, int quantity) {
        CartItem item = cartItemRepository.findById(cartItemId)
                .orElseThrow(() -> new RuntimeException("Cart item không tồn tại"));

        if (quantity <= 0) {
            cartItemRepository.delete(item);
        } else {
            item.setQuantity(quantity);
            cartItemRepository.save(item);
        }
    }

    /**
     * Xóa một item trong giỏ hàng
     */
    public void removeItem(Long cartItemId) {
        if (!cartItemRepository.existsById(cartItemId)) {
            throw new RuntimeException("Cart item không tồn tại");
        }
        cartItemRepository.deleteById(cartItemId);
    }

    /**
     * Xóa toàn bộ giỏ hàng của user
     */
    public void clearCart(User user) {
        List<CartItem> items = cartItemRepository.findByUser(user);
        cartItemRepository.deleteAll(items);
    }
}