import {parse,pages} from './catalog.mjs'
const json=(data,status=200)=>Response.json(data,{status,headers:{'Cache-Control':'no-store'}})
async function charts(request,key,ctx){
 if(!Object.hasOwn(pages,key))return json({},404)
 const cache=caches.default, cached=await cache.match(request)
 if(cached)return cached
 const page=pages[key]
 let data={}
 try{
 const res=await fetch(page.startsWith('https')?page:'https://www.netflix.com/tudum/top10/'+page,{headers:{'Accept-Language':'en-US'},signal:AbortSignal.timeout(9000)})
 data=parse(key,await res.text())
 }catch{}
 if(key==='it'&&!data.items?.length){
  const daily=parse('indiaDaily',await (await fetch(pages.daily,{signal:AbortSignal.timeout(9000)})).text())
  const items=daily.movies.flatMap((movie,i)=>[movie,daily.shows[i]]).filter(Boolean).slice(0,10)
  data={items,date:daily.date,mixed:true}
 }
 if(!(data.items?.length||data.movies?.length))return json({},503)
 const reply=Response.json(data,{headers:{'Cache-Control':'public,max-age=3600'}})
 ctx.waitUntil(cache.put(request,reply.clone()))
 return reply
}
async function record(request,db){
 if(request.method!=='POST'||!request.headers.get('Content-Type')?.startsWith('application/json'))return json({},405)
 const origin=request.headers.get('Origin')
 if(origin&&origin!==new URL(request.url).origin)return json({},403)
 const len=Number(request.headers.get('Content-Length'))
 if(!len||len>1200)return json({},413)
 const {device,client,kind,title,seconds}=await request.json()
 if(typeof device!=='string'||!/^[a-f0-9-]{36}$/.test(device)||!['web','tv'].includes(client)||!['visit','active','watch','source','download'].includes(kind))return json({},400)
 const day=new Date().toISOString().slice(0,10),country=request.cf?.country||'XX'
 const duration=Number.isInteger(seconds)&&seconds>0&&seconds<=60?seconds:0
 if(['active','watch'].includes(kind)&&!duration)return json({},400)
 if(['watch','source'].includes(kind)&&(typeof title!=='string'||!title.trim()||title.length>160))return json({},400)
 const ops=[db.prepare('INSERT INTO visitors VALUES (?,?,?,?,?) ON CONFLICT(day,device,client) DO UPDATE SET seconds=min(86400,seconds+excluded.seconds)').bind(day,device,country,client,kind==='active'?duration:0)]
 if(['watch','source','download'].includes(kind))ops.push(db.prepare('INSERT INTO activity VALUES (?,?,?,?) ON CONFLICT(day,title,kind) DO UPDATE SET total=total+excluded.total').bind(day,kind==='download'?'Google TV':title.trim(),kind,kind==='watch'?duration:1))
 await db.batch(ops)
 return json({ok:true})
}
async function stats(request,env){
 if(!env.ADMIN_KEY||request.headers.get('Authorization')!=='Bearer '+env.ADMIN_KEY)return json({error:'Access denied'},401)
 const q=async sql=>(await env.DB.prepare(sql).all()).results
 const [overview,countries,activity,days]=await Promise.all([
 q("SELECT count(distinct device) devices,coalesce(sum(seconds),0) seconds,count(distinct case when day=date('now') then device end) today FROM visitors"),
 q("SELECT country,client,count(distinct device) devices,sum(seconds) seconds FROM visitors GROUP BY country,client ORDER BY devices DESC LIMIT 100"),
 q("SELECT title,kind,sum(total) total FROM activity GROUP BY kind,title ORDER BY total DESC LIMIT 200"),
 q("SELECT day,count(distinct device) devices,sum(seconds) seconds FROM visitors GROUP BY day ORDER BY day DESC")])
 return json({overview:overview[0],countries,activity,days})
}
export default {
 async fetch(request,env,ctx){
  const {pathname,search}=new URL(request.url)
  if(!pathname.startsWith('/api/'))return Response.redirect('https://reels-tv.pages.dev'+pathname+search,301)
  try{
   if(pathname.startsWith('/api/charts/')&&request.method==='GET'&&!search)return await charts(request,pathname.split('/')[3],ctx)
   if(pathname==='/api/event'){
    if(env.EVENT_LIMIT){
     const limit=await env.EVENT_LIMIT.limit({key:request.headers.get('CF-Connecting-IP')||'local'})
     if(!limit.success)return json({},429)
    }
    return await record(request,env.DB)
   }
   if(pathname==='/api/stats')return await stats(request,env)
   return json({},404)
  }catch(e){return json({error:'Request failed'},e instanceof SyntaxError?400:503)}
 },
 async scheduled(_,env){
  await env.DB.batch(['visitors','activity'].map(t=>env.DB.prepare("DELETE FROM "+t+" WHERE day<date('now','-29 days')")))
 }
}
