(()=>{
  const button=document.querySelector('.nav-menu'),nav=document.querySelector('.main-nav');
  if(button&&nav){
    button.addEventListener('click',()=>{const open=nav.classList.toggle('open');button.setAttribute('aria-expanded',String(open));button.setAttribute('aria-label',open?'Cerrar navegación':'Abrir navegación')});
    document.addEventListener('keydown',e=>{if(e.key==='Escape'){nav.classList.remove('open');button.setAttribute('aria-expanded','false')}});
  }

  const slides=[...document.querySelectorAll('[data-hero-slide]')],dots=[...document.querySelectorAll('.hero-dots button')],carousel=document.querySelector('.academy-hero');
  if(slides.length>1&&carousel){
    let active=0,timer=null,paused=false;
    const reduced=window.matchMedia('(prefers-reduced-motion: reduce)').matches;
    const show=index=>{active=(index+slides.length)%slides.length;slides.forEach((slide,i)=>{const current=i===active;slide.classList.toggle('is-active',current);slide.setAttribute('aria-hidden',String(!current));slide.inert=!current});dots.forEach((dot,i)=>{const current=i===active;dot.classList.toggle('is-active',current);dot.setAttribute('aria-pressed',String(current))})};
    const stop=()=>{if(timer){clearInterval(timer);timer=null}};
    const start=()=>{stop();if(!reduced&&!paused)timer=setInterval(()=>show(active+1),7000)};
    carousel.querySelector('.hero-prev')?.addEventListener('click',()=>{show(active-1);start()});
    carousel.querySelector('.hero-next')?.addEventListener('click',()=>{show(active+1);start()});
    dots.forEach((dot,i)=>dot.addEventListener('click',()=>{show(i);start()}));
    carousel.addEventListener('mouseenter',()=>{paused=true;stop()});
    carousel.addEventListener('mouseleave',()=>{paused=false;start()});
    carousel.addEventListener('focusin',()=>{paused=true;stop()});
    carousel.addEventListener('focusout',e=>{if(!carousel.contains(e.relatedTarget)){paused=false;start()}});
    document.addEventListener('visibilitychange',()=>document.hidden?stop():start());
    start();
  }

  const reduce=window.matchMedia('(prefers-reduced-motion: reduce)').matches,fine=window.matchMedia('(pointer: fine)').matches;
  if(!reduce&&fine){let frame=0;document.addEventListener('pointermove',e=>{if(frame)return;frame=requestAnimationFrame(()=>{document.documentElement.style.setProperty('--pointer-x',`${(e.clientX/window.innerWidth)*100}%`);document.documentElement.style.setProperty('--pointer-y',`${(e.clientY/window.innerHeight)*100}%`);frame=0})},{passive:true})}
})();
