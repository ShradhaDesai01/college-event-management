document.addEventListener("DOMContentLoaded",async()=>{
 requireLogin();const user=currentUser();document.getElementById("welcome").textContent=`Welcome, ${user?.fullName||"student"}`;
 try{const rows=await apiRequest("/registrations/mine");const box=document.getElementById("my-events");
 box.innerHTML=rows.length?rows.map(r=>`<article class="simple-card"><h3>${escapeHtml(r.event.title)}</h3><p>${formatDate(r.event.eventDate)} · ${escapeHtml(r.event.venue)}</p><button class="secondary" onclick="cancelEvent(${r.event.id})">Cancel registration</button></article>`).join(""):"<p>You have not registered for any events yet.</p>";
 }catch(e){showMessage("dashboard-message",e.message,"error")}
});
async function cancelEvent(id){if(!confirm("Cancel this event registration?"))return;try{await apiRequest(`/registrations/${id}`,{method:"DELETE"});location.reload()}catch(e){alert(e.message)}}
