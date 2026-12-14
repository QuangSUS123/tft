# Thông tin trang bị – mod TFT

Tài liệu liệt kê toàn bộ trang bị trong mod, lấy theo mã nguồn hiện tại. Số liệu chỉnh trong `ModItems.java` (chỉ số), `GearEffects.java` (hiệu ứng) và `RadiantRecipe.java` (tỉ lệ lên đồ ánh sáng).

## Cách có được trang bị

| Loại | Cách có |
|---|---|
| Mảnh gốc | Mua rương mảnh đồ ngẫu nhiên ở shop (gacha), 40 coin |
| Đồ hoàn chỉnh | Ghép 2 mảnh gốc ở Bàn Rèn (ô 2 và ô 3, ô mẫu để trống) |
| Đồ ánh sáng | Đồ hoàn chỉnh + Radiant Essence ở Bàn Rèn, 50% thành công, thất bại mất đồ |
| Radiant Essence | Mua ở shop, 300 coin |
| Đồ Ornn | Mua ngẫu nhiên ở shop, 200 coin |

Chỉ đồ hoàn chỉnh, đồ ánh sáng và đồ Ornn đeo được (slot Curios, tối đa 6). Mảnh gốc không đeo được.

## 8 mảnh gốc

| Mảnh | Chỉ số |
|---|---|
| B.F. Sword | +2 sát thương |
| Needlessly Large Rod | +15% AP |
| Tear of the Goddess | +10% giảm hồi chiêu |
| Chain Vest | +2 giáp |
| Negatron Cloak | +10% kháng phép |
| Giant's Belt | +4 máu |
| Recurve Bow | +0.3 tốc đánh |
| Sparring Gloves | +8% chí mạng |

## 35 đồ hoàn chỉnh

Cột "Ánh sáng" là chỉ số của bản đồ ánh sáng (nhân đôi). Con số trong hiệu ứng cũng nhân đôi ở bản ánh sáng, riêng hồi chiêu giữ nguyên.

| Đồ | Công thức | Chỉ số | Ánh sáng | Hiệu ứng |
|---|---|---|---|---|
| Deathblade | B.F. Sword + B.F. Sword | +4 sát thương | +8 sát thương | Tăng 15% sát thương đòn đánh thường. |
| Edge of Night | B.F. Sword + Chain Vest | +2 sát thương, +2 giáp | +4 sát thương, +4 giáp | Khi máu xuống dưới 60%: miễn sát thương 1,5 giây (hồi 30 giây). |
| Sterak's Gage | B.F. Sword + Giant's Belt | +2 sát thương, +4 máu | +4 sát thương, +8 máu | Khi máu xuống dưới 50%: +6 máu hấp thụ và +10% sát thương trong 8 giây (hồi 40 giây). |
| Bloodthirster | B.F. Sword + Negatron Cloak | +2 sát thương, +10% kháng phép | +4 sát thương, +20% kháng phép | Hồi máu 15% sát thương gây ra; máu dưới 30% nhận 4 máu hấp thụ (hồi 60 giây). |
| Giant Slayer | B.F. Sword + Recurve Bow | +2 sát thương, +0.3 tốc đánh | +4 sát thương, +0.6 tốc đánh | Tăng 25% sát thương lên mục tiêu có máu tối đa từ 40 trở lên. |
| Infinity Edge | B.F. Sword + Sparring Gloves | +2 sát thương, +8% chí mạng | +4 sát thương, +16% chí mạng | Đòn chí mạng gây thêm 40% sát thương. |
| Spear of Shojin | B.F. Sword + Tear of the Goddess | +2 sát thương, +10% giảm hồi chiêu | +4 sát thương, +20% giảm hồi chiêu | Mỗi đòn đánh giảm 0,5 giây hồi chiêu của các hiệu ứng chủ động. |
| Bramble Vest | Chain Vest + Chain Vest | +4 giáp | +8 giáp | Phản 25% sát thương cận chiến nhận được. |
| Sunfire Cape | Chain Vest + Giant's Belt | +2 giáp, +4 máu | +4 giáp, +8 máu | Mỗi 2 giây đốt kẻ địch trong 3 block (1 sát thương phép, tăng theo AP). |
| Crownguard | Chain Vest + Needlessly Large Rod | +15% AP, +2 giáp | +30% AP, +4 giáp | Sau 10 giây không bị thương: nhận 4 máu hấp thụ. |
| Gargoyle Stoneplate | Chain Vest + Negatron Cloak | +2 giáp, +10% kháng phép | +4 giáp, +20% kháng phép | Mỗi kẻ địch trong 8 block (tối đa 5): +1 giáp và +3% kháng phép. |
| Titan's Resolve | Chain Vest + Recurve Bow | +2 giáp, +0.3 tốc đánh | +4 giáp, +0.6 tốc đánh | Mỗi lần đánh hoặc bị đánh +1 cộng dồn (tối đa 20): +1% sát thương, +0,1 giáp mỗi cộng dồn. |
| Steadfast Heart | Chain Vest + Sparring Gloves | +2 giáp, +8% chí mạng | +4 giáp, +16% chí mạng | Giảm 8% sát thương nhận vào khi máu trên 50%. |
| Protector's Vow | Chain Vest + Tear of the Goddess | +10% giảm hồi chiêu, +2 giáp | +20% giảm hồi chiêu, +4 giáp | Khi máu dưới 40%: +6 máu hấp thụ và +3 giáp trong 6 giây (hồi 60 giây). |
| Warmog's Armor | Giant's Belt + Giant's Belt | +8 máu | +16 máu | +20% máu tối đa; hồi 0,5 máu mỗi giây khi 5 giây không bị thương. |
| Morellonomicon | Giant's Belt + Needlessly Large Rod | +15% AP, +4 máu | +30% AP, +8 máu | Đòn đánh đốt mục tiêu 4 giây và giảm 33% hồi máu của chúng. |
| Evenshroud | Giant's Belt + Negatron Cloak | +10% kháng phép, +4 máu | +20% kháng phép, +8 máu | Gây thêm 10% sát thương lên kẻ địch trong 6 block. |
| Nashor's Tooth | Giant's Belt + Recurve Bow | +4 máu, +0.3 tốc đánh | +8 máu, +0.6 tốc đánh | Sau mỗi lần dùng hiệu ứng chủ động: +0,3 tốc đánh trong 4 giây. |
| Striker's Flail | Giant's Belt + Sparring Gloves | +4 máu, +8% chí mạng | +8 máu, +16% chí mạng | Mỗi 5 đòn đánh: gây 3 sát thương phép lan ra 2 block. |
| Spirit Visage | Giant's Belt + Tear of the Goddess | +10% giảm hồi chiêu, +4 máu | +20% giảm hồi chiêu, +8 máu | Tăng 25% lượng máu hồi nhận vào; hồi thêm 0,3 máu mỗi giây. |
| Rabadon's Deathcap | Needlessly Large Rod + Needlessly Large Rod | +30% AP | +60% AP | Nhân 1,25 tổng AP. |
| Ionic Spark | Needlessly Large Rod + Negatron Cloak | +15% AP, +10% kháng phép | +30% AP, +20% kháng phép | Sát thương phép của hiệu ứng lên kẻ địch trong 6 block tăng 15%. |
| Guinsoo's Rageblade | Needlessly Large Rod + Recurve Bow | +15% AP, +0.3 tốc đánh | +30% AP, +0.6 tốc đánh | Mỗi đòn đánh +4% tốc đánh, cộng dồn tối đa 20 lần. |
| Jeweled Gauntlet | Needlessly Large Rod + Sparring Gloves | +15% AP, +8% chí mạng | +30% AP, +16% chí mạng | Đòn chí mạng gây thêm 25% sát thương. |
| Archangel's Staff | Needlessly Large Rod + Tear of the Goddess | +15% AP, +10% giảm hồi chiêu | +30% AP, +20% giảm hồi chiêu | Mỗi 5 giây trong giao tranh +2% AP (tối đa 10 lần). |
| Dragon's Claw | Negatron Cloak + Negatron Cloak | +20% kháng phép | +40% kháng phép | Mỗi 2 giây hồi 1% máu tối đa cho mỗi kẻ địch trong 8 block (tối đa 4). |
| Kraken's Fury | Negatron Cloak + Recurve Bow | +10% kháng phép, +0.3 tốc đánh | +20% kháng phép, +0.6 tốc đánh | Mỗi đòn đánh +2% sát thương, cộng dồn tối đa 15 lần. |
| Quicksilver | Negatron Cloak + Sparring Gloves | +10% kháng phép, +8% chí mạng | +20% kháng phép, +16% chí mạng | 8 giây đầu giao tranh miễn nhiễm hiệu ứng xấu (hồi 45 giây). |
| Adaptive Helm | Negatron Cloak + Tear of the Goddess | +10% giảm hồi chiêu, +10% kháng phép | +20% giảm hồi chiêu, +20% kháng phép | Có kẻ địch trong 3 block: +10% giáp và +10% kháng phép; không có: +10% sát thương. |
| Red Buff | Recurve Bow + Recurve Bow | +0.6 tốc đánh | +1.2 tốc đánh | Đòn đánh đốt mục tiêu 3 giây, giảm 20% hồi máu; +10% sát thương lên mục tiêu đang cháy. |
| Last Whisper | Recurve Bow + Sparring Gloves | +0.3 tốc đánh, +8% chí mạng | +0.6 tốc đánh, +16% chí mạng | Đòn chí mạng giảm 20% giáp mục tiêu trong 5 giây. |
| Void Staff | Recurve Bow + Tear of the Goddess | +10% giảm hồi chiêu, +0.3 tốc đánh | +20% giảm hồi chiêu, +0.6 tốc đánh | Sát thương gây ra bỏ qua 20% giáp mục tiêu. |
| Thief's Gloves | Sparring Gloves + Sparring Gloves | +16% chí mạng | +32% chí mạng | Mỗi 30 giây nhận ngẫu nhiên 1 chỉ số trong 15 giây. |
| Hand of Justice | Sparring Gloves + Tear of the Goddess | +10% giảm hồi chiêu, +8% chí mạng | +20% giảm hồi chiêu, +16% chí mạng | Mỗi 20 giây luân phiên: +20% sát thương hoặc hút máu 20% (kéo dài 10 giây). |
| Blue Buff | Tear of the Goddess + Tear of the Goddess | +20% giảm hồi chiêu | +40% giảm hồi chiêu | Sau khi hạ gục kẻ địch: giảm 50% hồi chiêu còn lại. |

## 12 đồ Ornn

Mua ngẫu nhiên ở shop. Không có bản ánh sáng.

| Đồ | Chỉ số | Hiệu ứng |
|---|---|---|
| Death's Defiance | +4 máu | 50% sát thương nhận vào bị hoãn, trả dần trong 4 giây và không gây chết. |
| Diamond Hands | +2 giáp | Máu dưới 50%: bất tử 1,5 giây và nhận 5 coin (hồi 120 giây). |
| Eternal Winter | +10% kháng phép | Kẻ tấn công bị chậm 1,5 giây; sau 7 lần bị choáng 1 giây (hồi 15 giây). |
| Prowler's Claw | +12% chí mạng | Sau khi hạ gục: xóa hiệu ứng xấu, lướt tới kẻ địch xa nhất trong 8 block, 2 đòn kế tiếp chí mạng. |
| Lightshield Crest | +2 giáp, +10% kháng phép | Mỗi 3 giây cho người có máu thấp nhất trong 12 block 4 máu hấp thụ. |
| Mittens | +4 máu | +15% tốc độ chạy; miễn nhiễm chậm, cháy và giảm hồi máu. |
| Wit's End | +0,2 tốc đánh | Đòn đánh gây thêm 2 sát thương phép (theo AP) và hồi máu 30% lượng đó. |
| Deathfire Grasp | +15% AP | Đầu giao tranh: gây 20% máu tối đa mục tiêu (tối đa 15) dạng phép; 10 giây +25% sát thương (35% lên mục tiêu đó). |
| Aegis of Dawn | +3 giáp | Mỗi 2,5 giây trừ 3 giáp kẻ địch trong 3 block và hồi 1 máu cộng 10% giáp. |
| Rapid Firecannon | +0,3 tốc đánh | +1 tầm đánh; mỗi lần hạ gục thêm +0,5 (tối đa +3), hết giao tranh thì reset. |
| Statikk Shiv | +10% giảm hồi chiêu | Mỗi 3 đòn đánh: sét 3 sát thương phép lên 4 mục tiêu trong 6 block. |
| Zeke's Bleak Herald | +4 máu | Đầu giao tranh: kẻ địch trong 5 block bị đào chậm (giảm tốc đánh) 8 giây. |

## Ghi chú hiệu ứng

- **AP** tăng sát thương phép của các hiệu ứng chủ động. **Giảm hồi chiêu** rút ngắn hồi chiêu của chúng (tối đa 80%).
- **Kháng phép** giảm sát thương phép, thuốc, nổ và tên bắn (tối đa 80%).
- **Chí mạng**: đòn cận chiến chí mạng gây 1,5 lần sát thương, cộng thêm từ Infinity Edge và Jeweled Gauntlet.
- Quái thù địch mang trang bị ngẫu nhiên (đồ hoàn chỉnh thường) và dùng được hiệu ứng như người chơi. Quái không có thuộc tính tốc đánh và tầm đánh nên các chỉ số này không có tác dụng với quái.
