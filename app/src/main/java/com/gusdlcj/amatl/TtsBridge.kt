package com.gusdlcj.amatl

import android.webkit.WebView
import org.json.JSONObject

object READER {
    var web: WebView? = null
    var curCh = -1
    var open: ((Int) -> Unit)? = null
    var onPage: (() -> Unit)? = null
    var color = "rgba(212,175,90,0.4)"
    var turn: ((Boolean) -> Unit)? = null
    private var wantCh = -1
    private var text = ""
    private var hint = 0
    private var has = false

    fun mark(ch: Int, t: String, h: Int) {
        text = t
        hint = h
        has = true
        val moved = ch != wantCh
        wantCh = ch
        if (curCh != ch) {
            if (moved) open?.invoke(ch)
            return
        }
        js()
    }

    fun loaded(ch: Int) {
        curCh = ch
        if (has && ch == wantCh) js()
    }

    private fun js() {
        val w = web ?: return
        w.evaluateJavascript(
            "window.AMT?AMT.mark(" + JSONObject.quote(text) + "," + hint + "," + JSONObject.quote(color) + "):-1"
        ) { r -> if (r?.trim() == "1") onPage?.invoke() }
    }

    fun clear() {
        has = false
        wantCh = -1
        web?.evaluateJavascript("if(window.AMT)AMT.clear()", null)
    }

    fun detach() {
        web = null
        open = null
        onPage = null
        curCh = -1
        turn = null
    }
}

private val ENT = listOf(
    "&hellip;" to "…", "&laquo;" to "«", "&raquo;" to "»", "&mdash;" to "—", "&ndash;" to "–",
    "&ldquo;" to "“", "&rdquo;" to "”", "&lsquo;" to "‘", "&rsquo;" to "’", "&iexcl;" to "¡", "&iquest;" to "¿"
)

private fun cpOf(v: Int?, orig: String): String =
    if (v == null || v == 60 || v == 62 || v == 38 || v < 32 || v > 0x10FFFF) orig
    else String(Character.toChars(v))

fun decodeEnt(s: String): String {
    var t = s.replace(Regex("&#[xX]([0-9a-fA-F]+);")) { m -> cpOf(m.groupValues[1].toIntOrNull(16), m.value) }
        .replace(Regex("&#([0-9]+);")) { m -> cpOf(m.groupValues[1].toIntOrNull(), m.value) }
    for ((k, v) in ENT) t = t.replace(k, v)
    return t
}

val AMT_JS = """
(function(){
var d=document.getElementById('am');
if(!d||window.AMT)return;
var re=/\s/;
window.AMT={last:-1,
clear:function(){
var o=d.querySelectorAll('span.amt');
for(var i=0;i<o.length;i++){var s=o[i],p=s.parentNode;if(!p)continue;while(s.firstChild)p.insertBefore(s.firstChild,s);p.removeChild(s);p.normalize();}
},
mark:function(text,hint,col){
AMT.clear();
var w=document.createTreeWalker(d,NodeFilter.SHOW_TEXT,null),nodes=[],mp=[],of=[],parts=[],n,k=0;
while((n=w.nextNode())){
nodes.push(n);var v=n.nodeValue;
for(var j=0;j<v.length;j++){var c=v.charAt(j);if(!re.test(c)){parts.push(c);mp.push(k);of.push(j);}}
k++;
}
var N=parts.join('');
var q=text.replace(/\s/g,'');
if(q.length<3)return -1;
var from=Math.max(0,hint-400),st=-1,offs=[0,12,24];
for(var a=0;a<2&&st<0;a++){
for(var t=0;t<offs.length;t++){
var key=q.substr(offs[t],12);
if(key.length<6)break;
var p=N.indexOf(key,a==0?from:0);
if(p>=0){st=p-offs[t];break;}
}
}
if(st<0)return -1;
st=Math.max(0,st);
var en=Math.min(N.length,st+q.length)-1;
if(en<st)return -1;
var A=mp[st],B=mp[en],spans=[];
for(var i=A;i<=B;i++){
var tn=nodes[i],so=(i==A)?of[st]:0,eo=(i==B)?of[en]+1:tn.nodeValue.length;
if(eo<tn.nodeValue.length)tn.splitText(eo);
if(so>0)tn=tn.splitText(so);
if(tn.nodeValue.length==0)continue;
var sp=document.createElement('span');
sp.className='amt';
sp.style.cssText='background-color:'+col+'!important;border-radius:3px';
tn.parentNode.insertBefore(sp,tn);
sp.appendChild(tn);
spans.push(sp);
}
if(!spans.length)return -1;
var rc=spans[0].getClientRects();
var r=rc.length?rc[0]:spans[0].getBoundingClientRect();
var pg=Math.floor((r.left+d.scrollLeft+2)/window.innerWidth);
if(pg!==AMT.last){AMT.last=pg;AM.go(pg);return 1;}
return 0;
}};
})();
"""
