package personal.reel.tv.test;
import android.app.*;
import android.os.*;
import android.view.*;
import android.view.inputmethod.*;
import android.widget.*;
import android.graphics.drawable.*;
import android.webkit.*;
import android.net.Uri;
import java.net.*;
import java.io.*;
import java.util.concurrent.*;
import org.json.*;
import java.util.*;
import java.util.regex.*;

public class Main extends Activity {
 final String cine="https://cinejoy.pk/", look="https://www.lookmovie2.to/";
 final int mint=0xffffffff, dark=0xff0a0a0c;
 FrameLayout root;
 ScrollView home;
 LinearLayout list;
 EditText query;
 WebView web;
 View cursor,full;
 WebChromeClient.CustomViewCallback exit;
 int x,y,epoch;
 boolean held; View previousFocus;
 ExecutorService pool=Executors.newFixedThreadPool(2);
 int dp(int n){return Math.round(n*getResources().getDisplayMetrics().density);}
 GradientDrawable box(int c,int r){GradientDrawable b=new GradientDrawable();b.setColor(c);b.setCornerRadius(dp(r));return b;}
 TextView label(String t,int s,int color){
  TextView v=new TextView(this);v.setText(t);v.setTextColor(color);v.setTextSize(s);v.setPadding(0,dp(6),0,dp(6));list.addView(v);return v;
 }
 Button button(LinearLayout parent,String t,Runnable action){
  Button b=new Button(this);b.setText(t);b.setTextSize(16);b.setAllCaps(false);b.setSingleLine();b.setTextColor(-1);b.setBackground(box(0xff25252b,10));
  b.setOnFocusChangeListener((v,f)->{b.setBackground(box(f?mint:0xff25252b,10));b.setTextColor(f?dark:-1);});
  b.setOnClickListener(v->action.run());
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(parent.getOrientation()==LinearLayout.VERTICAL?-1:0,dp(48),parent.getOrientation()==LinearLayout.VERTICAL?0:1);p.setMargins(0,dp(4),dp(8),dp(4));parent.addView(b,p);return b;
 }
 public void onCreate(Bundle state){
  super.onCreate(state);root=new FrameLayout(this);root.setBackgroundColor(dark);setContentView(root);
  home=new ScrollView(this);root.addView(home);list=new LinearLayout(this);list.setOrientation(1);list.setPadding(dp(32),dp(9),dp(26),dp(40));home.addView(list);
  LinearLayout row=new LinearLayout(this);row.setGravity(Gravity.CENTER_VERTICAL);list.addView(row);
  TextView logo=text("R E E L",22,red);logo.setTypeface(null,1);row.addView(logo,dp(105),-2);
  query=new EditText(this);query.setHint("Search movies or shows");query.setTextSize(16);query.setSingleLine();query.setImeOptions(EditorInfo.IME_ACTION_SEARCH);
  query.setOnEditorActionListener((v,a,e)->{search();return true;});row.addView(query,new LinearLayout.LayoutParams(0,dp(52),2));
  button(row,"Search",this::search);button(row,"Home",this::netflix);button(row,"Cricket",this::sports);
  button(row,"Sri Lanka",()->charts(0));button(row,"USA",()->charts(1));
  privacy=button(row,"Privacy",this::settings);netflix();row.getChildAt(3).requestFocus();
 }
 String fetch(String url)throws Exception{
  HttpURLConnection c=(HttpURLConnection)new URL(url).openConnection();
  c.setConnectTimeout(9000);c.setReadTimeout(15000);c.setRequestProperty("Accept-Language","en-US");
  try(Reader reader=new InputStreamReader(c.getInputStream(),"UTF-8")){
   char[] buf=new char[8192];StringBuilder out=new StringBuilder();int n;
   while((n=reader.read(buf))!=-1&&out.length()<4500000)out.append(buf,0,n);
   return out.toString();
  }finally{c.disconnect();}
 }
 String match(String html,String pattern)throws Exception{
  Matcher m=Pattern.compile(pattern,Pattern.DOTALL).matcher(html);
  if(!m.find())throw new IOException("Missing data");return m.group(1);
 }
 boolean browsing,fromChart;
 int region;
 final int red=0xffed233b;
 final ExecutorService pictures=Executors.newFixedThreadPool(4);
 final android.util.LruCache<String,android.graphics.Bitmap> cache=new android.util.LruCache<String,android.graphics.Bitmap>(12000000){
  protected int sizeOf(String k,android.graphics.Bitmap b){return b.getByteCount();}
 };
 final HashMap<String,String> art=new HashMap<>();
 String seriesPoster="";
 String chosen="",cover="",currentTitle="",currentArt="";
 void image(ImageView iv,String url){
  iv.setTag(url);iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
  if(url.isEmpty())return;
  android.graphics.Bitmap hit=cache.get(url);if(hit!=null){iv.setImageBitmap(hit);return;}
  pictures.execute(()->{
   try{
    if(cache.get(url)==null){
     URL u=new URL(url);String host=u.getHost();
     if(!u.getProtocol().equals("https")||!(host.endsWith(".nflxso.net")||host.endsWith(".nflximg.net")||host.equals("www.lookmovie2.to")||host.equals("image.tmdb.org")||host.equals("cinejoy.pk")))return;
     HttpURLConnection c=(HttpURLConnection)u.openConnection();c.setConnectTimeout(5500);c.setReadTimeout(9000);
     try(InputStream in=c.getInputStream()){
      android.graphics.Bitmap bmp=android.graphics.BitmapFactory.decodeStream(in);
      if(bmp!=null)cache.put(url,bmp);
     }finally{c.disconnect();}
    }
    runOnUiThread(()->{if(url.equals(iv.getTag())&&iv.isAttachedToWindow())iv.setImageBitmap(cache.get(url));});
   }catch(Exception ignored){}
  });
 }
 TextView text(String value,int size,int color){
  TextView t=new TextView(this);t.setText(value);t.setTextSize(size);t.setTextColor(color);
  t.setTypeface(android.graphics.Typeface.create("sans-serif-medium",0));return t;
 }
 LinearLayout shelf(String title){
  TextView h=label(title,18,-1);h.setTypeface(null,1);h.setPadding(0,dp(12),0,dp(3));
  HorizontalScrollView scroll=new HorizontalScrollView(this);scroll.setHorizontalScrollBarEnabled(false);
  LinearLayout row=new LinearLayout(this);scroll.addView(row);list.addView(scroll);
  row.setTag(h);return row;
 }
 void frame(View v,Runnable click){
  v.setFocusable(true);v.setClickable(true);v.setOnClickListener(x->click.run());
  v.setOnFocusChangeListener((x,f)->{
   GradientDrawable border=box(0,5);border.setStroke(dp(3),f?-1:0);
   x.setForeground(border);x.setAlpha(f?1f:.92f);
  });
 }
 void card(LinearLayout row,int rank,String title,String url,int progress,Runnable action){
  FrameLayout tile=new FrameLayout(this);tile.setContentDescription(title);frame(tile,action);
  int width=progress>=0?215:143,height=progress>=0?106:165;
  LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(dp(width),dp(height));lp.setMargins(0,dp(3),dp(10),dp(3));row.addView(tile,lp);
  tile.setBackground(new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{0xff363947,0xff16171c}));
  ImageView poster=new ImageView(this);tile.addView(poster,-1,-1);image(poster,url);
  View tint=new View(this);tint.setBackground(new GradientDrawable(GradientDrawable.Orientation.TOP_BOTTOM,new int[]{0,0x18000000,0xff000000}));tile.addView(tint,-1,-1);
  if(rank>0){
   TextView num=text(" "+rank+" ",15,-1);num.setBackgroundColor(red);num.setGravity(Gravity.CENTER);
   tile.addView(num,new FrameLayout.LayoutParams(dp(30),dp(26),Gravity.TOP|Gravity.RIGHT));
  }
  TextView label=text(title,14,-1);label.setMaxLines(3);label.setEllipsize(android.text.TextUtils.TruncateAt.END);
  label.setPadding(dp(9),0,dp(8),dp(10));label.setShadowLayer(3,0,1,0xff000000);
  tile.addView(label,new FrameLayout.LayoutParams(-1,-2,Gravity.BOTTOM));
  if(progress>=0){
   View track=new View(this);track.setBackgroundColor(0xff65656b);tile.addView(track,new FrameLayout.LayoutParams(-1,dp(4),Gravity.BOTTOM));
   View bar=new View(this);bar.setBackgroundColor(red);tile.addView(bar,new FrameLayout.LayoutParams(dp(Math.max(3,width*progress/100)),dp(4),Gravity.BOTTOM));
  }
 }
 void choose(String title,String poster){
  chosen=title.replaceFirst("(?i): (Season [0-9]+.*|Limited Series|Part [0-9]+.*|Miniseries)$","");
  cover=poster;query.setText(chosen);search();fromChart=true;
 }
 void netflix(){charts(region);}
 void charts(int country){
  releaseShow();stopCatalog();int id=++epoch;browsing=true;fromChart=false;
  region=country;
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(query.getWindowToken(),0);
  list.removeViews(1,list.getChildCount()-1);
  FrameLayout hero=new FrameLayout(this);list.addView(hero,-1,dp(186));
  hero.setBackgroundColor(0xff1b1c21);
  ImageView back=new ImageView(this);hero.addView(back,new FrameLayout.LayoutParams(dp(550),-1,Gravity.RIGHT));
  View shade=new View(this);shade.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,new int[]{dark,0xff0a0a0c,0xaa0a0a0c,0,0}));hero.addView(shade,-1,-1);
  LinearLayout info=new LinearLayout(this);info.setOrientation(1);info.setGravity(Gravity.CENTER_VERTICAL);info.setPadding(dp(18),0,0,0);hero.addView(info,dp(420),-1);
  TextView badge=text(country==0?"NETFLIX    /    SRI LANKA":"NETFLIX    /    UNITED STATES",13,0xffff5262);info.addView(badge);
  TextView title=text("Loading today’s picks…",31,-1);title.setTypeface(null,1);title.setMaxLines(2);info.addView(title);
  TextView sub=text("",14,0xffdddddf);sub.setMaxLines(3);sub.setEllipsize(android.text.TextUtils.TruncateAt.END);info.addView(sub);
  TextView cta=text("  ▶   Find sources  ",14,dark);cta.setBackground(box(-1,4));cta.setGravity(Gravity.CENTER);
  LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-2,dp(31));p.topMargin=dp(8);info.addView(cta,p);cta.setVisibility(View.INVISIBLE);
  historyRow();
  int[] sections=country==0?new int[]{0,1,2}:new int[]{1,2,3,4};
  for(int section:sections){
   String name=new String[]{"Trending now","Top 10 movies","Top 10 shows","Daily movies","Daily shows"}[section];
   LinearLayout row=shelf(name+"    ·    Loading…");
   TextView status=(TextView)row.getTag();
   boolean featured=section==sections[0];
   pool.execute(()->{
    ArrayList<String> titles=new ArrayList<>(),urls=new ArrayList<>();
    String date=country==0?"Sri Lanka":"United States",wide="",summary="";
   try{
    if(section>=3){
     String page=fetch("https://www.whats-on-netflix.com/most-popular/");
     int start=page.indexOf("id=\"won-mp-country-US\"");
     String us=page.substring(start);
     date=match(us,"United States top 10 [^A-Za-z]+([^<]+)")+"   ·   What's on Netflix";
     String block=us.substring(us.indexOf(section==3?"aria-label=\"Movies\"":"aria-label=\"TV series\""));
     Matcher m=Pattern.compile("data-won-mp-trend-title=\"([^\"]+)\"").matcher(block.substring(0,block.indexOf("</table>")));
     while(m.find()&&titles.size()<10)titles.add(android.text.Html.fromHtml(m.group(1),0).toString());
    }else{
    String page=fetch(section==0?"https://www.netflix.com/lk/":"https://www.netflix.com/tudum/top10/"+(country==0?"sri-lanka":"united-states")+(section==2?"/tv":""));
    if(!match(page,"<title[^>]*>(.*?)</title>").contains(date))throw new IOException();
    if(section!=0)date="Week   "+match(page,"filters-week-select-selected.>([^<]+)");
    Matcher m=Pattern.compile(section==0?"top-10-element-[0-9]+.{0,2500}?</span>([^<]+)</div>":"top10-table-row-title.{0,2500}?<button>([^<]+)</button>",Pattern.DOTALL).matcher(page);
    while(m.find()&&titles.size()<10){
      titles.add(android.text.Html.fromHtml(m.group(1),0).toString());
      try{
       urls.add(match(m.group(),section==0?"url[(]([^)]+)[)]":"src=\"([^\"]+)").replace("&amp;","&"));
      }catch(Exception e){urls.add("");}
     }
     if(section==0&&!titles.isEmpty()){
      int ix=page.lastIndexOf(urls.get(0));
      if(ix>=0){
       String meta=page.substring(ix,Math.min(ix+4000,page.length()));
       wide=match(meta,"BILLBOARD.{0,900}?\\\"url\\\":\\\"([^\\\"]+)");
       summary=match(meta,"shortSynopsis\\\":\\\"([^\\\"]+)").replace("\\'","'");
      }
     }
    }
   }catch(Exception e){android.util.Log.w("Reel","Chart unavailable "+e.getClass().getSimpleName());}
   String period=date,wall=wide,desc=summary;
   runOnUiThread(()->{
    if(id!=epoch)return;
    status.setText(name+"    ·    "+(titles.isEmpty()?"Unavailable":period));
    if(titles.isEmpty()){
     button(row,"Reload lists",this::netflix).setLayoutParams(new LinearLayout.LayoutParams(dp(170),dp(46)));
     if(featured)title.setText("Browse the charts below");return;
    }
    if(featured){
     String first=titles.get(0),pic=urls.get(0);
     title.setText(first);sub.setText(desc.isEmpty()?"#1    •    "+name:desc);
     image(back,wall.isEmpty()?pic:wall);cta.setVisibility(View.VISIBLE);frame(hero,()->choose(first,pic));
    }
    for(int i=0;i<titles.size();i++){
     String t=titles.get(i),u=i<urls.size()?urls.get(i):art.getOrDefault(t,"");
     if(!u.isEmpty())art.put(t,u);
     card(row,i+1,t,u,-1,()->choose(t,u));
    }
   });
   });
  }
  home.scrollTo(0,0);
 }
 JSONArray history(){
  try{return new JSONArray(getPreferences(0).getString("recent","[]"));}catch(Exception e){return new JSONArray();}
 }
 void historyRow(){
  JSONArray recent=history();if(recent.length()==0)return;
  LinearLayout row=shelf("Continue watching");
  for(int i=0;i<recent.length();i++){
   JSONObject o=recent.optJSONObject(i);if(o==null)continue;
   String u=o.optString("url"),name=o.optString("title"),poster=o.optString("poster");
   card(row,0,"▶  "+name,poster,o.optInt("progress"),()->{
    if(!u.startsWith(cine)&&!u.startsWith(look))return;
    open(u);currentTitle=name;currentArt=poster;
   });
   row.getChildAt(row.getChildCount()-1).setOnLongClickListener(view->{
    JSONArray kept=new JSONArray();
    for(int k=0;k<recent.length();k++)if(recent.optJSONObject(k)!=o)kept.put(recent.optJSONObject(k));
    getPreferences(0).edit().putString("recent",kept.toString()).apply();netflix();toast("Removed from Continue watching");return true;
   });
  }
 }
 final ExecutorService reports=Executors.newSingleThreadExecutor();
 boolean foreground;
 long since;
 Button privacy;
 void settings(){
  boolean enabled=getPreferences(0).getBoolean("analytics",false);
  new AlertDialog.Builder(this).setTitle("Optional analytics · "+(enabled?"On":"Off"))
   .setMessage("Share a random device ID, approximate country, active time and titles played with Reel TV for 30 days. No account required. Continue watching always stays on this TV.")
   .setPositiveButton("Allow",(d,i)->{
    if(!enabled){
     getPreferences(0).edit().putBoolean("analytics",true).putString("anon",UUID.randomUUID().toString()).apply();
     since=SystemClock.elapsedRealtime();report("visit","",0);
    }
   }).setNegativeButton("Turn off",(d,i)->getPreferences(0).edit().putBoolean("analytics",false).remove("anon").apply()).show();
 }
 void report(String kind,String title,int seconds){
  String token=getPreferences(0).getString("anon","");
  if(token.isEmpty()||reports.isShutdown())return;
  reports.execute(()->{
   if(!token.equals(getPreferences(0).getString("anon","")))return;
   HttpURLConnection c=null;
   try{
    byte[] body=new JSONObject().put("device",token).put("kind",kind).put("client","tv").put("title",title.substring(0,Math.min(150,title.length()))).put("seconds",seconds).toString().getBytes("UTF-8");
    c=(HttpURLConnection)new URL("https://reels-tv.pages.dev/api/event").openConnection();
    c.setInstanceFollowRedirects(false);c.setConnectTimeout(5000);c.setReadTimeout(5000);
    c.setRequestMethod("POST");c.setDoOutput(true);c.setFixedLengthStreamingMode(body.length);c.setRequestProperty("Content-Type","application/json");
    try(OutputStream out=c.getOutputStream()){out.write(body);}
    c.getResponseCode();
   }catch(Exception ignored){}finally{if(c!=null)c.disconnect();}
  });
 }
 void reportTime(){
  long now=SystemClock.elapsedRealtime();
  int elapsed=(int)((now-since)/1000);since=now;
  if(elapsed>0&&elapsed<=60)report("active","",elapsed);
 }
 final Runnable heartbeat=new Runnable(){public void run(){
  if(foreground){reportTime();root.postDelayed(this,30000);}
 }};
 void track(WebView owner,String url){
  int resume=0;JSONArray old=history();
  for(int i=0;i<old.length();i++)if(url.equals(old.optJSONObject(i).optString("url")))resume=old.optJSONObject(i).optInt("seconds");
  final int seek=resume;
  owner.postDelayed(new Runnable(){
   int last=-1,pending=0;String previous="";
   public void run(){
    if(web!=owner)return;
    owner.evaluateJavascript("(()=>{let v=[...document.querySelectorAll('video')].sort((a,b)=>b.clientWidth-a.clientWidth)[0];if(!v||!Number.isFinite(v.duration)||v.duration<60||v.readyState<1)return null;if(!v.reelSeek&&"+seek+">4&&v.currentTime<5&&v.duration>"+seek+"){v.reelSeek=true;v.currentTime="+seek+";return null}return [Math.floor(v.currentTime),Math.ceil(v.duration)]})()",r->{
     if(web!=owner)return;
     try{
      JSONArray a=new JSONArray(r);int seconds=a.getInt(0),duration=a.getInt(1);
      String token=getPreferences(0).getString("anon","");
      if(!foreground||!token.equals(previous)){pending=0;last=-1;}
      if(foreground&&!token.isEmpty()&&last>=0&&seconds>last&&seconds-last<=6){
       pending+=seconds-last;
       if(pending>=8){report("watch",currentTitle,pending);pending=0;}
      }
      previous=token;last=foreground?seconds:-1;
      if(seconds>=4){
       JSONArray recent=history(),next=new JSONArray();
       if(seconds<duration*.97)next.put(new JSONObject().put("title",currentTitle).put("poster",currentArt).put("url",url).put("seconds",seconds).put("progress",100*seconds/duration));
       for(int i=0;i<recent.length()&&next.length()<5;i++)if(!url.equals(recent.getJSONObject(i).getString("url")))next.put(recent.get(i));
       getPreferences(0).edit().putString("recent",next.toString()).apply();
      }
     }catch(Exception ignored){}
     owner.postDelayed(this,4000);
    });
   }
  },1800);
 }
 static class Episode{
  int season,number;String title,url;
  Episode(int s,int n,String t,String u){season=s;number=n;title=t;url=u;}
  String name(){return "S"+season+"  E"+number+"     "+title;}
 }
 ArrayList<Episode> series=new ArrayList<>();
 int selected=-1;
 String showName="";
 WebView cinePage;
 int cineRequest;
 void releaseShow(){
  cineRequest++;
  if(cinePage!=null){root.removeView(cinePage);cinePage.destroy();cinePage=null;}
 }
 void cinePicker(String url,String name){
  releaseShow();stopCatalog();showName=name;series.clear();selected=-1;
  WebView v=cinePage=new WebView(this);
  root.addView(v,0,new FrameLayout.LayoutParams(root.getWidth(),root.getHeight()));
  v.setAlpha(0);v.setFocusable(false);v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
  WebSettings cfg=v.getSettings();cfg.setJavaScriptEnabled(true);cfg.setDomStorageEnabled(true);cfg.setAllowFileAccess(false);cfg.setAllowContentAccess(false);
  v.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return !r.getUrl().toString().startsWith(cine);}
  });
  v.loadUrl(url);readSeason(0);
 }
 int totalSeasons;
 void readSeason(int desired){
  WebView v=cinePage;int request=++cineRequest;
  AlertDialog loading=new AlertDialog.Builder(this).setTitle(showName).setMessage(desired==0?"Loading seasons…":"Loading season "+desired+"…").setNegativeButton("Cancel",null).show();
  v.postDelayed(new Runnable(){
   int count;
   public void run(){
    if(cinePage!=v||cineRequest!=request||!loading.isShowing())return;
    String script="(()=>{let target="+desired+",body=document.body.innerText,buttons=[...document.querySelectorAll('button')],links=[...document.links].filter(a=>/^[/]watch[/]tv[/][0-9]+[/][0-9]+[/][0-9]+$/.test(a.pathname));if(!links.length)return null;let n=+(body.match(/Seasons?[^0-9]{1,6}([0-9]+)/i)||[])[1]||1;if(!target)return [n];let rows=links.filter(a=>+a.pathname.split('/')[4]===target);if(rows.length)return [n,...rows.map(a=>[a.pathname,a.innerText.trim().split(String.fromCharCode(10)).slice(0,2).join(' ')])];let re=/^(Season|Series) +[0-9]+$/i,opener=buttons.find(b=>re.test(b.innerText.trim()));let option=[...document.querySelectorAll('button,li,div,span,[role=option]')].find(b=>b.getClientRects().length&&re.test(b.innerText.trim())&&+b.innerText.trim().split(' ').pop()===target);if(option)option.click();else if(opener)opener.click();return null})()";
    v.evaluateJavascript(script,result->{
     if(cinePage!=v||cineRequest!=request||!loading.isShowing())return;
     try{
      JSONArray rows=new JSONArray(result);
      if(desired==0){totalSeasons=Math.min(200,rows.getInt(0));loading.dismiss();seasons();return;}
      ArrayList<Episode> found=new ArrayList<>();HashSet<Integer> unique=new HashSet<>();
      for(int i=1;i<rows.length();i++){
       JSONArray data=rows.getJSONArray(i);String path=data.getString(0);
       if(!path.matches("/watch/tv/[0-9]+/"+desired+"/[0-9]+"))continue;
       int number=Integer.parseInt(path.substring(path.lastIndexOf('/')+1));
       if(unique.add(number))found.add(new Episode(desired,number,data.getString(1).replaceFirst("^E[0-9]+ +",""),cine+path.substring(1)));
      }
      if(!found.isEmpty()){
       found.sort(Comparator.comparingInt(e->e.number));
       series.removeIf(e->e.season==desired&&selected<0);
       series.addAll(found);loading.dismiss();episodes(desired);return;
      }
     }catch(Exception ignored){}
     if(++count<(desired==0?40:12)){v.postDelayed(this,900);return;}
     loading.dismiss();toast("Could not load this season. Try the other source.");
     if(desired!=0)seasons();
    });
   }
  },200);
 }
 void showPicker(String url,String name){
  releaseShow();
  int id=++epoch;stopCatalog();
  AlertDialog loading=new AlertDialog.Builder(this).setTitle(name).setMessage("Loading seasons…").setNegativeButton("Cancel",null).show();
  pool.execute(()->{
   ArrayList<Episode> found=new ArrayList<>();
   try{
    String play=look+match(fetch(url),"href=\"/(shows/play/[a-zA-Z0-9_-]+)\"");
    String raw=match(fetch(play),"window[.]seasons='(.*?)';");
    JSONObject seasons=new JSONObject(new JSONArray("[\""+raw.replace("\\'","'")+"\"]").getString(0));
    for(Iterator<String> keys=seasons.keys();keys.hasNext();){
     String key=keys.next();JSONObject episodes=seasons.getJSONObject(key).getJSONObject("episodes");
     for(Iterator<String> es=episodes.keys();es.hasNext();){
      String n=es.next();JSONObject e=episodes.getJSONObject(n);
      int season=Integer.parseInt(key),num=Integer.parseInt(n);
      found.add(new Episode(season,num,e.optString("title",""),play+"#S"+season+"-E"+num+"-"+e.getInt("id_episode")));
     }
    }
   }catch(Exception e){android.util.Log.w("Reel","Episode list "+e.getClass().getSimpleName());}
   runOnUiThread(()->{
    if(!loading.isShowing()||isFinishing()||isDestroyed())return;
    loading.dismiss();if(id!=epoch)return;
    if(found.isEmpty()){toast("Episode list unavailable. Opening show.");open(url);return;}
    found.sort(Comparator.comparingInt((Episode e)->e.season).thenComparingInt(e->e.number));
    series=found;showName=name;selected=-1;
    seasons();
   });
  });
 }
 void seasons(){
  ArrayList<Integer> values=new ArrayList<>();ArrayList<String> labels=new ArrayList<>();
  if(cinePage!=null)for(int n=1;n<=totalSeasons;n++){values.add(n);labels.add("Season "+n);}
  else for(Episode e:series)if(!values.contains(e.season)){values.add(e.season);labels.add("Season "+e.season);}
  int pos=selected<0?0:values.indexOf(series.get(selected).season);
  new AlertDialog.Builder(this).setTitle(showName).setSingleChoiceItems(labels.toArray(new String[0]),pos,(d,i)->{d.dismiss();episodes(values.get(i));}).show();
 }
 void episodes(int season){
  ArrayList<String> labels=new ArrayList<>();ArrayList<Integer> indexes=new ArrayList<>();
  for(int i=0;i<series.size();i++)if(series.get(i).season==season){indexes.add(i);labels.add(series.get(i).name());}
  if(indexes.isEmpty()&&cinePage!=null){readSeason(season);return;}
  new AlertDialog.Builder(this).setTitle(showName+"   /   Season "+season)
    .setSingleChoiceItems(labels.toArray(new String[0]),Math.max(0,indexes.indexOf(selected)),(d,i)->{d.dismiss();playEpisode(indexes.get(i));})
    .setOnCancelListener(d->seasons()).show();
 }
 void adjacent(int direction){
  if(selected<0)return;
  int i=selected+direction;
  if(cinePage!=null&&(i<0||i>=series.size()||series.get(i).season!=series.get(selected).season)){
   int season=series.get(selected).season+direction;
   if(season>0&&season<=totalSeasons)episodes(season);else toast("No further episodes");
   return;
  }
  playEpisode(i);
 }
 void playEpisode(int i){

  if(i<0||i>=series.size()){toast("No further episodes");return;}
  if(web!=null)close();
  Episode e=series.get(i);open(e.url);currentArt=seriesPoster;currentTitle=showName+"   S"+e.season+" E"+e.number;selected=i;toast(e.name()+"   •   ↑ Seasons   •   Back for episodes");
 }
 WebView catalog;
 void stopCatalog(){
  if(catalog!=null){root.removeView(catalog);catalog.destroy();catalog=null;}
 }
 void cineResults(String s,int id,TextView header,LinearLayout group){
  stopCatalog();
  WebView v=catalog=new WebView(this);
  root.addView(v,0,new FrameLayout.LayoutParams(root.getWidth(),root.getHeight()));
  v.setAlpha(0);v.setFocusable(false);v.setImportantForAccessibility(View.IMPORTANT_FOR_ACCESSIBILITY_NO_HIDE_DESCENDANTS);
  WebSettings cfg=v.getSettings();cfg.setJavaScriptEnabled(true);cfg.setDomStorageEnabled(true);cfg.setAllowFileAccess(false);cfg.setAllowContentAccess(false);
  v.setWebViewClient(new WebViewClient(){
   public boolean shouldOverrideUrlLoading(WebView w,WebResourceRequest r){return !r.getUrl().toString().startsWith(cine);}
  });
  v.loadUrl(cine+"search/"+s);
  root.postDelayed(new Runnable(){
   int count;
   public void run(){
    if(v!=catalog||id!=epoch)return;
    v.evaluateJavascript("(()=>[...document.links].filter(a=>a.origin===location.origin&&/^[/](movie|series)[/]/.test(a.pathname)).slice(0,32).map(a=>[a.pathname,a.innerText.trim()||a.querySelector('img')?.alt||a.title,a.querySelector('img')?.currentSrc||'']))()",data->{
     if(v!=catalog||id!=epoch)return;
     java.util.HashSet<String> seen=new java.util.HashSet<>();
     try{
      JSONArray items=new JSONArray(data);
      for(int i=0;i<items.length();i++){
       JSONArray item=items.getJSONArray(i);String path=item.getString(0);
       if(!path.matches("/(movie|series)/[A-Za-z0-9_%.-]+/?")||!seen.add(path))continue;
       String name=item.optString(1,"").replace('\n',' ');
       String pic=item.optString(2,"");
       String actual=name.isEmpty()?Uri.decode(path.substring(path.lastIndexOf('/')+1)).replace('-',' '):name;
       card(group,0,actual+"  ·  "+(path.startsWith("/movie/")?"Movie":"Series"),pic,-1,()->{
        String u=cine+path.substring(1);
        if(path.startsWith("/series/")){seriesPoster=pic;cinePicker(u,actual);}
        else{open(u);currentTitle=actual;if(!pic.isEmpty())currentArt=pic;}
       });
      }
     }catch(Exception ignored){}
     if(seen.isEmpty()&&++count<32){root.postDelayed(this,900);return;}
     header.setText(seen.isEmpty()?"CINEJOY   ·   No results received. Select Cinejoy to retry.":"CINEJOY");
     android.util.Log.i("Reel","Cinejoy results "+seen.size());
     stopCatalog();
    });
   }
  },1000);
 }
 void search(){search("all");}
 void search(String filter){
  releaseShow();browsing=false;fromChart=false;
  stopCatalog();
  int id=++epoch;
  ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(query.getWindowToken(),0);
  list.removeViews(1,list.getChildCount()-1);home.scrollTo(0,0);
  String q=query.getText().toString().trim(),s=Uri.encode(q,"").replace("'","%27");
  label(q.isEmpty()?"ENTER A TITLE TO SEARCH":"FILTER RESULTS",13,mint);
  LinearLayout row=new LinearLayout(this);list.addView(row);
  for(String key:new String[]{"all","cine","movies","shows"}){
   String title=key.equals("all")?"All":key.equals("cine")?"Cinejoy":"LookMovie · "+key;
   Button b=button(row,title,()->{if(query.length()==0){query.requestFocus();toast("Enter a title first");}else search(key);});
   if(!q.isEmpty()&&filter.equals(key))b.requestFocus();
  }
  if(q.isEmpty()){
   query.requestFocus();((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE)).showSoftInput(query,InputMethodManager.SHOW_IMPLICIT);
   button(list,"Sintel  ·  Stream trailer from W3C",()->open("trailer"));
   button(list,"Test playback  ·  30 seconds",()->open(null));return;
  }
  if(filter.equals("cine")||filter.equals("all")){
   LinearLayout g=shelf("CINEJOY   ·   Searching…");TextView h=(TextView)g.getTag();
   cineResults(s,id,h,g);
  }
  for(String type:new String[]{"movies","shows"}){
   if(!filter.equals("all")&&!filter.equals(type))continue;
   LinearLayout group=shelf("LOOKMOVIE   /   "+type.toUpperCase()+"    ·    Searching…");TextView header=(TextView)group.getTag();
   pool.execute(()->{
    JSONArray hits=null;
    try{
     HttpURLConnection c=(HttpURLConnection)new URL(look+"api/v1/"+type+"/do-search/?q="+s).openConnection();
     c.setConnectTimeout(6000);c.setReadTimeout(9000);
     try(BufferedReader r=new BufferedReader(new InputStreamReader(c.getInputStream(),"UTF-8"))){
      StringBuilder data=new StringBuilder();String line;
      while((line=r.readLine())!=null && data.length()<2000000)data.append(line);
      hits=new JSONObject(data.toString()).getJSONArray("result");
     }finally{c.disconnect();}
    }catch(Exception error){android.util.Log.w("Reel",type+" search failed: "+error.getClass().getSimpleName());}
    JSONArray results=hits;
    runOnUiThread(()->{
     if(epoch!=id)return;
     header.setText("LOOKMOVIE   /   "+type.toUpperCase()+(results==null?"    ·    Select this source to retry":results.length()==0?"    ·    No matches":""));
     if(results!=null)for(int i=0;i<Math.min(20,results.length());i++){
      JSONObject item=results.optJSONObject(i);if(item==null)continue;
      String slug=item.optString("slug");if(!slug.matches("[A-Za-z0-9_-]+"))continue;
      JSONObject poster=item.optJSONObject("poster");
      String path=poster==null?"":poster.optString("w200","");
      String pic=path.startsWith("/images/")?look+path.substring(1):art.getOrDefault(item.optString("title"),"");
      String name=item.optString("title");
      card(group,0,name+"  ·  "+item.optString("year"),pic,-1,()->{
       String u=look+type+"/view/"+slug;
       if(type.equals("shows")){seriesPoster=pic;showPicker(u,name);}
       else{open(u);currentTitle=name;if(!pic.isEmpty())currentArt=pic;}
      });
     }
    });
   });
  }
 }
 void toast(String msg){Toast.makeText(this,msg,Toast.LENGTH_SHORT).show();}
 void assist(WebView v){
  v.postDelayed(new Runnable(){
   int count;
   public void run(){
    if(web!=v||!automatic||count++>70)return;
    v.evaluateJavascript("(()=>{if(location.origin!=='https://www.lookmovie2.to')return 'wait';let $=s=>document.querySelector(s),visible=e=>e&&e.getClientRects().length&&getComputedStyle(e).visibility!=='hidden';let a=$('a.round-button[href^=\"/movies/play/\"]');if(visible(a)&&!window.reelStarted){window.reelStarted=true;a.click();return 'open'}let close=$('button.pre-init-ads--close'),timer=[...document.querySelectorAll('.player-pre-init-ads_timer__value')].find(visible);if(visible(close)&&!close.disabled&&(!timer||timer.textContent.trim()==='0')&&!window.reelClosed){window.reelClosed=true;close.click();return 'dismiss'}let v=$('video#video_player,video#video_player_html5_api,.player__wrapper video');if(v&&!v.paused&&v.currentTime>0){let box=v.closest('.video-js')||v;box.style.cssText+=';position:fixed!important;inset:0!important;width:100vw!important;height:100vh!important;padding:0!important;z-index:2147483646!important;background:black';return 'playing'}if(v&&visible(v)&&!visible(close)&&v.readyState>=1&&!window.reelPlay){window.reelPlay=true;v.play().catch(()=>{});return 'play'}return 'wait'})()",r->{
     if(web!=v||!automatic)return;
     if(!"\"wait\"".equals(r))android.util.Log.i("Reel","Player "+r);
     if("\"playing\"".equals(r)){automatic=false;return;}
     if(count>=70){automatic=false;toast("Playback has not started. Use OK or Back.");return;}
     v.postDelayed(this,600);
    });
   }
  },600);
 }
 boolean automatic;
 final String[] feeds={"Fox Cricket   ·   HD","Fox Cricket   ·   SD  540p","Willow   ·   HD","Willow   ·   SD","Willow 2   ·   HD","Willow 2   ·   SD","Willow Sports   ·   HD","Willow Sports   ·   SD"};
 String feedUrl(int i){return "https://livextv.pro/watch/"+(i<2?"27496":"27493")+(i==0||i==2?"":"?s="+(i<2?i:i-2));}
 boolean cricket,muted,paused;
 TextView liveLoading;
 void clearLiveLoading(){
  if(liveLoading!=null){root.removeView(liveLoading);liveLoading=null;}
 }
 void liveLoading(){
  clearLiveLoading();
  liveLoading=text("LIVE    /    "+feeds[channel]+"\nConnecting…     OK for controls",19,-1);
  liveLoading.setGravity(Gravity.CENTER);liveLoading.setBackgroundColor(dark);
  root.addView(liveLoading,-1,-1);
 }
 int liveRun,channel,volume=100;
 void sports(){
  new AlertDialog.Builder(this).setTitle("Cricket   /   Live channels").setItems(feeds,(d,i)->{
   muted=false;volume=100;channel=i;open(feedUrl(i));
  }).show();
 }
 void tune(int i){
  if(!cricket||web==null)return;
  hide();liveRun++;paused=false;channel=i;liveLoading();web.loadUrl(feedUrl(i));toast(feeds[i]);
 }
 void liveControls(){
  new AlertDialog.Builder(this).setTitle(feeds[channel]+"   /   "+(muted?"Muted":volume+"%"))
  .setItems(new String[]{"Change feed or quality",muted?"Unmute":"Mute",paused?"Play":"Pause","Reload stream","Return home"},(d,i)->{
   if(!cricket||web==null)return;
   if(i==0)new AlertDialog.Builder(this).setTitle("Choose a feed").setSingleChoiceItems(feeds,channel,(a,k)->{a.dismiss();tune(k);}).show();
   if(i==1)sound(0);
   if(i==2)toggleLive();
   if(i==3)tune(channel);
   if(i==4)close();
  }).show();
 }
 void liveCommand(String action){
  if(web!=null&&cricket)web.evaluateJavascript("window.reelFrame?.contentWindow?.postMessage({reel:1,muted:"+muted+",volume:"+(volume/100.0)+",action:'"+action+"'},'https://taifood-blog.asia')",null);
 }
 void sound(int delta){
  if(delta==0)muted=!muted;
  else{volume=Math.min(100,Math.max(0,volume+delta));muted=volume==0;}
  if(!muted&&volume==0)volume=10;
  liveCommand("sound");toast(muted?"Muted":"Stream volume   "+volume+"%");
 }
 void toggleLive(){clearLiveLoading();paused=!paused;liveCommand(paused?"pause":"play");}
 void setupLive(WebView v){
  try(BufferedReader in=new BufferedReader(new InputStreamReader(getAssets().open("live.js"),"UTF-8"))){
   StringBuilder js=new StringBuilder();String line;
   while((line=in.readLine())!=null)js.append(line).append('\n');
   if(androidx.webkit.WebViewFeature.isFeatureSupported(androidx.webkit.WebViewFeature.DOCUMENT_START_SCRIPT))
    androidx.webkit.WebViewCompat.addDocumentStartJavaScript(v,js.toString(),Collections.singleton("https://taifood-blog.asia"));
  }catch(Exception|LinkageError e){android.util.Log.w("Reel","Stream controls unavailable: "+e.getClass().getSimpleName());}
 }
 void sportPage(WebView v){
  int run=++liveRun;
  v.postDelayed(new Runnable(){
   int tries;
   public void run(){
    if(web!=v||!cricket||run!=liveRun)return;
    String js="(()=>{if(location.origin!=='https://livextv.pro')return false;let f=[...document.querySelectorAll('iframe')].find(f=>f.src.startsWith('https://taifood-blog.asia/embed/247-')&&f.clientWidth>230);if(!f)return false;for(let a=f.parentElement;a;a=a.parentElement){a.style.setProperty('transform','none','important');a.style.setProperty('contain','none','important');a.style.setProperty('overflow','visible','important');a.style.setProperty('filter','none','important');a.style.setProperty('clip-path','none','important');a.style.setProperty('z-index','2147483647','important');for(let b of a.children)if(b!==f&&!b.contains(f))b.style.setProperty('visibility','hidden','important')}f.style.cssText='position:fixed!important;inset:0!important;width:100vw!important;height:100vh!important;max-width:none!important;max-height:none!important;visibility:visible!important;z-index:2147483647!important;border:0!important;pointer-events:auto!important';document.documentElement.style.setProperty('overflow','hidden','important');window.reelFrame=f;if(!window.reelListener){window.reelListener=true;addEventListener('message',e=>{if(e.origin==='https://taifood-blog.asia'&&e.source===window.reelFrame.contentWindow&&e.data?.reelStatus===1)window.reelState=e.data})}return true})()";
    v.evaluateJavascript(js,r->{
     if(web!=v||run!=liveRun)return;
     if(!"true".equals(r)){if(++tries<35)v.postDelayed(this,500);else toast("No stream. Press OK to switch feeds.");return;}
     watchLive(v,run);
    });
   }
  },500);
 }
 void watchLive(WebView v,int run){
  v.postDelayed(new Runnable(){
   int ticks,stall;
   double last=-1;
   public void run(){
    if(web!=v||run!=liveRun)return;
    v.evaluateJavascript("(()=>{let f=window.reelFrame,s=window.reelState;return [document.elementFromPoint(innerWidth/2,innerHeight/2)===f,s?.time||0,s?.paused,s?.muted,s?.volume,s?.width,s?.buffer,s?.ready]})()",r->{
     if(web!=v||run!=liveRun)return;
     try{
      JSONArray state=new JSONArray(r);double now=state.optDouble(1,0);
      if(foreground&&!paused&&v.hasWindowFocus()){
       ticks++;
       if((ticks==4||ticks==8||ticks==13)&&now==0&&state.optBoolean(0)&&state.optBoolean(2,true)&&state.optInt(7,0)==0){
        x=root.getWidth()/2;y=root.getHeight()/2;tap();
       }
       if(now>0||ticks>=15)clearLiveLoading();
       if(ticks==21&&now==0){
        if(channel%2==0){toast("Trying SD");tune(channel+1);return;}
        toast("Stream unavailable • OK to switch feed");
       }
       if(ticks<=6||ticks%10==0)liveCommand("sound");
       if(ticks%10==0||ticks==12)android.util.Log.i("Reel","Live [frame,time,paused,muted,volume,width,buffer,ready] "+r);
       if(now>0&&Math.abs(now-last)<.05)stall++;else stall=0;
       if(stall==5)liveCommand("play");
       if(stall>=10&&channel%2==0){toast("Buffering • Switching to SD");tune(channel+1);return;}
       if(stall==12)toast("Stream stalled • Press OK to change feed");
       last=now;
      }
     }catch(Exception ignored){}
     v.postDelayed(this,1200);
    });
   }
  },1200);
 }
 void open(String url){
  cricket=feedUrl(channel).equals(url);paused=false;
  currentTitle=query.getText().toString().trim();currentArt=chosen.equalsIgnoreCase(currentTitle)?cover:"";
  selected=-1;previousFocus=getCurrentFocus();home.setVisibility(View.GONE);web=new WebView(this);root.addView(web);web.setBackgroundColor(dark);
  WebSettings cfg=web.getSettings();cfg.setJavaScriptEnabled(true);cfg.setDomStorageEnabled(true);cfg.setAllowFileAccess(false);cfg.setAllowContentAccess(false);cfg.setSupportMultipleWindows(true);cfg.setUseWideViewPort(true);cfg.setLoadWithOverviewMode(true);
  final boolean sport=cricket;
  if(sport){setupLive(web);cfg.setMediaPlaybackRequiresUserGesture(false);cfg.setJavaScriptCanOpenWindowsAutomatically(false);web.setKeepScreenOn(true);}
  web.setWebViewClient(new WebViewClient(){
   public WebResourceResponse shouldInterceptRequest(WebView v,WebResourceRequest req){
    String h=req.getUrl().getHost();
    if(sport&&h!=null&&h.matches("(^|.*[.])(majorashoful|effectivecpmnetwork|doubleclick|googlesyndication|googletagmanager|llvpn)[.](com|net)"))
     return new WebResourceResponse("text/plain","UTF-8",new ByteArrayInputStream(new byte[0]));
    return null;
   }
   public void onPageFinished(WebView v,String url){if(sport&&web==v)sportPage(v);}
   public void onReceivedError(WebView v,WebResourceRequest req,WebResourceError error){
    if(req.isForMainFrame()&&v==web){if(sport)clearLiveLoading();toast("Page failed to load. Press Back to choose another source.");android.util.Log.w("Reel","Page error "+error.getErrorCode());}
   }
   public boolean shouldOverrideUrlLoading(WebView v,WebResourceRequest req){
    Uri u=req.getUrl();String h=u.getHost();
    if(!"https".equals(u.getScheme())||h==null)return true;
    if(!req.isForMainFrame())return false;
    if(sport)return !("livextv.pro".equals(h)&&("/watch/27493".equals(u.getPath())||"/watch/27496".equals(u.getPath())));
    return !(h.equals("cinejoy.pk")||h.endsWith(".cinejoy.pk")||h.equals("lookmovie2.to")||h.endsWith(".lookmovie2.to"));
   }
  });
  web.setWebChromeClient(new WebChromeClient(){
   public void onShowCustomView(View v,CustomViewCallback cb){
    if(full!=null||web==null){cb.onCustomViewHidden();return;}
    full=v;exit=cb;root.addView(v);cursor.bringToFront();point();
   }
   public void onHideCustomView(){hide();}
  });
  cursor=new View(this);GradientDrawable ring=box(0xbb00daa9,12);ring.setStroke(dp(2),-1);cursor.setBackground(ring);
  root.addView(cursor,dp(15),dp(15));x=root.getWidth()/2;y=root.getHeight()/2;point();
  if(sport){cursor.setVisibility(View.INVISIBLE);liveLoading();}
  if(url==null||url.equals("trailer")){
   cfg.setMediaPlaybackRequiresUserGesture(false);
   web.loadDataWithBaseURL("file:///android_asset/","<body style='background:black;margin:0'><video style='width:100%;height:100%' autoplay controls src='"+(url==null?"check.mp4":"https://media.w3.org/2010/05/sintel/trailer.mp4")+"'></video></body>","text/html","UTF-8",null);
  }else{
   automatic=url.startsWith(look+"movies/view/")||url.startsWith(look+"shows/play/");
   if(automatic){cfg.setMediaPlaybackRequiresUserGesture(false);assist(web);}
   if(url.startsWith(cine+"watch/tv/")){cfg.setMediaPlaybackRequiresUserGesture(false);automatic=true;}
   web.loadUrl(url);if(!sport)track(web,url);
   if(url.startsWith(cine+"watch/tv/")){
    WebView owner=web;
    for(int delay=3000;delay<=42000;delay+=1500)owner.postDelayed(()->{
     if(web==owner&&automatic)owner.evaluateJavascript("(()=>{if(location.hostname!=='cinejoy.pk'||!location.pathname.startsWith('/watch/tv/'))return false;[...document.querySelectorAll('button')].find(b=>b.innerText.startsWith('Got it!'))?.click();let v=document.querySelector('video');if(!v)return false;if(!v.paused&&v.currentTime>0)return true;if(v.paused&&v.readyState>=1&&!v.ended)v.play().catch(()=>{});return false})()",r->{if(web==owner&&"true".equals(r)){automatic=false;android.util.Log.i("Reel","Cinejoy playing");}});
    },delay);
   }
  }
  if(!sport)toast("Arrows move • OK clicks • Hold OK for tools");
 }
 void hide(){if(full!=null){root.removeView(full);full=null;WebChromeClient.CustomViewCallback cb=exit;exit=null;cb.onCustomViewHidden();}}
 Runnable fade=()->{if(cursor!=null)cursor.setVisibility(View.INVISIBLE);};
 void point(){
  cursor.setX(x-dp(7));cursor.setY(y-dp(7));cursor.setVisibility(View.VISIBLE);root.removeCallbacks(fade);root.postDelayed(fade,2600);
 }
 void tap(){
  View target=full==null?web:full;long t=SystemClock.uptimeMillis();
  for(int a=0;a<2;a++){MotionEvent m=MotionEvent.obtain(t,t,a,x,y,0);m.setSource(InputDevice.SOURCE_TOUCHSCREEN);target.dispatchTouchEvent(m);m.recycle();}
 }
 void video(String code){
  web.evaluateJavascript("(()=>{let v=[...document.querySelectorAll('video')].sort((a,b)=>b.clientWidth-a.clientWidth)[0];if(!v)return false;"+code+";return true})()",r->{if(!"true".equals(r))toast("Use the pointer on the site's player controls");
   else if(web!=null)web.evaluateJavascript("(()=>{let v=document.querySelector('video');return v?[v.currentTime,v.paused,v.readyState]:null})()",state->{android.util.Log.i("Reel","Video [seconds, paused, ready] "+state);if(state.endsWith(",0]"))toast("Video not ready. Press Menu to reload or return to search.");});});
 }
 void menu(){
  if(cricket){liveControls();return;}
  ArrayList<String> actions=new ArrayList<>(Arrays.asList("Play or pause","Back 10 seconds","Forward 10 seconds","Toggle subtitles","Quality and player settings","Reload page","Return to search"));
  if(selected>=0)actions.addAll(Arrays.asList("Seasons and episodes","Next episode","Previous episode"));
  new AlertDialog.Builder(this).setTitle(selected<0?"Reel   /   Playback":series.get(selected).name()).setItems(actions.toArray(new String[0]),(d,i)->{
   switch(i){
    case 0:video("v.paused?v.play():v.pause()");break;
    case 1:video("v.currentTime-=10");break;
    case 2:video("v.currentTime+=10");break;
    case 3:video("let a=Array.from(v.textTracks).filter(t=>['captions','subtitles'].includes(t.kind));if(!a.length)return false;let on=a.some(t=>t.mode==='showing');a.forEach((t,i)=>t.mode=!on&&!i?'showing':'disabled')");break;
    case 4:point();toast("Move to the player’s gear or HD button and press OK");break;
    case 5:hide();web.reload();break;
    case 6:close();break;
    case 7:seasons();break;
    case 8:adjacent(1);break;
    case 9:adjacent(-1);break;
   }
  }).show();
 }
 Runnable hold=()->{if(web!=null){held=true;menu();}};
 public boolean dispatchKeyEvent(KeyEvent e){
  if(web==null)return super.dispatchKeyEvent(e);
  int k=e.getKeyCode(),n=e.getRepeatCount();boolean down=e.getAction()==0;
  if(cricket&&(k==23||k==66||k==82||k==85||k==126||k==127||(k>=19&&k<=22))){
   if(down&&n==0){
    if(k==19||k==20)sound(k==19?10:-10);
    else if(k==21||k==22)tune(channel^1);
    else if(k==85||(k==126&&paused)||(k==127&&!paused))toggleLive();
    else if(k==23||k==66||k==82)liveControls();
   }
   return true;
  }
  if(down&&k!=19&&k!=24&&k!=25)automatic=false;
  if(selected>=0&&(k==87||k==88||k==166||k==167||k==19)){
   if(down&&n==0){if(k==19)seasons();else adjacent((k==87||k==166)?1:-1);}
   return true;
  }
  if(k>=19&&k<=22){
   if(down){
    int step=dp(n==0?7:n<6?13:24),w=root.getWidth(),h=root.getHeight();
    x=Math.max(2,Math.min(w-2,x+(k==21?-step:k==22?step:0)));
    y=Math.max(2,Math.min(h-2,y+(k==19?-step:k==20?step:0)));
    if(full==null&&((k==19&&y==2)||(k==20&&y==h-2)))web.scrollBy(0,k==19?-dp(56):dp(56));
    point();
   }return true;
  }
  if(k==23||k==66){
   if(down&&n==0){held=false;root.postDelayed(hold,600);}
   if(!down){root.removeCallbacks(hold);if(!held&&!e.isCanceled())tap();}return true;
  }
  if(k==89||k==90||k==126||k==127){
   if(down&&n==0)video(k==89?"v.currentTime=Math.max(0,v.currentTime-10)":k==90?"v.currentTime+=10":k==126?"v.play()":"v.pause()");
   return true;
  }
  if(k==82||k==85){if(down&&n==0){if(k==82)menu();else video("v.paused?v.play():v.pause()");}return true;}
  return super.dispatchKeyEvent(e);
 }
 void close(){
  cricket=false;liveRun++;clearLiveLoading();
  root.removeCallbacks(hold);root.removeCallbacks(fade);hide();root.removeView(cursor);cursor=null;
  root.removeView(web);web.destroy();web=null;home.setVisibility(View.VISIBLE);if(previousFocus==null||!previousFocus.requestFocus())query.requestFocus();previousFocus=null;if(browsing&&!isFinishing()&&!isDestroyed())netflix();
 }
 public void onBackPressed(){
  if(full!=null)hide();else if(web!=null){if(cricket){close();sports();return;}int i=selected;close();if(i>=0)episodes(series.get(i).season);}else if(!browsing)netflix();else if(home.getScrollY()>0){home.scrollTo(0,0);((LinearLayout)list.getChildAt(0)).getChildAt(3).requestFocus();}else finish();
 }
 protected void onPause(){reportTime();foreground=false;root.removeCallbacks(heartbeat);if(web!=null)web.onPause();super.onPause();}
 protected void onResume(){super.onResume();foreground=true;since=SystemClock.elapsedRealtime();report("visit","",0);root.postDelayed(heartbeat,30000);if(web!=null)web.onResume();}
 protected void onDestroy(){reports.shutdown();releaseShow();stopCatalog();epoch++;pictures.shutdownNow();pool.shutdownNow();if(web!=null)close();super.onDestroy();}
}
