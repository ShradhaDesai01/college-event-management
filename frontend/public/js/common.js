function showMessage(id, message, type="info") {
 const el=document.getElementById(id); if(!el)return;
 el.textContent=message; el.className=`message ${type}`; el.hidden=false;
}
function currentUser(){try{return JSON.parse(localStorage.getItem("cem_user")||"null")}catch{return null}}
function requireLogin(){if(!localStorage.getItem("cem_token"))location.href="login.html"}
function logout(){localStorage.removeItem("cem_token");localStorage.removeItem("cem_user");location.href="index.html"}
function formatDate(value){return new Date(value).toLocaleString([], {dateStyle:"medium",timeStyle:"short"})}
function escapeHtml(value=""){return String(value).replace(/[&<>"']/g,c=>({"&":"&amp;","<":"&lt;",">":"&gt;",'"':"&quot;","'":"&#39;"}[c]))}
