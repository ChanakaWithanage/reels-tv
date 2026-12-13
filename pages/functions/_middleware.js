// Serve dated rankings even when a visitor or crawler doesn't run JavaScript.
export async function onRequest(context){
 const {request,env}=context
 const url=new URL(request.url)
 const match=url.pathname.match(/^\/netflix-(india|usa)-(movies|shows)$/)
 if(!match||request.method!=='GET')return context.next()
 const key=match[1][0]+match[2][0]
 const fallback=context.next()
 try{
  const data=await Promise.race([
   env.BACKEND.fetch(new URL('/api/charts/'+key,url).href).then(r=>r.json()),
   new Promise(resolve=>setTimeout(()=>resolve(null),1200))
  ])
  if(!data?.date||data.items?.length!==10)return fallback
  const escape=t=>String(t).replaceAll('&','&amp;').replaceAll('<','&lt;').replaceAll('>','&gt;')
  return new HTMLRewriter()
   .on('.fallback p',{element(e){e.setInnerContent(data.date)}})
   .on('.fallback ol',{element(e){e.setInnerContent(data.items.map(t=>'<li>'+escape(t.title)+'</li>').join(''),{html:true})}})
   .on('#title',{element(e){e.setInnerContent(data.items[0].title)}})
   .on('#wall',{element(e){if(data.items[0].img)e.setAttribute('src',data.items[0].img)}})
   .transform(await fallback)
 }catch{return fallback}
}
