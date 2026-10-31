import { API_BASE_URL } from "../config"
import  { useEffect, useState } from 'react'
import { useNavigate, useParams } from 'react-router-dom'
import { useAuth } from './useAuth'
import Navbar from './Navbar'
import type { ProfileType } from './ProfileType'
import { readApiError } from './utils/apiError'
import { type IncidentType } from './IncidentType'
const SolveIncident = ({profile}:{profile:ProfileType}) => {
    const {id,incidentId} = useParams()
    const {token,logout} = useAuth()
    const [incident,setIncident] = useState<IncidentType>()
    const navigate = useNavigate()
    const [error,setError]= useState("")
    const [solution,setSolution] = useState("")

    const handleSolveIncident = async(e:React.FormEvent<HTMLFormElement>)=>
        {
            e.preventDefault()
            const requestOptions = 
            {
                method:"PUT",
                headers:{"Content-Type":"application/text",Authorization:`Bearer ${token}`},
                body: solution
            }
            try{

                const res = await fetch(`${API_BASE_URL}/api/workspaces/${id}/incidents/${incidentId}/solve`,requestOptions)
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
              }catch(err)
              {
                console.log(err)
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
    <section className='ml-64 min-h-screen bg-slate-50 p-8 space-y-6'>
        <h1 className='text-2xl font-bold text-slate-900'>Solve Incident</h1>
    <div className='bg-white rounded-xl border border-slate-200 shadow-sm p-6'>
        {incident&&(
            <>
    <form className='max-w-2xl space-y-4 text-sm text-slate-700 break-words [&_span]:font-semibold [&_span]:text-slate-500' onSubmit={(e)=>handleSolveIncident(e)}>
        <h3>
            <span>incident Title:</span> {incident.title}
        </h3>

        <h3>
            <span>incident description:</span> {incident.description}
        </h3>
        <h3><span>Solution:</span></h3>
        <textarea className='w-full min-h-36 rounded-lg border border-slate-300 px-3 py-2 text-sm outline-none focus:ring-2 focus:ring-blue-500' value={solution} onChange={(e)=>setSolution(e.target.value)}/>
        
         
       
        <button className="bg-blue-600 text-white px-5 py-2.5 rounded-lg text-sm font-medium hover:bg-blue-700 cursor-pointer">Solve</button>
    </form>
       {incident.resolution &&(
        <div className='mt-6 rounded-lg border border-blue-100 bg-blue-50 p-5 space-y-3'>
        <p className='text-sm text-slate-700 whitespace-pre-wrap break-words'>{incident.resolution}</p>

        <h3 className='text-xs text-slate-500'>{incident.resolvedAt}</h3>
        </div>)}
        
        </>)}
    </div>
    {error && <h3 className="text-red-500 text-center">{error}</h3>}
    </section>
    
    </>
  )
}

export default SolveIncident