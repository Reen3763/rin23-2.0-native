# Rin23 — ข้อกำหนด UI/UX สำหรับ Android Views

ฉบับ 1.0 | 9 ธันวาคม 2569 | ขอบเขต: UI เท่านั้น | ภาษาไทย | 360–420 dp

**ข้อกำหนดคงเดิม:** ชื่อ Rin23, `com.rin23.app`, launcher icon เดิม, minSdk 29, arm64-v8a, ไม่มี permission/endpoint/library เพิ่ม, ไม่มีการแก้ Rust/proxy/integrity/protocol/signing หรือวิธีเขียน `Download/rin23` ไม่มีระบบชำระเงิน; บริจาคสมัครใจผ่านช่องทางเดิมเท่านั้น

เอกสารร่วม: `tokens.json` เป็นแหล่งค่าสีและขนาด, `components.md` เป็นสัญญา component, `asset-map.md` เป็น allowlist รูป, `strings_th.md` เป็นสัญญาข้อความ, `checklist.md` เป็นผลตรวจสเปกและแผนทดสอบจริง

## 1. หลักการและสัญญาร่วมทุกหน้า

### 1.1 โครงสร้างพื้นฐาน

```text
LinearLayout (vertical, match_parent × match_parent, bg)
├─ FrameLayout (system status bar inset; bg)
├─ LinearLayout (header, surface, height >=56)
├─ FrameLayout (content host, height=0, weight=1, bg)
│  └─ ListView หรือ ScrollView หรือ state layout (ตามหน้าจอ)
├─ LinearLayout (optional sticky action, surface, wrap_content)
├─ LinearLayout (optional BottomNav, surface, height>=64)
└─ FrameLayout (system navigation inset; surface)
```

- ทุกตัวเลขด้านมิติใช้ dp ยกเว้นขนาดตัวอักษรเป็น sp; `W` คือความกว้าง content area หลังหัก system insets ด้านซ้าย/ขวา; margin แนวนอน 16; gap 12; padding ข้อความ 12 หรือ 16 ตามที่ระบุ; ระยะหัวข้อ 16; ระยะ section 24. พื้นหลัง root `bg`, panel `surface`, neutral fill `surfaceAlt`, เส้นแบ่ง decorative `border` หนา 1. ไม่มี shadow/elevation ใหม่, ไม่มี gradient หลายสี (GradientDrawable ใช้ solid + radius/stroke เท่านั้น)
- พื้นที่กดทุกชนิด >=48×48; icon glyph 24 อยู่กลาง FrameLayout 48×48; ไอคอนประกอบที่ไม่กด 16/20/24 ตาม component; radius: card 16, button 16, chip 999, dialog 20, thumbnail 12. รูปใช้ ImageView CENTER_CROP + outline clip จาก GradientDrawable radius; ไม่สร้าง mask/Canvas/รูปใหม่
- Typography: Page title 24 bold, subpage title 22 bold, section 16 bold, card 16 semibold (ใช้ sans-serif-medium หากไม่มี weight 600 ใน font เดิม), body 14 normal, body emphasis 15 medium, caption 12 normal, badge 11 medium, button 14 medium, tab 11 medium, debug 12 monospace. ใช้ font ระบบที่รองรับไทย; `includeFontPadding=true`, ไม่บีบความสูงข้อความ; `minHeight` แทน fixed height สำหรับแถวข้อความ. ความสูงที่กำหนดเป็นขั้นต่ำที่ fontScale 1.0; กรณี fontScale สูงให้ wrap/เพิ่มความสูง ไม่ตัดวรรณยุกต์; card title จำกัด 2 บรรทัดที่ 1.0 เท่านั้น; TalkBack ใช้ชื่อเต็ม
- Header หน้า root: padding horizontal 16, title weight=1, icon actions 48 แต่ละปุ่ม; header หน้าย่อย: back 48, title weight=1, trailing action 48 ถ้ามี; ที่ 360 dp ให้ title wrap 2 บรรทัดเมื่อจำเป็น. Header ไม่เลื่อน. BottomNav ใช้ root tabs เท่านั้น. พื้นที่แถบล่างและ inset ไม่ซ้อนกัน; IME resize โดยใช้ behavior เดิม, hide BottomNav ขณะพิมพ์ Search ซึ่งเป็นหน้าย่อยอยู่แล้ว
- ใช้ Android Views ตามที่กำหนด: LinearLayout, FrameLayout, ListView, ScrollView, TextView, Button, ImageView, Switch; ช่องพิมพ์ใช้ **TextView ที่ editable ผ่าน setKeyListener(TextKeyListener)**, setSingleLine(true), inputType/IME_ACTION_SEARCH, focusable/touch/selection และ IME ตาม native; ไม่จำเป็นต้องเพิ่ม EditText ใน allowlist (หากโค้ดเดิมใช้ EditText อยู่ให้คงเดิมได้เฉพาะเมื่อทีมยืนยัน). Progress ใช้ FrameLayout + View ที่แทนด้วย FrameLayout; dialog ใช้ container ของ Dialog ระบบที่มีอยู่ + layout ตามข้อ 13. Toast ใช้ Toast มาตรฐานจากระบบเดิม; ไม่มี lib ใหม่
- หน้ารายการยาวใช้ ListView recycling; ห้ามวาง ListView ใน ScrollView; list selector/row click ปิดสำหรับ row container ที่มี child actions, child clickable/focusable แยก, list scroll แนวตั้ง. Header/footer เป็น `addHeaderView`/`addFooterView` ก่อน adapter; อัปเดต footer แทนสร้าง list ใหม่; row IDs จาก identity เดิม ไม่สร้าง backend ID. หน้าสั้นใช้ ScrollView(fillViewport=true) มี LinearLayout ลูกเพียงหนึ่งตัว. แถวกดใช้ TextView/LinearLayout clickable + RippleDrawable/state backgrounds, ไม่เพิ่ม custom View subclass
- กรณี layout สองคอลัมน์: `C = floor((W-32-12)/2)`; คอลัมน์ที่สองใช้เศษที่เหลือ. W=360 → 158+158; W=390 → 173+173; W=420 →188+188. Row LinearLayout horizontal, padding horizontal 16, gap 12, child width 0 weight 1 (หรือกำหนด C และ remainder); row margin bottom 12. รายการคี่ใช้ช่องว่างไม่ clickable กว้าง C. ที่ fontScale >=1.5 ให้ใช้การ์ดคอลัมน์เดียว W−32 เพื่อคงพื้นที่ข้อความและเป้าสัมผัส
- สำหรับ 5 หมวดให้ใช้ grid สองแถว (3+2) แทน HorizontalScrollView ซึ่งไม่อยู่ในรายการ Views; แถวแรก 3 ช่อง equal weight, แถวสอง 2 ช่อง equal weight, gap 8, margin 16, 48 minHeight; ป้ายหมวด wrap ได้. ผลลัพธ์ infinite scroll ยังคงแนวตั้ง
- รูปปก/แกลเลอรีใช้ข้อมูลรูปที่มีจริง; placeholder `surfaceAlt` กับ `ui_cube` หรือ `ui_file_search` ตาม asset map; ไม่ใช้รูปจากภายนอกเพิ่ม, ไม่ดึง URL ใหม่. ไม่มี shimmer หรือ animation พิเศษ
- สี: อ่าน semantic roles ใน tokens.json เท่านั้น. `primaryFill` = dark brandDeep / light brand, `primaryText` = dark onBrand / light bg (ค่าเดียวกัน). ข้อความทั่วไปบน bg/surface ใช้ text หรือ muted; บน surfaceAlt ใช้ text ทั้งสองธีม (dark muted ผ่านแต่เลือก text สม่ำเสมอ); red text/icon บน bg/surface ใช้ brand; ห้ามใช้ brand บน surfaceAlt; ป้าย success ใช้ text บน surface และคำกำกับ; ถ้าต้องการ accent สำเร็จแบบเติมสี ใช้ dark success เป็นข้อความบน surface หรือ light success เป็นพื้นพร้อม light text (4.70:1); เส้น border ใช้ตกแต่งเท่านั้น ห้ามเป็นตัวบอกสถานะ/ขอบ focus เพียงอย่างเดียว. ไม่มีข้อความบนภาพโดยตรง; วางในแถบ surface ทึบ. Disabled ใช้ text บน surfaceAlt + คำอธิบายและ enabled=false ไม่ลด alpha
- Ripple: neutral actions ใช้ RippleDrawable สี `surfaceAlt` กับ background surface/bg และ label/icon `text`; pressed/focused/selected neutral ใช้ solid surfaceAlt + text และ selected มีข้อความ/สถานะ accessibility; primary ใช้ StateListDrawable/foreground ตาม view API เดิม: normal primaryFill/primaryText, pressed surfaceAlt/text, focused primaryFill/primaryText กับ stroke primaryText 2 dp ด้านใน; RippleDrawable ของ primary ใช้สีเดียวกับพื้นของ state เพื่อไม่ทำให้ contrast ตก; disabled surfaceAlt/text. Focus neutral ใช้ stroke text 2 dp. ใช้ ripple bounded ตาม radius. Native Switch ใช้ tint thumb=text บน track surfaceAlt (ปิด), thumb=primaryText บน track primaryFill (เปิด), มีข้อความสถานะ เปิด/ปิด แยก; ห้ามใช้สีอย่างเดียว
- ธีม 3 ตัวเลือก: ตามระบบ / มืด / สว่าง. Resolve ตาม uiMode เมื่อเลือกตามระบบ; ผูกค่ากับ setting เดิม ไม่สร้าง storage backend; เมื่อเปลี่ยนธีม apply/rebind ทุก view รวม dialog, system bars (surface/status icons ตรงโหมด) และรูป glyph tint; เก็บ scroll, selection, query, active job และ nav stack ผ่าน state เดิม, ห้าม re-download/restart job. Toast/system picker ใช้หน้าตาระบบ OS ที่ควบคุมได้จำกัด
- Accessibility: contentDescription สำหรับ icon-only ทุกตัว (strings), decorative image `importantForAccessibility=no` หากชื่ออยู่ใน parent; card body และ bookmark เป็น focus แยก; selected/disabled ประกาศผ่าน View state และ label; อ่าน progress เมื่อเปลี่ยนช่วง 10% หรือจบ ไม่ประกาศทุก tick; heading accessibilityHeading=true เมื่อ API รองรับ (min 29 รองรับ); focus หลัง dialog กลับ trigger เดิม; TalkBack ลำดับบนลงล่าง ซ้ายไปขวา; ทุกการทำงานใช้ได้โดยไม่ต้องพึ่ง swipe

### 1.2 Navigation และสถานะร่วม

Root 3 tabs: หน้าหลัก / ดาวน์โหลด / ตั้งค่า. BottomNav min 64, horizontal 3 equal weight; แต่ละ item min 64 สูง, padding top/bottom 8, icon 24, gap 4, label 11, active label+icon brand บน surface, inactive muted บน surface; active มี underline 24×2 brand และ accessibility selected; ไม่ใช้แถบ surfaceAlt ใต้ icon แดง. กด tab เดิมกลับ root ของ tab และคง scroll ถ้าอยู่ root แล้ว; สลับ tab เก็บ scroll/filters; back จาก subpage กลับต้นทางพร้อม scroll; root back เปิดยืนยันปิดแอป. ไม่มี bottom nav บน subpage หรือ dialog.

```text
Home → Search → Detail → Variant dialog → Downloads (ผ่านปุ่มดูรายการ)
Home → Detail → Variant dialog
Home / Settings → Favorites → Detail
Downloads → Import / Minecraft / Delete / Folder
Settings → Debug terminal / Donation / About / Discord / Exit
```

State contract (ชื่อด้านล่างเป็น UI state ไม่ใช่ protocol): `initialLoading`, `content`, `empty`, `initialError`, `refreshing`, `appendLoading`, `appendError`, `endReached`. ใช้ข้อมูลสถานะจากแอปเดิม, ไม่เดาว่าไม่มีข้อมูลจาก error. initialLoading แสดงข้อความ 14 + 3 neutral placeholder rows min 80 (ไม่ clickable); empty/error ใช้ EmptyState/ErrorState; refreshing คงรายการและแสดงแถบ surface min 48 ด้านบน list header พร้อมข้อความ; appendLoading/appendError/endReached ใช้ footer min 56 padding 16; retry เฉพาะหน้าที่ล้มเหลว ไม่ล้างหน้าก่อนหน้า; ปิด append เมื่อ endReached; ผลเก่าที่มาช้าไม่แทนผลล่าสุดเมื่อเปลี่ยน query/filter. UI ต้องสะท้อนผลจริง ไม่แสดงสำเร็จก่อน callback เดิมยืนยัน. ถ้า callback ไม่ให้ progress/size ให้แสดงข้อความไม่ทราบ (ห้ามเดา)

---

## 2. Home — หน้าหลัก

```text
Header: Rin23 24 bold (weight 1) | Favorites 48
ListView
├─ HeaderGroup (vertical)
│  ├─ SearchAction (W−32 × 48 min, radius 16, margin 16, top 12)
│  ├─ ActionRow (margin 16, top 12, gap 8)
│  │  ├─ สุ่ม (weight 1, min48, ui_random 24)
│  │  └─ รีเฟรช (weight 1, min48, text only)
│  ├─ SectionHeader แนะนำ (top 24)
│  ├─ HeroCard (W−32, top 12)
│  ├─ SectionHeader หมวดหมู่ (top 24)
│  ├─ CategoryGrid (3+2, top 8)
│  └─ SectionHeader คอนเทนต์ | เรียง (top 24, bottom 12)
├─ ContentRow × N (2 ContentCard)
└─ Footer (padding 16)
BottomNav
```

SearchAction surfaceAlt, icon ui_search 24 + gap 8 + label 14 text, horizontal pad 12; tap opens Search. Hero เลือกจากรายการที่มีอยู่จริงโดยใช้รายการแนะนำเดิมหากมี; ถ้าไม่มี field แนะนำ ใช้รายการแรกของ feed ปัจจุบัน (UI presentation เท่านั้น ไม่อ้างว่าได้รับคัดเลือกจากเซิร์ฟเวอร์); เปลี่ยนหัวข้อเป็น `คอนเทนต์เด่น` ตาม string; ถ้าไม่มีรายการ ซ่อน hero และหัวข้อ. ไม่กรองทิ้งจาก feed เพื่อไม่เปลี่ยน pagination. CategoryGrid แอดออน / โลก / สกิน / เท็กซ์เจอร์ / ทั้งหมด; เริ่มจากค่าหมวดเดิมหรือทั้งหมดถ้าไม่เคยตั้ง; เปลี่ยนหมวดเรียก feed เดิมและ scroll กลับต้นส่วนรายการ. เรียงเปิด sort dialog ข้อ 13. Random ใช้ action สุ่มเดิม; pending disable เฉพาะปุ่ม; สำเร็จเปิด Detail, ไม่มีผลแสดงข้อความ, error แสดง retry. รีเฟรชใช้ action เดิม; pull-to-refresh ใช้ gesture handler เดิม หรือ OnTouchListener ที่ top ของ ListView ตรวจ down→up ระยะลง >=64 dp และ abs(dx)<abs(dy), ไม่ดึงระหว่าง scroll ปกติ, ไม่ consume tap; lock ระหว่าง refreshing. ปุ่มรีเฟรชเป็นทางเลือก accessibility เสมอ

States: initialLoading (คง header/search/category/nav, ซ่อน hero), empty (ซ่อน hero, EmptyState ตามหมวด, ปุ่มดูทั้งหมดเมื่อหมวดไม่ใช่ทั้งหมด/รีเฟรชเมื่อทั้งหมด), initialError (ErrorState ลองใหม่), refreshing (คง feed), appendLoading/error/end ตาม 1.2. Favorite toggle บน card ใช้ state เดิม, ถ้าล้มเหลวคืนสถานะก่อนหน้าและ toast. ภาพโหลด/ผิดพลาดใช้ placeholder. ป้ายรอคีย์ไม่ปิด card; detail ยังเปิดได้

## 3. Search — ค้นหา

```text
Header: Back48 | ค้นหา22 | (no trailing)
LinearLayout fixed controls (surface, padding horizontal16, bottom12)
├─ SearchField (height>=48, radius16, horizontal pad4)
│  ├─ SearchAction48 (ui_search24) | editable TextView 14 weight1 | Clear48
├─ CategoryGrid (top8)
└─ LinearLayout (top8, minHeight48)
   ├─ Section label14 weight1 | SortAction (min48, ui_sort24, label14)
ListView (weight1)
├─ Result header (margin16, minHeight48, label16)
├─ ContentRow × N
└─ Footer
```

ส่งคำค้นเมื่อ IME search หรือปุ่มค้นหาขนาด 48 (icon ซ้าย 48, field กลาง weight1, clear ขวา 48; field padding horizontal4). `clear` visible เมื่อมี query, invisible คงตำแหน่งเมื่อว่าง; tap ล้างและ focus field; back ครั้งแรกให้ IME ปิดตามระบบ, ครั้งถัดไปกลับต้นทาง. ใช้ query/filter/sort pipeline เดิม; ไม่ invent debounce backend; submit ข้อความเดิมตามกติกาเดิม; category/sort เปลี่ยนใช้คำค้นที่ submit ล่าสุด; sort dialog 3 ตัวเลือกจริง. ไม่แสดงจำนวนผลทั้งหมดถ้าไม่มี total; ใช้หัวข้อ `ผลการค้นหา` คงที่. เมื่อ query ว่างและยังไม่ส่ง แสดง EmptyState ชวนค้นหา; หากเลือกหมวดหรือ submit query ว่างและระบบเดิมรองรับ ให้แสดงรายการเดิมตามหมวด; ไม่บังคับเรียก query ว่างใหม่ถ้าไม่รองรับ. States: initialLoading, content, empty (ไม่พบ + ล้างคำค้น/ดูทั้งหมด), initialError (retry คง filter), refreshing หากระบบเดิมรองรับ, appendLoading/error/end. ที่ fontScale>=1.5 ให้ย้าย category/sort controls เข้า ListView header เพื่อไม่กินพื้นที่ผลลัพธ์; search field ยัง fixed

## 4. Detail — รายละเอียด

```text
Header: Back48 | รายละเอียด22 | Bookmark48
ScrollView (fillViewport)
└─ LinearLayout (pad16, vertical)
   ├─ Cover (W−32 × round((W−32)*9/16), radius12)
   ├─ Title (22 bold, top16, wrap)
   ├─ Creator (14, top4)
   ├─ MetaRow (top8, minHeight24, wrap rows if needed): type / new / rating / readiness
   ├─ Primary download block (top12, minHeight56)
   ├─ SectionHeader ข้อมูล (top24)
   ├─ KeyValue rows version / published / updated (each min48)
   ├─ SectionHeader คำอธิบาย (top24)
   ├─ Description (14, top8, wrap)
   ├─ SectionHeader แกลเลอรี (top24)
   ├─ Image preview (W−32 × round((W−32)*9/16), top8, radius12)
   ├─ GalleryControls (min48, top8, Prev/indicator/Next)
   └─ Bottom gap24
```

Primary download อยู่ใต้ชื่อ/สถานะตาม brief ไม่แยกปุ่มซ้ำล่างหน้าจอ; ขณะเลื่อนผ่านปุ่มสามารถกลับด้านบนด้วย scroll ตามปกติ (ไม่มี sticky ซ้ำ). ชื่อ/ผู้สร้างใช้ข้อมูลเดิม; rating แสดงค่าที่มีจริง ไม่เติม `/5` หรือดาวเต็มถ้า scale ไม่ทราบ; วันที่ใช้ค่าที่ parser เดิมรองรับ ถ้าไม่มีให้แสดงไม่ระบุ; version คงรูปแบบต้นทาง. ข้อมูล metadata วาง key 12 muted บน surface/bg, value 14 text; key width 104, value weight1; ที่ fontScale>=1.5 stack label/value. สถานะป้าย `พร้อมใช้`/`รอคีย์` แยกจากความผิดพลาด. `รอคีย์`: ปุ่ม disabled label `รอคีย์`, helper 13 `คอนเทนต์นี้ยังไม่พร้อมดาวน์โหลด` ไม่เพิ่ม endpoint ตรวจคีย์. พร้อมใช้: ปุ่ม `ดาวน์โหลด`; กดแล้วใช้ variant selector (ข้อ 13) เมื่อมีหลายตัว; ถ้ามีหนึ่งตัวใช้ flow เดิม (ไม่บังคับ dialog); ถ้าโหลด variant pending แสดง loading ใน action block; ไม่มี variant หรือ error แสดง retry ตามผลจริง. Running: ProgressBar + ยกเลิก48 (เมื่อ action เดิมรองรับ), secondary ดูรายการดาวน์โหลด48; Success: primary `เปิดด้วย Minecraft` ตามประเภท/วิธีเปิดเดิม + ดูรายการดาวน์โหลด; หากเปิดไม่ได้แจ้ง error ไม่ลบไฟล์; Fail: ErrorState compact + ลองใหม่ (คง variant เดิม). Canceled: แสดง `ยกเลิกแล้ว` + ดาวน์โหลดใหม่ตาม flow เดิม. ห้ามสมมติว่า download เสร็จเท่ากับ import สำเร็จ

Gallery: ภาพหนึ่งครั้ง ใช้ปุ่ม `ก่อนหน้า`/`ถัดไป` ขนาด min48, text14, indicator `n / total` 12 จากจำนวนจริง, 1 ภาพซ่อน controls, ไม่มีภาพซ่อน section, image error placeholder พร้อมปุ่มลองใหม่ถ้ามี handler เดิม; ไม่ต้องสร้าง icon ลูกศรใหม่. แตะภาพเปิด Dialog preview radius20, max width W−32, ImageView FIT_CENTER, ปุ่มปิด48, ไม่ต้องเพิ่ม zoom. Description ว่าง `ไม่มีคำอธิบาย`; initialLoading แสดง state page, initialError retry, item not found แสดง ErrorState + กลับ, ไม่แสดงข้อมูลคอนเทนต์อื่นทับ. Bookmark enabled เมื่อมีรายการจริง

## 5. Downloads — ดาวน์โหลด

```text
Header: ดาวน์โหลด24 | Folder48 | Import48
LinearLayout fixed (surface, margin horizontal16, bottom12)
├─ SearchField (>=48, ui_file_search 48, editable TextView, Clear48)
└─ Segmented row (top8, min48, gap8)
   ├─ กำลังดาวน์โหลด (weight1) | ไฟล์ที่ดาวน์โหลด (weight1)
ListView (weight1)
├─ SectionHeader/summary (min48, margin16)
├─ DownloadJobRow OR FileRow × N (margin16, bottom12)
└─ Footer state (if applicable)
BottomNav
```

default เปิด `กำลังดาวน์โหลด` ถ้ามี active job มิฉะนั้น `ไฟล์ที่ดาวน์โหลด`; เมื่อผู้ใช้เลือกแท็บแล้วคงค่าขณะอยู่ root. Search ค้นชื่อไฟล์ในแท็บไฟล์เท่านั้น; ในแท็บงานซ่อน SearchField (ไม่สร้างระบบค้น job); query ใช้รายการเดิม local/handler เดิม ไม่ network ใหม่. Folder button เรียกเปิด `Download/rin23` ด้วยกลไกเดิม; ถ้าระบบเปิดไม่ได้แจ้ง error และแสดง path (ไม่ขอ permission); Import เปิดหน้า 6

DownloadJobRow: surface radius16 padding12, title 16 wrap, variant 12 top4 ถ้ามี, status 14 top8, ProgressBar top8, percent/size line 12 top4, ActionRow top12 gap8. Queued/loading (ข้อความ `กำลังเตรียมดาวน์โหลด`, ไม่มีเปอร์เซ็นต์ปลอม), active (percent 0–100 จริง + size ที่รู้, ยกเลิก48), success (เปิดด้วย Minecraft48 / ดูไฟล์48), failed (ข้อความ error แบบไม่เปิดเผยข้อมูลภายใน + ลองใหม่48), canceled (ดาวน์โหลดใหม่48 ถ้าข้อมูลเดิมรองรับ; มิฉะนั้นกลับ Detail); retry คง variant เดิม, ไม่มีงานซ้ำจาก double tap. จำนวนงานใช้ข้อมูลจริงเท่านั้น; ไม่สร้าง progress จากเวลา. ถ้า size มีเพียง total ให้แสดง total; ถ้ามี downloaded และ total ให้แสดงคู่; ไม่รู้แสดง `ไม่ทราบขนาด`.

FileRow: surface radius16 padding12, line 1 ImageView ui_folder 24 decorative + name16 weight1 wrap + delete48 (ui_trash); line 2 size/extension 12 top4 จากข้อมูลเดิม; line 3 primary open Minecraft min48 top12; file pending operation ปิด action ที่ชนกัน; delete confirm ก่อนลบ; success ลบ row หลังผลจริง; failure คง row + toast/error; file missing แสดง error แล้วรีเฟรชรายการเดิม. ไม่แสดง metadata ที่ไม่มี. Empty ทั้งงานและไฟล์ใช้ข้อความคนละชุด; empty search ใช้ล้างคำค้น; initialLoading/error ทั้งสองแท็บใช้ state contract; list refresh จาก action/ผลเดิม, ไม่มี pagination ใหม่ถ้า local list ทั้งหมดโหลดครั้งเดียว. เมื่อเปิด Minecraft ไม่ถือว่านำเข้าเสร็จจนระบบเดิมรายงานได้

## 6. Import — นำเข้าไฟล์

```text
Header: Back48 | นำเข้าไฟล์22
ScrollView → LinearLayout pad16
├─ Surface card radius16 pad16
│  ├─ ui_import 48 decorative center
│  ├─ Title16 center top12
│  ├─ Body14 center top8 (รองรับ .mcpack/.mcaddon/.zip)
│  └─ Primary เลือกไฟล์ min48 top16
├─ Selected file card radius16 pad12 top16 (เมื่อเลือก)
│  ├─ filename16 | size12 top4 (ถ้ามี)
│  ├─ status14 top8
│  ├─ ProgressBar top8 (เมื่อระบบรายงาน)
│  └─ ActionRow top12 (นำเข้า / เลือกไฟล์ใหม่ / ยกเลิก ตาม state)
└─ Helper13 top16
```

ใช้ system picker/URI handling เดิม; ไม่เพิ่ม permission/เปลี่ยน MIME contract หรือ extraction. Idle (ไม่มีไฟล์), picking (เปิด picker เดิม ปิดปุ่มซ้ำ), picker canceled กลับ state ก่อนหน้าไม่แจ้ง error, selected (แสดงชื่อ/ขนาดจริง; นำเข้า min48 ถ้า flow เดิมแยกการยืนยัน; ถ้า auto-import เดิมให้เริ่มโดยตรง), validating/importing (ข้อความ + progress จริงถ้ามี; ยกเลิกเฉพาะถ้ามี callback), success (ข้อความ + เปิดด้วย Minecraft/ดูไฟล์ ถ้ามี output ที่เปิดได้), failure (ErrorState retry ถ้ายังใช้ URI ได้, เลือกไฟล์ใหม่), unsupported (แจ้งประเภทไม่รองรับ), missing URI/access (เลือกใหม่), no picker (ErrorState). ห้ามแสดง path/สิทธิ์ที่ไม่ได้รับ. ไม่สัญญาว่า ZIP ทุกไฟล์รองรับ; ใช้ validation เดิม

## 7. Favorites — รายการโปรด

```text
Header: Back48 | รายการโปรด22
ListView
├─ SectionHeader รายการที่บันทึก (min48, margin16)
├─ ContentRow × N (2 columns)
└─ Footer
```

ใช้ data รายการโปรดเดิม; ไม่มี sync/account ใหม่. กด card เปิด Detail; bookmark saved กดนำออกทันทีตาม toggle เดิม (ไม่ใช่ลบไฟล์); failure คืน state เดิม. ถ้านำรายการสุดท้ายออกแสดง EmptyState ปุ่ม `ไปหน้าหลัก`; กลับหน้าเดิมเมื่อ back. Loading/empty/error/content; pagination/append states เฉพาะเมื่อระบบเดิมมี; item รอคีย์ยังบันทึกได้ถ้าระบบเดิมอนุญาต; หากรายการไม่พบเปิด ErrorState ใน Detail. ภาพผิดพลาด placeholder

## 8. Settings — ตั้งค่า

```text
Header: ตั้งค่า24
ScrollView → LinearLayout (pad horizontal16, top16, bottom24)
├─ SectionHeader การแสดงผล
├─ Surface group radius16 (top8)
│  ├─ SettingRow ธีม (ui_display, subtitle=current theme)
│  └─ SettingRow การเรียง (ui_sort, subtitle=current sort)
├─ SectionHeader คอนเทนต์และไฟล์ (top24)
├─ Surface group radius16 (top8)
│  ├─ SettingRow ที่เก็บไฟล์ (ui_folder, Download/rin23)
│  └─ SettingRow รายการโปรด (ui_bookmark)
├─ SectionHeader ชุมชนและการสนับสนุน (top24)
├─ Surface group radius16 (top8)
│  ├─ SettingRow Discord (ui_community + ui_external)
│  └─ SettingRow สนับสนุนผู้พัฒนา (ui_heart)
├─ SectionHeader เครื่องมือวิเคราะห์ (top24)
├─ SettingRow ดีบักเทอร์มินัล (ui_info, radius16)
├─ SectionHeader แอป (top24)
├─ Surface group radius16 (top8)
│  ├─ SettingRow เกี่ยวกับ Rin23 (ui_info)
│  └─ SettingRow ปิดแอป (ui_power)
└─ App version (12 muted on bg, center, top16, actual installed version)
BottomNav
```

กลุ่มแบ่งแถวด้วย decorative border 1, inset 12. Theme row เปิด dialog 3 choices (ui_display / ui_moon / ui_sun), current selected; commit ผ่าน setting เดิม, เปลี่ยนทันทีหลังบันทึกสำเร็จ. Sort row เปิด dialog 3 choices เดิม. Storage row เปิด dialog แสดง path และปุ่มเปิดโฟลเดอร์ หากเดิมมีตัวเลือกที่เก็บให้แสดงเฉพาะรายการจริงและผูก action เดิม ไม่สร้าง destination ใหม่/เปลี่ยนข้อกำหนด Download/rin23. Discord ใช้ URL/action เดิม, ไม่มี URL ใน brief; unavailable → error, ไม่เดาลิงก์. Donation หน้า 10; About หน้า 11; Exit dialog ข้อ 13. Loading setting (แถว placeholder, actions ที่ไม่ขึ้นกับข้อมูลยังเปิดได้), content, load failure (แสดง ErrorState inline + retry; ไม่เดาค่าปัจจุบัน), saving (disable row เฉพาะที่กำลังบันทึก), success (อัปเดต subtitle), failure (คืนค่าเดิม + error); ปิดแอปเมื่อ active job ให้แจ้งผลตามพฤติกรรมเดิมโดยไม่สัญญาว่างานจะดำเนินต่อ

## 9. Debug terminal — ดีบักเทอร์มินัล

```text
Header: Back48 | ดีบักเทอร์มินัล22
LinearLayout (pad16, weight1)
├─ Helper13 (surface/bg, wrap)
├─ LogPanel FrameLayout (weight1, top12, surfaceAlt, radius16, padding12)
│  └─ ScrollView → selectable TextView (monospace 12, text, wrap lines)
└─ ActionRow (top12, gap8, min48)
   ├─ คัดลอก (weight1, min48)
   └─ ล้าง Log (weight1, min48, ui_trash24)
```

LogPanel scroll only; แสดง log raw จากแหล่งเดิม รวมรหัสเทคนิค DB_CONNECT ฯลฯ เฉพาะเมื่อมีจริง ไม่แก้เนื้อหา log/ไม่สร้าง log ตัวอย่างเป็นข้อมูลจริง. รักษาตำแหน่งผู้ใช้; autoscroll เมื่อก่อนอัปเดตอยู่ท้ายรายการ (ภายใน 24 dp) เท่านั้น. คัดลอกข้อความ snapshot ที่แสดงทั้งหมดผ่าน clipboard เดิม ไม่เขียนไฟล์/ส่งออก/ส่ง network; แจ้ง `คัดลอก Log แล้ว` เมื่อสำเร็จ; ล้างเปิด dialog และอัปเดตหลัง callback เดิม. States: loading `กำลังโหลด Log`, empty `ยังไม่มี Log` + disable copy/clear, content, read failure retry, copy failure, clearing pending disable clear, clear success empty, clear failure คง log. หาก log ยาวใช้ buffer/window เดิม ไม่เพิ่ม retention/engine policy. helper เตือนตรวจข้อมูลก่อนแชร์. Theme เปลี่ยนคง log scroll และ selection เท่าที่ view state รองรับ

## 10. Donation — สนับสนุนผู้พัฒนา

```text
Header: Back48 | สนับสนุนผู้พัฒนา22
ScrollView → LinearLayout pad16
├─ Surface card radius16 pad16
│  ├─ rin_icon ImageView 64×64 FIT_CENTER (decorative)
│  ├─ Title16 center top12
│  ├─ Body14 top8 (ฟรี / บริจาคสมัครใจ)
│  └─ Existing donation action(s) min48 top16, gap12
└─ Helper13 top16
```

แสดงเฉพาะช่องทางบริจาคจริงที่ flow เดิมมี (ข้อความ/QR/ลิงก์จากระบบเดิมเท่านั้น; QR ถ้ามีจริงจัด ImageView FIT_CENTER กว้าง min(W−64,240) สูงเท่ากว้าง ไม่สร้าง QR ใหม่); ไม่มีราคา preset, checkout, payment SDK, บังคับบริจาค หรือ permission ใหม่. Action label `เปิดช่องทางบริจาค` หรือ `คัดลอกข้อมูล` เฉพาะเมื่อ capability เดิมมีจริง. States: loading (ถ้าข้อมูลเดิม asynchronous), available, unavailable/empty (ข้อความ + กลับ), error (ลองใหม่เมื่อ handler เดิมมี), launching/copy pending disable action, external open/copy success (ไม่แสดงว่าบริจาคสำเร็จ), failure (error). ห้ามบันทึกยอดหรือสถานะบริจาคที่ไม่ได้รับจากระบบเดิม

## 11. About — เกี่ยวกับ Rin23

Header back48 + title22; ScrollView pad16; surface card radius16 pad16 มี rin_icon 64 center, `Rin23` 24 bold center top12, version14 top4 จากแอปจริง, description14 top16, package12 top8 `com.rin23.app` (คงเดิม), storage12 top8 `Download/rin23`, ช่องเครดิต/ลิงก์เฉพาะเดิมถ้ามี min48 top12. ถ้า version ไม่มีให้แสดง `ไม่ระบุ`; external error ใช้ error dialog; ไม่เดาชื่อผู้สร้าง/เลข version/ลิงก์. ไม่มี network requirement ใหม่

## 12. พฤติกรรม progress และโหลด

ใช้ ProgressBar component (FrameLayout track + fill) จาก components.md; `progress` มาจาก callback เดิม; clamp เฉพาะการวาด [0,100] และไม่แปลง 100 เป็น success จนมีผลยืนยัน; unknown ใช้ข้อความเท่านั้น ไม่มี % หรือ animation ปลอม. Retry/cancel/import/open/delete/clear/save pending state ล็อกเฉพาะ action ที่เกี่ยวข้อง; การกดซ้ำไม่เริ่ม action ใหม่. ถ้า callback cancellation ไม่รองรับ อย่าแสดงปุ่มยกเลิกที่กดไม่ได้ (ยกเว้นคำอธิบายจริง); ระบบดาวน์โหลดตาม brief รองรับยกเลิกจึงต้องผูก handler เดิมให้ครบ. ไม่มีการคิด retry policy/timeout ใหม่

## 13. Dialog และ Toast

Dialog shell: Dialog เดิม, width W−32 (max 388 ในช่วงเป้าหมาย), height wrap (max available screen height−32 หลัง inset/IME), surface radius20, padding20, title 20 bold, body14 top12, actions top20 gap8, minHeight48, horizontal equal weights เมื่อ fit, stack แนวตั้งเมื่อ fontScale>=1.5 หรือข้อความไม่พอ, primary อยู่ขวา/ล่าง. ScrollView เฉพาะ body ที่ยาว, header/actions คงอยู่; ขนาดข้อความไม่ต่ำกว่า 11; backdrop เป็น system dim เดิม (ไม่กำหนดสีใหม่); outside/back dismiss เท่ากับยกเลิกหากไม่ pending. ห้าม auto-confirm; focus กลับ trigger. ใช้คำตาม strings_th.md

| Dialog | เนื้อหา / การกระทำ | สถานะ/ผล |
|---|---|---|
| ยืนยันลบ | ชื่อไฟล์จริง + ข้อความลบไฟล์; ยกเลิก / ลบไฟล์ | pending disable ทั้งสอง; success ปิดและ refresh; fail คงไฟล์และแจ้ง error |
| ปิดแอป | ยืนยันปิด; active job แสดงคำเตือนกลางตาม string; ยกเลิก / ปิดแอป | invoke exit เดิมเท่านั้น; ไม่สั่ง cancel job เอง |
| ล้าง Log | ข้อความยืนยัน; ยกเลิก / ล้าง Log | pending; success empty; fail คง log |
| เลือกไฟล์ดาวน์โหลด (variant) | รายการ variant จริง min64/row padding12; ชื่อ14, ขนาด12 ถ้ามี, selected label12; ยกเลิก / ดาวน์โหลด | loading, empty, error+retry, selected/unselected; confirm disabled จนเลือก; callback เริ่มจริงแล้วปิด |
| เลือกธีม | 3 rows min56: ตามระบบ / มืด / สว่าง พร้อม icon เดิม + selected text | กด row เลือก; ยกเลิก / ใช้การตั้งค่า; saving / fail คืนค่า |
| เลือกการเรียง | 3 rows min56 จากชื่อและ enum เดิม + selected text | ยกเลิก / ใช้การตั้งค่า; saving / fail คืนค่า |
| ที่เก็บไฟล์ | path `Download/rin23`, ข้อมูล/ตัวเลือกเดิมถ้ามี | ปิด / เปิดโฟลเดอร์; fail error |
| เกิดข้อผิดพลาด | ข้อความไทย + รหัสเดิมถ้ามีและปลอดภัย (ไม่โชว์ token/URL ลับ); ปิด / ลองใหม่ถ้ามี | retry action เดิม; ไม่สร้าง error code |
| ดูภาพ | ImageView FIT_CENTER; ปิด48 | loading placeholder/error placeholder, image จริงเท่านั้น |

Toast: ใช้ระบบเดิม LENGTH_SHORT สำหรับบันทึก/นำออกโปรด, คัดลอก, ลบ, ล้าง Log, ยกเลิก; LENGTH_LONG สำหรับ error ที่ไม่ต้องให้กดแก้ (error ที่ต้อง retry ใช้ inline/dialog). ข้อความไม่เกิน 2 บรรทัดถ้าเป็นไปได้; ไม่ใช้ toast เป็นแหล่งข้อมูลเดียวสำหรับ failure ที่ต้องดำเนินการต่อ; Toast ของระบบถูก OS ควบคุม จึงไม่รับประกัน radius/สี/sp แบบ custom. ห้าม Toast ทุก progress tick; 1 ต่อเหตุการณ์ที่ผู้ใช้สั่ง; ไม่เพิ่มการแจ้งเตือนเบื้องหลัง

## 14. จุดเชื่อมต่อที่ต้องยืนยันกับซอร์สก่อนลงโค้ด

สเปกนี้ไม่มีซอร์สจริงให้ตรวจ จึงระบุ mapping แบบ semantic (ไม่ใช่ endpoint/API ใหม่): (1) label/enum การเรียงจริง 3 แบบ (2) variant metadata, rating scale, date parser, item ID/flag ready/new (3) callback ของ refresh/random/download/cancel/retry/open/import/delete (4) theme preference และ storage options เดิม (5) Discord/บริจาค/เกี่ยวกับ ช่องทางจริง (6) log read/copy/clear และ buffer เดิม (7) drawable existence/geometry จริง รวม launcher icon. อย่าเติมค่าที่ไม่รู้; ใช้ข้อความ fallback ใน strings. หาก capability ที่ brief ระบุไม่มีในซอร์ส ให้แจ้งทีม ไม่เพิ่ม backend เพื่อให้ UI ดูครบ

ข้อเสนอไม่บังคับ: ไม่มี drawable ใหม่ในขอบเขตนี้; หากทีมภายหลังอนุญาต HorizontalScrollView อาจเปลี่ยน CategoryGrid เป็นแถวเลื่อนแนวนอนได้ แต่สเปกฉบับนี้ใช้ Views allowlist เท่านั้น
