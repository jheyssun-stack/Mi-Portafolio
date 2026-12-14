import React, { useEffect, useMemo, useState } from 'react'
import { api, apiUrl, login, logout, register } from './api.js'
import adminArt from './role-art/admin.svg'
import teacherArt from './role-art/teacher.svg'
import studentArt from './role-art/student.svg'
import { activityFor } from './lessonActivities.js'

const roles = {
  ADMIN: {
    slug: 'admin', label: 'Administrador', short: 'ADMINISTRACIÓN',
    description: 'Gestiona cursos, docentes, estudiantes, matrículas y configuración del campus.',
    access: 'Ingresa con la cuenta propietaria de Google verificada.', image: adminArt,
    icon: '✦', headline: 'Dirige el campus',
  },
  TEACHER: {
    slug: 'docente', label: 'Docente', short: 'ESPACIO DOCENTE',
    description: 'Publica clases y acompaña el progreso de tus estudiantes.',
    access: 'Tu cuenta docente debe ser creada por el administrador.', image: teacherArt,
    icon: '▤', headline: 'Enseña con propósito',
  },
  STUDENT: {
    slug: 'estudiante', label: 'Estudiante', short: 'AULA VIRTUAL',
    description: 'Inscríbete en cursos, revisa tus clases y sigue tu avance.',
    access: 'Puedes crear una cuenta gratuita para comenzar.', image: studentArt,
    icon: '◈', headline: 'Aprende a tu ritmo',
  },
}

function roleFrom(value) {
  const normalized = (value || '').toLowerCase()
  if (['admin', 'administrador'].includes(normalized)) return 'ADMIN'
  if (['docente', 'teacher', 'profesor'].includes(normalized)) return 'TEACHER'
  if (['estudiante', 'student', 'alumno'].includes(normalized)) return 'STUDENT'
  return null
}

function setAddress(role, create = false) {
  const query = new URLSearchParams()
  const course = new URLSearchParams(location.search).get('curso')
  if (role) query.set('rol', roles[role].slug)
  if (create) query.set('registro', '1')
  if (course) query.set('curso', course)
  const value = query.toString()
  history.replaceState({}, '', `${location.pathname}${value ? `?${value}` : ''}`)
}

export default function Access({ onLogin, oauthError = '' }) {
  const params = useMemo(() => new URLSearchParams(location.search), [])
  const initialRole = roleFrom(params.get('rol'))
    || roleFrom(sessionStorage.getItem('jheyvx-oauth-role'))
    || (params.get('registro') === '1' ? 'STUDENT' : null)
  const [role, choose] = useState(initialRole)
  const [create, mode] = useState(params.get('registro') === '1' && initialRole === 'STUDENT')
  const [providers, setProviders] = useState([])
  const [online, connected] = useState(null)
  const [busy, wait] = useState(false)
  const [show, view] = useState(false)
  const [error, fail] = useState(oauthError || (params.get('oauth') === 'failed'
    ? 'No se pudo completar el acceso. Comprueba la cuenta y la configuración del proveedor.' : ''))
  const selected = role ? roles[role] : null

  useEffect(() => {
    if (location.hostname.endsWith('.github.io') && !window.JHEYVX_CONFIG?.apiBaseUrl) {
      connected(false)
      return
    }
    api.get('/api/auth/providers').then(value => {
      setProviders(Array.isArray(value) ? value : [])
      connected(true)
    }).catch(() => connected(false))
  }, [])

  function chooseRole(nextRole, registerMode = false) {
    choose(nextRole)
    mode(registerMode)
    fail('')
    sessionStorage.removeItem('jheyvx-oauth-role')
    setAddress(nextRole, registerMode)
  }

  function backToRoles() {
    choose(null)
    mode(false)
    fail('')
    sessionStorage.removeItem('jheyvx-oauth-role')
    setAddress(null)
  }

  async function send(event) {
    event.preventDefault()
    if (!online || busy || !role) return
    const form = new FormData(event.currentTarget)
    wait(true)
    fail('')
    try {
      const account = create
        ? await register(form.get('name'), form.get('email'), form.get('password'), 'Por asignar')
        : await login(form.get('email'), form.get('password'))
      if (account.role !== role) {
        logout()
        throw new Error(`Esta cuenta no tiene perfil de ${selected.label.toLowerCase()}. Elige el acceso que corresponde a tu cuenta.`)
      }
      sessionStorage.removeItem('jheyvx-oauth-role')
      onLogin(account)
    } catch (err) {
      fail(err.message)
    } finally {
      wait(false)
    }
  }

  function startSocial(event, provider) {
    event.preventDefault()
    sessionStorage.setItem('jheyvx-oauth-role', role)
    location.assign(apiUrl(`/oauth2/authorization/${provider}`))
  }

  const socialProviders = role === 'STUDENT'
    ? providers
    : role === 'ADMIN' ? providers.filter(provider => provider === 'google') : []

  return <main className={`access-screen ${selected ? `access-${selected.slug}` : 'access-selector'}`}>
    <div className="access-glow access-glow-one" aria-hidden="true" />
    <div className="access-glow access-glow-two" aria-hidden="true" />
    <header className="access-topbar">
      <a className="access-brand" href="../../index.html"><b>JV</b><span>JHEYVX <small>ACADEMY</small></span></a>
      <a className="access-home" href="../../index.html">← Volver al inicio</a>
    </header>

    {!selected ? <section className="access-selector-wrap">
      <div className="access-intro">
        <small className="access-kicker"><i /> CAMPUS DIGITAL · JHEYVX</small>
        <h1>Un espacio para<br/><em>cada camino.</em></h1>
        <p>Elige tu perfil para entrar al aula. Cada cuenta tiene herramientas y permisos distintos.</p>
      </div>
      <div className="role-grid" aria-label="Elige tu perfil">
        {Object.entries(roles).map(([key, item], index) => <button
          className={`role-card role-card-${item.slug}`} key={key} onClick={() => chooseRole(key)}>
          <span className="role-index">0{index + 1} / PERFIL</span>
          <span className="role-symbol" aria-hidden="true">{item.icon}</span>
          <strong>{item.label}</strong>
          <span>{item.description}</span>
          <i>Entrar a mi espacio <b>↗</b></i>
        </button>)}
      </div>
      <p className="access-security-note"><span>✦</span> Las cuentas docentes se habilitan desde administración. El registro abierto es solo para estudiantes.</p>
    </section> : <section className="access-login-layout">
      <div className="access-visual">
        <button className="access-back" onClick={backToRoles}>← Elegir otro perfil</button>
        <div className="access-visual-copy">
          <small className="access-kicker"><i /> {selected.short} · JHEYVX ACADEMY</small>
          <h1>{selected.headline.split(' ')[0]}<br/><em>{selected.headline.split(' ').slice(1).join(' ')}</em></h1>
          <p>{selected.description}</p>
          <div className="access-orbit-frame">
            <span className="access-orbit-ring ring-one" />
            <span className="access-orbit-ring ring-two" />
            <img src={selected.image} alt={`Ilustración 3D del espacio de ${selected.label.toLowerCase()}`} />
            <b className="access-float access-float-a">{selected.icon}</b>
            <b className="access-float access-float-b">JV</b>
          </div>
        </div>
        <div className="access-visual-foot"><span>APRENDE · ENSEÑA · CREA</span><span>PERFIL {role}</span></div>
      </div>

      <section className="access-form-wrap">
        <form className="access-form" onSubmit={send}>
          <div className="access-form-mark">{selected.icon}</div>
          <small className="access-kicker">{selected.short}</small>
          <h2>{create ? 'Crea tu cuenta' : `Hola, ${selected.label.toLowerCase()}`}</h2>
          <p>{create ? 'Regístrate como estudiante y empieza a aprender.' : selected.access}</p>

          {online === null ? <p className="access-status" role="status">Conectando con el aula…</p> : !online ? <aside className="access-alert" role="status">
            <b>El servidor del aula no responde</b>
            <span>El acceso se habilitará cuando la plataforma esté publicada y conectada al servidor.</span>
            <button type="button" onClick={() => location.reload()}>Reintentar conexión</button>
          </aside> : role === 'ADMIN' ? <>
            <div className="admin-account"><span>CUENTA PROPIETARIA</span><strong>jheyssun@gmail.com</strong><small>Usa Google con este correo. Las demás cuentas administrativas ingresan con el correo y contraseña definidos por el administrador.</small></div>
            {socialProviders.includes('google')
              ? <a className="social-action" href={apiUrl('/oauth2/authorization/google')} onClick={event => startSocial(event, 'google')}><b className="google-g">G</b> Continuar con Google <i>↗</i></a>
              : <div className="access-alert"><b>Google aún no está conectado</b><span>El proveedor Google debe estar configurado en el servidor para permitir el acceso de administración.</span></div>}
            <div className="social-divider">o usa tu cuenta administrativa</div>
            <label>Correo electrónico<input autoComplete="username" name="email" type="email" required maxLength="150" defaultValue="jheyssun@gmail.com" placeholder="correo@dominio.com"/></label>
            <label>Contraseña<span className="password-field"><input type={show ? 'text' : 'password'} name="password" autoComplete="current-password" required placeholder="Tu contraseña administrativa"/><button type="button" onClick={() => view(!show)}>{show ? 'Ocultar' : 'Ver'}</button></span></label>
            {error && <p className="access-error" role="alert">{error}</p>}
            <button className="access-submit" disabled={busy}>{busy ? 'Un momento…' : 'Iniciar sesión'} <i>↗</i></button>
          </> : <>
            {create && <label>Nombre completo<input autoComplete="name" name="name" required minLength="3" maxLength="140" placeholder="Tu nombre y apellidos"/></label>}
            <label>Correo electrónico<input autoComplete="email" name="email" type="email" required maxLength="150" placeholder="nombre@correo.com"/></label>
            <label>Contraseña<span className="password-field"><input type={show ? 'text' : 'password'} name="password" autoComplete={create ? 'new-password' : 'current-password'} required minLength={create ? 8 : 1} maxLength="72" placeholder={create ? 'Mínimo 8 caracteres' : 'Tu contraseña'}/><button type="button" onClick={() => view(!show)}>{show ? 'Ocultar' : 'Ver'}</button></span></label>
            {error && <p className="access-error" role="alert">{error}</p>}
            <button className="access-submit" disabled={busy}>{busy ? 'Un momento…' : create ? 'Crear cuenta gratis' : 'Iniciar sesión'} <i>↗</i></button>
            {role === 'STUDENT' && <div className="access-register-switch">{create ? '¿Ya tienes cuenta?' : '¿Primera vez aquí?'} <button type="button" onClick={() => chooseRole('STUDENT', !create)}>{create ? 'Inicia sesión' : 'Regístrate gratis'}</button></div>}
            {role === 'TEACHER' && <div className="teacher-note">¿Aún no tienes cuenta docente? Pide al administrador que habilite tu correo.</div>}
            {socialProviders.length > 0 && <><div className="social-divider">o continúa con</div><div className="social-row">{socialProviders.map(provider => <a key={provider} className="social-action" href={apiUrl(`/oauth2/authorization/${provider}`)} onClick={event => startSocial(event, provider)}><b className={provider === 'google' ? 'google-g' : 'facebook-g'}>{provider === 'google' ? 'G' : 'f'}</b>{provider === 'google' ? 'Google' : 'Facebook'} <i>↗</i></a>)}</div></>}
            {role === 'STUDENT' && !create && <small className="access-privacy">Al registrarte obtienes un perfil de estudiante. Las cuentas docentes y administrativas no se crean desde este formulario.</small>}
          </>}
          {role === 'ADMIN' && <small className="access-privacy">Acceso protegido. La cuenta administradora no tiene una contraseña pública en la página.</small>}
        </form>
        <footer className="access-form-footer">JV · JHEYVX ACADEMY <span>ACCESO SEGURO</span></footer>
      </section>
    </section>}
  </main>
}

export function Lessons({ courseId, courseCode, courseName }) {
  const [list, setList] = useState(null)
  const [error, setError] = useState('')
  const [busy, setBusy] = useState(false)
  const [answers, setAnswers] = useState({})
  const [checked, setChecked] = useState({})
  const [copied, setCopied] = useState('')

  async function open() {
    setError('')
    setBusy(true)
    try { setList(await api.get('/api/courses/' + courseId + '/lessons')) }
    catch (err) { setError(err.message) }
    finally { setBusy(false) }
  }

  async function complete(id) {
    setBusy(true)
    setError('')
    try {
      await api.post('/api/lessons/' + id + '/complete', {})
      setList(items => items.map(item => item.id === id ? { ...item, done: true } : item))
    } catch (err) { setError(err.message) }
    finally { setBusy(false) }
  }

  async function copyCode(id, code) {
    try {
      await navigator.clipboard.writeText(code)
      setCopied(id)
      window.setTimeout(() => setCopied(''), 1800)
    } catch { setError('No se pudo copiar automáticamente. Selecciona el código y cópialo manualmente.') }
  }

  function checkActivity(id, activity) {
    const value = answers[id]
    if (activity.type === 'quiz') {
      const correct = Number(value) === activity.answer
      setChecked(previous => ({ ...previous, [id]: { correct, message: activity.feedback } }))
      return
    }
    const enough = String(value || '').trim().length >= 20
    setChecked(previous => ({ ...previous, [id]: { correct: enough, message: enough ? activity.feedback : 'Escribe al menos 20 caracteres para guardar tu reflexión como autoevaluación.' } }))
  }

  const completedCount = list?.filter(item => item.done).length || 0
  return <div className="reader">
    <button className="reader-open" disabled={busy} onClick={list ? () => setList(null) : open}>
      {busy ? 'Cargando…' : list ? 'Cerrar el aula' : 'Entrar al aula →'}
    </button>
    {list && (list.length === 0
      ? <p className="reader-empty">El docente todavía no ha publicado clases para este curso.</p>
      : <div className="classroom-content">
        <header className="classroom-heading">
          <div><small>ESPACIO DE APRENDIZAJE · {courseCode || 'JHEYVX'}</small><h4>{courseName || 'Clases del curso'}</h4><p>Lee la explicación, revisa el ejemplo, completa la práctica y responde la pregunta de repaso.</p></div>
          <div className="class-progress"><b>{completedCount}<span>/{list.length}</span></b><small>CLASES<br/>COMPLETADAS</small></div>
        </header>
        <div className="class-progress-track"><i style={{ width: `${list.length ? completedCount / list.length * 100 : 0}%` }}/></div>
        <div className="lesson-list">{list.map((lesson, index) => {
          const parts = String(lesson.content || '').split(/\n\s*\n/).map(value => value.trim()).filter(Boolean)
          const hasCode = parts.length > 1 && /[{};]|\b(SELECT|CREATE|INSERT|UPDATE|DELETE|function|const|import|public class)\b/.test(parts[1])
          const code = hasCode ? parts[1] : ''
          const practice = parts.slice(hasCode ? 2 : 1).join('\n\n')
          const activity = activityFor(courseCode, index, lesson.title)
          const result = checked[lesson.id]
          const canComplete = lesson.done || result?.correct
          return <details className="lesson-unit" key={lesson.id} open={index === 0}>
            <summary><span className="lesson-number">{String(index + 1).padStart(2, '0')}</span><span className="lesson-summary"><small>{lesson.done ? 'COMPLETADA' : `CLASE ${String(index + 1).padStart(2, '0')} · LECTURA Y PRÁCTICA`}</small><b>{lesson.title}</b></span><i>{lesson.done ? '✓' : '＋'}</i></summary>
            <div className="lesson-body">
              <section className="lesson-explanation"><small>01 · CONCEPTO CLAVE</small><p>{parts[0] || 'Revisa el tema y sigue las actividades guiadas.'}</p></section>
              {code && <section className="lesson-code"><header><span><i/> EJEMPLO DE CÓDIGO</span><button type="button" onClick={() => copyCode(lesson.id, code)}>{copied === lesson.id ? 'Copiado ✓' : 'Copiar código'}</button></header><pre><code>{code}</code></pre></section>}
              {practice && <section className="lesson-practice"><small>02 · PRÁCTICA GUIADA</small><p>{practice}</p></section>}
              <section className="lesson-quiz">
                <div className="quiz-title"><span>03</span><div><small>COMPRUEBA LO APRENDIDO</small><b>{activity.type === 'quiz' ? 'Pregunta de repaso' : 'Reflexión de cierre'}</b></div></div>
                <p className="quiz-prompt">{activity.prompt}</p>
                {activity.type === 'quiz' ? <div className="quiz-options">{activity.options.map((option, optionIndex) => <label className={answers[lesson.id] === String(optionIndex) ? 'selected' : ''} key={option}><input type="radio" name={`question-${lesson.id}`} value={optionIndex} checked={answers[lesson.id] === String(optionIndex)} onChange={event => { setAnswers(previous => ({ ...previous, [lesson.id]: event.target.value })); setChecked(previous => ({ ...previous, [lesson.id]: null })) }}/><span>{String.fromCharCode(65 + optionIndex)}</span>{option}</label>)}</div>
                  : <textarea className="reflection-input" value={answers[lesson.id] || ''} onChange={event => { setAnswers(previous => ({ ...previous, [lesson.id]: event.target.value })); setChecked(previous => ({ ...previous, [lesson.id]: null })) }} rows="3" placeholder="Escribe tu respuesta con tus propias palabras…"/>}
                {result && <p className={`quiz-feedback ${result.correct ? 'correct' : 'retry'}`} role="status">{result.correct ? '✓ ' : '↻ '}{result.message}</p>}
                {!lesson.done && <div className="lesson-actions"><button type="button" className="quiz-check" onClick={() => checkActivity(lesson.id, activity)}>{activity.type === 'quiz' ? 'Revisar respuesta' : 'Guardar reflexión'}</button><button type="button" className="lesson-done" disabled={!canComplete || busy} onClick={() => complete(lesson.id)}>{busy ? 'Guardando…' : 'Marcar clase completada ✓'}</button></div>}
                {lesson.done && <p className="quiz-feedback correct">✓ Esta clase ya forma parte de tu progreso.</p>}
              </section>
            </div>
          </details>
        })}</div>
      </div>)}
    {error && <p className="reader-error" role="alert">{error}</p>}
  </div>
}

export function Publish({ courses }) {
  const [message, set] = useState('')
  async function save(event) { event.preventDefault(); const form = event.currentTarget, data = new FormData(form); try { await api.post('/api/courses/' + data.get('course') + '/lessons', { title: data.get('title'), content: data.get('content') }); form.reset(); set('Clase publicada.') } catch (error) { set(error.message) } }
  return <details className="writer"><summary>Publicar una clase</summary><form onSubmit={save}><label>Curso<select required name="course">{courses.map(course => <option value={course.id} key={course.id}>{course.name}</option>)}</select></label><label>Título<input required name="title" maxLength="140"/></label><label>Contenido<textarea rows="7" required name="content" maxLength="6000" placeholder="Explicación, código y ejercicio separados por una línea en blanco"/></label><button className="add">Publicar</button> <span role="status">{message}</span></form></details>
}
