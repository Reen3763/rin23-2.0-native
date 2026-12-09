package com.rin23.app;
import android.app.Activity;
import android.os.Bundle;
import android.content.res.Configuration;
import android.view.View;
/** Theme changes rebuild views only; the foreground engine keeps running. */
public abstract class ThemeActivity extends Activity {
 protected ThemePalette palette;protected int BG,PANEL,ALT,RED,RED_DEEP,TEXT,MUTED,ON_ACCENT,BORDER,SOFT,SUCCESS,PRIMARY,PRIMARY_TEXT;
 static boolean light(android.content.Context c){String mode=c.getSharedPreferences("appearance",0).getString("mode",null);if("light".equals(mode))return true;if("dark".equals(mode))return false;if("system".equals(mode))return (c.getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK)!=Configuration.UI_MODE_NIGHT_YES;return c.getSharedPreferences("appearance",0).getBoolean("light",false);}
 @Override public void onCreate(Bundle state){CrashLog.install(this);palette=new ThemePalette(light(this));
 setTheme(palette.light?R.style.AppThemeLight:R.style.AppTheme);
 BG=palette.background;PANEL=palette.surface;ALT=palette.surfaceAlt;RED=palette.accent;RED_DEEP=palette.accentDeep;TEXT=palette.text;MUTED=palette.muted;ON_ACCENT=palette.onAccent;BORDER=palette.border;SOFT=palette.soft;SUCCESS=palette.success;PRIMARY=palette.primaryFill();PRIMARY_TEXT=palette.primaryText();
 super.onCreate(state);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
 int flags=getWindow().getDecorView().getSystemUiVisibility();int lightFlags=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR|View.SYSTEM_UI_FLAG_LIGHT_NAVIGATION_BAR;
 getWindow().getDecorView().setSystemUiVisibility(palette.light?flags|lightFlags:flags&~lightFlags);
 }
 @Override protected void onResume(){super.onResume();if(palette.light!=light(this))recreate();}
 protected void setLightTheme(boolean light){setThemeMode(light?"light":"dark");}
 protected void setThemeMode(String mode){if(!mode.equals("system")&&!mode.equals("light")&&!mode.equals("dark"))return;getSharedPreferences("appearance",0).edit().putString("mode",mode).apply();recreate();}
}
