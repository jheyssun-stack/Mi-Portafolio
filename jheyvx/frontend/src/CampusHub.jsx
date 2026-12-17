import React,{useEffect,useState} from 'react';
import {api} from './api.js';
const labels={CLASS:'Clase en línea',TASK:'Tarea',EXAM:'Examen'};
const empty=()=>({type:'CLASS',title:'',description:'',meetingUrl:'',dueAt:'',published:true,questions:[]});
export function CampusHub({role,courses=[],enrollments=[]}){
 const staff=role!=='STUDENT',[tab,setTab]=useState('inbox'),[notices,setNotices]=useState([]),[cid,setCid]=useState(''),[items,setItems]=useState([]),[edit,setEdit]=useState(null),[error,setError]=useState(''),[message,setMessage]=useState(''),[review,setReview]=useState(null),[answers,setAnswers]=useState({}),[audience,setAudience]=useState('STUDENT');
 const available=staff?courses.filter(c=>c.active):courses.filter(c=>enrollments.some(e=>Number(e.courseId)===Number(c.id)&&['ACTIVE','COMPLETED'].includes(e.status)));
 const loadInbox=()=>api.get('/api/campus/notifications').then(setNotices).catch(e=>setError(e.message));
 const loadActivities=()=>cid?api.get('/api/campus/courses/'+cid+'/activities').then(setItems).catch(e=>setError(e.message)):Promise.resolve(setItems([]));
 useEffect(()=>{loadInbox()},[]);
 useEffect(()=>{setEdit(null);setReview(null);setAnswers({});loadActivities()},[cid]);
 const run=async fn=>{setError('');setMessage('');try{await fn()}catch(e){setError(e.message)}};
 const unread=notices.filter(n=>!n.readAt).length;
 function updateQuestion(i,patch){setEdit(v=>({...v,questions:v.questions.map((q,j)=>j===i?{...q,...patch}:q)}))}
 async function save(e){e.preventDefault();await run(async()=>{const payload={...edit,dueAt:edit.dueAt?new Date(edit.dueAt).toISOString():null};
  if(edit.type!=='EXAM')payload.questions=[];
  if(edit.id)await api.put('/api/campus/activities/'+edit.id,payload);else await api.post('/api/campus/courses/'+cid+'/activities',payload);
  setEdit(null);await loadActivities();setMessage('Actividad guardada.');})}
 async function submit(e,a){e.preventDefault();const form=new FormData(e.currentTarget);await run(async()=>{
  const choices=a.questions.map((_,i)=>form.has('q'+i)?Number(form.get('q'+i)):null);
  await api.post('/api/campus/activities/'+a.id+'/submit',{choices,text:form.get('answer')});setAnswers({});await loadActivities();await loadInbox();setMessage('Entrega registrada.');})}
 function startEdit(a){setEdit({...a,dueAt:a.dueAt?toLocal(a.dueAt):'',questions:a.questions||[]});setReview(null)}
 return <section className="campus-hub">
  <header className="hub-heading"><small>JHEYVX ACADEMY · CAMPUS</small><h1>{staff?'Gestión académica':'Mi espacio académico'}</h1><p>{staff?'Organiza clases, evaluaciones y comunicaciones del campus.':'Consulta avisos, clases y actividades de tus cursos.'}</p></header>
  <div className="hub-tabs"><button className={tab==='inbox'?'selected':''} onClick={()=>setTab('inbox')}>🔔 Notificaciones {unread>0&&<b>{unread}</b>}</button>
   <button className={tab==='activities'?'selected':''} onClick={()=>setTab('activities')}>{staff?'📚 Gestionar clases':'🎓 Aula y evaluaciones'}</button>
   {staff&&<button className={tab==='announce'?'selected':''} onClick={()=>setTab('announce')}>📣 Enviar aviso</button>}</div>
  {error&&<p role="alert" className="hub-error">{error}</p>}{message&&<p role="status" className="hub-ok">{message}</p>}
  {tab==='inbox'&&<div className="hub-list">{notices.length?notices.map(n=><article key={n.id} className={'hub-card '+(!n.readAt?'unread':'')}><small>{n.type} · {new Date(n.createdAt).toLocaleString('es-PE')}</small><h3>{n.title}</h3><p>{n.message}</p>{n.link?.startsWith('https://')&&<a href={n.link} target="_blank" rel="noreferrer">Abrir enlace ↗</a>} {!n.readAt&&<button onClick={()=>run(async()=>{await api.put('/api/campus/notifications/'+n.id+'/read',{});await loadInbox()})}>Marcar leído</button>}</article>):<p>Aún no tienes notificaciones.</p>}</div>}
  {tab==='announce'&&staff&&<form className="hub-card hub-form" onSubmit={e=>{e.preventDefault();const f=new FormData(e.currentTarget);run(async()=>{const r=await api.post('/api/campus/notifications',{audience,title:f.get('title'),message:f.get('message'),link:f.get('link')});setMessage('Aviso enviado a '+r.sent+' cuentas.');e.target?.reset?.()})}}>
   <h2>Nuevo comunicado</h2><label>Destinatarios<select value={audience} onChange={e=>setAudience(e.target.value)}><option value="STUDENT">Estudiantes</option>{role==='ADMIN'&&<><option value="TEACHER">Docentes</option><option value="ADMIN">Administradores</option></>}</select></label>
   <label>Título<input name="title" required maxLength={140}/></label><label>Mensaje<textarea name="message" required maxLength={1200}/></label><label>Enlace HTTPS opcional<input name="link" type="url" placeholder="https://"/></label><button>Enviar comunicado</button></form>}
  {tab==='activities'&&<>
   <div className="hub-card"><label>Curso<select value={cid} onChange={e=>setCid(e.target.value)}><option value="">Selecciona un curso</option>{available.map(c=><option key={c.id} value={c.id}>{c.name}</option>)}</select></label>
    {staff&&cid&&<button onClick={()=>{setEdit(empty());setReview(null)}}>＋ Crear actividad</button>}</div>
   {edit&&staff&&<form className="hub-card hub-form" onSubmit={save}><h2>{edit.id?'Editar actividad':'Nueva actividad'}</h2>
    <label>Tipo<select value={edit.type} onChange={e=>setEdit({...edit,type:e.target.value})}>{Object.entries(labels).map(([k,v])=><option key={k} value={k}>{v}</option>)}</select></label>
    <label>Título<input required maxLength={140} value={edit.title} onChange={e=>setEdit({...edit,title:e.target.value})}/></label>
    <label>Contenido e instrucciones<textarea required maxLength={6000} value={edit.description} onChange={e=>setEdit({...edit,description:e.target.value})}/></label>
    <label>Enlace de videoclase HTTPS<input type="url" value={edit.meetingUrl||''} onChange={e=>setEdit({...edit,meetingUrl:e.target.value})} placeholder="https://meet.google.com/…"/></label>
    {edit.type!=='CLASS'&&<label>Fecha límite opcional<input type="datetime-local" value={edit.dueAt||''} onChange={e=>setEdit({...edit,dueAt:e.target.value})}/></label>}
    {edit.type==='EXAM'&&<div className="hub-questions">{edit.questions.map((q,i)=><fieldset key={i}><legend>Pregunta {i+1}</legend>
     <input required placeholder="Enunciado" value={q.prompt} onChange={e=>updateQuestion(i,{prompt:e.target.value})}/>
     {q.options.map((o,j)=><label key={j}>Opción {j+1}<input required value={o} onChange={e=>updateQuestion(i,{options:q.options.map((v,k)=>j===k?e.target.value:v)})}/></label>)}
     <label>Respuesta correcta<select value={q.correctIndex} onChange={e=>updateQuestion(i,{correctIndex:Number(e.target.value)})}>{q.options.map((_,j)=><option key={j} value={j}>Opción {j+1}</option>)}</select></label>
     {q.options.length<8&&<button type="button" onClick={()=>updateQuestion(i,{options:[...q.options,'']})}>Añadir opción</button>}
     <button type="button" onClick={()=>setEdit({...edit,questions:edit.questions.filter((_,j)=>j!==i)})}>Quitar pregunta</button></fieldset>)}
     <button type="button" onClick={()=>setEdit({...edit,questions:[...edit.questions,{prompt:'',options:['',''],correctIndex:0}]})}>＋ Pregunta</button></div>}
    <label className="hub-check"><input type="checkbox" checked={edit.published} onChange={e=>setEdit({...edit,published:e.target.checked})}/> Publicar para estudiantes</label>
    <div><button>Guardar actividad</button> <button type="button" onClick={()=>setEdit(null)}>Cancelar</button></div></form>}
   {cid&&!items.length&&<p>No hay actividades disponibles en este curso.</p>}
   <div className="hub-list">{items.map(a=><article className="hub-card" key={a.id}><small>{labels[a.type]} {a.published?'· Publicada':'· Borrador'}</small><h3>{a.title}</h3><p className="hub-pre">{a.description}</p>
    {a.dueAt&&<p>Entrega hasta {new Date(a.dueAt).toLocaleString('es-PE')}</p>}
    {a.meetingUrl?.startsWith('https://')&&<a href={a.meetingUrl} target="_blank" rel="noreferrer">Entrar a videoclase ↗</a>}
    {staff?<><button onClick={()=>startEdit(a)}>Editar</button><button onClick={()=>run(async()=>setReview({activity:a.id,rows:await api.get('/api/campus/activities/'+a.id+'/submissions')}))}>Ver entregas</button></>:a.submitted?<p className="hub-ok">Entregado {a.score!=null?'· '+a.score+'/'+a.total:''} {a.feedback||''}</p>:a.type!=='CLASS'&&<form className="hub-form" onSubmit={e=>submit(e,a)}>
     {a.type==='EXAM'?a.questions.map((q,i)=><fieldset key={i}><legend>{i+1}. {q.prompt}</legend>{q.options.map((o,j)=><label className="hub-check" key={j}><input required type="radio" name={'q'+i} value={j}/>{o}</label>)}</fieldset>):<label>Tu entrega<textarea required name="answer" maxLength={6000}/></label>}
     <button>Enviar {a.type==='EXAM'?'examen':'tarea'}</button></form>}
   </article>)}</div>
   {review&&staff&&<div className="hub-card"><h2>Entregas</h2>{!review.rows.length&&<p>Aún no hay entregas.</p>}{review.rows.map(r=><form className="hub-form" key={r.id} onSubmit={e=>{e.preventDefault();const f=new FormData(e.currentTarget);run(async()=>{await api.put('/api/campus/submissions/'+r.id+'/review',{score:Number(f.get('score')),feedback:f.get('feedback')});setMessage('Calificación enviada.');setReview(null)})}}>
    <h3>{r.studentName}</h3><p>{r.answer}</p>{r.total===20||r.total==null?<><label>Nota / 20<input name="score" type="number" min="0" max="20" required defaultValue={r.score??''}/></label><label>Comentario<textarea name="feedback" maxLength={1200} defaultValue={r.feedback||''}/></label><button>Calificar</button></>:<p>{r.score}/{r.total}</p>}</form>)}</div>}
  </>}
 </section>
}
function toLocal(s){const d=new Date(s);return new Date(d.getTime()-d.getTimezoneOffset()*60000).toISOString().slice(0,16)}
