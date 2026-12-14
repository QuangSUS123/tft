# TFT – Trang bị Teamfight Tactics cho Minecraft

Mod Minecraft **Forge 1.20.1** mang hệ thống trang bị của Teamfight Tactics (TFT) vào Minecraft: kiếm coin bằng quest, quay gacha mảnh đồ, ghép trang bị ở bàn rèn, nâng lên đồ ánh sáng và đeo tối đa 6 món lên người.

> Đây là dự án của fan, làm để chơi cùng bạn bè. Dự án **không liên kết hay được bảo trợ bởi Riot Games**. Teamfight Tactics và các hình ảnh, tên trang bị thuộc quyền của Riot Games.

## Yêu cầu

| Thành phần | Phiên bản |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.x (khuyên dùng 47.4.28 trở lên) |
| Java | 17 |
| [Curios API](https://www.curseforge.com/minecraft/mc-mods/curios) | 5.5.0 trở lên cho 1.20.1 (bản đầy đủ, không phải bản `-api`) |

Cả người chơi lẫn server đều phải cài đủ `tft.jar` và Curios API, cùng phiên bản.

## Tính năng

### Trang bị
- **8 mảnh gốc**: B.F. Sword, Needlessly Large Rod, Tear of the Goddess, Chain Vest, Negatron Cloak, Giant's Belt, Recurve Bow, Sparring Gloves (không đeo được, chỉ để ghép).
- **35 đồ hoàn chỉnh**, ghép từ 2 mảnh theo công thức của TFT. Mỗi đồ cộng chỉ số của hai mảnh và có hiệu ứng riêng (hồi máu, phản sát thương, đốt, cộng dồn, khiên...). Rê chuột lên đồ để xem mô tả.
- **Đồ ánh sáng**: chỉ số và con số hiệu ứng nhân đôi.
- **12 đồ Ornn**: mua ngẫu nhiên ở shop, có chỉ số và hiệu ứng riêng.
- **6 slot trang bị** (phím `G`, dùng Curios API).

### Chỉ số mới
Ngoài chỉ số có sẵn của Minecraft (sát thương, giáp, máu, tốc đánh), mod thêm 4 thuộc tính:

| Thuộc tính | Tác dụng |
|---|---|
| Sức mạnh phép (AP) | Tăng sát thương của hiệu ứng chủ động |
| Giảm hồi chiêu | Rút ngắn hồi chiêu của hiệu ứng chủ động (tối đa 80%) |
| Kháng phép | Giảm sát thương phép, thuốc, nổ, tên bắn (tối đa 80%) |
| Tỉ lệ chí mạng | Đòn cận chiến chí mạng nhân 1,5 sát thương |

### Chế tạo
- **Ghép đồ**: đặt 2 mảnh gốc vào ô 2 và ô 3 của **Bàn Rèn** (để trống ô mẫu), ra đồ hoàn chỉnh.
- **Lên đồ ánh sáng**: đặt đồ hoàn chỉnh (ô 2) và **Radiant Essence** (ô 3). Có **50% thành công**, thất bại thì mất đồ.

### NPC và shop
- **Thương nhân TFT** đứng yên, bất tử tại tọa độ (0, 0). Người chơi đầu tiên vào thế giới mới sẽ xuất hiện cạnh NPC.
- Chuột phải NPC để mở shop với 4 tab:
  - **Quest**: nhận quest lấy coin (mỗi quest có debuff nhẹ riêng khi đang làm).
  - **Mảnh đồ**: rương mảnh đồ ngẫu nhiên (gacha).
  - **Ornn**: đồ Ornn ngẫu nhiên.
  - **Vật liệu**: Radiant Essence.

### Hệ thống quest
- Bảng quest **dùng chung cả server** (5 quest). Ai hoàn thành trước thì quest đó biến mất với những người khác.
- Hoàn thành hết bảng thì tự làm mới. Làm mới ngay thì tốn coin.
- **NPC có 10 cấp**, nâng bằng coin. Cấp càng cao quest càng khó nhưng thưởng nhiều coin hơn. Cấp đầu thưởng rất ít.
- Hủy quest để nhận quest khác phải **chờ 5 phút**.
- Coin lưu theo từng người chơi, không mất khi chết.

### Quái vật
- Quái thù địch (trừ boss) xuất hiện với trang bị ngẫu nhiên. Số món bằng số món nhiều nhất mà một người chơi đang online đeo.
- Quái dùng chỉ số và hiệu ứng của trang bị như người chơi, tên trang bị hiện trên đầu.
- Quái chết **không rớt** trang bị TFT.

## Cài đặt

1. Cài Minecraft Forge 1.20.1.
2. Tải **Curios API** cho 1.20.1.
3. Bỏ `tft-x.x.x.jar` và file Curios vào thư mục `mods`.
4. Vào game, tạo thế giới mới và tìm NPC ở (0, 0).

## Lệnh (cần quyền OP, dùng để thử nghiệm)

| Lệnh | Tác dụng |
|---|---|
| `/tftcoin <số>` | Cộng hoặc trừ coin cho bản thân |
| `/tftlevel <1-10>` | Đặt cấp NPC và làm mới bảng quest |

Gọi lại NPC nếu bị mất: `/summon tft:shop_npc 0 80 0`.

## Chỉnh cân bằng

| Muốn chỉnh | Sửa ở |
|---|---|
| Quest, thưởng coin, giá nâng cấp NPC, thời gian chờ hủy quest | `Quests.java` |
| Giá rương mảnh đồ, Ornn, Radiant Essence | `ShopMenu.java` |
| Chỉ số 8 mảnh gốc, hệ số đồ ánh sáng | `ModItems.java` |
| Tỉ lệ thành công khi lên đồ ánh sáng | `RadiantRecipe.java` |
| Hiệu ứng riêng của từng đồ | `GearEffects.java` |

## Build từ mã nguồn

Cần JDK 17.

```bash
./gradlew build        # ra file trong build/libs
./gradlew runClient    # chạy thử game
```

Trên Windows dùng `gradlew.bat`.

## Cấu trúc mã nguồn

```
src/main/java/com/quang/tft
├── TftMod.java            Lớp chính, đăng ký các thành phần
├── ModItems.java          Đăng ký mảnh gốc, đồ hoàn chỉnh, đồ ánh sáng, đồ Ornn
├── TftItem.java           Item trang bị (chỉ số, tooltip)
├── ModAttributes.java     4 thuộc tính mới
├── GearEffects.java       Hiệu ứng riêng của trang bị
├── CombatEvents.java      Sát thương, chí mạng, kháng phép
├── CombineRecipe.java     Ghép mảnh gốc ở bàn rèn
├── RadiantRecipe.java     Lên đồ ánh sáng
├── ShopNpc.java           NPC thương nhân
├── ShopMenu.java          Logic shop (mua, nâng cấp NPC)
├── ShopScreen.java        Giao diện shop
├── Quests.java            Mẫu quest, thưởng, debuff
├── QuestBoardData.java    Bảng quest dùng chung và cấp NPC
└── MobGear.java           Trang bị của quái
```


