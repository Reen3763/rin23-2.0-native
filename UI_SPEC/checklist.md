# Rin23 — Self-review และ QA handoff

วันที่ 9 ธันวาคม 2569 | ประเมินเอกสาร ไม่ใช่ผลทดสอบ APK

## 1. ผลตรวจข้อกำหนดระดับเอกสาร
- [x] มี 6 ไฟล์ครบ: DESIGN_SPEC.md, tokens.json, components.md, asset-map.md, strings_th.md, checklist.md
- [x] มี screen trees/dimensions/spacing/sp/radius และ states สำหรับ Home, Search, Detail, Downloads, Import, Favorites, Settings, Debug, Donation, About, Dialog/Toast
- [x] มี components 9 ตัวที่ขอครบ + shared primitives
- [x] สองธีม palette ใช้เฉพาะ hex ที่กำหนด; semantic aliases ไม่สร้าง hex ใหม่
- [x] กำหนด primary fill/text, secondary text, focus/pressed/disabled และกฎ contrast สำหรับ text บน alt
- [x] Touch target min48 dp; noninteractive glyph/badge/progress ไม่ถือเป็นปุ่ม
- [x] ข้อความคงที่ภาษาไทย; คำเทคนิคและข้อมูลจากต้นทางไม่แก้
- [x] มี 5 หมวด, sort 3 แบบผ่าน mapping เดิม, infinite/refresh/random/load/empty/error/end, download variant/progress/size/cancel/success/failure/retry
- [x] พร้อมใช้/รอคีย์/ใหม่/คะแนน/version/date/creator/gallery/description มีสัญญาการแสดงผลและ fallback
- [x] File search/open/delete/folder, import 3 extensions, favorites, settings ทุกกลุ่ม, log read/copy/clear, donation สมัครใจ
- [x] ไม่มี endpoint, permission, package, launcher icon, backend, payment SDK, custom Canvas/Lottie/lib ใหม่ในข้อกำหนด
- [x] asset map ครอบคลุม allowlist ทั้ง 31 ชื่อ; ไม่มี drawable ใหม่บังคับ
- [x] เลือกใช้ CategoryGrid 3+2 แทน HorizontalScrollView ตาม allowlist; การค้นหาใช้ native editable TextView ตามที่ระบุ
- [ ] ตรวจ mapping ของ sort 3 แบบและชื่อไทยจริง (ต้องใช้ซอร์สเดิม)
- [ ] ตรวจ drawable, action/callback และ data binding จริงจากซอร์ส (ยังไม่ได้รับไฟล์ซอร์สในแชทนี้)
- [ ] ตรวจ render/touch/contrast ทุกสถานะใน APK (ยังไม่ได้ implement หรือ build)

## 2. Contrast audit (WCAG relative luminance; ค่าสีทึบ)

| คู่สีที่ใช้จริง | Dark | Light | ผล ≥4.5 |
|---|---:|---:|---|
| text / bg | 17.02 | 16.97 | ผ่าน |
| text / surface | 15.78 | 17.72 | ผ่าน |
| text / surfaceAlt | 13.55 | 16.12 | ผ่าน |
| muted / bg | 7.30 | 4.63 | ผ่าน |
| muted / surface | 6.77 | 4.83 | ผ่าน |
| brand / bg | 4.97 | 4.63 | ผ่าน |
| brand / surface | 4.61 | 4.83 | ผ่าน |
| primaryText / primaryFill | 4.63 | 4.63 | ผ่าน |
| successLabelText / successLabelFill | 6.84 | 4.70 | ผ่าน |

ห้ามใช้ light muted/surfaceAlt (4.40), brand/surfaceAlt (dark 3.96, light 4.39), dark onBrand/brand (3.61), dark text/brandDeep (4.39), light success/surface (3.77) เป็นข้อความ. Progress fill/track และ border เป็นองค์ประกอบตกแต่งเสริมเท่านั้น; ความคืบหน้า/สถานะมีข้อความที่ผ่าน 4.5:1 แยก. รูปจริงและ system UI ไม่สามารถกำหนด contrast ของพิกเซลจาก token ได้; ไม่วางข้อความบนภาพ. หาก acceptance ต้องการ 4.5:1 สำหรับทุกพิกเซลรวมกราฟิกตกแต่ง/OS UI จะขัดกับ palette ที่กำหนด; ต้องยืนยันขอบเขตกับทีม. สถานะ pressed/focus/ripple ต้องตรวจจาก screenshot จริง ไม่อ้างผล audit สีทึบว่าเป็นผลทดสอบทุก frame.

## 3. QA matrix (ทีม implement แล้วทดสอบ)

อุปกรณ์/การตั้งค่า: Android 10 และรุ่น Android เป้าหมายที่ทีมใช้อยู่; arm64-v8a; 360/390/420 dp หลัง insets; dark/light/system; fontScale 1.0/1.3/1.5/2.0; gesture และ 3-button nav; Thai keyboard, TalkBack. ทุกกรณีด้านล่างยังไม่ทดสอบจริง.

| กลุ่ม | กรณีทดสอบและผลที่ต้องได้ |
|---|---|
| Layout | ไม่มี clipping/overlap; การ์ด 158/173/188 dp ตาม W; fontScale≥1.5 คอลัมน์เดียว; ปุ่ม≥48; Thai tone marks ไม่ทับ; system bars/IME ไม่ทับ action |
| Theme | เปลี่ยนระบบ/มืด/สว่างจากทุก flow ผ่าน Settings; rebind ทุก screen/dialog; กลับมาไม่เสีย query/scroll/active job; tint ถูกต้อง |
| Home | loading, content, empty, initial error, pull refresh, button refresh, refresh fail, append loading/error/retry/end; random pending/success/empty/fail; five categories; sort 3 จริง |
| Search | submit/clear, empty query, 5 categories, sort 3, no results, network error/retry, load next/end, stale response ไม่ทับ query ใหม่, IME/TalkBack |
| Detail | ready/wait key, new flag, creator/date/version missing, rating actual, 0/1/many gallery, image failure, description missing, not found/error/retry, favorite on/off/fail |
| Download | 0/1/many variants, variant loading/empty/error, selection required, progress 0/50/100, unknown size/progress, cancel/fail/cancel fail/retry/success, rapid tap, no success before callback |
| Files | loading/empty/search no match/error, actual filename, open Minecraft success/fail, open folder fail, delete confirm/cancel/pending/success/fail, missing file; no new permission |
| Import | picker cancel, .mcpack/.mcaddon/.zip accepted per existing parser, unsupported, lost access, valid/invalid, progress, success/fail/retry, no duplicate operations |
| Favorites | loading/empty/content/error, remove last, failed toggle restored, item unavailable, detail/back preserves scroll |
| Settings | actual theme and sort choices, saving/failure restore, storage path/action, Discord open/fail, About actual version, exit confirmation active job/no active job |
| Debug | read loading/empty/error, live update while scrolled up/down, copy content, copy fail, clear confirm/cancel/success/fail, no disk/network added, theme transition |
| Donation | existing channel only, unavailable/error/open/copy, no amount/checkout/false donation success, no payment requirement |
| Dialog/Toast | back/outside cancel, pending locks, long content scrolling, high font scaling, focus returns, proper Thai message, system toast limits |
| Accessibility | targets measured, TalkBack labels, selected/disabled states, progress announcements, focus ring, keyboard navigation; no color-only statuses |
| Regression | compare package/launcher icon/minSdk/ABI/permissions/endpoints/Rust/proxy/integrity/storage path/protocol/signing before/after; identical functional behavior |

## 4. ข้อสรุปการส่งมอบ
สเปกพร้อมเป็น handoff สำหรับ UI implementation แต่ไม่ใช่การรับรองว่า APK ผ่าน acceptance แล้ว. ข้อที่ยังปิดไม่ได้โดยไม่มีซอร์ส/ทดสอบจริง ได้แก่ชื่อการเรียง 3 แบบ, mapping/ความสามารถจริง (รวมช่องทางบริจาค/Discord), การแสดงผล Android/OEM, contrast ขณะ ripple, และการวัด touch/fontScale. ไม่สร้างค่าขึ้นมาเพื่อทำให้ checklist ดูผ่าน. ก่อน merge ต้องปิดรายการค้างและเก็บ screenshot/test log ของ QA matrix.
