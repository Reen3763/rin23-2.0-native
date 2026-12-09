# Rin23 2.0.2 — รุ่นเผยแพร่

อัปเกรดจาก Rin23 2.0.1 (versionCode 24) ได้โดยตรง — แพ็กเกจ `com.rin23.app` เดิม คีย์เซ็นเดิม

## สิ่งที่ได้เพิ่มจาก 2.0.1
- เอนจิน Rustcoin 1.3.0 (librinengine.so, API 29, 16 KiB alignment)
- Engine compatibility fix: จัดการ CR/LF ข้าม chunk, ล้างสถานะ prompt ตอนรีสตาร์ท, รายงาน stage/exception ตอนล้มเหลว
- Database diagnostics: รหัสขั้น DB_DIRECTORY / DB_CONNECT / DB_HTTP_<status> / DB_READ / DB_DECODE / DB_VALIDATE / DB_WRITE
- ดีบักเทอร์มินัล: ตั้งค่า > เครื่องมือวิเคราะห์ — อ่านอย่างเดียว, 300 รายการ, **คัดลอก / ล้าง เท่านั้น**
  (ไม่มีบันทึกเป็นไฟล์, บันทึกเฉพาะรอบที่เปิดแอป, ไม่แสดงข้อมูลลับ)
- แก้ DB_VALIDATE ที่ทำให้เปิดแอปไม่ได้: ยอมรับแถวคีย์ซ้ำที่ขัดกันแบบมีขอบเขต (MAX_CONFLICTS=1024)
- แก้ดีบักเทอร์มินัลเปิดไม่ได้: เพิ่ม `<activity .DebugActivity>` ใน AndroidManifest (เดิมไม่มี)

## คงไว้จาก 2.0.1
- UI refresh step 1: แท็บรายการโปรด, ทางลัดในหน้าตั้งค่า, โหมดธีม 3 แบบ (ตามระบบ/มืด/สว่าง)

## ข้อกำหนด
- Android 10 ขึ้นไป (minSdk 29), arm64-v8a เท่านั้น
- versionName 2.0.2 / versionCode 26 — อัปเดตทับ 2.0.1 (24) และ 2.0.3 (25) ได้โดยไม่ต้องถอน
