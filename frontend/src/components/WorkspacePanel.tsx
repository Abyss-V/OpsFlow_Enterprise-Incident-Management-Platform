import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { useAuth } from "./AuthContext";
import Navbar from "./Navbar";
import Footer from "./Footer";
import Incidents from "./Incidents";
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
const WorkspacePanel = ({profile}:{profile:ProfileType}) => {
  const { id } = useParams();
  const {token,logout} = useAuth()
  const navigate = useNavigate()
  const [error,setError] = useState("")
  const [incidents,setIncidents] = useState({items:[],nextCursor: null})
  const [loading,setLoading] = useState(false)
  const getIncidents=async(cursor)=>
    { setLoading(true) 
      const requestOptions = 
      {
        method:'GET',
        headers:
        {
          'Content-Type':'application/json',
          Authorization:`Bearer ${token}`
        }
      }
      try{
        const params = new URLSearchParams({size:"10"
        })
        if(cursor) params.set("cursor",cursor)
        const res = await fetch(`http://localhost:8080/api/workspaces/${id}/incidents?${params}`,requestOptions)
        if(res.status == 401)
          {
            logout()
            navigate("/")
            return;
          }
        if(res.ok)
          {
              const data  = await res.json()
              setIncidents(prev=>({items:cursor?
                [...prev.items,...data.items]
                : data.items,
                nextCursor:data.nextCursor}))
                
       
          }
          else
          {
            const message = await readApiError(res)
            setError(message)
          }
      }catch(err)
      {
        setError("something wrong with the server")
      }finally
      {
        setLoading(false)
      }
    }
  useEffect(()=>
    {
          getIncidents(null)
    },[])

  return (
    <>
    <Navbar profile={profile}/>
    <div className="incidents-panel">
      <h1><span>Workspace Id:</span> {profile.workspace}</h1>

        <button onClick={()=>navigate("/incidentpanel")}>Create/Edit Incidents</button>
        <button onClick={()=>navigate(`/${id}/teams`)}>Teams</button>
      <div className="incidents-container">
      <h2>Incidents</h2>
      <Incidents profile={profile} setIncidents={setIncidents} incidents={incidents}/>
      {incidents.nextCursor !== null && (<button disabled={loading} onClick={()=>getIncidents(incidents.nextCursor)}>{loading?"Loading...":"Load More"}</button>)}      </div>
    {error && <h3 className="error">{error}</h3>}
    </div>
    <Footer profile={profile}/>
    </>
  )
}

export default WorkspacePanel