package com.huntersystem.app

// Grouping affects only presentation. Every material and technical skill keeps its
// own explicit, independently confirmed key for the training compatibility rules.
private data class MaterialGroup(val title:String,val ids:List<String>)
private val materialGroups=listOf(
 MaterialGroup("Espacio y apoyo",listOf("space","wall","mat","chair","support","table","towel","stick","doorframe","ball","slider","swissball","foamroller","footanchor")),
 MaterialGroup("Bandas y barras",listOf("band","anchor","pullbar","lowbar","parallels","suspension","rings","abwheel")),
 MaterialGroup("Pesas y gimnasio",listOf("kb","plate","weightbelt","inclinebench","trapbar","safetybar","landmine","rack","lightlever","romanchair","sled","strap","medball","slamball","throwwall","battlerope","harness","rope")),
 MaterialGroup("Cardio y coordinación",listOf("plyobox","cones","ladder","hurdle","throwspace","partner","jumprope"))
)
private val specializedTools=setOf("trapbar","safetybar","landmine","rack","lightlever","romanchair","sled","strap","battlerope","harness","rope")
private val weightsTools=setOf("kb","plate","weightbelt","inclinebench","medball","slamball","throwwall")
internal val catalogV4120SkillKeys=listOf(
 "elite4120-ring-pushup-control","elite4120-pistol-control","elite4120-seal-row-control",
 "elite4120-reverse-hyper-control","elite4120-ghr-control","elite4120-trap-deadlift-control"
)
private val v4120GymMaterial=setOf("reversehyper4120","ghd4120","trapbar4120")
internal fun profileAllowedMaterials(equipment:String):Set<String>{
 val all=materialGroups.flatMap{it.ids}.toSet()+v4120GymMaterial+setOf("sealbench4120","weightbelt4120")
 return when(equipment){
  "gym"->all
  "db"->all-specializedTools-v4120GymMaterial
  else->all-specializedTools-weightsTools-v4120GymMaterial-"sealbench4120"
 }
}

internal fun selectedProfileMaterials(equipment:String,values:Map<String,String>):List<String>{
 val allowed=profileAllowedMaterials(equipment)
 return values.entries.filter{
  it.key.startsWith("materials46|")&&it.value=="true"&&it.key.substringAfter('|') in allowed
 }.map{it.key.substringAfter('|')}
}
internal fun selectedProfileCapabilities(equipment:String,values:Map<String,String>):List<String>{
 val allowed=profileAllowedCapabilities(equipment)
 return values.entries.filter{
  it.key.startsWith("capabilities46|")&&it.value=="true"&&it.key.substringAfter('|') in allowed
 }.map{it.key.substringAfter('|')}
}
internal fun selectedProfileGym(equipment:String,values:Map<String,String>):List<String>{
 if(equipment!="gym")return emptyList()
 val keys=setOf("barbell","cable","machine","smith","cardio","bench")
 return values.entries.filter{
  it.key.startsWith("gym_")&&it.value=="true"&&it.key.removePrefix("gym_") in keys
 }.map{it.key.removePrefix("gym_")}
}
private val capabilityGroups=listOf(
 MaterialGroup("Equilibrio y control",listOf("singlebalance","landing","rotation","hanging")),
 MaterialGroup("Fuerza y apoyos",listOf("strictpull","supporthold","overhead","inverted","nordic")),
 MaterialGroup("Técnicas avanzadas",listOf("ballistichinge","turkish","olympic","neuralguidance"))
)
internal fun profileAllowedCapabilities(equipment:String):Set<String>{
 val all=capabilityGroups.flatMap{it.ids}.toSet()+catalogV4120SkillKeys
 return when(equipment){
  "gym"->all
  "db"->all-"olympic"-catalogV4120SkillKeys.drop(3).toSet()
  else->all-setOf("overhead","ballistichinge","turkish","olympic")-catalogV4120SkillKeys.drop(2).toSet()
 }
}
/**
 * Controles compactos y explícitos.
 * Las opciones con varias claves requieren TODOS los complementos indicados:
 * nunca se infiere equipo ni habilidad a partir del nivel de entrenamiento.
 */
internal data class ProfileCompactOption(val label:String,val keys:List<String>)

internal val profileCompactMaterials=listOf(
 ProfileCompactOption("Espacio despejado, pared libre",listOf("materials46|space","materials46|wall")),
 ProfileCompactOption("Colchoneta",listOf("materials46|mat")),
 ProfileCompactOption("Silla estable",listOf("materials46|chair")),
 ProfileCompactOption("Banda elástica, anclaje seguro",listOf("materials46|band","materials46|anchor")),
 ProfileCompactOption("Barra de dominadas",listOf("materials46|pullbar")),
 ProfileCompactOption("Escalón o plataforma baja",listOf("step"))
)

internal val profileCompactGym=listOf(
 ProfileCompactOption("Barra con discos, banco (ambos)",listOf("gym_barbell","gym_bench")),
 ProfileCompactOption("Poleas, máquinas de fuerza (ambas)",listOf("gym_cable","gym_machine")),
 ProfileCompactOption("Máquinas de cardio",listOf("gym_cardio")),
 ProfileCompactOption("Rack con seguros",listOf("materials46|rack"))
)

internal val profileCompactDb=listOf(
 ProfileCompactOption("Banco de entrenamiento",listOf("bench"))
)

internal val profileCompactSkills=listOf(
 ProfileCompactOption("Equilibrio a una pierna durante 30 s",listOf("capabilities46|singlebalance")),
 ProfileCompactOption("Colgarse 20 s con control y sin dolor",listOf("capabilities46|hanging")),
 ProfileCompactOption("Aterrizar saltos bajos con estabilidad",listOf("capabilities46|landing"))
)
internal val profileCompactWeightSkill=ProfileCompactOption(
 "Control de una carga ligera sobre la cabeza, sin dolor",
 listOf("capabilities46|overhead")
)

internal fun profileCompactEquipment(equipment:String):List<ProfileCompactOption> =
 profileCompactMaterials+when(equipment){
  "gym"->profileCompactGym
  "db"->profileCompactDb
  else->emptyList()
 }

internal fun profileCompactCapabilities(equipment:String):List<ProfileCompactOption> =
 profileCompactSkills+if(equipment=="db"||equipment=="gym")listOf(profileCompactWeightSkill)
 else emptyList()

internal fun profileCompactSelected(option:ProfileCompactOption,values:Map<String,String>):Boolean=
 option.keys.all{values[it]=="true"}

/** Las selecciones avanzadas antiguas no desaparecen silenciosamente del perfil. */
internal fun profileLegacySelections(equipment:String,values:Map<String,String>):List<String>{
 val shown=(profileCompactEquipment(equipment)+profileCompactCapabilities(equipment))
  .flatMap{it.keys}.toSet()
 return values.keys.filter{key->
  values[key]=="true"&&key !in shown&&(
   key.startsWith("materials46|")||key.startsWith("capabilities46|")||
   key.startsWith("gym_")||key=="bench"||key=="step"
  )
 }.sorted()
}
