package com.rin23.app;
/** Semantic colors shared by all screens. Values mirror tokens.json (rin_* resources). No Android dependency. */
final class ThemePalette {
 final int background,surface,surfaceAlt,text,muted,accent,accentDeep,onAccent,border,soft,success,star;final boolean light;
 ThemePalette(boolean light){this.light=light;
 if(light){
  background=0xfffafafa;surface=0xffffffff;surfaceAlt=0xfff4f4f5;text=0xff18181b;muted=0xff71717a;
  accent=0xffdc2626;accentDeep=0xffdc2626;onAccent=0xfffafafa;border=0xffe4e4e7;soft=0xfffee7e6;
  success=0xff059669;star=0xffd97706;
 }else{
  background=0xff121214;surface=0xff1a1a1e;surfaceAlt=0xff27272a;text=0xfff4f4f5;muted=0xffa1a1aa;
  accent=0xffef4444;accentDeep=0xffdc2626;onAccent=0xfffafafa;border=0xff2d2d32;soft=0xff3a1d1d;
  success=0xff10b981;star=0xfff59e0b;
 }
 }
 /** Primary button fill: dark uses brandDeep, light uses brand (spec 1.1 roles). */
 int primaryFill(){return light?accent:accentDeep;}
 /** Primary button text: dark onBrand, light bg. */
 int primaryText(){return light?background:onAccent;}
}
