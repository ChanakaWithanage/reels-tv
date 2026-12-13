const el=id=>document.getElementById(id)
const feeds={
 fox:{label:'Fox Cricket',id:27496,embed:'fox-cricket'},
 willow:{label:'Willow',id:27493,embed:'willow'}
}
const params=new URLSearchParams(location.search)
let channel=params.get('channel')==='willow'?'willow':'fox'
let quality=params.get('quality')==='sd'?'sd':'hd'
const stage=el('stage'),cover=el('cover'),screenBox=el('screen')
const channels=document.querySelectorAll('[data-feed]')
const qualities=document.querySelectorAll('[data-quality]')
let active=false
function render(){
 const feed=feeds[channel],sd=quality==='sd'
 const label=feed.label+' · '+quality.toUpperCase()
 const src='https://livextv.pro/watch/'+feed.id+(sd?'?s=1':'')
 cover.querySelector('#watch').href=el('fallback').href=src
 cover.querySelector('#name').textContent=feed.label
 el('now').textContent=label
 channels.forEach(b=>b.setAttribute('aria-pressed',String(b.dataset.feed===channel)))
 qualities.forEach(b=>b.setAttribute('aria-pressed',String(b.dataset.quality===quality)))
 for(const id of ['reload','stop','expand'])el(id).hidden=!active
 if(!active){stage.replaceChildren(cover);return}
 const frame=document.createElement('iframe')
 frame.title=label+' live player'
 frame.allow='autoplay; fullscreen; picture-in-picture'
 frame.allowFullscreen=true
 frame.referrerPolicy='no-referrer'
 frame.src='https://taifood-blog.asia/embed/247-'+feed.embed+(sd?'_540p':'')
 stage.replaceChildren(frame)
}
function select(c,q){
 if(c===channel&&q===quality)return
 channel=c;quality=q
 history.replaceState(null,'','?channel='+channel+'&quality='+quality)
 render()
}
channels.forEach(b=>b.onclick=()=>select(b.dataset.feed,quality))
qualities.forEach(b=>b.onclick=()=>select(channel,b.dataset.quality))
el('embed').onclick=()=>{active=true;render()}
el('reload').onclick=render
function normal(){
 if(document.fullscreenElement)document.exitFullscreen().catch(()=>{})
 screenBox.classList.remove('wide')
 el('expand').textContent='⛶ Fullscreen'
}
el('stop').onclick=()=>{active=false;normal();render();el('embed').focus()}
el('expand').onclick=async()=>{
 if(document.fullscreenElement||screenBox.classList.contains('wide')){normal();return}
 try{await screenBox.requestFullscreen()}catch{screenBox.classList.add('wide')}
 el('expand').textContent='Exit fullscreen'
}
document.addEventListener('fullscreenchange',()=>{if(!document.fullscreenElement)normal()})
document.addEventListener('keydown',e=>{if(e.key==='Escape'&&screenBox.classList.contains('wide'))normal()})
window.addEventListener('pagehide',()=>{active=false;normal();render()})
render()
