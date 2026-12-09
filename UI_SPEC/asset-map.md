# Rin23 — drawable mapping (allowlist)
All resource names are exact `@drawable/NAME`. No new icons, image generation, vectors, Canvas, font icon or emoji. Existing cover/gallery/optional donation QR are supplied by the app's real data, not new assets. Do not tint `rin_icon`, `rin_cover` or actual images; tint UI glyph using semantic color. The actual files are not attached, so existence/appearance must be verified in source before build.

| Drawable | Element / usage | Glyph dp |
|---|---|---:|
| rin_icon | About, Donation (existing app icon image); preserve launcher reference unchanged | 64 |
| rin_cover | Existing brand artwork only if already used by app; optional, never as fake content cover | FIT_CENTER within W−32 × 16:9 |
| ui_home | BottomNav หน้าหลัก | 24 |
| ui_download | BottomNav ดาวน์โหลด; optional icon in download action | 24 |
| ui_settings | BottomNav ตั้งค่า | 24 |
| ui_bookmark | Home toolbar, card/detail unsaved, Settings favorites, favorites empty | 24 / 64 empty |
| ui_bookmark_saved | Card/detail saved | 24 |
| ui_cube | Category แอดออน, content cover placeholder | 20 / 24 |
| ui_globe | Category โลก | 20 |
| ui_shirt | Category สกิน | 20 |
| ui_grid | Category เท็กซ์เจอร์ | 20 |
| ui_filter | Category ทั้งหมด | 20 |
| ui_info | Detail/Settings information, Debug entry, ErrorState, About, empty generic | 24 / 48 error / 64 empty |
| ui_moon | Theme มืด | 24 |
| ui_sun | Theme สว่าง | 24 |
| ui_display | Theme ตามระบบ, theme SettingRow | 24 |
| ui_search | SearchAction, SearchField submit | 24 |
| ui_file_search | Downloads filename search, search empty | 24 / 64 empty |
| ui_clear_search | Clear search | 24 |
| ui_trash | Delete file, clear Log | 24 |
| ui_folder | Downloads open folder, file rows, storage, empty files | 24 / 64 empty |
| ui_import | Import toolbar, Import intro | 24 / 48 intro |
| ui_random | Random button | 24 |
| ui_star | Rating only if value available | 16 |
| ui_heart | Donation SettingRow | 24 |
| ui_community | Discord SettingRow | 24 |
| ui_power | Exit SettingRow | 24 |
| ui_external | External destination trailing decorative indicator | 24 |
| ui_back | Subpage back | 24 |
| ui_sort | Feed/search/settings sort | 24 |
| ui_close | Dialog close when icon-only; preview close | 24 |

All interactive glyphs sit within >=48×48 dp targets. Empty/loading/error decorative glyphs are not clickable. Refresh, previous/next, retry, cancel, download/open, confirm, copy, selection indicators use Thai text where no listed glyph fits. No chevrons/checkmarks/refresh icons added. `rin_cover` optional usage not required. No mandatory new asset proposals.
