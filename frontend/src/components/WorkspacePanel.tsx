import { useEffect, useState } from "react";
import { useNavigate, useParams } from "react-router-dom";
import { useAuth } from "./AuthContext";
import Navbar from "./Navbar";
import Incidents from "./Incidents";
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
import { type IncidentsType } from "./IncidentsType";
const WorkspacePanel = ({profile}:{profile:ProfileType}) => {
  const { id } = useParams();
  const {token,logout} = useAuth()
  const navigate = useNavigate()
  const [error,setError] = useState("")
  const [incidents,setIncidents] = useState<IncidentsType>({items:[],nextCursor:''})
  const [loading,setLoading] = useState(false)
  const getIncidents=async(cursor:string)=>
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
          getIncidents("")
    },[])
    useEffect(()=>
      {
          const timer = setTimeout(() => {
            setError("")

              }, 2000);
          
          return () => clearTimeout(timer);
      
      },[error])
  return (
    <>
    <Navbar profile={profile}/>
    <div className="ml-64 min-h-screen bg-slate-50 p-8">
      <h1 className="text-2xl font-bold text-slate-900">Workspace Dashboard</h1>
      <p className="text-sm text-slate-500 mt-2">
  Workspace ID: {profile.workspace}
</p>
<div className="flex gap-3 mt-6 mb-8">
        <button className="bg-blue-600 text-white px-5 py-2.5 rounded-lg hover:bg-blue-700 cursor-pointer"  onClick={()=>navigate("/incidentpanel")}>Create/Edit Incidents</button>
        <button  className="bg-white border border-slate-200 text-slate-700 px-5 py-2.5 rounded-lg hover:bg-slate-100 cursor-pointer" onClick={()=>navigate(`/${id}/teams`)}>Teams</button>
      </div>
      <div className="bg-white rounded-xl border border-slate-200 shadow-sm p-6">
      <h2 className="text-xl font-semibold text-slate-800 mb-5">Incidents</h2>
      <Incidents profile={profile} setIncidents={setIncidents} incidents={incidents}/>
      {incidents.nextCursor !== null && (<button disabled={loading} onClick={()=>getIncidents(incidents.nextCursor)}>{loading?"Loading...":"Load More"}</button>)}      </div>
    {error && <h3 className="text-center text-red-500">{error}</h3>}
    </div>
    
    </>
  )
}

export default WorkspacePanel