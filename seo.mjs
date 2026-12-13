import {readFileSync,writeFileSync} from 'node:fs'
const root='https://reels-tv.pages.dev'
const data=JSON.parse(readFileSync('public/catalog.json'))
const routes={
 '':['Reel TV | Netflix Top 10 for India & USA, Movies and Cricket','Explore Netflix movie and TV rankings in India and the USA. Search titles, save a watchlist, find cricket channels or get Reel TV for Google TV.'],
 cricket:['Live Cricket Channels | Fox Cricket & Willow – Reel TV','Choose a Fox Cricket or Willow feed, switch HD and SD, and find player controls and direct LiveXTV links for desktop, mobile and Google TV.'],
 'google-tv':['Reel TV APK for Google TV & Android TV | Install Guide','Download the signed Reel TV APK. Learn how to install it on Google TV, switch episodes, resume watching and use live cricket controls.']
}
for(const country of ['India','USA'])for(const type of ['Movies','TV Shows']){
 const slug='netflix-'+country.toLowerCase()+'-'+(type==='Movies'?'movies':'shows')
 const key=(country==='India'?'i':'u')+(type==='Movies'?'m':'s')
 routes[slug]=['Netflix Top 10: '+type+' · '+country+' | Reel TV','See the weekly Netflix Top 10 '+type.toLowerCase()+' in '+country+' in rank order. Search for a title, compare countries and save picks to My List.',key,country,type]
}
const esc=s=>s.replaceAll('&','&amp;').replaceAll('"','&quot;').replaceAll('<','&lt;').replaceAll('>','&gt;')
const write=(name,text)=>writeFileSync('public/'+name,text)
const links=Object.entries(routes).map(([slug,[,,k,c,t]])=>'<a href="/'+slug+'">'+(k?c+' · '+t:slug==='cricket'?'Live cricket':slug?'Google TV installation':'Reel TV home')+'</a>').join('')
for(const [slug,[title,desc,k,c,t]] of Object.entries(routes)){
 const url=root+'/'+slug
 let html=readFileSync('templates/'+(k||!slug?'index':slug)+'.html','utf8')
 const schema={'@context':'https://schema.org','@type':!slug?'WebSite':k?'CollectionPage':'WebPage',name:slug?title:'Reel TV',url,description:desc,inLanguage:'en'}
 html=html.replace(/<title>.*?<\/title>/,`<title>${esc(title)}</title>
<meta name="description" content="${esc(desc)}">
<link rel="canonical" href="${url}"><link rel="icon" href="/icon.svg" type="image/svg+xml">
<meta property="og:site_name" content="Reel TV"><meta property="og:type" content="website"><meta property="og:url" content="${url}">
<meta property="og:title" content="${esc(title)}"><meta property="og:description" content="${esc(desc)}">
<meta property="og:image" content="${root}/share.png"><meta property="og:image:width" content="1200"><meta property="og:image:height" content="630"><meta name="twitter:card" content="summary_large_image">
<script type="application/ld+json">${JSON.stringify(schema)}</script>`)
 if(k||!slug){
 const hero=data[k||'it'].items[0]
 const heading=k?'Netflix Top 10: '+t+' · '+c:'Reel TV · Movies, TV shows and live cricket'
 html=html.replace('<body>','<body data-chart="'+(k||'')+'">').replace('<main>','<main><h1 class="sr">'+heading+'</h1>').replace('<h1 id="title">Reel TV</h1>','<div id="title">'+esc(hero.title)+'</div>').replace('id="wall"','id="wall" fetchpriority="high" src="'+esc(hero.hero||hero.img)+'"')
 .replace('<div id="rows"></div>','<div id="rows">'+(k?[k]:['im','is','um','us']).map(key=>{
 const d=data[key]
 return '<section class="fallback"><h2>Netflix Top 10 '+(key[1]==='m'?'movies':'shows')+' in '+(key[0]==='i'?'India':'the USA')+'</h2><p>'+esc(d.date)+'</p><ol>'+d.items.map(x=>'<li>'+esc(x.title)+'</li>').join('')+'</ol></section>'
 }).join('')+'</div>')
 }
 html=html.replace('</main>','</main><div class="discover"><h2>Explore Reel TV</h2>'+links+'</div>')
 write((slug||'index')+'.html',html)
}
write('robots.txt','User-agent: *\nAllow: /\nSitemap: '+root+'/sitemap.xml\n')
write('sitemap.xml','<?xml version="1.0" encoding="UTF-8"?>\n<urlset xmlns="http://www.sitemaps.org/schemas/sitemap/0.9">\n'+Object.keys(routes).map(k=>'<url><loc>'+root+'/'+k+'</loc></url>').join('\n')+'\n</urlset>\n')
