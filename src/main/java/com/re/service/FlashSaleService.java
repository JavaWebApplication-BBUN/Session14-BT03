package com.re.service;

import com.re.entity.Order;
import com.re.entity.Product;
import org.hibernate.Session;
import org.hibernate.SessionFactory;
import org.hibernate.Transaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import jakarta.persistence.OptimisticLockException;
import java.time.LocalDateTime;

@Service
public class FlashSaleService {

    @Autowired
    private SessionFactory sessionFactory;

    /**
     * Xử lý đặt hàng Flash Sale với Optimistic Lock.
     *
     * Luồng xử lý:
     * 1. Mở Session và bắt đầu Transaction
     * 2. Đọc Product từ DB (kèm version hiện tại)
     * 3. Kiểm tra tồn kho: stock >= quantity?
     * 4. Nếu đủ hàng: Trừ kho, tạo Order, commit
     *    -> Hibernate tự kiểm tra @Version khi UPDATE
     *    -> Nếu version đã bị thay đổi bởi Thread khác -> OptimisticLockException
     * 5. Nếu không đủ hàng: Thông báo "Hết hàng"
     */
    public String placeOrder(Long productId, String customerName, int quantity) {
        Session session = sessionFactory.openSession();
        Transaction tx = null;

        try {
            tx = session.beginTransaction();

            // Bước 1: Đọc sản phẩm từ DB (Hibernate sẽ lưu version hiện tại vào bộ nhớ)
            Product product = session.get(Product.class, productId);

            if (product == null) {
                throw new Exception("Sản phẩm không tồn tại!");
            }

            // Bước 2: Kiểm tra tồn kho
            if (product.getStock() < quantity) {
                tx.rollback();
                return "Rất tiếc! Sản phẩm " + product.getName() + " đã hết hàng.";
            }

            // Bước 3: Trừ kho
            product.setStock(product.getStock() - quantity);

            // Bước 4: Tạo đơn hàng mới
            Order order = new Order();
            order.setCustomerName(customerName);
            order.setQuantity(quantity);
            order.setStatus("SUCCESS");
            order.setOrderDate(LocalDateTime.now());
            order.setProduct(product);
            session.persist(order);

            // Bước 5: Commit Transaction
            tx.commit();

            return "Đặt hàng thành công! Đơn hàng #" + order.getId()
                    + " - Khách hàng: " + customerName
                    + " - Sản phẩm: " + product.getName()
                    + " - Số lượng: " + quantity;

        } catch (OptimisticLockException e) {
            if (tx != null) tx.rollback();
            return "Hệ thống đang bận, vui lòng thử lại sau.";

        } catch (Exception e) {
            if (tx != null) tx.rollback();
            return "Lỗi: " + e.getMessage();

        } finally {
            session.close();
        }
    }
}
