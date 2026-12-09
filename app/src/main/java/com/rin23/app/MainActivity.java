package com.rin23.app;

import android.app.*;
import android.content.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.DocumentsContract;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.Editable;
import android.view.*;
import android.view.inputmethod.InputMethodManager;
import android.widget.*;
import java.util.*;

public final class MainActivity extends ThemeActivity implements EngineService.Observer {
 private boolean restorePosition;private int restoredScroll;private Button importButton;private TextView importInfo;private boolean relevance=true;private final Map<String,Parcelable> browsePositions=new HashMap<>();private FavoriteStore favorites;private List<Protocol.Item> savedItems=new ArrayList<>();private EditText fileQuery;private String fileFilter="";private LinearLayout fileControls,fileResults;private TextView fileCount;private EngineService service;private boolean bound=false;private String tab="home",filter="default",lastSignature="";private boolean showingSearch=false,latest=true;
 private LinearLayout homeControls;private EditText query;private LinearLayout results,filterRow;private TextView status;private ProgressBar progress;private Button search,retry;private ListView browser;private PullRefreshLayout pullRefresh;private BrowseAdapter browseAdapter;private TextView feedFooter,transferText;private LinearLayout transferCard;private ProgressBar transferBar;private boolean resetBrowser=true;private ScrollView scroller;private ImageLoader images;private final List<Button> navButtons=new ArrayList<>();
 private final ServiceConnection connection=new ServiceConnection(){public void onServiceConnected(ComponentName n,IBinder b){service=((EngineService.LocalBinder)b).get();bound=true;service.observe(MainActivity.this);}public void onServiceDisconnected(ComponentName n){bound=false;service=null;status.setText("การเชื่อมต่อขาดหาย กรุณาเปิดแอปใหม่");}};
 @Override public void onCreate(Bundle b){super.onCreate(b);if(!AppIntegrity.valid(this)){new AlertDialog.Builder(this).setTitle("ตรวจสอบแอปไม่ผ่าน").setMessage("กรุณาติดตั้ง Rin23 รุ่นที่ลงนามโดยผู้พัฒนาอีกครั้ง").setCancelable(false).setPositiveButton("ปิด",(dialog,which)->finish()).show();return;}images=new ImageLoader(this);try{favorites=Favorites.get(this);savedItems=favorites.items();}catch(Exception e){Toast.makeText(this,"อ่านรายการโปรดไม่ได้ กรุณาลองเปิดแอปใหม่",Toast.LENGTH_LONG).show();}latest=getPreferences(0).getBoolean("latest",true);relevance=getPreferences(0).getBoolean("relevance",true);getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
  LinearLayout root=column();root.setBackgroundColor(BG);root.setFocusableInTouchMode(true);root.setPadding(dp(16),dp(8),dp(16),0);setContentView(root);
  final String crash=CrashLog.last(this);
  if(crash!=null)root.post(()->showCrash(crash));
  root.setOnApplyWindowInsetsListener((v,insets)->{int top,bottom;if(Build.VERSION.SDK_INT>=30){android.graphics.Insets sys=insets.getInsets(WindowInsets.Type.systemBars()|WindowInsets.Type.ime());top=sys.top;bottom=sys.bottom;}else{top=insets.getSystemWindowInsetTop();bottom=insets.getSystemWindowInsetBottom();}v.setPadding(dp(16),Math.max(dp(8),top),dp(16),bottom);return insets;});
  homeControls=column();root.addView(homeControls,new LinearLayout.LayoutParams(-1,-2));
  LinearLayout head=row();head.setPadding(0,dp(4),0,dp(4));
  TextView brand=text("Rin23",24,TEXT);brand.setTypeface(Typeface.DEFAULT,Typeface.BOLD);head.addView(brand,new LinearLayout.LayoutParams(0,-2,1));
  Button favHead=button("",false);favHead.setPadding(dp(12),0,dp(12),0);AppIcons.apply(favHead,R.drawable.ui_bookmark_saved,RED,24);favHead.setContentDescription("รายการโปรด");head.addView(favHead,new LinearLayout.LayoutParams(dp(48),dp(48)));
  favHead.setOnClickListener(v->{tab="favorites";lastSignature="";showingSearch=false;changed();});homeControls.addView(head);
  LinearLayout sr=row();sr.setPadding(0,dp(12),0,0);
  LinearLayout searchAction=row();searchAction.setPadding(dp(12),0,dp(8),0);searchAction.setBackground(round(ALT,16));searchAction.setMinimumHeight(dp(48));
  searchAction.addView(AppIcons.view(this,R.drawable.ui_search,MUTED,20),new LinearLayout.LayoutParams(dp(20),dp(20)));searchAction.addView(space(8));
  query=new EditText(this);query.setSingleLine(true);query.setHint("ค้นหาแอดออน โลก สกิน…");query.setTextColor(TEXT);query.setHintTextColor(MUTED);query.setTextSize(14);query.setBackground(null);query.setImeOptions(android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH);searchAction.addView(query,new LinearLayout.LayoutParams(0,dp(48),1));
  Button clearQuery=button("",false);clearQuery.setPadding(dp(10),0,dp(10),0);AppIcons.apply(clearQuery,R.drawable.ui_clear_search,MUTED,20);clearQuery.setContentDescription("ล้างคำค้น");clearQuery.setVisibility(View.INVISIBLE);searchAction.addView(clearQuery,new LinearLayout.LayoutParams(dp(48),dp(48)));
  sr.addView(searchAction,new LinearLayout.LayoutParams(0,dp(48),1));sr.addView(space(8));
  Button menu=button("",false);menu.setPadding(dp(12),0,dp(12),0);AppIcons.apply(menu,R.drawable.ui_filter,TEXT,22);menu.setContentDescription("ประเภทและการเรียงลำดับ");sr.addView(menu,new LinearLayout.LayoutParams(dp(48),dp(48)));menu.setOnClickListener(v->filterMenu(menu));
  homeControls.addView(sr,new LinearLayout.LayoutParams(-1,-2));
  searchAction.setOnClickListener(v->query.requestFocus());
  clearQuery.setOnClickListener(v->{query.setText("");query.requestFocus();});
  query.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence c,int a,int b,int d){}public void onTextChanged(CharSequence c,int a,int b,int d){}public void afterTextChanged(Editable e){clearQuery.setVisibility(e.length()==0?View.INVISIBLE:View.VISIBLE);}});
  query.setOnEditorActionListener((v,id,event)->{if(id==android.view.inputmethod.EditorInfo.IME_ACTION_SEARCH){doSearch();return true;}return false;});
  LinearLayout actionRow=row();actionRow.setPadding(0,dp(12),0,0);
  search=button("ค้นหา",true);AppIcons.apply(search,R.drawable.ui_search,PRIMARY_TEXT,20);actionRow.addView(search,new LinearLayout.LayoutParams(0,dp(48),1));search.setOnClickListener(v->doSearch());
  actionRow.addView(space(8));
  Button randomQuick=button("สุ่ม",false);AppIcons.apply(randomQuick,R.drawable.ui_random,TEXT,20);actionRow.addView(randomQuick,new LinearLayout.LayoutParams(0,dp(48),1));randomQuick.setOnClickListener(v->randomMenu());
  homeControls.addView(actionRow,new LinearLayout.LayoutParams(-1,-2));
  filterRow=column();filterRow.setPadding(0,dp(8),0,dp(4));
  String[][] options={{"แอดออน","addon"},{"โลก","world"},{"สกิน","skin"},{"เท็กซ์เจอร์","texture"},{"ทั้งหมด","default"}};
  LinearLayout chipsTop=row(),chipsBottom=row();chipsTop.setPadding(0,0,0,0);chipsBottom.setPadding(0,dp(8),0,0);
  filterRow.addView(chipsTop,new LinearLayout.LayoutParams(-1,-2));filterRow.addView(chipsBottom,new LinearLayout.LayoutParams(-1,-2));
  for(int idx=0;idx<options.length;idx++){String[] option=options[idx];Button chip=button(option[0],false);chip.setTag(option[1]);chip.setTextSize(12);chip.setSingleLine(true);chip.setGravity(Gravity.CENTER);chip.setIncludeFontPadding(false);chip.setMinimumHeight(dp(48));AppIcons.ripple(chip,round(PANEL,16));
   LinearLayout target=idx<3?chipsTop:chipsBottom;LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,dp(48),1);if(idx>0&&idx!=3)lp.leftMargin=dp(8);if(idx==4)lp.leftMargin=dp(8);target.addView(chip,lp);
   chip.setOnClickListener(v->{if(service==null||!service.canBrowse())return;filter=option[1];paintFilters();tab="home";showingSearch=true;resetBrowser=true;service.search(query.getText().toString(),filter,searchNewest(),1);});}
  paintFilters();
  homeControls.addView(filterRow,new LinearLayout.LayoutParams(-1,-2));
  progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setIndeterminate(true);progress.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(RED));homeControls.addView(progress,new LinearLayout.LayoutParams(-1,dp(2)));status=text("กำลังเปิด Rin23…",11,MUTED);status.setPadding(0,dp(8),0,dp(8));homeControls.addView(status);retry=button("เริ่มใหม่",false);retry.setVisibility(View.GONE);homeControls.addView(retry);retry.setOnClickListener(v->{if(service!=null)service.retry();});
  scroller=new ScrollView(this);scroller.setFillViewport(true);scroller.setClipToPadding(false);results=column();results.setPadding(0,dp(4),0,dp(10));scroller.addView(results);root.addView(scroller,new LinearLayout.LayoutParams(-1,0,1));
  browser=new ListView(this);browser.setDivider(null);browser.setSelector(new android.graphics.drawable.ColorDrawable(Color.TRANSPARENT));browser.setClipToPadding(false);browser.setPadding(0,dp(4),0,dp(12));browser.setVerticalScrollBarEnabled(false);
  feedFooter=text("",12,MUTED);feedFooter.setGravity(Gravity.CENTER);feedFooter.setPadding(0,dp(20),0,dp(24));browser.addFooterView(feedFooter,null,true);feedFooter.setOnClickListener(v->{if(service!=null)service.loadMore(true);});browseAdapter=new BrowseAdapter();browser.setAdapter(browseAdapter);pullRefresh=new PullRefreshLayout(this);pullRefresh.attach(browser,new PullRefreshLayout.Refresh(){public boolean canRefresh(){return tab.equals("home")&&service!=null&&service.canBrowse()&&!service.feed.loading;}public void refresh(){resetBrowser=true;if(showingSearch)service.search(query.getText().toString(),filter,searchNewest(),1);else service.loadHome();status.setText("กำลังรีเฟรชผลงาน…");}});root.addView(pullRefresh,new LinearLayout.LayoutParams(-1,0,1));
  browser.setOnScrollListener(new AbsListView.OnScrollListener(){public void onScrollStateChanged(AbsListView v,int st){}public void onScroll(AbsListView v,int first,int visible,int total){if(visible>0&&first+visible>=total-2&&service!=null&&tab.equals("home"))service.loadMore(false);}});
  transferCard=column();transferCard.setBackground(round(PANEL,16));transferCard.setPadding(dp(14),dp(10),dp(14),dp(12));transferText=text("",12,TEXT);transferCard.addView(transferText);transferBar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);transferBar.setMax(100);transferBar.setProgressTintList(android.content.res.ColorStateList.valueOf(RED));transferBar.setIndeterminateTintList(android.content.res.ColorStateList.valueOf(RED));LinearLayout.LayoutParams barParams=new LinearLayout.LayoutParams(-1,dp(5));barParams.topMargin=dp(9);transferCard.addView(transferBar,barParams);root.addView(transferCard);transferCard.setVisibility(View.GONE);
  LinearLayout nav=row();nav.setPadding(dp(4),dp(8),dp(4),dp(8));nav.setBackground(round(PANEL,16));String[][] tabs={{"หน้าแรก","home"},{"ดาวน์โหลด","files"},{"ตั้งค่า","settings"}};int[] icons={R.drawable.ui_home,R.drawable.ui_download,R.drawable.ui_settings};for(int n=0;n<tabs.length;n++){final String target=tabs[n][1];Button button=button(tabs[n][0],false);button.setTextSize(10);button.setSingleLine(true);button.setPadding(dp(2),dp(4),dp(2),dp(4));button.setTag(icons[n]);AppIcons.applyTop(button,icons[n],MUTED,21);navButtons.add(button);LinearLayout.LayoutParams np=new LinearLayout.LayoutParams(0,dp(60),1);np.leftMargin=dp(3);np.rightMargin=dp(3);nav.addView(button,np);button.setOnClickListener(v->{if(tab.equals(target))return;if(tab.equals("home")||tab.equals("favorites"))browsePositions.put(tab,browser.onSaveInstanceState());if(fileQuery!=null){((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(fileQuery.getWindowToken(),0);if(tab.equals("files"))fileQuery.clearFocus();}tab=target;if(tab.equals("home")){resetBrowser=false;}lastSignature="";changed();if(tab.equals("home")||tab.equals("favorites")){Parcelable position=browsePositions.get(tab);if(position!=null)browser.onRestoreInstanceState(position);else browser.setSelection(0);}});}root.addView(nav);
  if(!Arrays.asList(Build.SUPPORTED_ABIS).contains("arm64-v8a")){status.setText("รุ่นนี้รองรับ Android ARM64 เท่านั้น");progress.setVisibility(View.INVISIBLE);search.setEnabled(false);return;}
  if(b!=null){tab=b.getString("screen","home");filter=b.getString("category","default");showingSearch=b.getBoolean("searching",false);query.setText(b.getString("query",""));if(fileQuery!=null){fileFilter=b.getString("fileQuery","");fileQuery.setText(fileFilter);}else fileFilter=b.getString("fileQuery","");paintFilters();for(String key:new String[]{"home","favorites"}){Parcelable pos=b.getParcelable("position_"+key);if(pos!=null)browsePositions.put(key,pos);}resetBrowser=false;restoredScroll=b.getInt("scroll",0);restorePosition=true;}else if("files".equals(getIntent().getStringExtra("tab")))tab="files";Intent intent=new Intent(this,EngineService.class);startForegroundService(intent);bindService(intent,connection,BIND_AUTO_CREATE);
 }
 private void showCrash(String report){
  if(isFinishing()||isDestroyed())return;
  TextView body=new TextView(this);
  body.setText(report.length()>6000?report.substring(0,6000)+"\n…":report);
  body.setTextSize(12);body.setTypeface(Typeface.MONOSPACE);body.setTextColor(TEXT);body.setTextIsSelectable(true);
  android.widget.ScrollView list=new android.widget.ScrollView(this);list.addView(body);
  new AlertDialog.Builder(this).setTitle("แอปหยุดทำงานล่าสุด").setView(list)
   .setPositiveButton("คัดลอก",(d,w)->{((android.content.ClipboardManager)getSystemService(CLIPBOARD_SERVICE)).setPrimaryClip(android.content.ClipData.newPlainText("Rin23 crash log",report));Toast.makeText(this,"คัดลอกแล้ว ส่งให้ผู้พัฒนาได้เลย",Toast.LENGTH_SHORT).show();})
   .setNeutralButton("ลบ",(d,w)->CrashLog.clear(this))
   .setNegativeButton("ปิด",null).show();
 }
 private void pickLocalFile(){if(service==null||service.importing)return;Intent picker=new Intent(Intent.ACTION_OPEN_DOCUMENT).addCategory(Intent.CATEGORY_OPENABLE).setType("*/*").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION|Intent.FLAG_GRANT_PERSISTABLE_URI_PERMISSION);try{startActivityForResult(picker,51);}catch(ActivityNotFoundException e){Toast.makeText(this,"ไม่พบแอปเลือกไฟล์",Toast.LENGTH_LONG).show();}}
 @Override protected void onActivityResult(int request,int result,Intent data){super.onActivityResult(request,result,data);if(request!=51||result!=RESULT_OK||data==null||data.getData()==null)return;Uri source=data.getData();if(!"content".equals(source.getScheme())||service==null){Toast.makeText(this,"เปิดไฟล์นี้ไม่ได้ กรุณาเลือกใหม่",Toast.LENGTH_LONG).show();return;}String name="Imported Pack.zip";try(android.database.Cursor cursor=getContentResolver().query(source,new String[]{android.provider.OpenableColumns.DISPLAY_NAME},null,null,null)){if(cursor!=null&&cursor.moveToFirst()&&!cursor.isNull(0))name=cursor.getString(0);}catch(Exception ignored){}try{getContentResolver().takePersistableUriPermission(source,Intent.FLAG_GRANT_READ_URI_PERMISSION);}catch(Exception ignored){}service.importLocal(source,name);}
 private void randomMenu(){if(service==null||service.randomBusy)return;String[] names={"แอดออน","โลก","สกิน","เท็กซ์เจอร์","ทุกประเภท"};String[] kinds={"addon","world","skin","texture","default"};new AlertDialog.Builder(this).setTitle("วันนี้อยากเล่นอะไร?").setItems(names,(d,n)->{Toast.makeText(this,"กำลังสุ่มผลงาน…",Toast.LENGTH_SHORT).show();service.randomPick(kinds[n],(item,error)->{if(isFinishing()||isDestroyed())return;if(item!=null)showDetails(item);else new AlertDialog.Builder(this).setTitle("ลองสุ่มอีกครั้ง").setMessage(error).setPositiveButton("ตกลง",null).show();});}).setNegativeButton("ยกเลิก",null).show();}
 private void paintFilters(){paintChips(filterRow);}
 private void paintChips(ViewGroup group){for(int i=0;i<group.getChildCount();i++){View v=group.getChildAt(i);if(v instanceof ViewGroup){paintChips((ViewGroup)v);continue;}if(v instanceof Button){Button b=(Button)v;Object tag=b.getTag();boolean selected=filter.equals(tag);AppIcons.ripple(b,round(selected?PRIMARY:PANEL,16));b.setTextColor(selected?PRIMARY_TEXT:MUTED);b.setSelected(selected);AppIcons.applyTop(b,chipIcon((String)tag),selected?PRIMARY_TEXT:MUTED,20);b.setCompoundDrawablePadding(dp(5));}}}
 private int chipIcon(String kind){if("addon".equals(kind))return R.drawable.ui_cube;if("world".equals(kind))return R.drawable.ui_globe;if("skin".equals(kind))return R.drawable.ui_shirt;if("texture".equals(kind))return R.drawable.ui_grid;return R.drawable.ui_filter;}
 private void filterMenu(View anchor){PopupMenu menu=new PopupMenu(this,anchor);menu.getMenu().add(0,1,0,"หน้าแรก / ค้นพบ");menu.getMenu().add(0,2,1,"เรียง: ใหม่ล่าสุด");menu.getMenu().add(0,3,2,"เรียง: ค่าเริ่มต้น");menu.getMenu().add(0,4,3,"ดูทุกประเภท");menu.getMenu().add(0,5,4,"เรียง: ตรงคำค้น");menu.setOnMenuItemClickListener(item->{switch(item.getItemId()){case 1:tab="home";showingSearch=false;lastSignature="";resetBrowser=true;if(service!=null)service.loadHome();changed();break;case 2:latest=true;relevance=false;doSearch();break;case 3:latest=false;relevance=false;doSearch();break;case 5:relevance=true;doSearch();break;case 4:filter="default";paintFilters();doSearch();break;}getPreferences(0).edit().putBoolean("latest",latest).putBoolean("relevance",relevance).apply();return true;});menu.show();}
 private void doSearch(){if(service==null||!service.canBrowse())return;tab="home";showingSearch=true;lastSignature="";((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(query.getWindowToken(),0);resetBrowser=true;service.search(query.getText().toString(),filter,searchNewest(),1);}
 private boolean searchNewest(){return SearchQuery.normalize(query.getText().toString()).isEmpty()?latest:!relevance&&latest;}
 @Override public void changed(){if(service==null)return;if(importButton!=null)importButton.setEnabled(!service.importing);if(importInfo!=null)importInfo.setText(service.importStatus.isEmpty()?"รองรับ .mcpack • .mcaddon • .zip":service.importStatus);status.setText(service.status);progress.setVisibility(service.isBusy()?View.VISIBLE:View.INVISIBLE);search.setEnabled(service.canBrowse());retry.setVisibility(service.state.equals("ERROR")?View.VISIBLE:View.GONE);
  boolean home=tab.equals("home");boolean browse=home||tab.equals("favorites");homeControls.setVisibility(home?View.VISIBLE:View.GONE);feedFooter.setVisibility(home?View.VISIBLE:View.GONE);pullRefresh.setVisibility(browse?View.VISIBLE:View.GONE);scroller.setVisibility(browse?View.GONE:View.VISIBLE);
  feedFooter.setText(service.feed.loading?"กำลังโหลดผลงานต่อ…":!service.feed.error.isEmpty()?service.feed.error:service.feed.exhausted?(service.items.isEmpty()?"ไม่พบผลงาน ลองเปลี่ยนคำค้น":"ดูครบแล้ว • "+service.items.size()+" ผลงาน"):"เลื่อนลงเพื่อค้นพบเพิ่มเติม");
  boolean transferring=service.state.equals("DOWNLOADING")||service.state.equals("VARIANT")||service.state.equals("SAVING");transferCard.setVisibility(transferring?View.VISIBLE:View.GONE);
  if(transferring){int pct=service.downloadPercent;transferBar.setIndeterminate(pct<0);if(pct>=0)transferBar.setProgress(pct);transferText.setText(service.transferStage+"  "+(pct>=0?pct+"%":"")+"\n"+TransferMeter.bytes(service.downloadedBytes)+" / "+TransferMeter.bytes(service.downloadTotal));}
  for(int i=0;i<navButtons.size();i++){boolean chosen=tab.equals(new String[]{"home","files","settings"}[i]);navButtons.get(i).setBackground(round(chosen?SOFT:Color.TRANSPARENT,14));navButtons.get(i).setTextColor(chosen?RED:MUTED);navButtons.get(i).setSelected(chosen);AppIcons.applyTop(navButtons.get(i),(Integer)navButtons.get(i).getTag(),chosen?RED:MUTED,21);}
  String signature=tab+showingSearch+service.state+service.revision+service.page+service.downloads.size()+service.homeLoaded+service.randomBusy;
  if(!signature.equals(lastSignature)){lastSignature=signature;if(browse){browseAdapter.notifyDataSetChanged();if(resetBrowser){resetBrowser=false;browser.setSelection(0);}browser.post(()->{if(tab.equals("home")&&browser.getChildCount()>0&&browser.getLastVisiblePosition()>=browser.getCount()-3)service.loadMore(false);});}else renderList();}
  if(restorePosition){restorePosition=false;browser.post(()->{Parcelable pos=browsePositions.get(tab);if(pos!=null)browser.onRestoreInstanceState(pos);});scroller.post(()->scroller.scrollTo(0,restoredScroll));}
  if(service.consumeVariantDialog()){String[] labels=service.variantLabels.toArray(new String[0]);if(labels.length==0){service.chooseVariant(1);return;}new AlertDialog.Builder(this).setTitle("เลือกรุ่นของแพ็ก").setItems(labels,(d,w)->service.chooseVariant(w+1)).setCancelable(false).show();}
 }
 private void renderList(){results.removeAllViews();if(tab.equals("files"))renderFiles();else renderSettings();scroller.scrollTo(0,0);}
 private final class BrowseAdapter extends BaseAdapter {
  public int getCount(){if(service==null)return 0;if(tab.equals("favorites"))return (savedItems.size()+1)/2+1;return (service.items.size()+1)/2+(showingSearch?0:1);}
  public Object getItem(int position){return position;}public long getItemId(int position){return position;}
  public int getViewTypeCount(){return 2;}public int getItemViewType(int position){return (tab.equals("favorites")||!showingSearch)&&position==0?0:1;}
  public View getView(int position,View old,android.view.ViewGroup parent){
   if(getItemViewType(position)==0)return tab.equals("favorites")?favoritesHeader():welcome();
   LinearLayout line=old instanceof LinearLayout?(LinearLayout)old:row();line.removeAllViews();line.setGravity(Gravity.TOP);line.setPadding(0,0,0,dp(12));int start=(position-(!tab.equals("favorites")&&showingSearch?0:1))*2;List<Protocol.Item> data=tab.equals("favorites")?savedItems:service.items;
   for(int col=0;col<2;col++){if(col==1)line.addView(space(12));int at=start+col;if(at<data.size())line.addView(itemCard(data.get(at)),new LinearLayout.LayoutParams(0,-2,1));else line.addView(new View(MainActivity.this),new LinearLayout.LayoutParams(0,1,1));}return line;
  }
 }
 private View welcome(){LinearLayout wrap=column();wrap.setPadding(0,dp(4),0,dp(16));
  Protocol.Item hero=featuredItem();
  if(hero!=null){wrap.addView(sectionHeader("คอนเทนต์เด่น"));wrap.addView(featured(hero));}
  wrap.addView(sectionHeader("คอนเทนต์"));
  return wrap;}
 private View sectionHeader(String title){TextView t=text(title,16,TEXT);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);t.setPadding(0,dp(24),0,dp(12));return t;}
 private Protocol.Item featuredItem(){if(service==null)return null;for(Protocol.Item candidate:service.items){if(candidate.available&&!candidate.imageUrl.isEmpty())return candidate;}return null;}
 /** Hero card at the top of the home feed, drawn from real feed data only. */
 private View featured(final Protocol.Item first){
  FrameLayout frame=new FrameLayout(this);frame.setBackground(round(PANEL,16));frame.setClipToOutline(true);
  ImageView art=new ImageView(this);art.setScaleType(ImageView.ScaleType.CENTER_CROP);art.setImageResource(R.drawable.rin_cover);images.load(first.imageUrl,art);frame.addView(art,new FrameLayout.LayoutParams(-1,dp(196)));
  View shade=new View(this);shade.setBackgroundColor(0x99121214);frame.addView(shade,new FrameLayout.LayoutParams(-1,dp(84),Gravity.BOTTOM));
  LinearLayout copy=column();copy.setPadding(dp(16),dp(12),dp(16),dp(14));
  TextView heroTitle=text(first.title,16,Color.WHITE);heroTitle.setTypeface(Typeface.DEFAULT,Typeface.BOLD);heroTitle.setMaxLines(2);heroTitle.setEllipsize(TextUtils.TruncateAt.END);copy.addView(heroTitle);
  TextView meta=text(typeLabel(first.type)+(first.creator.isEmpty()?"":" • "+first.creator),12,0xffe4e4e7);meta.setPadding(0,dp(6),0,0);copy.addView(meta);
  frame.addView(copy,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
  frame.setOnClickListener(v->showDetails(first));
  return frame;}
 private View itemCard(Protocol.Item item){LinearLayout c=column();c.setBackground(round(PANEL,16));c.setClipToOutline(true);c.addView(packCover(item));LinearLayout copy=column();copy.setPadding(dp(12),dp(11),dp(12),dp(14));TextView title=text(item.title,14,TEXT);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);title.setMaxLines(2);title.setMinLines(2);title.setLineSpacing(dp(2),1);title.setEllipsize(TextUtils.TruncateAt.END);copy.addView(title);TextView author=text(item.creator,11,MUTED);author.setSingleLine(true);author.setEllipsize(TextUtils.TruncateAt.END);copy.addView(author);TextView type=text(typeLabel(item.type)+rating(item),10,RED);type.setPadding(0,dp(8),0,0);copy.addView(type);c.addView(copy);c.setOnClickListener(v->showDetails(item));return c;}
 private View packCover(Protocol.Item item){FrameLayout frame=new FrameLayout(this);frame.addView(cover(item.imageUrl));if(!item.available&&!tab.equals("favorites")){TextView shade=text("ไม่พร้อมใช้งาน รอแป๊บ",11,Color.WHITE);shade.setGravity(Gravity.CENTER);shade.setPadding(dp(8),dp(8),dp(8),dp(8));shade.setBackgroundColor(0xc4111115);frame.addView(shade,new FrameLayout.LayoutParams(-1,-1));}if(CatalogClient.isNew(item,System.currentTimeMillis())){TextView badge=text("ใหม่",10,0xff21100f);badge.setTypeface(Typeface.DEFAULT,Typeface.BOLD);badge.setPadding(dp(9),dp(3),dp(9),dp(3));badge.setBackground(round(0xfff0d9a8,7));FrameLayout.LayoutParams lp=new FrameLayout.LayoutParams(-2,-2,Gravity.TOP|Gravity.LEFT);lp.leftMargin=dp(8);lp.topMargin=dp(8);frame.addView(badge,lp);}Button save=button("",false);save.setPadding(dp(10),dp(10),dp(10),dp(10));paintFavorite(save,item.id);save.setOnClickListener(v->toggleFavorite(item));FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(dp(44),dp(44),Gravity.TOP|Gravity.RIGHT);sp.topMargin=dp(5);sp.rightMargin=dp(5);frame.addView(save,sp);return frame;}
 private View favoritesHeader(){LinearLayout wrap=column();wrap.setPadding(0,dp(12),0,dp(16));TextView title=text("รายการโปรด",24,TEXT);AppIcons.apply(title,R.drawable.ui_bookmark_saved,RED,24);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);wrap.addView(title);TextView hint=text(savedItems.isEmpty()?"แตะไอคอนคั่นหน้าบนผลงานเพื่อเก็บไว้ดูภายหลัง":"เก็บไว้แล้ว "+savedItems.size()+" ผลงาน • แตะเพื่อดูรายละเอียด",12,MUTED);hint.setPadding(0,dp(8),0,dp(8));wrap.addView(hint);if(savedItems.isEmpty()){ImageView icon=AppIcons.view(this,R.drawable.ui_bookmark,RED,48);LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(64),dp(64));ip.gravity=Gravity.CENTER_HORIZONTAL;ip.topMargin=dp(32);ip.bottomMargin=dp(16);wrap.addView(icon,ip);}return wrap;}
 private void paintFavorite(Button button,String id){boolean saved=favorites!=null&&favorites.contains(id);AppIcons.apply(button,saved?R.drawable.ui_bookmark_saved:R.drawable.ui_bookmark,saved?RED:TEXT,22);button.setContentDescription(saved?"นำออกจากรายการโปรด":"เก็บในรายการโปรด");button.setEnabled(favorites!=null&&!FavoriteStore.key(id).isEmpty());}
 private void toggleFavorite(Protocol.Item item){if(favorites==null)return;try{boolean saved=favorites.toggle(item);savedItems=favorites.items();browseAdapter.notifyDataSetChanged();Toast.makeText(this,saved?"เก็บในรายการโปรดแล้ว":"นำออกจากรายการโปรดแล้ว",Toast.LENGTH_SHORT).show();}catch(Exception e){Toast.makeText(this,"บันทึกรายการโปรดไม่ได้ กรุณาลองใหม่",Toast.LENGTH_LONG).show();}}
 private String filesSegment="";
 private boolean hasActiveJobs(){if(service==null)return false;for(EngineService.Download d:service.downloads)if(!d.complete)return true;return service.state.equals("DOWNLOADING")||service.state.equals("VARIANT")||service.state.equals("SAVING");}
 private void renderFiles(){
  if(filesSegment.isEmpty())filesSegment=hasActiveJobs()?"active":"files";
  LinearLayout head=row();head.setPadding(0,dp(8),0,dp(8));TextView title=text("ดาวน์โหลด",24,TEXT);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);head.addView(title,new LinearLayout.LayoutParams(0,-2,1));
  Button folder=button("",false);AppIcons.apply(folder,R.drawable.ui_folder,TEXT,22);folder.setContentDescription("เปิดโฟลเดอร์ Download/rin23");head.addView(folder,new LinearLayout.LayoutParams(dp(48),dp(48)));folder.setOnClickListener(v->openDownloads());
  Button imp=button("",false);AppIcons.apply(imp,R.drawable.ui_import,TEXT,22);imp.setContentDescription("นำเข้าไฟล์จากเครื่อง");head.addView(imp,new LinearLayout.LayoutParams(dp(48),dp(48)));imp.setOnClickListener(v->pickLocalFile());importButton=imp;
  results.addView(head);
  LinearLayout seg=row();seg.setPadding(0,dp(4),0,dp(12));
  Button activeTab=button("กำลังดาวน์โหลด",false),filesTab=button("ไฟล์ที่ดาวน์โหลด",false);
  for(Button b:new Button[]{activeTab,filesTab}){b.setTextSize(13);b.setMinHeight(dp(48));}
  LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(0,dp(48),1);LinearLayout.LayoutParams flp=new LinearLayout.LayoutParams(0,dp(48),1);flp.leftMargin=dp(8);
  seg.addView(activeTab,alp);seg.addView(filesTab,flp);results.addView(seg);
  final boolean active="active".equals(filesSegment);
  activeTab.setBackground(round(active?PRIMARY:PANEL,16));activeTab.setTextColor(active?PRIMARY_TEXT:MUTED);
  filesTab.setBackground(round(active?PANEL:PRIMARY,16));filesTab.setTextColor(active?MUTED:PRIMARY_TEXT);
  activeTab.setOnClickListener(v->{filesSegment="active";renderList();});
  filesTab.setOnClickListener(v->{filesSegment="files";renderList();});
  if(!active){
   LinearLayout searchRow=row();LinearLayout.LayoutParams srp=new LinearLayout.LayoutParams(-1,dp(48));srp.bottomMargin=dp(12);searchRow.setBackground(round(ALT,16));searchRow.setPadding(dp(4),0,dp(4),0);
   searchRow.addView(AppIcons.view(this,R.drawable.ui_file_search,MUTED,20),new LinearLayout.LayoutParams(dp(44),dp(48)));
   fileQuery=new EditText(this);fileQuery.setSingleLine(true);fileQuery.setTextSize(14);fileQuery.setTextColor(TEXT);fileQuery.setHintTextColor(MUTED);fileQuery.setHint("ค้นหาชื่อไฟล์ที่ดาวน์โหลด…");fileQuery.setBackground(null);
   if(fileFilter!=null&&!fileFilter.isEmpty())fileQuery.setText(fileFilter);
   searchRow.addView(fileQuery,new LinearLayout.LayoutParams(0,dp(48),1));
   Button clearFiles=button("",false);AppIcons.apply(clearFiles,R.drawable.ui_clear_search,MUTED,20);clearFiles.setContentDescription("ล้างคำค้นไฟล์");searchRow.addView(clearFiles,new LinearLayout.LayoutParams(dp(48),dp(48)));clearFiles.setOnClickListener(v->{fileQuery.setText("");fileFilter="";renderFileRows();});
   fileQuery.addTextChangedListener(new TextWatcher(){public void beforeTextChanged(CharSequence c,int a,int b,int d){}public void onTextChanged(CharSequence c,int a,int b,int d){}public void afterTextChanged(Editable e){fileFilter=e.toString();if(tab.equals("files")&&fileResults!=null)renderFileRows();}});
   results.addView(searchRow,srp);
  }
  fileResults=column();results.addView(fileResults);
  if(active)renderJobRows();else renderFileRows();
 }
 private void renderFileRows(){
  if(service==null)return;fileResults.removeAllViews();
  int matches=0;
  for(EngineService.Download d:service.downloads){if(!d.complete)continue;if(!FileSearch.matches(d.name,fileFilter))continue;matches++;
   LinearLayout c=card();
   LinearLayout line=row();
   line.addView(AppIcons.view(this,R.drawable.ui_folder,MUTED,24),new LinearLayout.LayoutParams(dp(24),dp(24)));line.addView(space(12));
   TextView name=text(d.name,16,TEXT);name.setTypeface(Typeface.DEFAULT,Typeface.BOLD);name.setMaxLines(2);line.addView(name,new LinearLayout.LayoutParams(0,-2,1));
   Button delete=button("",false);AppIcons.apply(delete,R.drawable.ui_trash,RED,22);delete.setContentDescription("ลบไฟล์");line.addView(delete,new LinearLayout.LayoutParams(dp(48),dp(48)));
   delete.setOnClickListener(v->new AlertDialog.Builder(this).setTitle("ลบไฟล์นี้ถาวร?").setMessage(d.name+"\n\nไฟล์จะถูกลบจาก Download/rin23").setNegativeButton("ยกเลิก",null).setPositiveButton("ลบไฟล์",(dialog,which)->service.deleteDownload(d)).show());
   c.addView(line);
   TextView size=text("ขนาดไฟล์ • "+TransferMeter.bytes(d.size),12,MUTED);size.setPadding(dp(36),dp(6),0,0);c.addView(size);
   Button open=button("เปิดด้วย Minecraft",true);AppIcons.apply(open,R.drawable.ui_cube,PRIMARY_TEXT,18);LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(-1,dp(48));op.topMargin=dp(12);c.addView(open,op);open.setOnClickListener(v->openPack(d));
   fileResults.addView(c);
  }
  TextView summary=text(fileFilter.isEmpty()?"ไฟล์ที่ดาวน์โหลดแล้ว "+matches+" ไฟล์":"พบ "+matches+" ไฟล์",12,MUTED);summary.setPadding(0,dp(4),0,dp(8));fileResults.addView(summary);
  if(matches==0){LinearLayout empty=card();empty.addView(text(service.downloads.isEmpty()?"ยังไม่มีไฟล์ที่ดาวน์โหลด":"ไม่พบไฟล์ที่ค้นหา",16,TEXT));TextView help=text(service.downloads.isEmpty()?"ไฟล์ที่ดาวน์โหลดสำเร็จจะแสดงที่นี่":"ลองใช้ชื่อบางส่วน หรือล้างคำค้น",13,MUTED);help.setPadding(0,dp(10),0,0);empty.addView(help);fileResults.addView(empty);}
 }
 private void renderJobRows(){
  if(service==null)return;
  int active=0;
  for(EngineService.Download d:service.downloads){if(d.complete)continue;active++;LinearLayout c=card();
   TextView name=text(d.name,16,TEXT);name.setTypeface(Typeface.DEFAULT,Typeface.BOLD);name.setMaxLines(2);c.addView(name);
   String stage=service.state.equals("DOWNLOADING")||service.state.equals("VARIANT")||service.state.equals("SAVING")?"กำลังดาวน์โหลด":"กำลังเตรียมดาวน์โหลด";
   TextView status=text(stage,14,TEXT);status.setPadding(0,dp(8),0,0);c.addView(status);
   int pct=service.downloadPercent;ProgressBar bar=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);bar.setMax(100);bar.setProgress(Math.max(0,Math.min(100,pct)));bar.setProgressTintList(android.content.res.ColorStateList.valueOf(PRIMARY));LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(8));bp.topMargin=dp(8);c.addView(bar,bp);
   String sizeLine=(pct>=0?pct+"% • ":"")+TransferMeter.bytes(service.downloadedBytes)+" / "+TransferMeter.bytes(service.downloadTotal);
   TextView sizes=text(sizeLine,12,MUTED);sizes.setPadding(0,dp(6),0,0);c.addView(sizes);
   fileResults.addView(c);}
  if(active==0){LinearLayout empty=card();empty.addView(text("ไม่มีงานที่กำลังดำเนินการ",16,TEXT));TextView help=text("เริ่มดาวน์โหลดจากหน้าหลัก หรือดูไฟล์ที่ได้แล้วในแท็บถัดไป",13,MUTED);help.setPadding(0,dp(10),0,0);empty.addView(help);fileResults.addView(empty);}
 }
 private void renderSettings(){section("ตั้งค่า");
  sectionLabel("การแสดงผล");
  LinearLayout display=card();
  String themeName=themeLabel();String sortName=latest?"ใหม่ล่าสุด":"ค่าเริ่มต้น";
  settingRow(display,R.drawable.ui_display,"ธีม","ปัจจุบัน: "+themeName,this::themeDialog);
  divider(display);
  settingRow(display,R.drawable.ui_sort,"การเรียงผลงาน","ปัจจุบัน: "+sortName,this::sortDialog);
  results.addView(display);
  sectionLabel("คอนเทนต์และไฟล์");
  LinearLayout contentGroup=card();
  settingRow(contentGroup,R.drawable.ui_folder,"ที่จัดเก็บไฟล์","Download/rin23",this::openDownloads);
  divider(contentGroup);
  settingRow(contentGroup,R.drawable.ui_bookmark_saved,"รายการโปรด","ผลงานที่บันทึกไว้",()->{tab="favorites";lastSignature="";changed();});
  results.addView(contentGroup);
  sectionLabel("ชุมชนและการสนับสนุน");
  LinearLayout community=card();
  settingRow(community,R.drawable.ui_community,"เข้าร่วม Discord","พูดคุยและติดตามข่าวสาร Rin23",()->{try{startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse("https://discord.gg/FmUBCt7u5g")));}catch(ActivityNotFoundException e){Toast.makeText(this,"ไม่พบแอปสำหรับเปิดลิงก์",Toast.LENGTH_LONG).show();}});
  divider(community);
  settingRow(community,R.drawable.ui_heart,"สนับสนุนผู้พัฒนา","บริจาคโดยสมัครใจด้วยซองอั่งเปา",()->startActivity(new Intent(this,DonationActivity.class)));
  results.addView(community);
  sectionLabel("เครื่องมือวิเคราะห์");
  LinearLayout tools=card();
  settingRow(tools,R.drawable.ui_info,"ดีบักเทอร์มินัล","ดู คัดลอก และล้าง Log การทำงาน",()->startActivity(new Intent(this,DebugActivity.class)));
  results.addView(tools);
  sectionLabel("แอป");
  LinearLayout app=card();
  settingRow(app,R.drawable.ui_info,"เกี่ยวกับ Rin23","เวอร์ชันและข้อมูลแอป",this::showAbout);
  divider(app);
  settingRow(app,R.drawable.ui_power,"ปิดแอป","หยุดงานเบื้องหลังทั้งหมด",()->new AlertDialog.Builder(this).setTitle("ปิด Rin23?").setMessage("งานดาวน์โหลดที่กำลังทำอยู่จะหยุดลง").setNegativeButton("ยกเลิก",null).setPositiveButton("ปิดแอป",(d,w)->{service.shutdown();finish();}).show());
  results.addView(app);
  TextView version=text("Rin23 "+AppVersion.NAME+" • com.rin23.app",12,MUTED);version.setGravity(Gravity.CENTER);version.setPadding(0,dp(16),0,dp(8));results.addView(version);
 }
 private void sectionLabel(String title){TextView t=text(title,13,MUTED);t.setPadding(0,dp(20),0,dp(8));results.addView(t);}
 private void divider(LinearLayout parent){View rule=new View(this);rule.setBackgroundColor(BORDER);LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,dp(1));lp.leftMargin=dp(54);parent.addView(rule,lp);}
 private String themeLabel(){String mode=getSharedPreferences("appearance",0).getString("mode",null);if("light".equals(mode))return "สว่าง";if("dark".equals(mode))return "มืด";return "ตามระบบ";}
 private void themeDialog(){String[] names={"ตามระบบ","มืด","สว่าง"};String[] keys={"system","dark","light"};int current=0;for(int i=0;i<keys.length;i++)if(keys[i].equals(getSharedPreferences("appearance",0).getString("mode","system")))current=i;new AlertDialog.Builder(this).setTitle("ธีม").setSingleChoiceItems(names,current,(d,w)->{setThemeMode(keys[w]);d.dismiss();}).setNegativeButton("ยกเลิก",null).show();}
 private void sortDialog(){String[] names={"ใหม่ล่าสุด","ค่าเริ่มต้น","ตรงคำค้นมากที่สุด"};int current=relevance?2:(latest?0:1);new AlertDialog.Builder(this).setTitle("การเรียงผลงาน").setSingleChoiceItems(names,current,(d,w)->{if(w==0){latest=true;relevance=false;}else if(w==1){latest=false;relevance=false;}else{latest=false;relevance=true;}getPreferences(0).edit().putBoolean("latest",latest).putBoolean("relevance",relevance).apply();d.dismiss();doSearch();}).setNegativeButton("ยกเลิก",null).show();}
 private void settingRow(LinearLayout parent,int icon,String title,String subtitle,Runnable action){LinearLayout line=row();line.setPadding(0,dp(16),0,dp(16));line.setMinimumHeight(dp(68));FrameLayout tile=new FrameLayout(this);tile.setBackground(round(SOFT,12));ImageView image=AppIcons.view(this,icon,RED,22);tile.addView(image,new FrameLayout.LayoutParams(dp(22),dp(22),Gravity.CENTER));line.addView(tile,new LinearLayout.LayoutParams(dp(42),dp(42)));line.addView(space(12));LinearLayout copy=column();copy.addView(text(title,14,TEXT));TextView sub=text(subtitle,11,MUTED);sub.setPadding(0,dp(4),0,0);copy.addView(sub);line.addView(copy,new LinearLayout.LayoutParams(0,-2,1));if(action!=null){line.setBackground(new android.graphics.drawable.RippleDrawable(android.content.res.ColorStateList.valueOf(palette.light?0x12000000:0x15ffffff),null,null));ImageView arrow=AppIcons.view(this,R.drawable.ui_external,MUTED,18);line.addView(arrow,new LinearLayout.LayoutParams(dp(18),dp(18)));line.setOnClickListener(v->action.run());line.setFocusable(true);line.setContentDescription(title+" "+subtitle);}parent.addView(line);}
 private void section(String title){LinearLayout line=row();TextView t=text(title,24,TEXT);t.setTypeface(Typeface.DEFAULT,Typeface.BOLD);line.addView(t);View rule=new View(this);rule.setBackgroundColor(BORDER);LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(0,dp(1),1);rp.leftMargin=dp(14);line.addView(rule,rp);line.setPadding(0,dp(17),0,dp(12));results.addView(line);}
 private String rating(Protocol.Item item){return item.rating>=0?" • "+String.format(Locale.ROOT,"%.1f",item.rating):"";}
 private ImageView cover(String url){ImageView image=new ImageView(this){@Override protected void onMeasure(int w,int h){int width=View.MeasureSpec.getSize(w);if(width<=0)width=dp(160);super.onMeasure(View.MeasureSpec.makeMeasureSpec(width,View.MeasureSpec.EXACTLY),View.MeasureSpec.makeMeasureSpec(width*9/16,View.MeasureSpec.EXACTLY));}};image.setLayoutParams(new LinearLayout.LayoutParams(-1,-2));image.setBackgroundColor(SOFT);image.setImageResource(R.drawable.rin_icon);image.setScaleType(ImageView.ScaleType.CENTER_CROP);image.setContentDescription("รูปปกผลงาน");images.load(url,image);return image;}
 private void showDetails(Protocol.Item item){startActivity(new Intent(this,DetailsActivity.class).putExtra("id",item.id).putExtra("title",item.title));}
 private String typeLabel(String s){switch(s){case "Addon":return "แอดออน";case "World":case "WorldTemplate":return "โลก";case "SkinPack":return "สกิน";case "TexturePack":case "ResourcePack":return "เท็กซ์เจอร์";default:return s;}}
 private void empty(String heading,String desc){LinearLayout c=card();c.setPadding(dp(20),dp(28),dp(20),dp(28));c.addView(text(heading,21,TEXT));TextView t=text(desc,13,MUTED);t.setPadding(0,dp(12),0,0);t.setLineSpacing(dp(4),1);c.addView(t);results.addView(c);}
 private void openPack(EngineService.Download d){
  try{
   Uri source=Uri.parse(d.uri);
   try(android.os.ParcelFileDescriptor check=getContentResolver().openFileDescriptor(source,"r")){if(check==null)throw new java.io.FileNotFoundException();}
   Uri pack=PackProvider.share(this,d.uri,d.name);
   Intent intent=new Intent(Intent.ACTION_VIEW).setPackage("com.mojang.minecraftpe");
   intent.setDataAndType(pack,PackProvider.mime(d.name));
   intent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
   intent.setClipData(ClipData.newRawUri(d.name,pack));
   android.content.pm.ResolveInfo handler=getPackageManager().resolveActivity(intent,android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);
   if(handler==null){intent.setDataAndType(pack,"application/zip");handler=getPackageManager().resolveActivity(intent,android.content.pm.PackageManager.MATCH_DEFAULT_ONLY);}
   if(handler!=null){intent.setComponent(new ComponentName(handler.activityInfo.packageName,handler.activityInfo.name));}
   else{
    // Some Minecraft versions omit matching content-URI filters. Deliver the
    // VIEW intent and file to the installed game's actual exported entry point.
    Intent launch=getPackageManager().getLaunchIntentForPackage("com.mojang.minecraftpe");
    if(launch==null)throw new ActivityNotFoundException();
    intent.setComponent(launch.getComponent());intent.setDataAndType(pack,PackProvider.mime(d.name));
   }
   startActivity(intent);
  }catch(ActivityNotFoundException e){new AlertDialog.Builder(this).setMessage("ไม่พบ Minecraft ที่เปิดใช้งานอยู่ กรุณาติดตั้งหรือเปิดใช้งาน Minecraft ในโปรไฟล์เดียวกับ Rin23").setPositiveButton("ตกลง",null).show();}
  catch(Exception e){new AlertDialog.Builder(this).setMessage("ส่งไฟล์เข้า Minecraft ไม่สำเร็จ ไฟล์อาจถูกย้ายหรือลบ หรือเกมไม่อนุญาตให้นำเข้า\n\n"+e.getClass().getSimpleName()).setPositiveButton("ตกลง",null).show();}
 }
 private void openDownloads(){try{Intent i=new Intent(Intent.ACTION_VIEW);i.setDataAndType(DocumentsContract.buildDocumentUri("com.android.externalstorage.documents","primary:Download/rin23"),"vnd.android.document/directory");i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);startActivity(i);}catch(Exception e){try{startActivity(new Intent("android.intent.action.VIEW_DOWNLOADS"));}catch(Exception ignored){Toast.makeText(this,"เปิดแอปจัดการไฟล์ แล้วไปที่ Download/rin23",Toast.LENGTH_LONG).show();}}}
 private void showAbout(){new AlertDialog.Builder(this).setTitle("เกี่ยวกับแอป").setMessage("Rin23 "+AppVersion.NAME+"\nเครื่องมือพื้นฐาน: Rin 1.0.0\n© 2026 Rin23. สามารถแจกจ่ายต่อได้โดยอิสระ แต่ห้ามจำหน่าย\n\nแอปนี้ฟรีโดยสมบูรณ์ หากคุณจ่ายเงินซื้อ คุณถูกหลอกแล้ว 555+\n\nบันทึกไฟล์: Download/rin23\nไม่มีระบบชำระเงินเพื่อปลดล็อกฟีเจอร์ มีช่องบริจาคโดยสมัครใจ\n\nไม่มีส่วนเกี่ยวข้องกับ Mojang หรือ Microsoft").setPositiveButton("ตกลง",null).show();}
 private LinearLayout column(){LinearLayout l=new LinearLayout(this);l.setOrientation(1);return l;}
 private LinearLayout row(){LinearLayout l=new LinearLayout(this);l.setOrientation(0);l.setGravity(Gravity.CENTER_VERTICAL);return l;}
 private LinearLayout card(){LinearLayout l=column();l.setBackground(round(PANEL,16));l.setPadding(dp(17),dp(16),dp(17),dp(16));LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.bottomMargin=dp(12);l.setLayoutParams(lp);return l;}
 private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextSize(size);t.setTextColor(color);t.setFontFeatureSettings("kern");return t;}
 private Button button(String s,boolean primary){Button b=new Button(this);b.setText(s);b.setTextSize(13);b.setAllCaps(false);b.setMinHeight(0);b.setMinimumHeight(0);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(dp(12),dp(4),dp(12),dp(4));b.setTextColor(new android.content.res.ColorStateList(new int[][]{new int[]{-android.R.attr.state_enabled},new int[]{}},new int[]{primary?ON_ACCENT:MUTED,primary?ON_ACCENT:TEXT}));b.setBackground(round(primary?RED:PANEL,12));b.setStateListAnimator(null);AppIcons.ripple(b,round(primary?RED:PANEL,14));return b;}
 private GradientDrawable round(int color,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));if(color==PANEL)d.setStroke(dp(1),BORDER);return d;}
 private View space(int width){View v=new View(this);v.setLayoutParams(new LinearLayout.LayoutParams(dp(width),1));return v;}
 private LinearLayout.LayoutParams weighted(){return new LinearLayout.LayoutParams(0,dp(44),1);}
 private int dp(float n){return Math.round(n*getResources().getDisplayMetrics().density);}
 @Override protected void onSaveInstanceState(Bundle out){super.onSaveInstanceState(out);if(query==null||browser==null||scroller==null)return;out.putString("screen",tab);out.putString("category",filter);out.putBoolean("searching",showingSearch);out.putString("query",query.getText().toString());out.putString("fileQuery",fileQuery==null?"":fileQuery.getText().toString());if(tab.equals("home")||tab.equals("favorites"))browsePositions.put(tab,browser.onSaveInstanceState());for(String key:browsePositions.keySet())out.putParcelable("position_"+key,browsePositions.get(key));out.putInt("scroll",scroller.getScrollY());}
 @Override protected void onNewIntent(Intent intent){super.onNewIntent(intent);setIntent(intent);if("files".equals(intent.getStringExtra("tab"))){tab="files";lastSignature="";if(service!=null)changed();}}
 @Override protected void onStart(){super.onStart();if(favorites!=null){savedItems=favorites.items();lastSignature="";browseAdapter.notifyDataSetChanged();}if(service!=null)service.observe(this);}
 @Override protected void onStop(){if(service!=null)service.unobserve(this);super.onStop();}
 @Override protected void onDestroy(){if(service!=null)service.unobserve(this);if(bound){unbindService(connection);bound=false;}if(images!=null)images.close();super.onDestroy();}
}
