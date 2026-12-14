const activities = {
  SIS101: [
    {
      prompt: '¿Qué resultado imprime 31 / 2.0 en Java?',
      options: ['15', '15.5', '16'],
      answer: 1,
      feedback: 'Al usar 2.0, Java realiza división decimal. El resultado es 15.5.',
    },
    {
      prompt: 'Si nota vale 10, ¿qué rama ejecuta `nota >= 11`?',
      options: ['Aprobado', 'Repaso', 'Ninguna: el programa se detiene'],
      answer: 1,
      feedback: '10 no alcanza el límite 11, por eso el programa muestra “Repaso”.',
    },
    {
      prompt: 'Para {18, 15, 20, 17, 16}, ¿cuál es el promedio?',
      options: ['16.2', '17.2', '86'],
      answer: 1,
      feedback: 'La suma es 86. Al dividir 86 entre los 5 elementos se obtiene 17.2.',
    },
  ],
  SIS204: [
    {
      prompt: '¿Para qué sirve la clave primaria de una tabla?',
      options: ['Para distinguir cada fila', 'Para ordenar siempre por nombre', 'Para guardar varias filas iguales'],
      answer: 0,
      feedback: 'La clave primaria identifica una fila y no debe repetirse.',
    },
    {
      prompt: '¿Qué nombres devuelve `WHERE nombre LIKE "J%"`?',
      options: ['Los que terminan en J', 'Los que empiezan con J', 'Todos los nombres de una letra'],
      answer: 1,
      feedback: 'El comodín % representa cualquier texto después de la J.',
    },
    {
      prompt: '¿Qué conserva un LEFT JOIN cuando no hay matrícula?',
      options: ['El curso de la tabla izquierda', 'Solo las matrículas de la derecha', 'Ninguna fila'],
      answer: 0,
      feedback: 'LEFT JOIN conserva todas las filas de la tabla izquierda y completa con NULL si no hay coincidencia.',
    },
  ],
  SIS221: [
    {
      prompt: 'En `<Curso nombre="Java" />`, ¿qué recibe el componente?',
      options: ['Una prop llamada nombre con valor Java', 'Un estado global llamado Java', 'Una ruta del navegador'],
      answer: 0,
      feedback: 'El atributo JSX se convierte en la prop nombre que el componente puede leer.',
    },
    {
      prompt: '¿Qué hace `setN(valor => valor + 1)` al pulsar el botón?',
      options: ['Suma uno al estado anterior', 'Reinicia el estado', 'Cambia la URL'],
      answer: 0,
      feedback: 'La función recibe el estado anterior y calcula el siguiente valor de forma segura.',
    },
    {
      prompt: '¿Por qué revisar `response.ok` antes de leer una respuesta HTTP?',
      options: ['Para detectar una respuesta fallida', 'Para cambiar el método a POST', 'Para convertir JSON en JSX'],
      answer: 0,
      feedback: 'response.ok permite comprobar si el estado HTTP fue exitoso antes de procesar los datos.',
    },
  ],
}

export function activityFor(courseCode, index, lessonTitle) {
  const quiz = activities[String(courseCode || '').toUpperCase()]?.[index]
  if (quiz) return { ...quiz, type: 'quiz' }
  return {
    type: 'reflection',
    prompt: `Explica con tus palabras cómo aplicarías “${lessonTitle}” en una actividad de este curso.`,
    options: [],
    feedback: 'La respuesta queda como autoevaluación personal; consulta con tu docente si necesitas retroalimentación.',
  }
}
