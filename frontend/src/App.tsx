
import { Route, Routes } from 'react-router-dom'
import './App.css'
import { useAuth } from './components/AuthContext'

import HomePage from './components/HomePage'
import Login from './components/Login'

import Signup from './components/Signup'
import Notfound from './components/Notfound'
import { useEffect, useState } from 'react'
import AdminPanel from './components/AdminPanel'
import Profile from './components/Profile'
import WorkspacePanel from './components/WorkspacePanel'
import IncidentPanel from './components/IncidentPanel'
import About from './components/About'
import WorkspaceAdminPanel from './components/WorkspaceAdminPanel'
import SolveIncident from './components/SolveIncident'
import Incident from './components/Incident'
import ShowSolution from './components/ShowSolution'

import Teams from './components/Teams'

function App() {
  const { token, isAuthenticated ,logout} = useAuth();
  const [profile,setProfile] = useState(null)

  useEffect(()=>
    {
      if(!token)
        {
          setProfile(null)
          return;
        }
      const getProfile = async()=>{
        const requestOptions = 
        {
          method:'GET',
          headers:{'Content-Type':'application/json',Authorization:`Bearer ${token}`}
          
        }
        try
        {
        const res = await fetch("http://localhost:8080/api/users/profile",requestOptions)
        if(res.status == 401)
          {
            logout()
            return;
          }
        if(res.ok)
          {
            const data = await res.json()
            setProfile(data)
        
          } 
        else
        {
  
          throw new Error("Something Wrong")
        }
      }catch(err)
      {
        console.log(err.message)
        
       
        
      }
      }
      getProfile()
      
    },[token,isAuthenticated])
    useEffect(()=>
      {
        if(isAuthenticated)
        {
        const checklogout = setInterval(async()=>
          {
     
        try {
          const res = await fetch(
            "http://localhost:8080/api/users/profile",
            {
              headers: {
                Authorization: `Bearer ${token}`
              }
            }
          );
        
          if (res.status === 401) {
            logout();
            setProfile(null);
          }
        } catch (err) {
          console.error("Authentication check failed:", err);
        }
          },2000)
 
            return () => {
              clearInterval(checklogout);
        }
        
        };
      },[token])
      if (isAuthenticated && !profile) {
        return;
      }
  return (
 
      
      <Routes>
         {((profile && profile.role!="PLATFORMADMIN") || !isAuthenticated ) &&<Route path="/" element={isAuthenticated? <HomePage profile={profile} /> :<Login/>}/>}
        {!isAuthenticated&&<Route path="/signup" element={<Signup/>}/>}
        {((profile&&profile.role == "PLATFORMADMIN"))&&<Route path="/adminpanel" element={isAuthenticated && <AdminPanel profile={profile} /> }/>}
        {isAuthenticated&& <Route path='/profile' element={<Profile profile={profile}/>}/>}
        {(profile&&profile.role != "PLATFORMADMIN")&& <Route path='/:id' element={<WorkspacePanel profile={profile}/>}/>}
        {(profile&&profile.role != "PLATFORMADMIN")&& <Route path='/incidentpanel' element={<IncidentPanel profile={profile}/>}/>}
        {isAuthenticated&& <Route path='/about' element={<About profile={profile}/>}/>}
        {((profile&&profile.role == "WORKSPACEADMIN"))&&<Route path="/workspaceadminpanel" element={isAuthenticated && <WorkspaceAdminPanel profile={profile} /> }/>}
        {((profile&&profile.role == "AGENT"))&&<Route path=":id/:incidentId/solve" element={isAuthenticated && <SolveIncident  profile={profile} /> }/>}
        {((profile&&profile.role == "AGENT"))&&<Route path=":id/:incidentId/showsolution" element={isAuthenticated && <ShowSolution profile={profile} /> }/>}
        {((profile&&profile.role != "PLATFORMADMIN"))&&<Route path=":id/teams" element={isAuthenticated && <Teams profile={profile} /> }/>}

        <Route path="/notfound" element={<Notfound/>}/>
        <Route path="*" element={<Notfound/>}/>

      </Routes>
     
  )
}

export default App
