# DaGa 2.0 - Đá gà Thomo (bản gameplay, gà vanilla tạm)

Yêu cầu: Paper 26.x, Java 25, Vault + plugin kinh tế (EssentialsX).

## Build
Đưa toàn bộ nội dung thư mục này (nhớ giữ `.github/workflows`) lên một repo GitHub mới, chạy Actions,
tải `DaGa-2.0.1.jar` vào `plugins/` rồi restart server. Build báo đỏ thì gửi log lỗi.

## Cài sới (admin)
1. Xây sới phẳng có tường, bán kính khoảng 5 block.
2. Đứng giữa sàn: `/dg arena create <tên> <pvp|ao|pve>`
3. Đứng chỗ đặt bảng tỉ số: `/dg arena setholo <tên>`; đứng chỗ đặt Chủ sới: `/dg arena setdealer <tên>`
4. `/dg arena start <tên>` để mở sới, `/dg arena stop <tên>` để đóng (huỷ trận, hoàn cược).
5. Khi tạo sới hoặc đổi tâm/bán kính, ranh giới tự hiện như claim đất (đá phát sáng = góc, khối vàng = cạnh). Xem lại: `/dg arena show <tên>`, ẩn: `/dg arena hide`.
6. Xoá sới: `/dg arena delete <tên>`.
7. Chỉnh thời gian gà nghỉ: `/dg hoisuc <min> [max]` (ngày Minecraft, hoặc `10p` = 10 phút thật). Hồi sức vẫn chạy khi chủ gà offline.

Loại sới: `pvp` (hai người chơi ghép cặp), `ao` (gà ảo tự đá mỗi 30 phút), `pve` (gà của bạn đá gà ảo của sới).
Sới `pvp` vắng người cũng tự mở trận gà ảo mỗi 30 phút (tắt trong config: virtual.pvp-arena-idle-virtual).

## Chợ
Chợ bán trứng bằng lệnh: `/dg give <người chơi> <trang|tia|do> [số lượng]`
(DeluxeMenus: `[console] dg give %player_name% trang`). Mỗi giống có loại trứng riêng.

## Chơi
- Đặt trứng xuống đất: gà nở. Chuột phải vào gà: xem chỉ số và chăm sóc (ăn, vuốt ve, chữa bệnh, tập luyện).
- Ngồi + chuột phải vào gà (tay trống): cầm gà lên tay. Ngồi + chuột phải: thả gà xuống.
- Bấm Chủ sới: đặt cược, đăng ký gà đá (cầm gà trên tay), rút gà khỏi hàng chờ.
- Người xem: bấm vào gà đang đá hoặc `/dg cuoc`, `/dg cuoc do 50k`.

## Quyền
`dagaga.use` (mặc định ai cũng có), `dagaga.admin` (mặc định OP).

## Ghi chú
- Mọi con số (thưởng, cân nặng, kèo, hồi sức, chăm sóc) nằm trong `config.yml`.
- Model BetterModel chưa gắn: `ModelAdapter` đã có sẵn, bản sau thay `NoModel` bằng bản BetterModel
  (3 model ga_do, ga_tia, ga_trang; animation idle, walk, attack, crow).
- Chỉ dùng tiền trong game. Cá cược tiền thật ở Việt Nam là bất hợp pháp.
