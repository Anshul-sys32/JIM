const status=document.querySelector("#status");
const image=document.querySelector("#demo");
const params=new URLSearchParams(location.search);
const exercise=params.get("exercise")||"pushup";
const assets={bench:"bench",pushup:"pushup",incline_db:"incline_db",pullup:"pullup",row:"row",latpulldown:"latpulldown",ohp:"ohp",lateral:"lateral",facepull:"facepull",curl:"curl",chinup:"chinup",triceps:"triceps",squat:"squat",legpress:"legpress",rdl:"rdl",bridge:"bridge",calf:"calf",plank:"plank",deadbug:"deadbug"};
function fail(message){status.textContent=message;status.hidden=false;}
const asset=assets[exercise];
if(!asset){fail("No exercise-specific animation is mapped for this movement.");}
else{
 const reducedMotion=window.matchMedia("(prefers-reduced-motion: reduce)").matches;
 image.src=`media/${asset}.${reducedMotion?"png":"webp"}`;
 image.alt=`3D movement demonstration: ${exercise}`;
 image.addEventListener("load",()=>{status.hidden=true;},{once:true});
 image.addEventListener("error",()=>fail("The offline exercise animation could not be loaded."),{once:true});
}
