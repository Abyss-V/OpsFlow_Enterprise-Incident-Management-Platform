
import { Route, Routes } from 'react-router-dom'
import './App.css'
import { useAuth } from './components/useAuth'

import HomePage from './components/HomePage'
import Login from './components/Login'

import Signup from './components/Signup'
import Notfound from './components/Notfound'
import { useEffect, useState } from 'react'
import AdminPanel from './components/AdminPanel'
import Profile from './components/Profile'
import WorkspacePanel from './components/WorkspacePanel'
import IncidentPanel from './components/IncidentPanel'

import WorkspaceAdminPanel from './components/WorkspaceAdminPanel'
import SolveIncident from './components/SolveIncident'
import ShowSolution from './components/ShowSolution'

import Teams from './components/Teams'
import { type ProfileType } from './components/ProfileType'
import { API_BASE_URL } from './config'

function App() {
  const { token, isAuthenticated ,logout} = useAuth();
  const [profile,setProfile] = useState<ProfileType>()

  useEffect(()=>
    {
      if(!token)
        {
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
        const res = await fetch(`${API_BASE_URL}/api/users/profile`,requestOptions)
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
      }catch(err:unknown)
      {
        console.log(err instanceof Error ? err.message : String(err))
        
       
        
      }
      }
      getProfile()
      
    // Intentionally rerun only when the listed dependencies change.
    // eslint-disable-next-line react-hooks/exhaustive-deps
    },[token,isAuthenticated])
    useEffect(()=>
      {
        if(isAuthenticated)
        {
        const checklogout = setInterval(async()=>
          {
     
        try {
          const res = await fetch(
            `${API_BASE_URL}/api/users/profile`,
            {
              headers: {
                Authorization: `Bearer ${token}`
              }
            }
          );
        
          if (res.status === 401) {
            logout();
            setProfile(undefined);
          }
        } catch (err) {
          console.error("Authentication check failed:", err);
        }
          },2000)
 
            return () => {
              clearInterval(checklogout);
        }
        
        };
      // Intentionally rerun only when the listed dependencies change.
      // eslint-disable-next-line react-hooks/exhaustive-deps
      },[token])
      if (isAuthenticated && !profile) {
        return;
      }
  return (
 
      
      <Routes>
         {((profile && profile.role!="PLATFORMADMIN") || !isAuthenticated ) &&<Route path="/" element={isAuthenticated && profile? <HomePage profile={profile} /> :<Login/>}/>}
        {!isAuthenticated&&<Route path="/signup" element={<Signup/>}/>}
        {((profile&&profile.role == "PLATFORMADMIN"))&&<Route path="/adminpanel" element={isAuthenticated && <AdminPanel profile={profile} /> }/>}
        {isAuthenticated && profile&& <Route path='/profile' element={<Profile profile={profile}/>}/>}
        {(profile&&profile.role != "PLATFORMADMIN")&& <Route path='/:id' element={<WorkspacePanel profile={profile}/>}/>}
        {(profile&&profile.role != "PLATFORMADMIN")&& <Route path='/incidentpanel' element={<IncidentPanel profile={profile}/>}/>}
        {((profile&&profile.role == "WORKSPACEADMIN"))&&<Route path="/workspaceadminpanel" element={isAuthenticated && <WorkspaceAdminPanel profile={profile} /> }/>}
        {((profile&&profile.role == "AGENT"))&&<Route path=":id/:incidentId/solve" element={isAuthenticated && <SolveIncident  profile={profile} /> }/>}
        {((profile))&&<Route path=":id/:incidentId/showsolution" element={isAuthenticated && <ShowSolution profile={profile} /> }/>}
        {((profile&&profile.role != "PLATFORMADMIN"))&&<Route path=":id/teams" element={isAuthenticated && <Teams profile={profile} /> }/>}

        <Route path="/notfound" element={<Notfound/>}/>
        <Route path="*" element={<Notfound/>}/>

      </Routes>
     
  )
}

export default App
