const $=id=>document.getElementById(id),node=(tag,text,cls)=>{const e=document.createElement(tag);if(text)e.textContent=text;if(cls)e.className=cls;return e}
function btn(text,fn,cls){const b=node('button',text,cls);b.onclick=fn;return b}
const data=await fetch('/catalog.json').then(r=>r.json())
const chart=document.body.dataset.chart
let region=chart?.[0]||(localStorage.region==='u'?'u':'i'),view=chart?(chart[1]==='s'?'shows':'movies'):'all',saved=JSON.parse(localStorage.list||'[]'),featured,slide=0
$('region').value=region
const key=t=>t.replace(/: (Season \d+.*|Limited Series|Miniseries|Part \d+.*)$/i,'')
function send(kind,title='',seconds=0){
 if(localStorage.analytics!=='yes')return
 const device=localStorage.device||=crypto.randomUUID()
 fetch('/api/event',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({device,client:'web',kind,title:title.slice(0,160),seconds}),keepalive:true}).catch(()=>{})
}
send('visit')
let elapsed=0
setInterval(()=>{if(!document.hidden&&document.hasFocus()&&localStorage.analytics==='yes'&&++elapsed>=20){send('active','',elapsed);elapsed=0}},1000)
function flush(){if(elapsed)send('active','',elapsed);elapsed=0}
document.addEventListener('visibilitychange',()=>{if(document.hidden)flush()})
window.addEventListener('pagehide',flush)
document.querySelector('.pill').onclick=()=>send('download')
function modal(...items){$('content').replaceChildren(...items);if(!$('modal').open)$('modal').showModal()}
$('close').onclick=()=>$('modal').close()
$('privacy').onclick=()=>modal(node('h2','Privacy & analytics'),node('p','Your list and region stay in this browser. Artwork and external sources load from third parties. Optional analytics sends a random device ID, approximate country, active time, APK clicks and titles selected for a source search. No account or precise location. Data is kept for 30 days.'),node('p','Analytics is '+(localStorage.analytics==='yes'?'on':'off')+'.'),btn('Allow analytics',()=>{localStorage.analytics='yes';send('visit');$('modal').close()},'primary'),btn('Keep off',()=>{localStorage.analytics='no';delete localStorage.device;$('modal').close()},'secondary'))
const all=()=>Object.values(data).flatMap(d=>d.items||[...d.movies,...d.shows])
function toggle(t){saved=saved.some(x=>x.title===t.title)?saved.filter(x=>x.title!==t.title):[t,...saved];localStorage.list=JSON.stringify(saved);render()}
const saveLabel=t=>saved.some(x=>x.title===t.title)?'✓ In my list':'＋ My list'
function detail(t){
 const q=encodeURIComponent(key(t.title)),links=node('div','','actions')
 for(const [label,url] of [['Cinejoy','https://cinejoy.pk/search/'+q],['LookMovie · Movies','https://www.lookmovie2.to/movies/search/?q='+q],['LookMovie · Shows','https://www.lookmovie2.to/shows/search/?q='+q]]){
 const a=node('a',label,'primary');a.href=url;a.target='_blank';a.rel='noopener noreferrer';a.onclick=()=>send('source',t.title);links.append(a)}
 modal(node('strong','Choose a source'),node('h2',t.title),node('p','Opens a search on the selected provider in a new tab. Availability varies. For integrated playback, download the Google TV app.'),links,node('p'),btn(saveLabel(t),()=>{toggle(t);detail(t)},'secondary'))
}
function fold(value){
 return value.normalize('NFKD').replace(/[\u0300-\u036f]/g,'').toLowerCase().replace(/[^\p{L}\p{N}]+/gu,' ').trim()
}
const destinations=[
 ['Live cricket · Fox Cricket and Willow HD / SD','/cricket'],
 ['Google TV and Android TV app · APK download','/google-tv'],
 ...Array.from(document.querySelectorAll('.discover a[href^="/netflix-"]'),a=>['Netflix Top 10 '+a.textContent,a.href])
]
$('search').onclick=()=>{
 const input=node('input'),results=node('div')
 input.placeholder='Title, cricket, country or TV app'
 input.type='search'
 input.setAttribute('aria-label','Search Reel TV')
 results.setAttribute('aria-live','polite')
 function update(){
  const q=input.value.trim(),term=fold(q),words=term.split(' ')
  const matches=text=>words.every(w=>fold(text).includes(w))
  const pages=destinations.filter(([label])=>matches(label)).slice(0,term?4:2)
  const score=t=>fold(t.title)===term?0:fold(t.title).startsWith(term)?1:2
  const found=[...new Map([...saved,...all()].filter(t=>matches(t.title)).map(t=>[t.title,t])).values()].sort((a,b)=>score(a)-score(b)).slice(0,7)
  results.replaceChildren(...pages.map(([label,url])=>{const a=node('a',label+' ↗','result');a.href=url;return a}),...found.map(t=>btn(t.title,()=>detail(t),'result')))
  if(q)results.append(btn('Find sources for “'+q+'”',()=>detail({title:q}),'result'))
 }
 input.oninput=update
 input.onkeydown=e=>{
  if(e.key==='Escape'){e.preventDefault();document.getElementById('modal').close();return}
  if(e.key==='Enter'&&input.value.trim())results.firstElementChild?.click()
  if(e.key==='ArrowDown'){e.preventDefault();results.firstElementChild?.focus()}
 }
 results.onkeydown=e=>{
  if(e.key==='ArrowUp'||e.key==='ArrowDown'){
   e.preventDefault()
   if(e.key==='ArrowUp')(e.target.previousElementSibling||input).focus()
   else e.target.nextElementSibling?.focus()
  }
 }
 modal(node('h2','Search Reel'),input,results);update();input.focus()
}
document.addEventListener('keydown',e=>{
 if(e.key==='/'&&!$('modal').open&&!e.metaKey&&!e.ctrlKey){e.preventDefault();$('search').click()}
})
function shelf(label,items,date='',rank=true){
 const head=node('div','','heading'),row=node('div','','rail')
 head.append(node('h2',label),node('small',date))
 for(const n of [-1,1]){const arrow=btn(n<0?'‹':'›',()=>row.scrollBy({left:n*row.clientWidth*.8,behavior:'smooth'}));arrow.setAttribute('aria-label',(n<0?'Previous ':'Next ')+label);head.append(arrow)}
 items.forEach((t,i)=>{
 const card=btn('',()=>detail(t),'card'),art=node('div',t.title,'art')
 const src=t.img||all().find(x=>x.img&&key(x.title)===key(t.title))?.img
 if(src){const img=node('img');img.alt='';img.loading='lazy';img.src=src;img.onerror=()=>img.remove();art.append(img)}
 if(rank)art.append(node('b',String(i+1)))
 card.append(art,node('span',t.title));row.append(card)})
 $('rows').append(head,row)
}
function render(){
 const m=data[region+'m'],s=data[region+'s'],india=region==='i',country=india?'India':'USA'
 const group=view==='shows'?s:view==='movies'||!india?m:data.it
 const eligible=group.items.filter(t=>t.img)
 const picks=(eligible.length?eligible:m.items).slice(0,5)
 featured=picks[slide]||picks[0]
 $('wall').src=featured.hero||featured.img||data.im.items[0].img
 $('title').textContent=featured.title;$('title').className=featured.title.length>15?'long':''
 $('about').textContent=featured.about||'Explore this week’s Netflix Top 10 in '+country+'.'
 $('kicker').textContent='Netflix  /  '+country+(group.mixed?'   •   Trending':'   •   #'+(slide+1))+(featured.year?'   •   '+featured.year:'')
 $('find').onclick=()=>detail(featured);$('save').textContent=saveLabel(featured);$('save').onclick=()=>toggle(featured)
 $('dots').replaceChildren(...picks.map((t,i)=>{const b=btn('',()=>{slide=i;render()},slide===i?'current':'');b.setAttribute('aria-label',t.title);return b}))
 $('rows').replaceChildren()
 if(view==='saved'){shelf('My list',saved,'',false);if(!saved.length)$('rows').append(node('p','Save titles with + My list.','empty'));return}
 if(india&&view==='all')shelf('Trending in India',data.it.items,data.it.date||'Netflix',!data.it.mixed)
 if(view!=='shows')shelf('Top 10 movies · '+country,m.items,m.date)
 if(view!=='movies')shelf('Top 10 shows · '+country,s.items,s.date)
 if(!india)for(const k of ['movies','shows'])if(view==='all'||view===k)shelf('Daily '+k+' · USA',data.daily[k],data.daily.date)
}
const route=(region,view)=>'/netflix-'+(region==='i'?'india':'usa')+'-'+view
if(chart){
 document.querySelector('.on').classList.remove('on')
 document.querySelector('[data-view="'+view+'"]').classList.add('on')
}
document.querySelectorAll('nav button').forEach(b=>b.onclick=()=>{
 if(['movies','shows'].includes(b.dataset.view)){location.href=route(region,b.dataset.view);return}
 if(chart&&b.dataset.view==='all'){location.href='/';return}
 document.querySelector('.on').classList.remove('on');b.classList.add('on');view=b.dataset.view;slide=0;render()})
$('region').onchange=e=>{region=localStorage.region=e.target.value;if(chart&&view!=='saved'){location.href=route(region,view);return}slide=0;render()}
render()
Promise.allSettled(Object.keys(data).map(async k=>{const r=await fetch('/api/charts/'+k);if(r.ok){const d=await r.json();if((d.items||d.movies)?.length){
 if(d.mixed){
  d.items=d.items.map(t=>all().find(x=>x.hero&&key(x.title)===key(t.title))||all().find(x=>x.img&&key(x.title)===key(t.title))||t)
 }
 data[k]=d
 }}})).then(()=>{if(!scrollY&&!$('modal').open)render()})
