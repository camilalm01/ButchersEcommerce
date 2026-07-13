let accessToken: string | null = null;
export const tokenStore={get:()=>accessToken,set:(v:string|null)=>{accessToken=v}};
let refreshing: Promise<boolean>|null=null;
async function refresh():Promise<boolean>{
  if(!refreshing) refreshing=fetch('/api/auth/refresh',{method:'POST',credentials:'include',headers:{'X-Correlation-Id':crypto.randomUUID()}}).then(async r=>{if(!r.ok)return false;const d=await r.json();tokenStore.set(d.accessToken??d.access_token??null);return !!tokenStore.get()}).finally(()=>refreshing=null);
  return refreshing;
}
export async function api<T>(path:string,init:RequestInit={},retry=true):Promise<T>{
 const headers=new Headers(init.headers); headers.set('Accept','application/json'); headers.set('X-Correlation-Id',crypto.randomUUID());
 if(init.body&&!headers.has('Content-Type'))headers.set('Content-Type','application/json');
 if(tokenStore.get())headers.set('Authorization',`Bearer ${tokenStore.get()}`);
 const r=await fetch(`/api${path}`,{...init,headers,credentials:'include'});
 if(r.status===401&&retry&&path!='/auth/login'&&await refresh())return api<T>(path,init,false);
 if(!r.ok){let message=`Error ${r.status}`;try{const d=await r.json();message=d.message??d.error??message}catch{}throw new Error(message)}
 if(r.status===204)return undefined as T; return r.json() as Promise<T>;
}
