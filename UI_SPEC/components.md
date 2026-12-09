# Rin23 — Component specification
ใช้ร่วมกับ DESIGN_SPEC.md และ tokens.json; ทุกขนาดเป็น dp ยกเว้นตัวอักษร sp. ทุก component ใช้ Android Views allowlist เท่านั้น. ค่าสีเป็น semantic token, ไม่มีสีใหม่. minHeight ขยายตาม fontScale; margin ภายนอกกำหนดในแต่ละหน้า. Ripple/focus/disabled ตาม DESIGN_SPEC §1.1

## ContentCard
```text
LinearLayout vertical, width C, wrap, surface, radius16, padding8
├─ FrameLayout (width C−16, height round((C−16)*9/16), radius12, minHeight48)
│  ├─ ImageView CENTER_CROP (fill, clip)
│  └─ FrameLayout top-end 48×48, surface radius16
│     └─ ImageView ui_bookmark / ui_bookmark_saved 24 center
├─ TextView title16 medium (top8, max2 lines at fontScale1)
├─ TextView creator12 muted (top4, max1 line at fontScale1)
├─ TextView type12 muted (top4, wrap)
├─ TextView rating12 text (top4, if supplied, ui_star16 optional)
├─ TextView readiness12 medium (top8, wrap)
└─ TextView ใหม่11 medium (top4, if actual flag)
```
At W360 C=158, image142×80; W390 C=173 image157×88; W420 C=188 image172×97. Body whole card clickable except bookmark independent action; area >=48. Content title and creator full TalkBack. Height wrap; row top-align cards, background extent equal to row height when adapter measures both (set minimum to larger measured height; do not truncate). Ready `text`, wait `text` + literal `รอคีย์`; new `brand` on surface, no text overlay on image. Rating not supplied → omit; creator missing → `ไม่ระบุผู้สร้าง`; image pending/error → surfaceAlt + ui_cube24 text; no retry button within card; details can retry when available. Favorite off/on (ui_bookmark / ui_bookmark_saved), pending disable button; error restore; card remains openable when wait. Focus ring text2. Avoid nested clickable conflict: image bookmark overlay independent; rest click card; parent accessibility content includes full title, not duplicate child descriptions.

## CategoryChip
LinearLayout horizontal, minHeight48, width equal share, radius999, pad horizontal8/vertical8, icon 20, gap4, text13 medium wrap (center vertically). Normal surfaceAlt/text, selected primaryFill/primaryText with selected=true; pressed neutral surfaceAlt/text; focus stroke text or primaryText as appropriate. Grid (3+2) in DES §1.1; W360 first row (328−16)/3=104; second (328−8)/2=160. If Thai text or fontScale makes icon+label too wide, stack icon above text, minHeight64; keep row heights equal. Icons: addon ui_cube, world ui_globe, skin ui_shirt, texture ui_grid, all ui_filter. Selected description `%s, เลือกอยู่`. No indicator by color alone: selected state announced; visible selected chip includes `เลือกอยู่` 11 on second line (wrap, minHeight64), or selected text as separate second line if icon stacked.

## HeroCard
LinearLayout width W−32, radius16, surface, padding12; ImageView width W−56 height round((W−56)*9/16), radius12, top0; title16 top12 max2 at 1.0; creator12 top4; type/rating/readiness as separate wrapped lines or one row when fits, gap4; Button `ดูรายละเอียด` min48 top12 width match_parent, primary. Entire image/title may open details (one focusable body action or button, not both duplicate); no text overlay on image. Image pending/error placeholder ui_cube24. Empty: hide component. Not a new endpoint/algorithm: selection in DESIGN_SPEC §2.

## ProgressBar
LinearLayout vertical width match; status TextView14 text; track FrameLayout height8 top8 radius999 surfaceAlt (decorative); fill FrameLayout height8 width round(trackWidth×clampedPercent/100), radius999; active fill `brand`, success fill `success`; visible percent and size TextView12 text top4; all progress numbers must come from actual data; no fabricated size; unknown progress hide track/percent and show `กำลังดำเนินการ` / state-specific label; no animation needed. Error/canceled hide fill or retain last known progress only with explicit failed/canceled status; success displays success only on confirmed callback. Noninteractive track not touch target; cancel/retry separate Button min48. Accessibility progress spoken from label, track decorative.

## EmptyState
LinearLayout center horizontal, pad24, width match, minHeight192; ImageView64 decorative `ui_file_search` / `ui_folder` / `ui_bookmark` / `ui_info` (map), tint text; title16 top12, body14 top8 center, action Button min48 top16 width match or wrap >=48; no action if not meaningful. Background bg or surface; on surfaceAlt body text (not muted in light). Loading uses same structure without action and text `กำลังโหลด…` or context-specific; not shown as empty during request. Text strings context-specific.

## ErrorState
Same layout as EmptyState, icon ui_info 48, title16, body14, optional code12 (only existing safe code), primary `ลองใหม่` min48 when retry available; secondary `กลับ`/`ปิด` min48 top8 when appropriate. Compact inline variant: pad12, minHeight96, icon24 beside title, body top8, action top12. No red text on surfaceAlt, no invented error codes. Pending retry disables only action; old content retained for append/refresh failure.

## SettingRow
LinearLayout horizontal width match minHeight64, padding12, icon24 text/muted (decorative), gap12; central vertical weight1, title15 text, optional subtitle13 muted top4 (text if alt), optional trailing ImageView ui_external24 (decorative), Switch or text label. Row click min48; Switch min48×48, row and switch represent one action/focus stop (don't invoke twice). No arrow asset invented. Disabled surfaceAlt/text with helper; loading placeholder no click; saving label `กำลังบันทึก…`; failure restore. Dividers only between group rows inset12 thickness1. Destructive row text brand on surface, pressed text on surfaceAlt.

## IconTile
FrameLayout min48×48 radius16, padding12, centered ImageView24 tint text; background surface (or neutral flat same as host), pressed surfaceAlt, selected surface + brand tint, focus stroke text2, disabled surfaceAlt/text. Always set contentDescription, no tooltip-only names. If labeled action: LinearLayout horizontal min48 pad12, icon24 gap8 label14 medium; wrap at high fontScale. For header/folder/bookmark/back/clear etc. Bookmark on image uses opaque surface; do not tint actual rin_icon/rin_cover.

## SectionHeader
LinearLayout horizontal minHeight32, width match, title16 bold weight1, optional action min48 (then header min48), text14/24 icon, padding horizontal16 when parent full width (0 inside already padded containers). Gap8 between title and action. `accessibilityHeading=true` on title. No action means no clickable area. Header text wraps; if title/action cannot fit, stack action below, each ≥48. Background inherited bg/surface; text token.

## Shared primitives
- PrimaryButton: Button min48 (detail min56), radius16, horizontal16/vertical12, text14 medium, no allCaps, fill primaryFill/onPrimary; pressed neutral text, disabled surfaceAlt/text; focus inner stroke2. SecondaryButton: same dimensions, surface/text, border1 decorative; focus text2. Destructive button same as primary with explicit verb.
- SearchField: horizontal min48 surfaceAlt radius16 padding horizontal4, leading icon action48, editable TextView weight1 padding horizontal4 vertical8, 14 text, hint text (not muted on alt); clear48, hidden invisible when empty. IME action search; focus text2; disabled text and status. No new keyboard library.
- StatusLabel: noninteractive TextView minHeight24 padding horizontal8 vertical4 radius999; normal surface/text, neutral surfaceAlt/text, new brand on surface, success dark success text on surface / light success fill+text, explicit label every time. Never show text on image or colored glyph without a label.
- BottomNav, Dialog, FileRow, DownloadJobRow, GalleryControls: exact dimensions and states in DESIGN_SPEC §§1.2,4,5,13.
