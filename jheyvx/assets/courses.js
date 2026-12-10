(()=>{
  const cards=[...document.querySelectorAll('[data-course-type]')],grid=document.querySelector('#courseGrid'),search=document.querySelector('#courseSearch'),category=document.querySelector('#categoryFilter'),level=document.querySelector('#levelFilter'),sort=document.querySelector('#sortCourses'),count=document.querySelector('#resultsCount'),empty=document.querySelector('#emptyCourses'),clear=document.querySelector('#clearFilters'),buttons=[...document.querySelectorAll('[data-filter]')];
  if(!grid||!cards.length)return;
  const params=new URLSearchParams(location.search),initialArea=params.get('area');
  if(initialArea&&category.querySelector(`[value="${CSS.escape(initialArea)}"]`))category.value=initialArea;
  let type='all';
  const run=()=>{
    const q=(search.value||'').trim().toLocaleLowerCase('es'),cat=category.value,lvl=level.value;
    const visible=cards.filter(card=>(type==='all'||card.dataset.courseType===type)&&(cat==='all'||card.dataset.courseCategory===cat)&&(lvl==='all'||card.dataset.courseLevel===lvl)&&(!q||card.dataset.search.includes(q)||card.textContent.toLocaleLowerCase('es').includes(q)));
    cards.forEach(card=>card.hidden=!visible.includes(card));
    visible.sort((a,b)=>sort.value==='az'?a.querySelector('h2').textContent.localeCompare(b.querySelector('h2').textContent,'es'):sort.value==='price'?(a.dataset.courseType==='free'? -1:1):Number(a.dataset.courseCategory==='programacion'?0:a.dataset.courseCategory==='web'?1:2)-Number(b.dataset.courseCategory==='programacion'?0:b.dataset.courseCategory==='web'?1:2));
    visible.forEach(card=>grid.append(card));
    count.textContent=`${visible.length} ${visible.length===1?'curso disponible':'cursos disponibles'}`;
    empty.hidden=visible.length>0;
  };
  buttons.forEach(button=>button.addEventListener('click',()=>{type=button.dataset.filter;buttons.forEach(item=>{const active=item===button;item.classList.toggle('active',active);item.setAttribute('aria-pressed',String(active))});run()}));
  [search,category,level,sort].forEach(control=>control.addEventListener(control===search?'input':'change',run));
  clear.addEventListener('click',()=>{search.value='';category.value='all';level.value='all';sort.value='recommended';type='all';buttons.forEach((item,i)=>{const active=i===0;item.classList.toggle('active',active);item.setAttribute('aria-pressed',String(active))});run();search.focus()});
  document.addEventListener('keydown',e=>{if(e.key==='/'&&!['INPUT','TEXTAREA','SELECT'].includes(document.activeElement.tagName)){e.preventDefault();search.focus()}});
  run();
})();
