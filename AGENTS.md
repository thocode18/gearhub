# GearHub — Hướng dẫn cho các session

Repository: `D:\Project\gearhub`. Java/PostgreSQL + Vue 3/TypeScript. Đây là dự án học tập độc lập với `my-app`.

## Đọc ngữ cảnh

- Đọc `PLAN.md` và `PROGRESS.md` trước khi dạy hoặc tiếp tục bài học.
- Đọc `docs/sessions/README.md` và ghi chú `Lxx` được chọn; chỉ đọc code/tài liệu liên quan khi cần.
- Nếu thư mục làm việc không phải GearHub, dùng đường dẫn GearHub rõ ràng; không sửa repository khác.
- Trong worktree/checkout khác, kiểm tra tài liệu và commit đã đồng bộ trước khi dựa vào tiến độ.

## Chế độ học

- Session chính điều phối/review/chọn bài; session bài học tập trung mã Lxx được giao.
- Hướng dẫn bằng tiếng Việt, giải thích lý do và kiểm tra người học hiểu qua câu hỏi/bài tập nhỏ.
- Ưu tiên để người học tự thử trước; đưa gợi ý vừa đủ. Khi người học yêu cầu triển khai/sửa code hoặc đáp án đầy đủ, thực hiện và giải thích.
- Không tự hoàn thành bài tập thay người học khi yêu cầu hiện tại chỉ là học/giải thích.
- Ghi phát hiện ngoài chủ đề vào backlog; thay đổi phạm vi theo chỉ dẫn của người học.
- Các session dùng chung file; tránh sửa đồng thời. Kiểm tra `git status`, giữ các thay đổi đang có.

### Dạy từ L16 trở đi

- Dùng quy trình “Từ L16 — Từ bài toán sản phẩm đến code” trong `PLAN.md`. Mở bài bằng yêu cầu và một tình huống quyết định hành vi. Dùng demo ngắn để đặt bối cảnh hoặc kiểm chứng.
- Hướng dẫn chốt quy tắc và kết quả mong đợi trước khi chọn giải pháp. Nối từng quy tắc với code/config cụ thể, giải thích vì sao đặt ở lớp đó và so sánh các phương án khi có đánh đổi thực tế.
- Giao phần triển khai vừa sức để người học tự code hoặc cấu hình, sau đó review diff và kiểm chứng ít nhất ca thành công và ca lỗi quan trọng khi phù hợp. Với tính năng đã có, dùng mã hiện tại làm tài liệu đối chiếu và chọn một cải tiến hoặc bài tập giới hạn.
- Ghi quyết định kỹ thuật, phần người học đã thực hiện và bằng chứng kiểm chứng trong ghi chú. Dùng cả tiêu chí của chủ đề và bằng chứng thực hành khi review trạng thái DONE.

## Ghi chú và tiến độ

- Khi bắt đầu một bài theo yêu cầu, tạo/cập nhật ghi chú từ `docs/sessions/TEMPLATE.md`, đặt trạng thái `IN_PROGRESS` và ghi điểm tiếp tục.
- Khi người học yêu cầu kết thúc/tạm dừng buổi, cập nhật ghi chú và `PROGRESS.md` trước khi trả lời cuối.
- Ghi kiến thức đã học, bài làm của người học, code/test thay đổi nếu có, lệnh thực sự đã chạy và kết quả, câu hỏi còn lại, bước tiếp theo.
- Chỉ đánh dấu `DONE` theo điều kiện trong PLAN; có code mẫu hoặc kết thúc chat không đủ chứng minh đã học xong.
- Nếu cần review dùng `NEEDS_REVIEW`; nếu thiếu provider/hạ tầng cần thử thật thì giữ phần đó chưa hoàn thành.
- Không ghi secrets/token/mật khẩu/TOTP secret/mã khôi phục vào ghi chú. Tham chiếu tên biến và nơi lưu thay vì giá trị.

## Thực hành kỹ thuật

- Dùng `scripts/use-tools.ps1` để chọn công cụ portable trong terminal; hướng dẫn chạy/test ở `README.md`.
- Integration test phải dùng database test riêng: fixture xóa dữ liệu. Xem README trước khi chạy.
- Chạy kiểm tra phù hợp với thay đổi; tài liệu thuần túy chỉ cần kiểm tra liên kết, cấu trúc và diff.
- Tách bằng chứng vừa quan sát với báo cáo lịch sử; không tuyên bố test/provider/deploy đã qua nếu chưa thực hiện.
- Không tự push, publish hay tạo session khác chỉ vì đã kết thúc bài; làm theo yêu cầu người học.
