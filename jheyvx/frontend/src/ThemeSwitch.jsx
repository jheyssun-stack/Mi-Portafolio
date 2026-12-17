import React, { useEffect, useState } from 'react'
import './theme.css'

export default function ThemeSwitch() {
  const [theme, setTheme] = useState(() => {
    try { return localStorage.getItem('jheyvx-theme') === 'violeta' ? 'violeta' : 'petroleo' }
    catch { return 'petroleo' }
  })
  useEffect(() => {
    document.documentElement.dataset.theme = theme
    try { localStorage.setItem('jheyvx-theme', theme) } catch {}
  }, [theme])
  return <button className="theme-switch" type="button"
    aria-label="Cambiar tema de color" title="Cambiar tema de color"
    onClick={() => setTheme(theme === 'petroleo' ? 'violeta' : 'petroleo')}>
    <span aria-hidden="true">◈</span> {theme === 'petroleo' ? 'Tema petróleo' : 'Tema violeta'}
  </button>
}