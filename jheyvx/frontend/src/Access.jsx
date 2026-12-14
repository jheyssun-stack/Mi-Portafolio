import React,{useState,useEffect} from 'react'
import {api,apiUrl,login,register} from './api.js'

export default function Access({onLogin}){
 const params=new URLSearchParams(location.search)
 const [create,mode]=useState(params.get('registro')==='1')
 const [online,connected]=useState(null),[providers,set]=useState([]),[busy,wait]=useState(false),[show,view]=useState(false)
 const [error,fail]=useState(params.get('oauth')==='failed'?'No pudimos verificar tu correo. Revisa la cuenta seleccionada.':'')
 useEffect(()=>{
   if(location.hostname.endsWith('.github.io')&&!window.JHEYVX_CONFIG?.apiBaseUrl){connected(false);return}
   api.get('/api/auth/providers').then(x=>{connected(Array.isArray(x));set(x||[])}).catch(()=>connected(false))
 },[])
 async function send(e){
   e.preventDefault();if(!online||busy)return
   const f=new FormData(e.currentTarget)
   wait(true);fail('')
   try{
    const data=[f.get('email'),f.get('password')]
    onLogin(create?await register(f.get('name'),...data,'Tecnología'):await login(...data))
   }catch(err){fail(err.message)}finally{wait(false)}
 }
 return <main className="access">
  <div className="gate"><a href="../../index.html"><img width="42" src="../../assets/mark.svg" alt=""/>JHEYVX Academy</a>
  <h1>Tu próxima clase<br/><em>empieza aquí.</em></h1></div>
  <form onSubmit={send}>
   <a href="../../index.html">← Inicio</a>
   <h2>{create?'Crea tu cuenta':'Entrar al aula'}</h2>
   <p>{create?'Regístrate como estudiante para acceder a tus cursos.':'Accede a tus clases y continúa donde te quedaste.'}</p>
   {online===null?<p role="status">Conectando con el aula…</p>:!online?<aside role="status">El aula aún no está conectada al servidor. Puedes consultar el catálogo sin ingresar datos.<div><a href="../../cursos.html">Explorar cursos →</a></div><button type="button" onClick={()=>location.reload()}>Reintentar</button></aside>:<>
   {providers.filter(x=>['google','facebook'].includes(x)).map(p=><a className="social" key={p} href={apiUrl('/oauth2/authorization/'+p)}>Continuar con {p==='google'?'Google':'Facebook'}</a>)}
   {create&&<label>Nombre y apellido<input autoComplete="name" name="name" required minLength="3" maxLength="140" placeholder="Tu nombre completo"/></label>}
   <label>Correo electrónico<input autoComplete="email" name="email" type="email" required maxLength="150" placeholder="nombre@correo.com"/></label>
   <label>Contraseña<span><input type={show?'text':'password'} name="password" autoComplete={create?'new-password':'current-password'} required minLength={create?8:1} maxLength="72" placeholder={create?'Mínimo 8 caracteres':'Tu contraseña'}/><button type="button" onClick={()=>view(!show)}>{show?'Ocultar':'Ver'}</button></span></label>
   {error&&<p role="alert">{error}</p>}
   <button className="solid" disabled={busy}>{busy?'Un momento…':create?'Crear cuenta →':'Iniciar sesión →'}</button>
   <div>{create?'¿Ya tienes cuenta?':'¿Primera vez aquí?'} <button type="button" onClick={()=>{mode(!create);fail('')}}>{create?'Inicia sesión':'Regístrate gratis'}</button></div>
   </>}
  </form>
 </main>
}

export function Lessons({courseId}){
 const [list,set]=useState(null),[error,fail]=useState(''),[busy,wait]=useState(false)
 async function open(){
   fail('');wait(true)
   try{set(await api.get('/api/courses/'+courseId+'/lessons'))}catch(e){fail(e.message)}finally{wait(false)}
 }
 async function complete(id){
   wait(true);fail('')
   try{await api.post('/api/lessons/'+id+'/complete',{});set(list.map(l=>l.id===id?{...l,done:true}:l))}catch(e){fail(e.message)}finally{wait(false)}
 }
 return <div className="reader"><button disabled={busy} onClick={list?()=>set(null):open}>{list?'Cerrar clases':'Abrir clases →'}</button>
 {list&&(!list.length?<p>Las clases se publicarán pronto.</p>:<>
 <p>{list.filter(l=>l.done).length} de {list.length} clases completadas</p>
 <progress max={list.length} value={list.filter(l=>l.done).length}/>
 {list.map((l,i)=><details key={l.id}><summary>{l.done?'✓ ':i+1+'. '}{l.title}</summary>
 {l.content.split('\n\n').map((v,n)=>n===1?<pre key={n}>{v}</pre>:<p key={n}>{v}</p>)}
 {!l.done&&<button disabled={busy} onClick={()=>complete(l.id)}>Completar clase</button>}</details>)}</>)}
 {error&&<p role="alert">{error}</p>}</div>
}

export function Publish({courses}){
 const [msg,set]=useState('')
 async function save(e){
  e.preventDefault()
  const form=e.currentTarget,f=new FormData(form)
  try{await api.post('/api/courses/'+f.get('course')+'/lessons',{title:f.get('title'),content:f.get('content')});form.reset();set('Clase publicada.')}catch(err){set(err.message)}
 }
 return <details className="writer"><summary>Publicar una clase</summary>
 <form onSubmit={save}><label>Curso<select required name="course">{courses.map(c=><option value={c.id} key={c.id}>{c.name}</option>)}</select></label>
 <label>Título<input required name="title" maxLength="140"/></label>
 <label>Contenido<textarea rows="7" required name="content" maxLength="6000" placeholder="Explicación, código y ejercicio separados por una línea en blanco"/></label>
 <button className="add">Publicar</button> <span role="status">{msg}</span></form></details>
}
