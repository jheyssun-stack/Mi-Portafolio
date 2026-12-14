const API_BASE=(window.JHEYVX_CONFIG?.apiBaseUrl||'').replace(/\/+$/,'');
export const apiUrl=path=>API_BASE+path;
const TOKEN='jheyvx-token',USER='jheyvx-user';

export function currentUser(){try{const user=JSON.parse(sessionStorage.getItem(USER));if(user?.demo){logout();return null}return user}catch{return null}}
export function rememberUser(user){sessionStorage.setItem(USER,JSON.stringify(user))}
export function logout(){sessionStorage.removeItem(TOKEN);localStorage.removeItem(TOKEN);sessionStorage.removeItem(USER);localStorage.removeItem(USER)}

async function readResponse(response){
  const data=response.status===204?null:await response.json().catch(()=>null);
  if(response.status===404&&!data)throw Error('El API aún no está conectado. GitHub Pages muestra la interfaz, pero el registro necesita un servidor publicado.');
  if(!response.ok)throw Error(data?.message||`El servidor respondió ${response.status}.`);
  return data;
}

export async function login(email,password){
  let response;
  try{response=await fetch(apiUrl('/api/auth/login'),{method:'POST',credentials:'include',headers:{'Content-Type':'application/json',Accept:'application/json'},body:JSON.stringify({email:email.trim(),password})})}
  catch{throw Error('No se pudo conectar con JHEYVX Academy. El servidor todavía no está publicado o está apagado.')}
  const result=await readResponse(response);
  if(!result?.token||!result?.user)throw Error('El servidor no devolvió una sesión válida.');
  sessionStorage.setItem(TOKEN,result.token);rememberUser(result.user);return result.user;
}

export async function register(fullName,email,password,program='Por asignar'){
  let response;
  try{response=await fetch(apiUrl('/api/auth/register'),{method:'POST',credentials:'include',headers:{'Content-Type':'application/json',Accept:'application/json'},body:JSON.stringify({fullName:fullName.trim(),email:email.trim(),password,program})})}
  catch{throw Error('No se pudo conectar con el servidor. El registro se guardará cuando el API esté publicado.')}
  await readResponse(response);
  return login(email,password);
}

export async function oauthProviders(){
  try{const response=await fetch(apiUrl('/api/auth/providers'),{credentials:'include',headers:{Accept:'application/json'}});if(!response.ok)return[];const value=await response.json();return Array.isArray(value)?value.filter(x=>['google','facebook'].includes(x)):[]}catch{return[]}
}

async function request(path,method='GET',body){
  const token=sessionStorage.getItem(TOKEN)||'';let response;
  try{response=await fetch(apiUrl(path),{method,credentials:'include',headers:{Accept:'application/json','Content-Type':'application/json',...(token?{Authorization:`Bearer ${token}`}:{})},...(body===undefined?{}:{body:JSON.stringify(body)})})}
  catch{throw Error('No se pudo conectar con el API de JHEYVX Academy. Revisa la dirección configurada y que el servidor esté activo.')}
  return readResponse(response);
}

export const api={get:path=>request(path),post:(path,body)=>request(path,'POST',body),put:(path,body)=>request(path,'PUT',body),delete:path=>request(path,'DELETE')};
