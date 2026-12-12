# Quy trình học qua các session

## Bắt đầu trong đúng project

Thư mục dùng chung là `D:\Project\gearhub`. Hãy thêm/mở thư mục này trong Codex và mở các session bài học từ project đó. Nếu session vẫn ở `my-app`, chỉ dẫn rõ đường dẫn GearHub trong prompt; không dựa vào tên chat để xác định thư mục.

Các file đã lưu là căn cứ bàn giao. Prompt vẫn cần chỉ rõ bài và các file phải đọc; không dựa vào việc session mới tự nhớ toàn bộ cuộc hội thoại trước. `AGENTS.md` cung cấp hướng dẫn chung khi làm việc trong repository GearHub.

Tên gợi ý cho session chính: `GearHub — Điều phối học tập`. Tên bài học: `GearHub — L01 — Khám phá sản phẩm`, rồi L02, L03… Mở lại session cũ nếu tiếp tục cùng bài. Đường dẫn ghi chú ổn định quan trọng hơn tên hiển thị của chat.

Mặc định dùng cùng thư mục local và học tuần tự. Nếu chọn worktree riêng, chuyển các commit PLAN/tiến độ/ghi chú cần thiết sang checkout đó trước; sau bài phải đưa kết quả về checkout chung. Không sửa code/PROGRESS từ hai session đồng thời.

## Mở bài đầu tiên

Copy prompt này vào session mới trong project GearHub:

```text
Đây là session bài học L01 — Khám phá GearHub và mô tả sản phẩm.
Repository: D:\Project\gearhub.
Hãy đọc AGENTS.md, PLAN.md, PROGRESS.md, docs/sessions/README.md
và docs/sessions/L01-kham-pha-san-pham.md.

Tóm tắt mục tiêu và điểm bắt đầu, cập nhật bài L01 thành IN_PROGRESS,
rồi hướng dẫn tôi làm bước đầu. Dạy từng bước, cho tôi tự thực hành
và hỏi đáp trong phạm vi bài này. Đừng viết sẵn bài làm thay tôi.
Nếu tôi chưa biết một khái niệm nền tảng, giải thích bằng ví dụ nhỏ.
```

Với bài khác, thay mã/tên bài, yêu cầu đọc các ghi chú tiền đề cần thiết và tạo ghi chú từ TEMPLATE nếu chưa có. Đối chiếu bảng trong PLAN thay vì tự suy đoán nội dung bài.

## Mở bài từ L16 trở đi

```text
Bắt đầu bài Lxx trong D:\Project\gearhub. Đọc AGENTS.md, PLAN.md,
PROGRESS.md và ghi chú bàn giao. Áp dụng cách học từ L16 trong PLAN.

Đặt một bài toán GearHub có nhu cầu người dùng và tình huống lỗi cụ thể.
Cho tôi tự chốt hành vi, so sánh cách xử lý và xác định phần dữ liệu,
API, UI hoặc hạ tầng chịu trách nhiệm trước khi triển khai.
Chia nhỏ phần thực hành để tôi tự viết code hoặc cấu hình, rồi review
diff và giúp tôi kiểm chứng ca chính cùng ca lỗi quan trọng.
Dùng bản mẫu làm tài liệu đối chiếu. Ghi lại quyết định, phần tôi đã làm,
phép kiểm thực tế và điểm tiếp tục.
```

Bắt đầu bằng một quyết định nhỏ trong bài toán, rồi để người học trả lời và làm từng bước. Dùng [quy trình trong PLAN](../../PLAN.md) để chọn đầu ra phù hợp với từng chủ đề.

## Tiếp tục một bài dang dở

```text
Tiếp tục bài L01 trong D:\Project\gearhub.
Đọc AGENTS.md, PLAN.md, PROGRESS.md và ghi chú L01.
Bắt đầu từ mục "Điểm tiếp tục", kiểm tra thay đổi mới nếu có,
rồi hướng dẫn tôi thực hiện bước đang dở. Không lặp lại phần đã có bằng chứng hoàn thành.
```

## Kết thúc hoặc tạm dừng buổi học

```text
Kết thúc buổi học tại đây. Hãy cập nhật ghi chú bài hiện tại và PROGRESS.md:
- Những gì tôi đã học và tự thực hành; dẫn tới bài làm hoặc file code.
- Những gì đã sửa; nhánh/commit nếu có; test thực sự đã chạy và kết quả.
- Câu hỏi, lỗi, bài tập hoặc kiểm tra còn thiếu.
- Trạng thái theo tiêu chí của PLAN và bước cụ thể để tiếp tục.
Chỉ đánh dấu DONE khi đã đủ bằng chứng; còn dở thì giữ IN_PROGRESS
hoặc NEEDS_REVIEW. Nếu tôi yêu cầu tạm dừng bài, dùng PAUSED và ghi
điều kiện tiếp tục. Tóm tắt ngắn phần bàn giao cho session chính.
```

Không cần chép toàn bộ hội thoại vào ghi chú; chỉ giữ kiến thức, quyết định và bằng chứng cần cho buổi sau. Có thể lưu nhiều mục ngày/buổi trong cùng file Lxx. Nếu hết buổi trước khi xong bài, lần sau tiếp tục session đó.

## Quay về session chính

```text
Đây là session chính của GearHub, repository D:\Project\gearhub.
Hãy đọc AGENTS.md, PLAN.md, PROGRESS.md và các ghi chú vừa cập nhật.
Review đầu ra theo tiêu chí bài học; chỉ rõ phần còn thiếu nếu có,
cập nhật tiến độ theo bằng chứng và chọn một bước tiếp theo phù hợp.
Cho tôi prompt mở/tiếp tục bài đó. Chưa bắt đầu làm bài tập trong session chính.
```

Nếu không muốn chuyển lại session chính, có thể yêu cầu bài hiện tại đề xuất bước tiếp theo và ghi vào tiến độ; quyết định đó cần rõ ràng trong ghi chú để session chính đọc được.

## Mẫu và nguồn tham khảo

- [Mẫu ghi chú](TEMPLATE.md)
- [Phiếu L01](L01-kham-pha-san-pham.md)
- [Kế hoạch](../../PLAN.md) và [tiến độ](../../PROGRESS.md)

Cách dùng hướng dẫn repository và file ghi lại tiến độ được tham khảo từ [OpenAI Docs — Iterating Development Workflows with Codex](https://developers.openai.com/cookbook/examples/codex/iterating-development-workflows-with-codex). Tên PLAN/PROGRESS và cách chia Lxx là quy ước của GearHub, không phải yêu cầu định dạng của ứng dụng Codex.
