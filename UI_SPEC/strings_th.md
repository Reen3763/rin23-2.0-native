# Rin23 — สัญญาข้อความภาษาไทย

คีย์ด้านซ้ายเป็นชื่อ resource ที่เสนอสำหรับ `res/values/strings.xml` ไม่ใช่ protocol/API; ให้ reuse resource เดิมที่ความหมายตรงกัน. ข้อความ `%1$s`, `%2$s`, `%1$d` มาจากข้อมูลจริงเท่านั้น; escape XML ตาม Android; ถ้าค่าขาดใช้ fallback ไม่แสดง `null`, `NaN` หรือ placeholder ดิบ. ชื่อคอนเทนต์/ผู้สร้าง/คำอธิบาย/variant/log/Discord/ชื่อไฟล์/เวอร์ชัน/รหัสเทคนิคเป็นข้อมูลต้นทาง จึงคงข้อความเดิม; ไม่แปลข้อมูลเองหรือเรียกบริการแปลใหม่. ป้าย UI ที่ทีมควบคุมเป็นภาษาไทยทั้งหมด ยกเว้นชื่อแอปและศัพท์เทคนิค.

## ทั่วไป / นำทาง
| Resource | ข้อความ |
|---|---|
| app_name | Rin23 |
| nav_home | หน้าหลัก |
| nav_downloads | ดาวน์โหลด |
| nav_settings | ตั้งค่า |
| action_back | กลับ |
| action_close | ปิด |
| action_cancel | ยกเลิก |
| action_retry | ลองใหม่ |
| action_refresh | รีเฟรช |
| action_random | สุ่ม |
| action_apply | ใช้การตั้งค่า |
| action_open | เปิด |
| action_go_home | ไปหน้าหลัก |
| action_view_all | ดูทั้งหมด |
| action_view_detail | ดูรายละเอียด |
| action_clear_search | ล้างคำค้น |
| action_select_file | เลือกไฟล์ |
| action_select_again | เลือกไฟล์ใหม่ |
| action_previous | ก่อนหน้า |
| action_next | ถัดไป |
| action_copy | คัดลอก |
| action_copy_info | คัดลอกข้อมูล |
| action_open_external | เปิดลิงก์ภายนอก |
| selected | เลือกอยู่ |
| selection_a11y | %1$s, เลือกอยู่ |
| state_on | เปิด |
| state_off | ปิด |
| state_loading | กำลังโหลด… |
| state_refreshing | กำลังรีเฟรช… |
| state_append_loading | กำลังโหลดเพิ่มเติม… |
| state_append_error | โหลดเพิ่มเติมไม่สำเร็จ |
| state_refresh_error | รีเฟรชไม่สำเร็จ |
| state_end | แสดงครบแล้ว |
| state_empty | ยังไม่มีข้อมูล |
| state_error | เกิดข้อผิดพลาด |
| state_load_failed | โหลดข้อมูลไม่สำเร็จ |
| state_operation_failed | ดำเนินการไม่สำเร็จ |
| state_working | กำลังดำเนินการ… |
| state_saving | กำลังบันทึก… |
| state_save_failed | บันทึกการตั้งค่าไม่สำเร็จ |
| state_saved | บันทึกการตั้งค่าแล้ว |
| state_canceled | ยกเลิกแล้ว |
| state_not_specified | ไม่ระบุ |
| state_image_unavailable | ไม่สามารถแสดงภาพได้ |
| state_external_failed | ไม่สามารถเปิดลิงก์ได้ |
| error_code | รหัสข้อผิดพลาด: %1$s |
| error_retry_helper | กรุณาลองใหม่อีกครั้ง |
| error_no_retry | ไม่สามารถดำเนินการได้ในขณะนี้ |
| action_unavailable | ไม่สามารถใช้ได้ในขณะนี้ |

## Home / Search / รายการคอนเทนต์
| Resource | ข้อความ |
|---|---|
| home_featured | แนะนำ |
| home_featured_fallback | คอนเทนต์เด่น |
| home_categories | หมวดหมู่ |
| home_content | คอนเทนต์ |
| category_addon | แอดออน |
| category_world | โลก |
| category_skin | สกิน |
| category_texture | เท็กซ์เจอร์ |
| category_all | ทั้งหมด |
| search_title | ค้นหา |
| search_hint | ค้นหาคอนเทนต์ |
| search_submit | ค้นหา |
| search_results | ผลการค้นหา |
| search_initial_title | ค้นหาคอนเทนต์ที่คุณสนใจ |
| search_initial_body | พิมพ์ชื่อคอนเทนต์หรือเลือกหมวดหมู่ |
| search_empty_title | ไม่พบคอนเทนต์ |
| search_empty_body | ลองเปลี่ยนคำค้นหรือหมวดหมู่ |
| feed_empty_title | ยังไม่มีคอนเทนต์ |
| feed_empty_body | ลองเลือกหมวดหมู่อื่นหรือรีเฟรช |
| feed_load_failed | โหลดคอนเทนต์ไม่สำเร็จ |
| random_loading | กำลังสุ่ม… |
| random_empty | ไม่พบคอนเทนต์สำหรับสุ่ม |
| random_failed | สุ่มคอนเทนต์ไม่สำเร็จ |
| sort_action | เรียง |
| sort_title | เลือกการเรียง |
| sort_current | การเรียง: %1$s |
| badge_new | ใหม่ |
| badge_ready | พร้อมใช้ |
| badge_wait_key | รอคีย์ |
| creator_missing | ไม่ระบุผู้สร้าง |
| creator_format | ผู้สร้าง: %1$s |
| type_format | ประเภท: %1$s |
| rating_format | คะแนน: %1$s |
| favorite_add | เพิ่มในรายการโปรด |
| favorite_remove | นำออกจากรายการโปรด |
| favorite_added | เพิ่มในรายการโปรดแล้ว |
| favorite_removed | นำออกจากรายการโปรดแล้ว |
| favorite_failed | บันทึกรายการโปรดไม่สำเร็จ |

**การเรียง 3 แบบ:** คีย์ `sort_option_1`, `sort_option_2`, `sort_option_3` เป็นช่อง mapping กับ enum/ข้อความจริงในซอร์สเดิมตามลำดับเดิม (ไม่ใช่ label ให้แสดง); ต้องตรวจ label ไทยทั้งสามก่อน build. ไม่สมมติว่าเป็นล่าสุด/ยอดนิยม/ชื่อ เพราะ brief ไม่ให้ชื่อหรือ semantics. หาก source มี label อังกฤษ ให้ทีมแปลตามความหมายจริงก่อนส่ง QA. ห้ามแสดงคำว่า sort_option_1 หรือชื่อ placeholder ต่อผู้ใช้; ถ้าค่าโหลดไม่ได้แสดง state_load_failed.

## Detail / variant / download
| Resource | ข้อความ |
|---|---|
| detail_title | รายละเอียด |
| detail_info | ข้อมูล |
| detail_description | คำอธิบาย |
| detail_description_empty | ไม่มีคำอธิบาย |
| detail_gallery | แกลเลอรี |
| detail_gallery_index | %1$d / %2$d |
| detail_gallery_preview | ดูภาพ |
| detail_cover_a11y | ภาพปกของ %1$s |
| detail_gallery_a11y | ภาพที่ %1$d จาก %2$d |
| detail_version | เวอร์ชัน |
| detail_published | วันที่เผยแพร่ |
| detail_updated | วันที่อัปเดต |
| detail_not_found | ไม่พบคอนเทนต์นี้ |
| detail_load_failed | โหลดรายละเอียดไม่สำเร็จ |
| wait_key_helper | คอนเทนต์นี้ยังไม่พร้อมดาวน์โหลด |
| download_action | ดาวน์โหลด |
| download_retry | ลองใหม่ |
| download_again | ดาวน์โหลดใหม่ |
| download_cancel | ยกเลิกการดาวน์โหลด |
| download_view_jobs | ดูรายการดาวน์โหลด |
| download_view_files | ดูไฟล์ |
| download_open_minecraft | เปิดด้วย Minecraft |
| download_preparing | กำลังเตรียมดาวน์โหลด… |
| download_running | กำลังดาวน์โหลด |
| download_cancelling | กำลังยกเลิก… |
| download_canceled | ยกเลิกการดาวน์โหลดแล้ว |
| download_cancel_failed | ยกเลิกการดาวน์โหลดไม่สำเร็จ |
| download_success | ดาวน์โหลดสำเร็จ |
| download_failed | ดาวน์โหลดไม่สำเร็จ |
| download_percent | %1$d%% |
| download_size_unknown | ไม่ทราบขนาด |
| download_size_total | ขนาด: %1$s |
| download_size_pair | %1$s / %2$s |
| download_variant_format | ตัวเลือก: %1$s |
| variant_title | เลือกไฟล์ดาวน์โหลด |
| variant_hint | เลือกไฟล์ที่ต้องการดาวน์โหลด |
| variant_loading | กำลังโหลดตัวเลือก… |
| variant_empty | ไม่มีไฟล์ให้ดาวน์โหลด |
| variant_error | โหลดตัวเลือกไม่สำเร็จ |
| variant_unavailable | ยังไม่สามารถดาวน์โหลดไฟล์นี้ได้ |
| minecraft_open_failed | ไม่สามารถเปิดไฟล์ด้วย Minecraft ได้ |
| minecraft_open_started | ส่งไฟล์ไปยัง Minecraft แล้ว |

## Downloads / ไฟล์
| Resource | ข้อความ |
|---|---|
| downloads_tab_jobs | กำลังดาวน์โหลด |
| downloads_tab_files | ไฟล์ที่ดาวน์โหลด |
| downloads_search_hint | ค้นหาชื่อไฟล์ |
| downloads_search_empty | ไม่พบไฟล์ที่ค้นหา |
| downloads_search_empty_body | ลองเปลี่ยนคำค้น |
| downloads_jobs_empty | ไม่มีรายการดาวน์โหลด |
| downloads_jobs_empty_body | เลือกคอนเทนต์จากหน้าหลักเพื่อดาวน์โหลด |
| downloads_files_empty | ยังไม่มีไฟล์ที่ดาวน์โหลด |
| downloads_files_empty_body | ไฟล์ที่ดาวน์โหลดสำเร็จจะแสดงที่นี่ |
| downloads_jobs_load_failed | โหลดรายการดาวน์โหลดไม่สำเร็จ |
| downloads_files_load_failed | โหลดรายการไฟล์ไม่สำเร็จ |
| file_open_folder | เปิดโฟลเดอร์ |
| file_folder_failed | ไม่สามารถเปิดโฟลเดอร์ได้ |
| file_path | ที่เก็บไฟล์: %1$s |
| file_missing | ไม่พบไฟล์นี้ |
| file_delete | ลบไฟล์ |
| file_delete_a11y | ลบไฟล์ %1$s |
| file_delete_title | ยืนยันการลบไฟล์ |
| file_delete_body | ต้องการลบไฟล์ %1$s ออกจากที่เก็บไฟล์หรือไม่? |
| file_deleting | กำลังลบไฟล์… |
| file_deleted | ลบไฟล์แล้ว |
| file_delete_failed | ลบไฟล์ไม่สำเร็จ |
| file_open_a11y | เปิด %1$s ด้วย Minecraft |

## Import
| Resource | ข้อความ |
|---|---|
| import_title | นำเข้าไฟล์ |
| import_intro_title | เลือกไฟล์จากเครื่อง |
| import_intro_body | รองรับไฟล์ .mcpack, .mcaddon และ .zip ตามรูปแบบที่แอปรองรับ |
| import_helper | เลือกไฟล์ที่ต้องการนำเข้าเพื่อใช้งานกับ Minecraft |
| import_action | นำเข้า |
| import_picking | กำลังเปิดตัวเลือกไฟล์… |
| import_selected | เลือกไฟล์แล้ว |
| import_validating | กำลังตรวจสอบไฟล์… |
| import_running | กำลังนำเข้าไฟล์… |
| import_cancel | ยกเลิกการนำเข้า |
| import_success | นำเข้าไฟล์สำเร็จ |
| import_failed | นำเข้าไฟล์ไม่สำเร็จ |
| import_unsupported | ไม่รองรับไฟล์ประเภทนี้ |
| import_access_failed | ไม่สามารถเข้าถึงไฟล์ได้ กรุณาเลือกไฟล์ใหม่ |
| import_picker_failed | ไม่สามารถเปิดตัวเลือกไฟล์ได้ |

## Favorites
| Resource | ข้อความ |
|---|---|
| favorites_title | รายการโปรด |
| favorites_section | รายการที่บันทึก |
| favorites_empty_title | ยังไม่มีรายการโปรด |
| favorites_empty_body | กดไอคอนบันทึกบนคอนเทนต์ที่ชอบเพื่อเก็บไว้ดูภายหลัง |
| favorites_error | โหลดรายการโปรดไม่สำเร็จ |

## Settings / About / Donation
| Resource | ข้อความ |
|---|---|
| settings_display | การแสดงผล |
| settings_content_files | คอนเทนต์และไฟล์ |
| settings_community_support | ชุมชนและการสนับสนุน |
| settings_diagnostics | เครื่องมือวิเคราะห์ |
| settings_app | แอป |
| settings_theme | ธีม |
| settings_theme_title | เลือกธีม |
| theme_system | ตามระบบ |
| theme_dark | มืด |
| theme_light | สว่าง |
| settings_sort | การเรียง |
| settings_storage | ที่เก็บไฟล์ |
| settings_discord | Discord |
| settings_donation | สนับสนุนผู้พัฒนา |
| settings_about | เกี่ยวกับ Rin23 |
| settings_exit | ปิดแอป |
| settings_loading | กำลังโหลดการตั้งค่า… |
| settings_load_failed | โหลดการตั้งค่าไม่สำเร็จ |
| storage_title | ที่เก็บไฟล์ |
| storage_default_path | Download/rin23 |
| about_version | เวอร์ชัน %1$s |
| about_package | แพ็กเกจ: com.rin23.app |
| about_description | แอปสำหรับค้นหาและดาวน์โหลดคอนเทนต์ Minecraft Bedrock |
| donation_title | สนับสนุนผู้พัฒนา |
| donation_body | Rin23 เปิดให้ใช้งานฟรี คุณสามารถสนับสนุนผู้พัฒนาได้ตามความสมัครใจ |
| donation_helper | การบริจาคไม่ใช่เงื่อนไขในการใช้งานแอป |
| donation_open | เปิดช่องทางบริจาค |
| donation_loading | กำลังโหลดช่องทางบริจาค… |
| donation_unavailable | ยังไม่มีช่องทางบริจาคในขณะนี้ |
| donation_error | ไม่สามารถเปิดช่องทางบริจาคได้ |
| donation_opened | เปิดช่องทางบริจาคแล้ว |
| donation_copied | คัดลอกข้อมูลแล้ว |
| donation_copy_failed | คัดลอกข้อมูลไม่สำเร็จ |
| exit_title | ยืนยันการปิดแอป |
| exit_body | ต้องการปิดแอป Rin23 หรือไม่? |
| exit_active_body | ยังมีรายการดาวน์โหลดที่กำลังดำเนินการ ต้องการปิดแอปหรือไม่? |
| exit_failed | ไม่สามารถปิดแอปได้ |

## Debug terminal
| Resource | ข้อความ |
|---|---|
| debug_title | ดีบักเทอร์มินัล |
| debug_helper | ใช้ตรวจสอบ Log การทำงานของแอป กรุณาตรวจสอบข้อมูลก่อนแชร์ให้ผู้อื่น |
| debug_loading | กำลังโหลด Log… |
| debug_empty | ยังไม่มี Log |
| debug_read_failed | อ่าน Log ไม่สำเร็จ |
| debug_copy | คัดลอก |
| debug_copied | คัดลอก Log แล้ว |
| debug_copy_failed | คัดลอก Log ไม่สำเร็จ |
| debug_clear | ล้าง Log |
| debug_clear_title | ยืนยันการล้าง Log |
| debug_clear_body | ต้องการล้าง Log ทั้งหมดหรือไม่? |
| debug_clearing | กำลังล้าง Log… |
| debug_cleared | ล้าง Log แล้ว |
| debug_clear_failed | ล้าง Log ไม่สำเร็จ |

## Accessibility / formatting
Icon-only contentDescription ใช้ resource ที่ตรง action (`action_back`, `action_close`, `action_clear_search`, `search_submit`, `favorites_title`, `favorite_add`, `favorite_remove`, `file_delete_a11y`, `file_open_folder`, `import_title`, `debug_clear` ฯลฯ); ใช้ชื่อเต็มของ card/file และ state selected/disabled ผ่าน View. ตัวเลข progress เป็น integer จริง, ขนาดใช้ formatter เดิม, วันที่ใช้ parser เดิม. ไม่เพิ่มหน่วยหรือ rating scale ที่แอปไม่ได้ให้มา. TextView ปุ่ม setAllCaps(false), ไม่ต่อคำไทยกับ dynamic values แบบ hardcode ใน layout. คำที่แสดงจาก OS เช่น picker/Toast อาจเป็นภาษาระบบของเครื่อง ไม่ใช่ข้อความที่แอปควบคุม.
