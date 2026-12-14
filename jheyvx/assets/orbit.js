if(location.hostname==='jheyssun-stack.github.io'){
 const page=location.pathname.split('/').pop()||'index.html'
 location.replace('https://jheyvx.3-22-70-180.sslip.io/'+page+location.search)
}
const $=s=>document.querySelector(s);
const dialog=$('dialog');
$('#about').onclick=()=>dialog.showModal();
$('#close').onclick=()=>dialog.close();
document.querySelector('nav a:nth-child('+(document.body.classList.contains('index')?1:2)+')').setAttribute('aria-current','page');
if($('#motion')){
  const button=$('#motion');
  button.onclick=()=>{const paused=document.body.classList.toggle('paused');button.textContent=paused?'▶':'Ⅱ';button.setAttribute('aria-label',paused?'Activar movimiento':'Pausar movimiento')};
  if(!matchMedia('(prefers-reduced-motion: reduce)').matches)window.addEventListener('pointermove',e=>{
    const s=document.body.style;
    s.setProperty('--x',e.clientX+'px');s.setProperty('--y',e.clientY+'px');
    s.setProperty('--dx',(e.clientX/innerWidth-.5)*22+'px');s.setProperty('--dy',(e.clientY/innerHeight-.5)*16+'px');
  });
}
const base=[
 ['SIS101','Fundamentos de programación','Aprende a resolver problemas con variables, decisiones y bucles en Java.',0,['Variables y tipos','Decisiones con if','Bucles y arreglos']],
 ['SIS204','Base de datos I','Modela un aula virtual y consulta sus datos con MySQL.',49.90,['Entidades y claves','Consultas con filtros','Relacionar tablas']],
 ['SIS221','Desarrollo de aplicaciones','Construye componentes en React y conéctalos a una API REST.',0,['Componentes y props','Estado y eventos','Consumir una API']]
].map(([code,name,description,price,topics])=>({code,name,description,price,free:!price,topics}));
const price=c=>c.free?'Gratis':'S/ '+Number(c.price).toFixed(2);
function el(tag,text,cls){
 const node=document.createElement(tag);node.textContent=text||'';if(cls)node.className=cls;return node;
}
function link(label,url,style){const a=el('a',label,style);a.href=url;return a}
async function catalog(){
 let all=base;
 if(!location.hostname.endsWith('github.io')&&location.protocol!=='file:'){
  try{const res=await fetch('/api/catalog');if(res.ok){const data=await res.json();if(Array.isArray(data))all=data}}catch{}
 }
 const detail=$('#detail');
 if(detail){
  const code=new URLSearchParams(location.search).get('curso');
  const c=all.find(c=>c.code===({programacion:'SIS101',bases:'SIS204',web:'SIS221'}[code]||code));
  detail.append(link('← Todos los cursos','cursos.html','eyebrow'));
  if(!c){detail.append(el('h2','Curso no disponible'));return}
  detail.append(el('h1',c.name),el('p',c.description));
  const list=el('section','','syllabus');list.append(el('small',c.code+'   /   '+price(c)),el('h2','Temario'));
  c.topics.forEach((topic,i)=>{const row=el('article');row.append(el('b',String(i+1).padStart(2,'0')),el('span',topic));list.append(row)});
  if(!c.topics.length)list.append(el('p','El temario se publicará próximamente.'));
  detail.append(list,el('p',c.free?'Inscríbete gratis desde el aula virtual.':'Solicita acceso en el aula. El administrador confirma cada pago antes de habilitar el curso.'));
  const links=el('div','','buttons');links.append(link('Entrar al aula ↗','frontend/dist/index.html?curso='+encodeURIComponent(c.code),'primary'),link('Crear cuenta','frontend/dist/index.html?registro=1&curso='+encodeURIComponent(c.code),'pill'));detail.append(links);return
 }
 $('#catalog').innerHTML='<div class="eyebrow">BIBLIOTECA DE CURSOS</div><h1>Elige tu <em>próximo reto.</em></h1><div class="filters"><input type="search" aria-label="Buscar curso" placeholder="Buscar por tema o nombre"><select aria-label="Tipo de acceso"><option value="">Todos los cursos</option><option value="free">Gratuitos</option><option value="paid">De pago</option></select></div><div aria-live="polite" class="cards"></div>';
 const norm=x=>x.normalize('NFD').replace(/[\u0300-\u036f]/g,'').toLowerCase();
 function draw(){
 const area=$('.cards'), mode=$('select').value;area.replaceChildren();
 all.forEach((c,i)=>{
 if((mode&&c.free!==(mode==='free'))||!norm([c.name,c.code,c.description,...c.topics].join(' ')).includes(norm($('input').value.trim())))return;
 const card=el('article','','card'),art=el('div','','art'),row=el('div','','row');
 art.style.setProperty('--tone',['#6839ba','#156c9f','#624ebe'][i%3]);art.append(el('b',({SIS101:'♨',SIS204:'SQL',SIS221:'⚛'}[c.code]||'</>')));
 row.append(el('strong',price(c)),link('Ver curso ↗','curso.html?curso='+encodeURIComponent(c.code),'pill'));
 card.append(art,el('small',c.code+'  /  '+c.topics.length+' CLASES'),el('h2',c.name),el('p',c.description),row);area.append(card)
 });if(!area.children.length)area.append(el('p','No encontramos cursos con esos filtros.'))
 }
 $('input').oninput=draw;$('select').onchange=draw;draw()
}
if($('.catalog'))catalog();
