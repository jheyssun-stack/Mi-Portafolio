import React,{useEffect,useState} from 'react';
import {api} from './api.js';
let sdk;
function loadCulqi(){if(window.CulqiCheckout)return Promise.resolve();if(!sdk)sdk=new Promise((resolve,reject)=>{const s=document.createElement('script');s.src='https://js.culqi.com/checkout-js';s.onload=()=>window.CulqiCheckout?resolve():reject(Error('Checkout no disponible.'));s.onerror=()=>{sdk=null;reject(Error('No se pudo cargar Culqi.'))};document.body.append(s)});return sdk}
let dsScript;
function load3DS(){if(window.Culqi3DS)return Promise.resolve();if(!dsScript)dsScript=new Promise((resolve,reject)=>{
 const s=document.createElement('script');s.src='https://3ds.culqi.com';s.onload=()=>window.Culqi3DS?resolve():reject(Error('3DS no disponible.'));
 s.onerror=()=>{dsScript=null;reject(Error('No se pudo cargar la autenticación bancaria.'))};document.body.append(s)});return dsScript}
async function authenticateCard(token,amount,email){
 await load3DS();const ds=window.Culqi3DS;ds.reset();ds.publicKey=window.__jheyvxCulqiPublicKey;
 ds.settings={charge:{totalAmount:amount,currency:'PEN',returnUrl:location.origin+location.pathname},card:{email}};
 const deviceId=await ds.generateDevice();if(!deviceId)throw Error('No se pudo identificar el dispositivo.');
 return new Promise((resolve,reject)=>{
  const cleanup=()=>{clearTimeout(timer);window.removeEventListener('message',receive);ds.reset()};
  const receive=event=>{if(event.origin!==location.origin||!event.data||typeof event.data!=='object')return;
   if(event.data.parameters3DS){const authentication3DS=event.data.parameters3DS;cleanup();resolve({deviceId,authentication3DS})}
   else if(event.data.error){cleanup();reject(Error('El banco no pudo autenticar la tarjeta.'))}};
  const timer=setTimeout(()=>{cleanup();reject(Error('La autenticación expiró.'))},180000);
  window.addEventListener('message',receive);try{ds.initAuthentication(token)}catch(e){cleanup();reject(e)}
 });
}
export function Checkout({course,user,onClose,onRefresh}){
 const [config,setConfig]=useState(null),[method,setMethod]=useState(''),[busy,setBusy]=useState(false),[error,setError]=useState(''),[result,setResult]=useState(null),[phone,setPhone]=useState('');
 useEffect(()=>{api.get('/api/checkout/config').then(c=>{setConfig(c);if(c.channels?.yapeNumber||c.channels?.yapeQr)setMethod('YAPE_MANUAL');else if(c.available)setMethod('YAPE')}).catch(e=>setError(e.message))},[]);
 async function finish(r){setResult(r);await onRefresh?.()}
 async function online(kind){setBusy(true);setError('');try{
  let order,amount=Math.round(Number(course.price)*100);
  if(kind==='YAPE'){const o=await api.post('/api/checkout/courses/'+course.id+'/yape-order',{phone});order=o.order;amount=o.amount}
  await loadCulqi();
  const settings={title:'JHEYVX Academy',currency:'PEN',amount,...(order?{order}:{})};
  const parts=user.fullName.trim().split(/\s+/);
  const paymentMethods={tarjeta:kind==='CARD',yape:kind==='YAPE',billetera:false,bancaMovil:false,agente:false,cuotealo:false};
  const checkout=new window.CulqiCheckout(config.publicKey,{settings,client:{email:user.email,firstName:parts[0],lastName:parts.slice(1).join(' ')||parts[0]},options:{lang:'es',modal:true,installments:false,paymentMethods,paymentMethodsSort:Object.keys(paymentMethods)}});
  checkout.culqi=async()=>{if(checkout.token?.id){const token=checkout.token.id;checkout.close();setBusy(true);
    try{let extra={};if(token.startsWith('tkn_')){window.__jheyvxCulqiPublicKey=config.publicKey;extra=await authenticateCard(token,amount,user.email);delete window.__jheyvxCulqiPublicKey}
    const r=await api.post('/api/checkout/courses/'+course.id+'/charge',{token,...extra});await finish(r)}catch(e){setError(e.message)}finally{setBusy(false)}
   }else if(checkout.error){setError('Culqi no pudo completar la operación. Revisa los datos antes de intentar de nuevo.');setBusy(false)}
   else if(checkout.order){checkout.close();setError('La orden quedó pendiente. Contacta al administrador antes de repetir el pago.');setBusy(false)}
   else setBusy(false)};
  checkout.open();setBusy(false);
 }catch(e){setError(e.message);setBusy(false)}}
 async function claim(e){e.preventDefault();setBusy(true);setError('');try{const f=new FormData(e.currentTarget);await finish(await api.post('/api/checkout/courses/'+course.id+'/claim',{method:method==='YAPE_MANUAL'?'YAPE':'PLIN',reference:f.get('reference')}))}catch(e){setError(e.message)}finally{setBusy(false)}}
 const ch=config?.channels||{},manual=method==='YAPE_MANUAL'||method==='PLIN';
 const number=method==='YAPE_MANUAL'?ch.yapeNumber:ch.plinNumber,qr=method==='YAPE_MANUAL'?ch.yapeQr:ch.plinQr;
 if(result){const paid=result.status==='PAID';return <div className={'checkout-overlay '+(paid?'paid-overlay':'')} role="dialog" aria-modal="true"><div className="checkout-box result-box"><div className="result-icon">{paid?'✓':result.status==='TEST_PAID'?'◇':'◷'}</div><small>JHEYVX ACADEMY</small><h2>{paid?'¡Pago confirmado!':result.status==='TEST_PAID'?'Prueba completada':'Pago en revisión'}</h2><p>{paid?'Gracias por tu compra. Tu curso ya está disponible.':result.status==='TEST_PAID'?'No se habilitó el curso ni se realizó un cobro real.':'El acceso se habilitará después de verificar la operación.'}</p><button onClick={onClose}>Volver al campus</button></div></div>}
 return <div className="checkout-overlay" role="dialog" aria-modal="true" aria-label="Comprar curso"><div className="checkout-box">
 <button className="checkout-close" onClick={onClose} aria-label="Cerrar">×</button><small>COMPRA SEGURA · JHEYVX</small><h2>Acceso al curso</h2><p>{course.name}</p><div className="checkout-price">S/ {Number(course.price).toFixed(2)}</div>
 {!config&&!error&&<p>Cargando métodos…</p>}
 {config&&<><div className="method-list">
 {config.available&&<><button className={method==='CARD'?'selected':''} onClick={()=>setMethod('CARD')}>💳 Tarjeta · Culqi</button><button className={method==='YAPE'?'selected':''} onClick={()=>setMethod('YAPE')}>Yape · Culqi</button></>}
 {(ch.yapeNumber||ch.yapeQr)&&<button className={method==='YAPE_MANUAL'?'selected':''} onClick={()=>setMethod('YAPE_MANUAL')}>Pagar con Yape</button>}
 {(ch.plinNumber||ch.plinQr)&&<button className={method==='PLIN'?'selected':''} onClick={()=>setMethod('PLIN')}>Plin · transferencia</button>}
 </div>
 {config.test&&<p>Entorno de pruebas de Culqi. No activa el curso.</p>}
 {method==='CARD'&&<><p>Culqi abre el formulario seguro de tarjeta. JHEYVX no guarda el número ni el CVV.</p><button disabled={busy} onClick={()=>online('CARD')}>Abrir pago seguro</button></>}
 {method==='YAPE'&&<form onSubmit={e=>{e.preventDefault();online('YAPE')}}><label>Celular Yape<input value={phone} onChange={e=>setPhone(e.target.value)} required pattern="9[0-9]{8}" maxLength={9} inputMode="numeric" placeholder="9XXXXXXXX"/></label><p>Se enviará a Culqi para crear la orden. Ingresa tu código de aprobación solo en su formulario.</p><button disabled={busy}>Continuar con Yape</button></form>}
 {manual&&<form onSubmit={claim}><p>Transfiere S/ {Number(course.price).toFixed(2)} a {ch.payee||'la cuenta indicada'} {number&&<b>· {number}</b>}</p>{qr&&<img className="payment-qr" src={qr} alt="QR de pago del administrador"/>}<label>Número de operación<input name="reference" required pattern="[A-Za-z0-9-]{4,100}" maxLength={100}/></label><p>El administrador verificará el abono antes de activar el curso.</p><button disabled={busy}>Enviar para verificación</button></form>}
 {!config.available&&!ch.yapeNumber&&!ch.yapeQr&&!ch.plinNumber&&!ch.plinQr&&<p>El administrador todavía no configuró métodos de pago.</p>}</>}
 {error&&<p role="alert" className="hub-error">{error}</p>}</div></div>
}
export function PaymentManager(){
 const [config,setConfig]=useState(null),[review,setReview]=useState([]),[error,setError]=useState(''),[msg,setMsg]=useState('');
 async function reload(){const [c,r]=await Promise.all([api.get('/api/checkout/config'),api.get('/api/checkout/review')]);setConfig(c);setReview(r)}
 useEffect(()=>{reload().catch(e=>setError(e.message))},[]);
 async function upload(e,key){const file=e.target.files?.[0];if(!file)return;if(!['image/png','image/jpeg'].includes(file.type)||file.size>350000){setError('Usa PNG o JPEG de hasta 350 KB.');return}
 const reader=new FileReader();reader.onload=()=>setConfig(c=>({...c,channels:{...c.channels,[key]:reader.result}}));reader.readAsDataURL(file)}
 async function save(e){e.preventDefault();setError('');try{await api.put('/api/checkout/channels',config.channels);setMsg('Métodos guardados.')}catch(e){setError(e.message)}}
 async function decide(e,id){e.preventDefault();const f=new FormData(e.currentTarget);setError('');try{await api.put('/api/checkout/review/'+id,{approve:f.get('decision')==='approve',reference:f.get('reference')});setMsg('Revisión registrada.');await reload()}catch(e){setError(e.message)}}
 async function importChannels(e){
  const file=e.target.files?.[0];if(!file)return;
  try{const data=JSON.parse(await file.text());
   if(typeof data.payee!=='string'||!/^9[0-9]{8}$/.test(data.yapeNumber||'')||!/^data:image\/(jpeg|png);base64,/.test(data.yapeQr||'')||data.yapeQr.length>500000)throw Error();
   setConfig(c=>({...c,channels:{...c.channels,payee:data.payee,yapeNumber:data.yapeNumber,yapeQr:data.yapeQr}}));
   setMsg('Datos cargados. Pulsa Guardar métodos para aplicarlos.');setError('');
  }catch{setError('Archivo de configuración inválido.')}
 } const ch=config?.channels;
 return <section className="campus-hub"><header className="hub-heading"><small>ADMINISTRACIÓN · COBROS</small><h1>Pagos del campus</h1><p>Configura tus transferencias y revisa los abonos recibidos.</p></header>
 {error&&<p className="hub-error">{error}</p>}{msg&&<p className="hub-ok">{msg}</p>}
 {ch&&<form className="hub-card hub-form" onSubmit={save}><h2>Datos de cobro</h2><label>Importar configuración privada de Yape<input type="file" accept="application/json,.json" onChange={importChannels}/></label><p>Culqi: {config.available?(config.test?'pruebas':'producción habilitada'):'sin configurar'}. Las claves privadas se configuran en el servidor.</p>
 <label>Beneficiario<input value={ch.payee||''} maxLength={140} onChange={e=>setConfig({...config,channels:{...ch,payee:e.target.value}})}/></label>
 {['yape','plin'].map(k=><fieldset key={k}><legend>{k.toUpperCase()}</legend><label>Número<input value={ch[k+'Number']||''} maxLength={30} onChange={e=>setConfig({...config,channels:{...ch,[k+'Number']:e.target.value}})}/></label>
 <label>Tu QR PNG o JPEG<input type="file" accept="image/png,image/jpeg" onChange={e=>upload(e,k+'Qr')}/></label>{ch[k+'Qr']&&<><img className="payment-qr" src={ch[k+'Qr']} alt={'QR '+k}/><button type="button" onClick={()=>setConfig({...config,channels:{...ch,[k+'Qr']:''}})}>Quitar QR</button></>}</fieldset>)}
 <button>Guardar métodos</button></form>}
 <h2>Operaciones por revisar</h2><p>Comprueba el abono en tu banco o proveedor antes de aprobar.</p>
 {review.length?review.map(r=><form className="hub-card hub-form" key={r.id} onSubmit={e=>decide(e,r.id)}><b>Solicitud #{r.id} · curso {r.courseId}</b><p>{r.method} · S/ {(r.amount/100).toFixed(2)} · {r.status} · {r.reference||'Sin referencia'}</p>
 <label>Referencia comprobada<input name="reference" required pattern="[A-Za-z0-9-]{4,100}"/></label><label>Decisión<select name="decision"><option value="approve">Aprobar tras verificar</option><option value="reject">Rechazar</option></select></label><button>Registrar decisión</button></form>):<p>No hay operaciones pendientes.</p>}</section>
}
