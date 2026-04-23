package ra.edu.ex03;

import org.hibernate.Session;
import org.hibernate.Transaction;
import javax.persistence.OptimisticLockException;

public void processFlashSale(Long productId, Long userId, int quantity) {
    Session session = HibernateUtils.getSessionFactory().openSession();
    Transaction transaction = null;

    try {
        transaction = session.beginTransaction();

        // 1. Lấy thông tin sản phẩm (Hibernate sẽ tự động đính kèm version hiện tại)
        Product product = session.get(Product.class, productId);

        if (product == null) {
            throw new Exception("Sản phẩm không tồn tại!");
        }

        // 2. Kiểm tra tồn kho
        if (product.getStock() < quantity) {
            throw new Exception("Rất tiếc, sản phẩm đã hết hàng!");
        }

        // 3. Trừ kho
        product.setStock(product.getStock() - quantity);
        session.update(product);

        // 4. Tạo đơn hàng mới
        Order newOrder = new Order();
        newOrder.setProductId(productId);
        newOrder.setUserId(userId);
        newOrder.setQuantity(quantity);
        newOrder.setStatus("PENDING");
        session.save(newOrder);

        // 5. Xác nhận giao dịch
        // Tại thời điểm commit này, Hibernate sẽ tự động kiểm tra @Version
        transaction.commit();
        System.out.println("Chúc mừng! Bạn đã chốt đơn Flash Sale thành công.");

    } catch (OptimisticLockException e) {
        // Bắt lỗi khi có Thread khác đã nhanh tay mua trước làm thay đổi Version
        if (transaction != null) {
            transaction.rollback();
        }
        System.out.println("Hệ thống đang bận, vui lòng thử lại sau!");

    } catch (Exception e) {
        // Xử lý các lỗi nghiệp vụ hoặc lỗi hệ thống khác
        if (transaction != null) {
            transaction.rollback();
        }
        System.out.println("Lỗi: " + e.getMessage());

    } finally {
        session.close();
    }
}