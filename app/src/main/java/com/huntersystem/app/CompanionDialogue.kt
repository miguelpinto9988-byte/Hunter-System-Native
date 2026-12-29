package com.huntersystem.app

import org.json.JSONObject

enum class DialogueMoment { WELCOME, EXERCISE, SERIES, SURVEY, COMPLETED, GUIDE }
data class DialogueContext(
 val moment:DialogueMoment,
 val group:String="",
 val exercise:String="",
 val set:Int=0,
 val sets:Int=0,
 val target:Int=0,
 val seconds:Boolean=false,
 val cue:String="",
 val rpe:Int=0,
 val fatigue:Boolean=false
)

/**
 * Local, deterministic dialogue composer. Does not call an online model or invent
 * a measurement. Its input is the actual mission/exercise and saved RPE.
 */
object CompanionDialogue {
 private fun character(profile:JSONObject?)=companionKey(profile)
 private fun choose(date:String,context:DialogueContext,first:String,second:String):String {
  val seed=(date+context.moment.name+context.group+context.exercise).hashCode().ushr(1)
  return if(seed%2==0)first else second
 }
 private fun shortLine(id:String,moment:DialogueMoment):String=when(id){
  "igris"->when(moment){
   DialogueMoment.WELCOME->"Cazador, comenzamos con disciplina."
   DialogueMoment.EXERCISE->"Mantén el control de cada repetición."
   DialogueMoment.SERIES->"Registra la serie con precisión."
   DialogueMoment.SURVEY->"Evalúa el esfuerzo con sinceridad."
   DialogueMoment.COMPLETED->"Misión cumplida. Descansa."
   DialogueMoment.GUIDE->"La técnica es prioritaria."
  }
  "iron"->when(moment){
   DialogueMoment.WELCOME->"¡Vamos, equipo! A trabajar."
   DialogueMoment.EXERCISE->"¡Firme y con buena técnica!"
   DialogueMoment.SERIES->"¡Una serie más registrada!"
   DialogueMoment.SURVEY->"¡Cuéntame cuánto te exigió!"
   DialogueMoment.COMPLETED->"¡Buen trabajo, a recuperar!"
   DialogueMoment.GUIDE->"¡Avanza sin perder la forma!"
  }
  "tank"->when(moment){
   DialogueMoment.WELCOME->"Estoy aquí. Vamos a tu ritmo."
   DialogueMoment.EXERCISE->"Muévete con calma y estabilidad."
   DialogueMoment.SERIES->"Buen momento para revisar cómo estás."
   DialogueMoment.SURVEY->"Escucha tu cuerpo y responde."
   DialogueMoment.COMPLETED->"Ahora toca recuperarte."
   DialogueMoment.GUIDE->"Prioriza comodidad y control."
  }
  "beru"->when(moment){
   DialogueMoment.WELCOME->"¡El desafío nos reclama, cazador!"
   DialogueMoment.EXERCISE->"¡Concentra tu energía en el gesto!"
   DialogueMoment.SERIES->"¡La serie está en tus manos!"
   DialogueMoment.SURVEY->"¡Revela el esfuerzo de esta batalla!"
   DialogueMoment.COMPLETED->"¡Victoria! La recuperación también cuenta."
   DialogueMoment.GUIDE->"¡Poder con técnica, no con prisa!"
  }
  else->when(moment){
   DialogueMoment.WELCOME->"Revisemos qué toca hoy."
   DialogueMoment.EXERCISE->"Observa la secuencia y tu ejecución."
   DialogueMoment.SERIES->"Anotemos lo que hiciste realmente."
   DialogueMoment.SURVEY->"Tu valoración ayudará a revisar el plan."
   DialogueMoment.COMPLETED->"Sesión registrada. Revisaremos los datos."
   DialogueMoment.GUIDE->"Comparemos lo previsto con tus registros."
  }
 }
 /** Same established local personalities, with the exact tutorial instruction
  * unchanged. Never reuse a training-specific sentence that misstates an UI action. */
 // Actual registration/saved name, never a hard-coded or generic address.
 // Preserve accents, spaces and punctuation while removing control/format marks.
 internal fun tutorialDisplayName(raw:String?):String=
  raw.orEmpty().map{if(it.isWhitespace())' ' else it}.joinToString("")
   .filter{!Character.isISOControl(it)&&Character.getType(it)!=Character.FORMAT.toInt()}
   .trim().replace(Regex(" +")," ").take(40).trim()

 private fun companionPresentationName(spec:MonarchCompanionSpec)=
  spec.title.split(" ").joinToString(" "){it.lowercase().replaceFirstChar{c->c.uppercase()}}

 internal fun tutorialIntroduction(spec:MonarchCompanionSpec,userName:String?):String{
  val name=tutorialDisplayName(userName)
  val own=companionPresentationName(spec)
  val introduction=if(name.isEmpty())"Soy" else "$name, soy"
  val beru=if(name.isEmpty())"¡Oh, mi rey!" else "¡Oh, mi rey, $name!"
  return when(spec.asset){
   "igris"->"$introduction $own. Seré tu acompañante y te guiaré en tu camino de entrenamiento, con disciplina."
   "iron"->if(name.isEmpty())"¡Soy $own! Te acompañaré y guiaré durante tu entrenamiento, con determinación."
       else "¡$name, soy $own! Te acompañaré y guiaré durante tu entrenamiento, con determinación."
   "tank"->"$introduction $own. Estoy aquí para acompañarte y guiarte durante tu entrenamiento, a tu ritmo."
   "beru"->"$beru Soy $own. Lo acompañaré y guiaré durante su camino de entrenamiento."
   "tusk"->"$introduction $own. Te acompañaré y guiaré durante tu entrenamiento, paso a paso y a tu ritmo."
   else->"$introduction $own. Te acompañaré y guiaré durante tu entrenamiento; revisaremos juntos las opciones."
  }
 }

 fun tutorialInstruction(asset:String,step:String,instruction:String,userName:String?=null):String {
  val name=tutorialDisplayName(userName)
  val comma=if(name.isEmpty())"" else ", $name"
  // A short transition when the main tour starts, not another full introduction.
  val opening=if(step=="profile-entry")when(asset){
   "igris"->"Continuemos nuestro recorrido$comma."
   "iron"->"¡Sigamos con determinación$comma!"
   "tank"->"Seguimos a tu ritmo$comma."
   "beru"->"¡Oh, mi rey$comma! Continuemos."
   "tusk"->"Sigamos paso a paso$comma."
   else->"Continuemos con las opciones$comma."
  }else{
   // Use character-specific transitions at meaningful changes of subject only.
   // Explanations in between are direct; no recurring catchphrase is attached
   // mechanically to every control. The actual instruction is never altered.
   val voice=when(asset){"igris"->0;"iron"->1;"tank"->2;"beru"->3;"tusk"->4;else->5}
   val contextual=when(step){
    "profile-level"->listOf(
      "Elige un esfuerzo acorde a tu experiencia$comma.",
      "¡Empecemos por donde estás hoy$comma!",
      "Encuentra un nivel cómodo para empezar$comma.",
      "Mi rey$comma, el nivel debe ajustarse a su experiencia.",
      "Valora tu técnica antes de avanzar$comma.",
      "Empecemos por tu experiencia$comma.")
    "profile-modality"->listOf(
      "Ahora define cómo organizarás tu entrenamiento.",
      "¡Decide cómo quieres entrenar!",
      "Escoge la modalidad que mejor encaje en tu día.",
      "El Sistema seguirá la modalidad que prefiera.",
      "La estructura del entrenamiento importa.",
      "Puedes elegir tu forma de entrenar.")
    "profile-equipment"->listOf(
      "Prepararemos el entrenamiento con los recursos reales.",
      "¡Trabajemos con lo que tienes!",
      "No necesitas tener todo el equipo.",
      "Usaremos el material a su alcance.",
      "Identifica primero tu material disponible.",
      "Veamos qué equipo tienes.")
    "profile-week"->listOf(
      "Distribuye el esfuerzo y la recuperación.",
      "¡Cada jornada cuenta, incluido el descanso!",
      "También está bien reservar días de descanso.",
      "Su calendario marcará el ritmo de las sesiones.",
      "Organizar la semana facilita la recuperación.",
      "Organiza tus días según puedas entrenar.")
    "profile-health"->listOf(
      "Las precauciones tienen prioridad.",
      "Entrenar bien también significa cuidarse.",
      "Pon tu bienestar por delante del esfuerzo.",
      "Su bienestar es lo primero.",
      "Respeta las señales de tu cuerpo.",
      "Revisa estas precauciones antes de seguir.")
    "profile-companion"->listOf(
      "Puedes escoger quién te acompañará.",
      "¡Elige a tu compañero de entrenamiento!",
      "Elige a quien te haga sentir cómodo.",
      "Puede elegir quién estará a su lado.",
      "El acompañante es una elección personal.",
      "Escoge a quien prefieras.")
    "boss"->listOf(
      "Este reto requiere preparación.",
      "¡Aquí tienes un reto extra!",
      "Puedes dejar este reto para otro día.",
      "Aquí hay un desafío adicional, mi rey.",
      "Considera el reto cuando estés preparado.",
      "Conoce este reto opcional.")
    "missions-entry"->listOf(
      "Revisa tu entrenamiento previsto$comma.",
      "¡Vamos a ver lo que tienes por delante$comma!",
      "Veamos qué tienes previsto para hoy$comma.",
      "Aquí están sus misiones, mi rey$comma.",
      "Consultemos tu planificación$comma.",
      "Revisemos tu calendario$comma.")
    "routines-entry"->listOf(
      "Una sesión adicional es una decisión tuya.",
      "¡También puedes entrenar por tu cuenta!",
      "Si te apetece otra sesión, aquí tienes opciones.",
      "Puede elegir sesiones adicionales a voluntad.",
      "Aquí puedes complementar tu plan.",
      "Explora entrenamientos adicionales.")
    "gym-entry"->listOf(
      "Si entrenas con máquinas, entra aquí.",
      "¡Veamos qué puedes hacer en el gimnasio!",
      "Si hoy tienes máquinas disponibles, esta es tu sección.",
      "Aquí está su espacio de entrenamiento con máquinas.",
      "Pasemos a las sesiones con equipamiento.",
      "Aquí se preparan las sesiones de gimnasio.")
    "exercises-entry"->listOf(
      "Conoce los movimientos antes de practicarlos.",
      "¡Descubre cómo se hace cada movimiento!",
      "Aprende cada ejercicio a tu ritmo.",
      "Aquí puede consultar cada movimiento.",
      "Observa la técnica de cada ejercicio.",
      "Consulta cómo realizar los ejercicios.")
    else->null
   }
   contextual?.get(voice).orEmpty()
  }
  return if(opening.isBlank())instruction else "$opening $instruction"
 }
 /**
  * Detailed controls can be described as one checklist or successive short
  * speech bubbles. Each version preserves the same actions and precautions.
  * A page never changes the tutorial's actual focus or performs an action.
  */
 fun tutorialPages(asset:String,step:String,instruction:String,userName:String?=null):List<String>{
  val specific=when(step){
   "profile-body-map"->when(asset){
    "igris"->listOf("1. Selecciona la zona afectada.\n2. Indica la condición.\n3. Confirma las zonas.\nLas precauciones siguen aunque pauses los filtros opcionales. El mapa no diagnostica ni sustituye una evaluación profesional.")
    "iron"->listOf("¡Señala dónde tienes la molestia! Elige su condición y confirma las zonas. Esas precauciones se mantienen incluso con los filtros en pausa. Esto no es un diagnóstico ni reemplaza una evaluación profesional.")
    "tank"->listOf("Si alguna zona te molesta, tómate un momento. Tócala en el mapa, indica su condición y confirma las zonas.","Aunque pauses los filtros opcionales, el Sistema sigue respetando esas precauciones. El mapa no diagnostica ni reemplaza una evaluación profesional.")
    "beru"->listOf("Marque la zona afectada, mi rey. Indique su condición y confirme las zonas para que el Sistema las tenga en cuenta.","Incluso si pausa los filtros opcionales, sus precauciones permanecen. El mapa no ofrece diagnósticos ni sustituye una evaluación profesional.")
    "tusk"->listOf("Primero, toca la zona del cuerpo afectada.","Después, indica qué condición tiene y confirma las zonas seleccionadas.","El Sistema mantendrá esas precauciones aunque pauses los filtros opcionales. Recuerda: el mapa no diagnostica ni sustituye una evaluación profesional.")
    else->listOf("Registra la zona afectada y su condición. Confirma las zonas para aplicar sus precauciones.","Estas precauciones permanecen con los filtros opcionales en pausa. El mapa no diagnostica ni sustituye una evaluación profesional.")
   }
   "profile-organization"->when(asset){
    "igris"->listOf("• Por rondas: una serie de cada ejercicio; después repites el ciclo.\n• Por ejercicios: completa todas las series de uno antes de pasar al siguiente.")
    "iron"->listOf("¡Dos maneras de organizarte! Haz una serie de cada ejercicio y repite la ronda, o termina todas las series de un ejercicio antes de pasar al siguiente.")
    "tank"->listOf("Puedes ir alternando: una serie de cada ejercicio y después repites el ciclo. O puedes terminar las series de un ejercicio antes de pasar a otro. Escoge lo que te resulte cómodo.")
    "beru"->listOf("Por rondas, mi rey: una serie de cada movimiento y se repite el ciclo. Por ejercicios, completa todas las series de uno antes de continuar al siguiente.")
    "tusk"->listOf("Por rondas: haces una serie de cada ejercicio. Cuando terminas el ciclo, empiezas otra ronda.","Por ejercicios: completas todas las series del primer ejercicio antes de pasar al siguiente.")
    else->null
   }
   "profile-rest"->when(asset){
    "igris"->listOf("Selecciona 30, 60 o 90 segundos.\n• Por ejercicios: entre series y al cambiar de ejercicio.\n• Por rondas: entre rondas completas.\nEl plan puede ajustar la pausa.")
    "iron"->listOf("¡Recupera energía! Elige 30, 60 o 90 segundos. Descansas entre series y ejercicios, o entre rondas completas si entrenas por rondas. El plan puede ajustar esa pausa.")
    "tank"->listOf("Escoge una pausa de 30, 60 o 90 segundos, según te resulte cómodo. Por ejercicios se aplica entre series y al cambiar de ejercicio; por rondas, entre rondas completas. El plan puede ajustar ese descanso.")
    "beru"->listOf("Elija 30, 60 o 90 segundos de recuperación. Su descanso se aplica entre series y ejercicios, o entre rondas completas, según la organización escogida. El plan puede ajustar la pausa.")
    "tusk"->listOf("Elige 30, 60 o 90 segundos para recuperarte.","Por ejercicios, la pausa llega entre series y al cambiar de ejercicio. Por rondas, después de completar la ronda. El plan puede ajustar esa pausa.")
    else->null
   }
   "profile-health"->when(asset){
    "igris"->listOf("Activos: se aplican los filtros opcionales marcados.\nEn pausa: dejan de aplicarse y pueden aparecer alternativas antes excluidas.\nLas restricciones de salud y zonas del mapa corporal se respetan siempre.")
    "iron"->listOf("Con los filtros activos se respetan tus indicaciones opcionales. En pausa, el Sistema puede ofrecer más opciones. ¡Las restricciones de salud y del mapa corporal siguen aplicándose siempre!")
    "tank"->listOf("Al activar los filtros, el Sistema aplica las indicaciones opcionales que marcaste. Si los pausas, pueden aparecer alternativas antes excluidas.","No te preocupes: las restricciones de salud y del mapa corporal se respetan siempre.")
    "beru"->listOf("Con los filtros activos, el Sistema sigue las indicaciones opcionales que haya marcado. Si los pausa, pueden aparecer alternativas antes excluidas.","Sus restricciones de salud y las zonas del mapa corporal se respetan siempre. Esas precauciones no se pausan.")
    "tusk"->listOf("Activos: se aplican los filtros opcionales marcados.","En pausa: dejan de aplicarse y pueden aparecer alternativas antes excluidas.","Las restricciones de salud y zonas del mapa corporal se respetan siempre.")
    else->null
   }
   "generator","gym-generator"->when(asset){
    "igris"->listOf("1. Elige grupo, nivel y tiempo.\n2. Selecciona equipo y Ajustes extra.\n3. Pulsa Generar rutinas para obtener las combinaciones compatibles.")
    "iron"->listOf("¡Construye tu sesión! Elige grupo, nivel, tiempo, equipo y Ajustes extra. Después pulsa Generar rutinas para obtener combinaciones compatibles.")
    "tank"->listOf("Puedes adaptar la sesión a lo que necesitas: elige grupo, nivel, tiempo, equipo y Ajustes extra. Cuando estés listo, pulsa Generar rutinas para ver las combinaciones compatibles.")
    "beru"->listOf("Elija el grupo, nivel, tiempo, equipo y Ajustes extra, mi rey. Al pulsar Generar rutinas, el Sistema preparará combinaciones compatibles con su selección.")
    "tusk"->listOf("Configura el grupo, nivel, tiempo, equipo y Ajustes extra según la sesión que buscas.","Cuando hayas terminado de elegir, pulsa Generar rutinas. El Sistema buscará las combinaciones compatibles con esos ajustes.")
    else->null
   }
   else->null
  }
  return specific?:listOf(tutorialInstruction(asset,step,instruction,userName))
 }
 fun message(profile:JSONObject?,tier:VisualTier,context:DialogueContext,date:String=today()):String {
  val id=character(profile)
  val short=shortLine(id,context.moment)
  if(tier==VisualTier.SAVER)return short
  val group=context.group.takeIf{it in GroupEvolution.families}?.let{GroupEvolution.label(it)}
  val difficulty=when(profile?.s("difficulty")){
   "basic"->"nivel básico";"intermediate"->"nivel intermedio";"advanced"->"nivel avanzado";else->"tu nivel actual"
  }
  val isStrain=context.fatigue||context.rpe>=8
  val exercise=context.exercise.take(110)
  val detail=when(context.moment){
   DialogueMoment.WELCOME -> if(group!=null)
    "Hoy corresponde "+group.lowercase()+", con actividades compatibles con "+difficulty+"."
    else "Revisa el calendario y elige el entrenamiento que tengas pendiente."
   DialogueMoment.EXERCISE -> {
    val dose=if(context.target>0)" El objetivo mostrado es "+context.target+
     (if(context.seconds)" segundos." else " repeticiones.") else ""
    if(exercise.isBlank())"Sigue las instrucciones de la sesión."+dose
    else "Ejercicio actual: "+exercise+"."+dose
   }
   DialogueMoment.SERIES -> {
    val order=if(context.set>0&&context.sets>0)"Serie "+context.set+" de "+context.sets+". " else ""
    order+(if(exercise.isNotBlank())"Estás registrando "+exercise+". " else "")+
     "Anota únicamente la cantidad y carga que realizaste."
   }
   DialogueMoment.SURVEY -> (if(group!=null)"Has trabajado "+group.lowercase()+". " else "")+
    "Valora del 1 al 10 cuánto te costó la sesión; este registro se utilizará para revisar la próxima sesión del mismo grupo."
   DialogueMoment.COMPLETED -> (if(group!=null)"Se registró "+group.lowercase()+". " else "")+
    (if(context.rpe in 1..10)"Tu esfuerzo declarado fue "+context.rpe+" de 10. " else "")+
    "La próxima planificación consultará ese dato y los registros anteriores."
   DialogueMoment.GUIDE -> (if(group!=null)"Tu grupo de referencia es "+group.lowercase()+". " else "")+
    "Consulta el ejercicio, tu nivel y los registros antes de valorar cambios."
  }
  val attention=when{
   isStrain->"Has registrado un esfuerzo elevado o fatiga; prioriza la recuperación y revisa cualquier molestia."
   context.moment==DialogueMoment.EXERCISE&&context.cue.isNotBlank()->
    "Punto técnico de la ficha: "+context.cue.take(155)+"."
   context.moment==DialogueMoment.SERIES->"No es necesario igualar una cifra prevista si la ejecución se deteriora."
   context.moment==DialogueMoment.SURVEY->"Responde según lo que sentiste, sin cambiar la valoración para obtener más dificultad."
   else->"Si aparece dolor nuevo o aumenta una molestia, detén la actividad y revisa tus restricciones."
  }
  val opening=when(id){
   "tusk"->choose(date,context,"Controla el ritmo.","Una pausa también prepara el siguiente movimiento.")
   "igris"->choose(date,context,"Orden y constancia.","El progreso exige control.")
   "iron"->choose(date,context,"¡Escudo firme, energía lista!","¡Vamos con determinación!")
   "tank"->choose(date,context,"Cuento contigo, paso a paso.","No hace falta apresurarse.")
   "beru"->choose(date,context,"¡Que el desafío sea digno!","¡Observemos tu avance, cazador!")
   else->choose(date,context,"Pensemos en el siguiente dato útil.","Podemos interpretar el contexto antes de avanzar.")
  }
  if(tier==VisualTier.BALANCED)return short+" "+detail+
   (if(isStrain)" "+attention else "")
  val closing=when(id){
   "tusk"->"Mantén un ritmo que puedas sostener y descansa cuando lo necesites."
   "igris"->"Mantén la ejecución deliberada y registra los resultados con precisión."
   "iron"->"¡El objetivo es entrenar bien y llegar preparado a la siguiente misión!"
   "tank"->"Tu ritmo y tu descanso también forman parte del progreso."
   "beru"->"¡La auténtica victoria consiste en dominar cada movimiento!"
   else->"Distingamos esfuerzo registrado de progreso demostrado; las próximas sesiones se compararán con el historial de ese grupo."
  }
  return listOf(opening,detail,attention,closing).joinToString(" ")
 }
}
