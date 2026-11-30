const modal=document.querySelector('#login-modal');
const show=()=>{modal.classList.add('is-open');modal.setAttribute('aria-hidden','false');document.body.style.overflow='hidden';setTimeout(()=>document.querySelector('#login-email').focus(),40)};
const hide=()=>{modal.classList.remove('is-open');modal.setAttribute('aria-hidden','true');document.body.style.overflow=''};
document.querySelectorAll('#open-login,#hero-login,#cta-login,[data-open-login]').forEach(b=>b.addEventListener('click',show));
document.querySelectorAll('[data-close-login]').forEach(b=>b.addEventListener('click',hide));
document.addEventListener('keydown',e=>{if(e.key==='Escape')hide()});
document.querySelector('#menu-toggle').addEventListener('click',()=>document.querySelector('.site-header nav').classList.toggle('is-open'));
document.querySelectorAll('.site-header nav a').forEach(a=>a.addEventListener('click',()=>document.querySelector('.site-header nav').classList.remove('is-open')));
document.querySelector('#show-demo').addEventListener('click',()=>{document.querySelector('#login-email').value='admin@jheyvx.edu';document.querySelector('#login-password').value='JheyvxDemo2026!';document.querySelector('#login-error').textContent='Cuenta de muestra seleccionada. Pulsa “Entrar a AulaVX”.'});
document.querySelector('#login-form').addEventListener('submit',e=>{e.preventDefault();const email=document.querySelector('#login-email').value.trim().toLowerCase();const password=document.querySelector('#login-password').value;const error=document.querySelector('#login-error');if(email!=='admin@jheyvx.edu'||password!=='JheyvxDemo2026!'){error.textContent='Esta portada solo tiene una cuenta de demostración. Inicia la plataforma completa con Docker para cuentas conectadas a MySQL.';return}sessionStorage.setItem('jheyvx-demo-session','active');location.href='campus/index.html'});

document.querySelectorAll('[data-filter]').forEach(button=>button.addEventListener('click',()=>{document.querySelectorAll('[data-filter]').forEach(b=>b.classList.toggle('active',b===button));document.querySelectorAll('[data-course-type]').forEach(card=>card.hidden=button.dataset.filter!=='all'&&card.dataset.courseType!==button.dataset.filter)}));
