const out=document.querySelector('main')
function add(p,t,v){const e=document.createElement(t);e.textContent=v;p.append(e);return e}
function table(title,columns,rows){add(out,'h2',title);const t=add(out,'table','');for(const [i,row] of [columns,...rows].entries()){const tr=add(t,'tr','');row.forEach(v=>add(tr,i?'td':'th',v))}if(!rows.length)add(out,'p','No activity yet.')}
document.querySelector('form').onsubmit=async e=>{
 e.preventDefault();out.textContent='Loading…'
 try{
 const r=await fetch('/api/stats',{headers:{Authorization:'Bearer '+document.querySelector('input').value.trim()}})
 if(!r.ok){out.textContent=r.status===401?'Invalid key':'Statistics unavailable';return}
 const {overview:o,countries,days,activity}=await r.json()
 const min=s=>(s/60).toFixed(1)
 out.textContent=''
 add(out,'h2',o.devices+' unique devices · '+o.today+' today · '+min(o.seconds)+' active minutes')
 table('Country & platform',['Country','Platform','Devices','Minutes'],countries.map(x=>[x.country,x.client,x.devices,min(x.seconds)]))
 table('Watched on TV',['Title','Minutes'],activity.filter(x=>x.kind==='watch').map(x=>[x.title,min(x.total)]))
 table('Source and APK clicks',['Title','Event','Count'],activity.filter(x=>x.kind!=='watch').map(x=>[x.title,x.kind,x.total]))
 table('Daily activity',['Day','Devices','Minutes'],days.map(x=>[x.day,x.devices,min(x.seconds)]))
 }catch{out.textContent='Statistics unavailable'}
}
