package com.rin23.app;
/** Semantic colors shared by all screens. No Android dependency. */
final class ThemePalette {
 final int background,surface,text,muted,accent,onAccent,border,soft,success,star;final boolean light;
 ThemePalette(boolean light){this.light=light;
 background=light?0xfffafafa:0xff121214;surface=light?0xffffffff:0xff1a1a1e;
 text=light?0xff18181b:0xfff4f4f5;muted=light?0xff71717a:0xffa1a1aa;
 accent=light?0xffdc2626:0xffef4444;onAccent=0xfffafafa;
 border=light?0xffe4e4e7:0xff2d2d32;soft=light?0xfffee7e6:0xff3a1d1d;
 success=light?0xff059669:0xff10b981;star=light?0xffd97706:0xfff59e0b;
 }
}
