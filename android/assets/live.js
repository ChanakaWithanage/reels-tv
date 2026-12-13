(()=>{
 if(window===top||!location.pathname.startsWith('/embed/247-'))return
 let muted=false,volume=1,paused=false,started=false
 const player=()=>document.querySelector("video")
 function adjust(v){
  if(v.muted!==muted)v.muted=muted
  if(Math.abs(v.volume-volume)>.01)v.volume=volume
 }
 addEventListener("message",e=>{
  if(e.source!==parent||e.origin!=="https://livextv.pro"||e.data?.reel!==1)return
  const v=player()
  muted=!!e.data.muted; volume=Math.max(.05,Math.min(1,Number(e.data.volume)||1))
  if(!v)return
  adjust(v)
  if(e.data.action==="pause"){paused=true;v.pause()}
  if(e.data.action==="play"){paused=false;v.play().catch(()=>{})}
 })
 setInterval(()=>{
  const v=player()
  if(!v)return
  if(v.currentTime>0&&!v.paused)started=true
  if(started||v.readyState>0)adjust(v)
  let buffer=0
  for(let i=0;i<v.buffered.length;i++)if(v.buffered.start(i)<=v.currentTime&&v.buffered.end(i)>=v.currentTime)buffer=v.buffered.end(i)-v.currentTime
  parent.postMessage({reelStatus:1,time:v.currentTime,ready:v.readyState,muted:v.muted,volume:v.volume,paused:v.paused,buffer,width:v.videoWidth},"https://livextv.pro")
 },800)
})()
