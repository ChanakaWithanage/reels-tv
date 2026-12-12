import assert from 'node:assert/strict'
import {readFileSync} from 'node:fs'
import {DatabaseSync} from 'node:sqlite'
import worker from './worker.mjs'
const db=new DatabaseSync(':memory:')
db.exec(readFileSync('schema.sql','utf8'))
const env={ADMIN_KEY:'test',DB:{
 prepare(sql){return {bind(...values){return ()=>db.prepare(sql).run(...values)},all(){return {results:db.prepare(sql).all()}}}},
 batch(ops){for(const op of ops)op()}
}}
const event=async input=>{
 const body=JSON.stringify({client:'tv',device:'e640d9c6-6bfd-4552-a116-0ed3c48de624',...input})
 const r=new Request('https://test/api/event',{method:'POST',headers:{'Content-Type':'application/json','Content-Length':String(Buffer.byteLength(body))},body})
 r.cf={country:'LK'}
 return (await worker.fetch(r,env)).status
}
assert.equal(await event({kind:'visit'}),200)
assert.equal(await event({kind:'active',seconds:30}),200)
assert.equal(await event({kind:'watch',seconds:12,title:'Test title'}),200)
assert.equal(await event({kind:'watch',seconds:72,title:'Test title'}),400)
assert.equal(await event({kind:'download',client:'web',device:crypto.randomUUID()}),200)
const stats=token=>worker.fetch(new Request('https://test/api/stats',{headers:{authorization:'Bearer '+token}}),env)
assert.equal((await stats('wrong')).status,401)
const s=await (await stats('test')).json()
assert.deepEqual(s.overview,{devices:2,today:2,seconds:30})
assert.equal(s.activity.find(x=>x.kind==='watch').total,12)
assert.equal(s.countries[0].country,'LK')
console.log('Analytics tests passed')
