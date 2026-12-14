import React from 'react';

import {Lessons} from './Access.jsx'
export default function StudentLearningPage({ courses = [], enrollments = [], payments = {}, onEnroll }) {
  const active = enrollments.filter((item) => ['ACTIVE','COMPLETED'].includes(item.status));
  const pending = enrollments.filter((item) => item.status === 'PENDING');
  const activeIds = new Set(active.map((item) => Number(item.courseId)));
  const pendingIds = new Set(pending.map((item) => Number(item.courseId)));
  const wanted = new URLSearchParams(location.search).get('curso');
  const published = courses.filter((course) => course.active).sort((a,b)=>Number(b.code===wanted)-Number(a.code===wanted));
  const hasPaymentInfo = payments.provider && payments.provider !== 'Pendiente de configurar'
    || payments.payee || payments.instructions || payments.qrImageUrl || payments.checkoutUrl;

  return <>
    <header className="heading student-heading">
      <div><small>JHEYVX ACADEMY · ESPACIO PERSONAL</small><h1>Aprende a tu <em>ritmo.</em></h1>
        <p>Consulta tus inscripciones, revisa el temario y solicita acceso a las rutas disponibles.</p></div>
      <span>MI CAMPUS<br/>ESTUDIANTE</span>
    </header>

    <section className="student-class-list">
      <div className="student-section-title"><div><small>RUTAS EN LAS QUE ESTÁS INSCRITO</small><h2>Mis clases</h2></div><b>{active.length} activas</b></div>
      {active.length ? <div className="student-course-grid my-classroom">{active.map((item) => <article className="student-course-card enrolled-card" key={item.id}>
        <small>{item.courseCode} · PERIODO {item.term}</small><h3>{item.courseName}</h3><span>● Matrícula activa</span>
        <Lessons courseId={item.courseId} courseCode={item.courseCode} courseName={item.courseName}/>
      </article>)}</div> : <p className="student-empty">Todavía no tienes una clase activa. Inscríbete en una opción gratuita o solicita acceso a un curso pagado.</p>}
      {pending.length > 0 && <div className="student-pending"><b>{pending.length} solicitud{pending.length === 1 ? '' : 'es'} en revisión</b><span>El administrador debe aprobar el acceso después de revisar el pago fuera de la plataforma. Este sitio no cobra en línea.</span></div>}
    </section>

    <section className="student-class-list">
      <div className="student-section-title"><div><small>CATÁLOGO ACADÉMICO</small><h2>Explorar cursos</h2></div><span>Gratis · inscripción directa &nbsp; / &nbsp; Pagados · revisión manual</span></div>
      {published.length ? <div className="student-course-grid">{published.map((course, index) => {
        const id = Number(course.id), hasAccess = activeIds.has(id), hasRequest = pendingIds.has(id);
        return <article className={'student-course-card course-tone-' + (index % 3)} key={course.id}>
          <small>{course.code} · {course.credits} CRÉDITOS</small><h3>{course.name}</h3>
          <p>{course.description || 'Curso disponible en JHEYVX Academy.'}</p>
          <div className="student-course-foot"><b>{course.free ? 'GRATUITO' : `S/ ${Number(course.price || 0).toFixed(2)}`}</b>
            {hasAccess ? <a className="student-open-course" href={'../../curso.html?curso=' + encodeURIComponent(course.code)}>Ver temario ↗</a>
              : <button disabled={hasRequest} onClick={() => onEnroll(course)}>{hasRequest ? 'Solicitud enviada' : course.free ? 'Inscribirme ↗' : 'Solicitar acceso ↗'}</button>}
          </div>
        </article>;
      })}</div> : <p className="student-empty">Aún no hay cursos publicados. Vuelve a consultar más adelante.</p>}
      {published.some((course) => !course.free) && hasPaymentInfo && <PaymentInstructions payments={payments}/>}
    </section>
  </>;
}

function PaymentInstructions({ payments }) {
  return <aside className="student-payment-info"><div><small>ACCESO A CURSOS PAGADOS · REVISIÓN MANUAL</small><h3>{payments.provider || 'Instrucciones del administrador'}</h3>
    <p>{payments.payee && <><b>Beneficiario: {payments.payee}. </b></>}{payments.instructions || 'Solicita al administrador las instrucciones antes de realizar un pago.'}</p>
    <span>El registro de solicitud no confirma el pago. El administrador habilita el acceso manualmente.</span></div>
    {payments.checkoutUrl?.startsWith('https://') && <a className="student-open-course" href={payments.checkoutUrl} target="_blank" rel="noopener noreferrer">Pagar con tarjeta en {new URL(payments.checkoutUrl).hostname} ↗</a>}
    {payments.qrImageUrl?.startsWith('https://') && <img referrerPolicy="no-referrer" src={payments.qrImageUrl} alt="Código QR compartido por el administrador"/>}
  </aside>;
}
