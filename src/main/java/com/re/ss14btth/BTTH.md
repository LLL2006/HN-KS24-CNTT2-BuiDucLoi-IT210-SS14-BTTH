Nếu chương trình bị Crash ngay sau khi cập nhật số dư nhưng chưa lưu lịch sử mà không dùng Transaction:

Ví sẽ tăng tiền nhưng lịch sử trống trơn.



Tại sao chỉ có 1 câu SELECT? Vì Hibernate có First-Level Cache (L1) gắn liền với Session. Khi đã tải wallet lên lần đầu, nó sẽ lưu vào bộ nhớ. Các lần gọi sau trong cùng Session, Hibernate chỉ việc "bốc" từ bộ nhớ ra, không cần hỏi Database nữa.

Nếu gọi session.evict(wallet)? Hibernate sẽ đuổi đối tượng đó khỏi bộ nhớ đệm. Lần gọi get tiếp theo sẽ buộc phải chạy thêm một lệnh SELECT nữa để nạp lại dữ liệu.


Sau khi lỗi xảy ra, ví A có mất tiền không?

Kết quả: Không mất đồng nào.

Cơ chế Rollback: Khi lệnh tx.rollback() được gọi, Hibernate sẽ gửi tín hiệu xuống Database để hủy bỏ mọi thay đổi tạm thời của Transaction đó. Dữ liệu được khôi phục về trạng thái chính xác tại thời điểm beginTransaction().



Lỗi xảy ra khi nào? Xảy ra khi bạn gọi wallet.getHistories().size() ở ngoài khối Transaction. Vì FetchType.LAZY, Hibernate chỉ lấy danh sách khi thực sự cần. Nếu lúc cần mà Session đã đóng, nó không lấy được dữ liệu và ném lỗi.

Cách sửa với JOIN FETCH:

Thay vì dùng session.get, hãy dùng HQL JOIN FETCH