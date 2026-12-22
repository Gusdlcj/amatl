package com.gusdlcj.amatl

fun readerJs4(bg: String, fg: String, size: Int, line: Float, m: Int, font: String, frac: Float): String = """
(function(){
var M=$m;
var d=document.getElementById('am');
if(!d){
d=document.createElement('div');d.id='am';
while(document.body.firstChild){d.appendChild(document.body.firstChild);}
document.body.appendChild(d);
if(!document.documentElement.lang){document.documentElement.lang='es';}
var s=document.createElement('style');
s.textContent='@font-face{font-family:AmLit;src:url(https://amatl.local/__f/literata.ttf);font-weight:200 900}@font-face{font-family:AmRS;src:url(https://amatl.local/__f/robotoslab.ttf)}html,body{margin:0!important;padding:0!important;height:100%!important;width:100%!important;overflow:hidden!important;background:$bg!important}#am,#am *{color:$fg!important;background-color:transparent!important;font-family:$font!important;break-before:auto!important;break-after:auto!important;break-inside:auto!important;page-break-before:auto!important;page-break-after:auto!important;page-break-inside:auto!important}#am{font-size:${size}px!important;line-height:$line!important;text-align:justify;-webkit-hyphens:auto;hyphens:auto}#am p{margin:0 0 .8em 0!important}#am h1,#am h2,#am h3{margin:.7em 0!important}';
(document.head||document.documentElement).appendChild(s);
var im=document.createElement('style');im.id='amimg';
(document.head||document.documentElement).appendChild(im);
}
function cap(){
var els=d.querySelectorAll('*'),lim=Math.min(els.length,300),H=window.innerHeight;
for(var i=0;i<lim;i++){
var cs=getComputedStyle(els[i]);
['marginTop','paddingTop','marginBottom'].forEach(function(k){
var v=parseFloat(cs[k]);
if(v>H*0.1){els[i].style.setProperty(k.replace(/[A-Z]/g,function(x){return '-'+x.toLowerCase();}),(H*0.05)+'px','important');}
});
}
}
function lay(){
var W=window.innerWidth,H=window.innerHeight,PV=H<500?14:28;
d.style.cssText='position:fixed!important;top:0!important;left:0!important;overflow:hidden!important;box-sizing:border-box!important;width:'+W+'px!important;height:'+H+'px!important;padding:'+PV+'px '+M+'px!important;column-width:'+(W-2*M)+'px!important;column-gap:'+(2*M)+'px!important;column-fill:auto!important;';
document.getElementById('amimg').textContent='#am img,#am svg{max-width:100%!important;max-height:'+(H-2*PV-20)+'px!important;height:auto!important;object-fit:contain}';
}
window.AM={
pages:function(){return Math.max(1,Math.ceil((d.scrollWidth-12)/window.innerWidth));},
cur:function(){return Math.round(d.scrollLeft/window.innerWidth);},
go:function(i){AM.cp=i;d.scrollLeft=i*window.innerWidth;},
next:function(){var c=AM.cur(),n=AM.pages(),b=d.scrollLeft;if(c<n-1){AM.go(c+1);if(Math.abs(d.scrollLeft-b)>2)return 1;}return 0;},
prev:function(){var c=AM.cur();if(c>0){AM.go(c-1);return 1;}return 0;},
frac:function(){return AM.cur()/AM.pages();}
};
d.addEventListener('scroll',function(){var t=(AM.cp||0)*window.innerWidth;if(Math.abs(d.scrollLeft-t)>2){d.scrollLeft=t;}});window.addEventListener('scroll',function(){window.scrollTo(0,0);});
function place(){var f=$frac;if(f<0){AM.go(AM.pages()-1);}else{AM.go(Math.floor(f*AM.pages()+1e-6));}}
function redo(){var f=AM.frac();lay();AM.go(Math.floor(f*AM.pages()+1e-6));}
lay();cap();
setTimeout(function(){lay();place();},150);
setTimeout(redo,700);
setTimeout(redo,1800);
window.addEventListener('load',redo);
window.addEventListener('resize',redo);
var imgs=d.querySelectorAll('img');
for(var i=0;i<imgs.length;i++){imgs[i].addEventListener('load',redo);}
})();
"""
