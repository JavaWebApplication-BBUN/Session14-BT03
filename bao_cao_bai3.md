# Báo Cáo Bài 3: Chốt Đơn Flash Sale (Concurrency & Isolation Level)

## 1. Phân tích (I/O)

**Input:** Người dùng nhấn "Mua ngay" và nhập thông tin: tên khách hàng, số lượng mua

**Output:**
- Mua thành công → Hiển thị thông tin đơn hàng, trừ tồn kho
- Hết hàng → Thông báo "Hết hàng"
- Tranh chấp → Thông báo "Hệ thống đang bận, vui lòng thử lại sau"

## 2. Đề xuất giải pháp

Sử dụng **Optimistic Lock** với `@Version` để tránh bán lố mà không làm ảnh hưởng trải nghiệm người dùng.

Khi 2 Thread cùng đọc `version = 0`, Thread commit sau sẽ thấy version đã thay đổi → Hibernate ném `OptimisticLockException` → rollback → không bán lố.

## 3. Thiết kế các bước

```
Nhấn "Mua ngay"
    → Bắt đầu Transaction
    → Đọc Product từ DB (lưu version)
    → Kiểm tra tồn kho (stock >= quantity?)
        → Không đủ → Rollback → Báo "Hết hàng"
        → Đủ hàng → Trừ kho, tạo Order → Commit
            → Thành công → Báo "Đặt hàng thành công"
            → OptimisticLockException → Rollback → Báo "Thử lại sau"
    → Đóng Session
```
