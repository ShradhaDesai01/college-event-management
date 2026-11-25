document.addEventListener("DOMContentLoaded",()=>{
 const login=document.getElementById("login-form"), register=document.getElementById("register-form");
 if(login)login.addEventListener("submit",async e=>{e.preventDefault();try{
  const data=await apiRequest("/auth/login",{method:"POST",body:JSON.stringify({email:login.email.value,password:login.password.value})});
  localStorage.setItem("cem_token",data.token);localStorage.setItem("cem_user",JSON.stringify(data));
  location.href=data.role==="ADMIN"?"admin.html":"dashboard.html";
 }catch(err){showMessage("form-message",err.message,"error")}});
 if(register)register.addEventListener("submit",async e=>{e.preventDefault();try{
  const data=await apiRequest("/auth/register",{method:"POST",body:JSON.stringify({fullName:register.fullName.value,email:register.email.value,password:register.password.value})});
  localStorage.setItem("cem_token",data.token);localStorage.setItem("cem_user",JSON.stringify(data));location.href="dashboard.html";
 }catch(err){showMessage("form-message",err.message,"error")}});
});
