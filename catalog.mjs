const decode=s=>s.replaceAll('&amp;', '&').replace(/&#(x?[0-9a-f]+);/gi,(_,v)=>String.fromCodePoint(parseInt(v.replace(/^x/,'0x')))).replace(/\\'/g,"'").replace(/\\x([a-f0-9]{2})/gi,(_,x)=>String.fromCharCode(parseInt(x,16)))
export const pages={it:'https://www.netflix.com/in/',im:'india',is:'india/tv',um:'united-states',us:'united-states/tv',daily:'https://www.whats-on-netflix.com/most-popular/'}
export function parse(key,s){
 if(key==='daily'||key==='indiaDaily'){
 const country=key==='daily'?'US':'IN'
 const us=s.split('id="won-mp-country-'+country+'"')[1]?.split('id="won-mp-country-')[0]||''
 const list=type=>Array.from((us.split('aria-label="'+type+'"')[1]||'').split('</table>')[0].matchAll(/data-won-mp-trend-title="([^"]+)"/g),m=>({title:decode(m[1])})).slice(0,10)
 return {date:us.match(/(?:United States|India) top 10 [^A-Za-z]+([^<]+)/)?.[1],movies:list('Movies'),shows:list('TV series')}
 }
 if(!s.match(/<title[^>]*>(.*?)<\/title>/)?.[1].includes(key[0]==='i'?'India':'United States'))return {items:[]}
 const trending=key==='it'
 const pattern=trending?/top-10-element-\d+"[\s\S]{0,1500}?url\(([^)]+)\)[\s\S]{0,350}?<\/span>([^<]+)<\/div>/g:/top10-table-row-title[\s\S]{0,400}?src="([^"]+)"[\s\S]{0,400}?<button>([^<]+)<\/button>/g
 const items=Array.from(s.matchAll(pattern),m=>{
 const img=decode(m[1]),title=decode(m[2])
 const ix=s.lastIndexOf(img),meta=s.slice(ix,ix+4500)
 const hero=meta.match(/BILLBOARD.{0,900}?"url":"([^"]+)"/)?.[1]
 const about=decode(meta.match(/"shortSynopsis":"([^"]+)"/)?.[1]||'')
 return {title,img,...(trending?{hero,about,year:meta.match(/latestYear":(\d+)/)?.[1]}:{})}
 }).slice(0,10)
 return {date:s.match(/filters-week-select-selected.>([^<]+)/)?.[1]||'',items}
}
