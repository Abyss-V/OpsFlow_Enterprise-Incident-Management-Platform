import { API_BASE_URL } from "../config"
import  { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuth } from './useAuth'
import Navbar from './Navbar'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
import { type IncidentType } from './IncidentType'
const ShowSolution = ({profile}:{profile:ProfileType}) => {
    const {id,incidentId} = useParams()
    const {token,logout} = useAuth()
    const navigate = useNavigate()
    const [error,setError] = useState("")
    const [incident,setIncident] = useState<IncidentType>()
    useEffect(()=>{
        const getIncident = async()=>
            {
                const requestOptions = 
                {
                    method:"GET",
                    headers:{"Content-Type":"application/json",Authorization:`Bearer ${token}`}
                }
                try{
    
                    const res = await fetch(`${API_BASE_URL}/api/workspaces/${id}/incidents/${incidentId}`,requestOptions)
                    if(res.status == 401)
                      {
                        logout()
                        navigate("/")
                        return;
                      }
                    if(res.ok)
                      {
                          const incid  = await res.json()
                          setIncident(incid)
                   
                      }
                      else{
                                        const message = await readApiError(res)

                                    setError(message)

                      }
                  }catch
                  {
                                    setError("Something wrong with server")
                  }
            }
            getIncident()
        
    // Intentionally run on mount using initial values.
    // eslint-disable-next-line react-hooks/exhaustive-deps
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
    
        {incident&&(
            <div className='ml-64 p-8 min-h-screen bg-slate-50 space-y-6'>
                <h1 className='text-2xl font-bold text-slate-900'>Solution</h1>
        <div className='border bg-white space-y-4 p-8 border-slate-200 shadow-sm rounded-lg  min-w-0  text-sm text-slate-700 break-words  [&_span]:font-semibold [&_span]:text-slate-500'>
        <h3><span>Incident Id:</span> {incident.id}</h3>
        <h3><span>Incident Title:</span> {incident.title}</h3>
        <div className='space-y-2'>
        <h3 className='text-sm font-semibold text-slate-500'>Incident Description:</h3><p className='text-sm text-slate-700 whitespace-pre-wrap break-words'>{incident.description}</p>
        </div>
        <h3><span>Incident Status:</span> {incident.status}</h3>
        <h3><span>Incident Solver:</span> {incident.owner}</h3>
        <h3><span>Incident Reporter:</span> {incident.reporter}</h3>
        <h3><span>Incident Service:</span> {incident.service}</h3>
        <h3><span>Incident Team:</span> {incident.assignedTeam}</h3>
        <div className='space-y-2'>
        <h3 className='text-sm font-semibold text-slate-500'>Incident Resolution:</h3><p className='text-sm text-slate-700 whitespace-pre-wrap break-words'>{incident.resolution}</p>
        </div>        <h3><span>Incident ResolvedAt:</span> {incident.resolvedAt}</h3>
        <h3><span>Incident createdAt:</span> {incident.createdAt}</h3>
        </div>
        </div>
        )}
        {error&&<h3 className="ml-64 px-8 text-sm text-red-600">{error}</h3>}
    
    </>
  )
}

export default ShowSolution