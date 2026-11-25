async function loadEvents(){
 const container=document.getElementById("events"); container.innerHTML="<p>Loading events…</p>";
 try{
  const q=document.getElementById("search").value.trim();
  const events=await apiRequest(`/events${q?`?q=${encodeURIComponent(q)}`:""}`);
  container.innerHTML=events.length?events.map(e=>`<article class="event-card">
   ${e.imageUrl?`<img src="${escapeHtml(e.imageUrl)}" alt="" onerror="this.style.display='none'">`:""}
   <div class="event-content"><span class="tag">Upcoming event</span><h3>${escapeHtml(e.title)}</h3>
   <p>${escapeHtml(e.description)}</p><p><b>${formatDate(e.eventDate)}</b> · ${escapeHtml(e.venue)}</p>
   <button onclick="bookEvent(${e.id})">Register</button></div></article>`).join(""):"<p>No events found. Try another search.</p>";
 }catch(e){container.innerHTML=`<p class="error">${escapeHtml(e.message)}</p>`}
}
async function bookEvent(id){
 if(!localStorage.getItem("cem_token")){location.href="login.html";return}
 try{await apiRequest(`/registrations/${id}`,{method:"POST"});alert("Registration confirmed! View it in your dashboard.");}
 catch(e){alert(e.message)}
}
document.addEventListener("DOMContentLoaded",()=>{loadEvents();document.getElementById("search").addEventListener("input",loadEvents)});
