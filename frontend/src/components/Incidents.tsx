import type { Dispatch, SetStateAction } from "react"
import { useEffect, useState } from 'react'
import Incident from './Incident'
import { useNavigate } from 'react-router-dom'
import { useAuth } from './useAuth'
import type { ProfileType } from './ProfileType'
import type { IncidentsType } from './IncidentsType'
import { readApiError } from './utils/apiError'
import type { IncidentType } from './IncidentType'
import { API_BASE_URL } from "../config"
const Incidents = ({incidents,profile,setIncidents}:{incidents:IncidentsType,profile:ProfileType,setIncidents:Dispatch<SetStateAction<IncidentsType>>}) => {
  const {token,logout} = useAuth()
  const navigate = useNavigate()
  const [success,setSuccess] = useState("")
  const [error,setError] = useState("")
  const handleTakeOwnership = async(id:string)=>
    {
      const requestOptions = 
        {
          method:'PUT',
          headers:
          {
            'Content-Type':'application/json',
            Authorization:`Bearer ${token}`
          }
        }
        try{

          const res = await fetch(`${API_BASE_URL}/api/workspaces/${profile.workspace}/incidents/${id}/ownership/assign`,requestOptions)
          if(res.status == 401)
            {
              logout()
              navigate("/")
              return;
            }
          if(res.ok)
            {
              const data = await res.json()
              setIncidents((prev:IncidentsType)=>({...prev,items: prev.items.map((incident:IncidentType)=>incident.id==id ? {...incident,owner:data.id,status:"IN_PROGRESS"}:incident)
          }))
              setSuccess(id)
         
            }
            else
              {
           const message = await readApiError(res)
                setError(message)
              }
        }catch
        {
      setError("something wrong with the server")
        }
    }
    useEffect(()=>
      {
          const timer = setTimeout(() => {
            setError("")

              }, 2000);
          
          return () => clearTimeout(timer);
      
      },[error])
  return (
    <div className='flex flex-col gap-4'>
      {incidents.items && incidents.items.length != 0?
      incidents.items.map((incident:IncidentType)=>
      (<div className='rounded-xl border border-slate-200 bg-white p-5 shadow-sm hover:border-blue-200 transition-colors'>
      <Incident incident={incident}/>
      {profile.role == "AGENT" && 
      
      (
      
      <>
      
      {profile.id!=incident.reporter && profile.team == incident.assignedTeam && !["SOLVED","CLOSED","OPEN"].includes(incident.status)&&<button className='bg-blue-600 text-white px-4 py-2 rounded-lg text-sm font-medium hover:bg-blue-700 cursor-pointer' onClick={()=>navigate(`/${profile.workspace}/${incident.id}/solve`)}>Solve</button>}
      {profile.id!=incident.reporter && profile.team == incident.assignedTeam && !["SOLVED","CLOSED","IN_PROGRESS"].includes(incident.status)&&(
        <div className='flex flex-wrap gap-3 mt-4'>
        <button className='bg-slate-100 text-slate-700 px-4 py-2 rounded-lg text-sm font-medium hover:bg-slate-200 cursor-pointer' onClick={()=>handleTakeOwnership(incident.id)}>Take Ownership</button>
        {success == incident.id &&<h3 className='success'>AGENT took ownership successfully</h3>}
        {error == incident.id&&<h3 className='error'>something wrong with taking ownership</h3>}
        </div>)}
      
      </>)}
        </div>
      )):<h2  className="text-center text-slate-500 py-10">No incident found.</h2> }
      {error && <h3 className="text-center text-red-500 py-10">{error}</h3>}
    </div>
  )
}

export default Incidents